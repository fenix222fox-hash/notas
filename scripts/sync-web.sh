#!/usr/bin/env bash
# Copia o app web (fonte única na raiz do repositório) para dentro do projeto Android.
# Rode este script sempre que alterar index.html antes de gerar o APK.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/android/app/src/main/assets/www"

mkdir -p "$DEST"
cp "$ROOT/index.html" "$DEST/index.html"
cp "$ROOT/icon.svg" "$DEST/icon.svg"
cp "$ROOT/manifest.webmanifest" "$DEST/manifest.webmanifest"

echo "App web sincronizado em ${DEST#$ROOT/}"
