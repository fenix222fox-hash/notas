package com.fenix222fox.notas;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Casca Android do app Notas: um WebView em tela cheia carregando o app web
 * que fica em assets/www. Não usa bibliotecas externas nem pede permissões.
 */
public class MainActivity extends Activity {

    private static final int REQ_FILE = 1001;
    private static final int REQ_SAVE = 1002;

    private static final int COLOR_BG_LIGHT = 0xFFF4F0E7;
    private static final int COLOR_PANEL_LIGHT = 0xFFECE6DA;
    private static final int COLOR_NAV_LIGHT_OLD = 0xFF2B2822;
    private static final int COLOR_BG_DARK = 0xFF191815;
    private static final int COLOR_PANEL_DARK = 0xFF131210;

    private static final String START_URL = "file:///android_asset/www/index.html";

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private String pendingSaveContent;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);   // necessário para file:///android_asset em targetSdk >= 30
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("file".equals(scheme) || "about".equals(scheme)
                        || "data".equals(scheme) || "blob".equals(scheme)) {
                    return false;
                }
                // Qualquer link externo abre no navegador padrão do aparelho
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                }
                return true;
            }
        });

        // Habilita o <input type="file"> usado na importação de backup
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;

                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                        "application/json", "text/plain", "application/octet-stream"
                });
                try {
                    startActivityForResult(intent, REQ_FILE);
                } catch (Exception e) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
                return true;
            }
        });

        webView.addJavascriptInterface(new Bridge(), "AndroidBridge");

        setContentView(webView);
        applySystemBars(isSystemDark());

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(START_URL);
        }
    }

    /* ---------------------------------------------------------------------
       Ponte JS -> Android
       --------------------------------------------------------------------- */
    private class Bridge {
        /** Exportação de backup: abre o seletor nativo "Salvar como…". */
        @JavascriptInterface
        public void saveBackup(String filename, String content) {
            pendingSaveContent = content;
            final Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, sanitizeFilename(filename));
            runOnUiThread(() -> {
                try {
                    startActivityForResult(intent, REQ_SAVE);
                } catch (Exception e) {
                    pendingSaveContent = null;
                    notifyBackupResult(false);
                }
            });
        }

        /** Mantém as barras do sistema combinando com o tema claro/escuro do app web. */
        @JavascriptInterface
        public void setTheme(String theme) {
            final boolean dark = "dark".equals(theme);
            runOnUiThread(() -> applySystemBars(dark));
        }
    }

    /* ---------------------------------------------------------------------
       Resultado dos seletores de arquivo
       --------------------------------------------------------------------- */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_FILE) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    result = new Uri[count];
                    for (int i = 0; i < count; i++) {
                        result[i] = data.getClipData().getItemAt(i).getUri();
                    }
                } else if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
            }
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(result);
                filePathCallback = null;
            }
        } else if (requestCode == REQ_SAVE) {
            boolean ok = false;
            String content = pendingSaveContent;
            pendingSaveContent = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null && content != null) {
                try (OutputStream os = getContentResolver().openOutputStream(data.getData())) {
                    if (os != null) {
                        os.write(content.getBytes(StandardCharsets.UTF_8));
                        os.flush();
                        ok = true;
                    }
                } catch (Exception ignored) {
                }
            }
            notifyBackupResult(ok);
        }
    }

    private void notifyBackupResult(boolean ok) {
        if (webView == null) return;
        webView.evaluateJavascript(
                "window.__notasOnBackupResult && window.__notasOnBackupResult(" + (ok ? "true" : "false") + ");",
                null);
    }

    /* ---------------------------------------------------------------------
       Botão "voltar": deixa o app web fechar modal/editor antes de sair
       --------------------------------------------------------------------- */
    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        webView.evaluateJavascript(
                "(function(){try{return !!(window.__notasHandleBack && window.__notasHandleBack());}catch(e){return false;}})()",
                value -> {
                    if ("true".equals(value)) return;
                    if (webView != null && webView.canGoBack()) {
                        webView.goBack();
                    } else {
                        finish();
                    }
                });
    }

    /* ---------------------------------------------------------------------
       Barras do sistema (status/navegação) e cores de fundo
       --------------------------------------------------------------------- */
    private boolean isSystemDark() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    @SuppressWarnings("deprecation")
    private void applySystemBars(boolean dark) {
        int bg = dark ? COLOR_BG_DARK : COLOR_BG_LIGHT;
        int panel = dark ? COLOR_PANEL_DARK : COLOR_PANEL_LIGHT;

        Window window = getWindow();
        window.setStatusBarColor(panel);
        window.setNavigationBarColor(bg);
        window.setBackgroundDrawable(new ColorDrawable(bg));

        View decor = window.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (dark) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                // Android 7.x não escurece os ícones da barra de navegação: usa fundo escuro
                window.setNavigationBarColor(COLOR_NAV_LIGHT_OLD);
            }
        }
        decor.setSystemUiVisibility(flags);

        if (webView != null) webView.setBackgroundColor(bg);
    }

    /* ---------------------------------------------------------------------
       Ciclo de vida
       --------------------------------------------------------------------- */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (webView != null) webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private static String sanitizeFilename(String name) {
        if (name == null || name.trim().isEmpty()) return "notas-backup.json";
        String clean = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (clean.isEmpty() || clean.equals(".") || clean.equals("..")) clean = "notas-backup";
        if (!clean.toLowerCase().endsWith(".json")) clean += ".json";
        return clean;
    }
}
