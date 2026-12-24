# Notas

Um app de notas simples e bonito, feito em HTML, CSS e JavaScript puros — sem dependências e sem build.

| Lista (escuro) | Nota (escuro) | Lista (claro) |
| --- | --- | --- |
| <img src="capturas/lista-escuro.png" width="230" alt="Lista de notas no tema escuro"> | <img src="capturas/nota-escuro.png" width="230" alt="Editor de nota no tema escuro"> | <img src="capturas/lista-claro.png" width="230" alt="Lista de notas no tema claro"> |

## Funcionalidades

- Criar, editar e excluir notas (com confirmação)
- Salvamento automático no dispositivo (`localStorage`) enquanto você digita
- Busca por título e conteúdo, ignorando acentos e maiúsculas
- Fixar notas importantes no topo
- Tema claro e escuro (segue o sistema, com botão para alternar)
- Exportar e importar backup em arquivo `.json`
- Layout responsivo: duas colunas no desktop, navegação por telas no celular
- Funciona offline e pode ser instalado como app (PWA) via manifest + service worker
- Atalhos: `Ctrl+N` nova nota, `Ctrl+F` buscar, `Ctrl+S` salvar, `Esc` voltar/fechar

## Como usar

Com Python 3 instalado:

```bash
cd notas
python3 -m http.server 8000
```

Depois abra `http://127.0.0.1:8000` no navegador. Também funciona abrindo o `index.html` diretamente (sem os recursos de PWA/offline).

## Arquivos

| Arquivo | Descrição |
| --- | --- |
| `index.html` | App completo (HTML + CSS + JS em um só arquivo) |
| `manifest.webmanifest` | Metadados para instalação como app |
| `sw.js` | Service worker para funcionamento offline |
| `icon.svg` | Ícone do app |

## Observação

As notas ficam salvas apenas neste navegador/dispositivo. Use **Exportar** para gerar um backup antes de trocar de aparelho ou limpar os dados do navegador.
