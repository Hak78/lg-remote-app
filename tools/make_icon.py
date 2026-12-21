#!/usr/bin/env python3
"""Regenerate the launcher icon PNGs from text-only source.

The icon images are binary, so they are not kept in the GitHub repo.
Run this once after cloning, before building:

    python3 tools/make_icon.py

Needs Pillow:  pip install Pillow
Writes ic_launcher.png into every app/src/main/res/mipmap-* folder
and a 192x192 icon-preview.png next to the project root.
"""
import os

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}

NAVY = (27, 34, 54, 255)
TEAL = (0, 150, 168, 255)
WHITE = (255, 255, 255, 255)
ARCS = [(238, 64, 53, 255), (247, 127, 0, 255), (252, 191, 73, 255)]  # red, orange, yellow
DOT = (220, 38, 38, 255)


def font(px):
    for path in (
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
    ):
        if os.path.exists(path):
            return ImageFont.truetype(path, px)
    return ImageFont.load_default()


def draw_icon(size):
    s = size / 192.0  # design on a 192x192 canvas, then scale
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    def box(x0, y0, x1, y1):
        return [x0 * s, y0 * s, x1 * s, y1 * s]

    # Dark rounded-square background.
    d.rounded_rectangle(box(2, 2, 190, 190), radius=42 * s, fill=NAVY)

    # Three infrared arcs above the TV, widest (red) on the outside.
    cx, cy = 96, 92
    for i, colour in enumerate(ARCS):
        r = 74 - i * 20
        d.arc(box(cx - r, cy - r, cx + r, cy + r), start=205, end=335,
              fill=colour, width=max(1, round(15 * s)))
    # Red dot at the centre of the arcs, white ring around it.
    d.ellipse(box(cx - 13, cy - 13, cx + 13, cy + 13), fill=WHITE)
    d.ellipse(box(cx - 9, cy - 9, cx + 9, cy + 9), fill=DOT)

    # TV: white frame, teal screen, white play triangle, small stand.
    d.rounded_rectangle(box(22, 98, 170, 146), radius=10 * s, fill=WHITE)
    d.rounded_rectangle(box(30, 105, 162, 139), radius=6 * s, fill=TEAL)
    d.polygon([(86 * s, 112 * s), (86 * s, 132 * s), (106 * s, 122 * s)], fill=WHITE)
    d.rectangle(box(90, 146, 102, 152), fill=WHITE)
    d.rounded_rectangle(box(72, 152, 120, 157), radius=2 * s, fill=WHITE)

    # Plain text (no official logos): the app works with LG and Stream TVs.
    text = "STREAM+LG"
    f = font(max(8, round(25 * s)))
    w = d.textlength(text, font=f)
    d.text(((size - w) / 2, 160 * s), text, font=f, fill=WHITE)
    return img


def main():
    for density, size in SIZES.items():
        folder = os.path.join(ROOT, "app", "src", "main", "res", f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        draw_icon(size).save(os.path.join(folder, "ic_launcher.png"))
        print(f"mipmap-{density}/ic_launcher.png  {size}x{size}")
    draw_icon(192).save(os.path.join(ROOT, "icon-preview.png"))
    print("icon-preview.png  192x192")


if __name__ == "__main__":
    main()
