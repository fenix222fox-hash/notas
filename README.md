# Notas

Um app de notas simples e bonito, feito em HTML, CSS e JavaScript puros — sem dependências e sem build. Funciona no navegador (celular ou desktop), como PWA instalável e como **app Android nativo (APK)**. A interface está disponível em **português, inglês e espanhol**, e o app começa vazio, sem notas de exemplo.

<p>
  <img src="capturas/lista-escuro.png" width="230" alt="Lista de notas no tema escuro">
  <img src="capturas/nota-escuro.png" width="230" alt="Editor de nota no tema escuro">
  <img src="capturas/lista-claro.png" width="230" alt="Lista de notas no tema claro">
  <img src="capturas/icone-android.png" width="120" alt="Ícone do app Android">
</p>

## Funcionalidades

- Criar, editar e excluir notas (com confirmação) — notas em branco não ficam salvas
- Salvamento automático no dispositivo (`localStorage`) enquanto você digita
- Busca por título e conteúdo, ignorando acentos e maiúsculas
- Fixar notas importantes no topo
- Tema claro e escuro (segue o sistema, com botão para alternar)
- **Interface em português, inglês e espanhol**: detecta o idioma do sistema e pode ser trocada pelo menu de idioma (🌐)
- Exportar e importar backup em arquivo `.json`
- Layout responsivo: duas colunas no desktop, navegação por telas no celular
- Funciona offline e pode ser instalado como app (PWA) via manifest + service worker
- Atalhos: `Ctrl+N` nova nota, `Ctrl+F` buscar, `Ctrl+S` salvar, `Esc` voltar/fechar
- Acessível pelo teclado: navegação na lista com setas, foco preso no diálogo e rótulos traduzidos
- Contraste de cores ajustado para atender WCAG AA no tema claro e no escuro

## Qualidade e desempenho

- Gravação no `localStorage` com *debounce* (0,38 s ao pausar; no máximo a cada 1,2 s digitando) e *flush* ao sair ou ocultar a página
- Índice de busca em cache, recalculado só quando necessário
- Lista só é recriada no DOM quando o conteúdo muda, preservando o foco do teclado
- Menu de idioma fechado por toque fora, `Esc` ou botão "voltar" do Android
- Importação limitada a 5 MB para não travar o aparelho
- Versões antigas: as notas de exemplo embutidas são removidas uma única vez (somente se continuarem intactas)

## Migração de versões antigas

Se você já usava uma versão anterior, as duas notas de exemplo ("Bem-vindo(a) ao Notas 👋" e "Lista de compras") são removidas automaticamente na primeira abertura — desde que você não as tenha editado. Notas em branco também são descartadas. Nenhuma nota sua é apagada.

## Baixar o app Android (APK)

👉 **[Baixar o APK mais recente](https://github.com/fenix222fox-hash/notas/releases/latest)**

- Requer Android 7.0 (API 24) ou superior.
- **Zero permissões** e 100% offline: as notas ficam somente no seu aparelho.
- O APK é gerado e assinado automaticamente pelo GitHub Actions a cada release (veja [`.github/workflows/android.yml`](.github/workflows/android.yml)).
- Ao instalar, o Android pode pedir para permitir instalação de fontes desconhecidas — é normal para apps fora da Play Store.
- Para atualizar, instale por cima da versão anterior.

No app Android, o botão "voltar" fecha o modal/editor antes de sair, a exportação usa o seletor nativo "Salvar como…" e as barras do sistema acompanham o tema do app.

## Como usar no navegador

Com Python 3 instalado:

```bash
python3 -m http.server 8000
```

Depois abra `http://127.0.0.1:8000` no navegador. Também funciona abrindo o `index.html` diretamente (sem os recursos de PWA/offline).

## Gerar o APK localmente

Requisitos: JDK 17 e Android SDK com `platforms;android-36` e `build-tools;36.0.0`.

```bash
./scripts/sync-web.sh          # copia o app web para dentro do projeto Android
cd android
./gradlew assembleRelease      # gera app/build/outputs/apk/release/app-release.apk
```

O APK sai assinado com a chave pública do projeto (`android/keystore/notas-release.jks`, senha `notas-release`, alias `notas`), usada apenas para permitir atualizações por cima da versão anterior.

Para publicar uma nova versão pelo GitHub (Actions → **Build APK** → *Run workflow*), informe a versão e o `versionCode`. Também é possível disparar por tag: `git tag v1.0.1 && git push origin v1.0.1`.

## Estrutura

| Caminho | Descrição |
| --- | --- |
| `index.html` | App web completo (HTML + CSS + JS em um só arquivo; fonte única da interface, com os textos em pt-BR, en e es) |
| `manifest.webmanifest` | Metadados para instalação como PWA |
| `sw.js` | Service worker para funcionamento offline no navegador |
| `icon.svg` | Ícone do app |
| `android/` | Projeto Android (WebView nativo, sem bibliotecas externas) |
| `android/app/src/main/java/.../MainActivity.java` | Casca Android: WebView, ponte JS (backup, tema, voltar) e seletor de arquivos |
| `android/keystore/notas-release.jks` | Chave de assinatura pública do projeto |
| `scripts/sync-web.sh` | Copia o app web para `android/app/src/main/assets/www` |
| `scripts/make_icons.py` | Gera os ícones PNG do Android (requer Pillow) |
| `.github/workflows/android.yml` | CI que gera o APK e publica a release |
| `capturas/` | Capturas de tela usadas neste README |

## Observação

As notas ficam salvas apenas neste navegador/aparelho. Use **Exportar** para gerar um backup antes de trocar de celular ou limpar os dados do navegador.
