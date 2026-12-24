#!/usr/bin/env python3
"""Gera os ícones PNG do app Android (mipmaps) a partir do mesmo desenho do icon.svg.

Uso: python3 scripts/make_icons.py  (requer Pillow)
"""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "android" / "app" / "src" / "main" / "res"

SIZES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}

MASTER = 1024


def rounded_mask(size, radius):
    mask = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(mask)
    d.rounded_rectangle((0, 0, size - 1, size - 1), radius=radius, fill=255)
    return mask


def circle_mask(size):
    mask = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(mask)
    d.ellipse((0, 0, size - 1, size - 1), fill=255)
    return mask


def draw_master():
    """Desenha o ícone em 1024x1024 (escala 2x do viewBox 512 do icon.svg)."""
    n = MASTER
    # Fundo: gradiente diagonal #f0964f -> #c4531f
    c0, c1 = (240, 150, 79), (196, 83, 31)
    grad = Image.new("RGB", (n, n))
    px = grad.load()
    for y in range(n):
        for x in range(n):
            t = (x + y) / (2 * (n - 1))
            px[x, y] = (
                round(c0[0] + (c1[0] - c0[0]) * t),
                round(c0[1] + (c1[1] - c0[1]) * t),
                round(c0[2] + (c1[2] - c0[2]) * t),
            )

    img = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    img.paste(grad, (0, 0))
    d = ImageDraw.Draw(img)

    # Folha de papel
    d.rounded_rectangle((272, 216, 752, 808), radius=56, fill=(255, 250, 242, 255))
    # Barra de título
    d.rounded_rectangle((352, 328, 672, 376), radius=24, fill=(229, 138, 82, 255))
    # Linhas de texto
    for top, right in ((444, 672), (524, 672), (604, 560)):
        d.rounded_rectangle((352, top, right, top + 32), radius=16, fill=(234, 214, 197, 255))
    # Selo com "+"
    d.ellipse((672 - 88, 712 - 88, 672 + 88, 712 + 88), fill=(196, 83, 31, 255))
    d.rounded_rectangle((672 - 10, 668, 672 + 10, 756), radius=10, fill=(255, 250, 242, 255))
    d.rounded_rectangle((628, 712 - 10, 716, 712 + 10), radius=10, fill=(255, 250, 242, 255))
    return img


def main():
    master = draw_master()
    square = master.copy()
    square.putalpha(rounded_mask(MASTER, 224))

    round_icon = master.copy()
    round_icon.putalpha(circle_mask(MASTER))

    for density, size in SIZES.items():
        folder = RES / f"mipmap-{density}"
        folder.mkdir(parents=True, exist_ok=True)
        square.resize((size, size), Image.LANCZOS).save(folder / "ic_launcher.png", optimize=True)
        round_icon.resize((size, size), Image.LANCZOS).save(folder / "ic_launcher_round.png", optimize=True)
        print(f"mipmap-{density}: {size}x{size}")

    # Prévia 512px para documentação
    preview = ROOT / "capturas" / "icone-android.png"
    preview.parent.mkdir(exist_ok=True)
    square.resize((512, 512), Image.LANCZOS).save(preview, optimize=True)
    print(f"prévia: {preview.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
