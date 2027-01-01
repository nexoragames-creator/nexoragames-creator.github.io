#!/usr/bin/env python3
"""Generate launcher icons: glossy green slime under a gold star, night sky."""
import math
import os
import random
from PIL import Image, ImageDraw, ImageFilter

BASE = os.path.dirname(os.path.abspath(__file__))
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
SS = 4  # supersampling


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def make(size):
    s = size * SS
    img = Image.new("RGB", (s, s), (7, 11, 22))
    d = ImageDraw.Draw(img, "RGBA")

    # Night-sky gradient
    top, bottom = (16, 42, 82), (7, 11, 22)
    for y in range(s):
        d.line([(0, y), (s, y)], fill=lerp(top, bottom, y / s))

    # Stars
    rnd = random.Random(2026)
    for _ in range(46):
        x, y = rnd.uniform(0, s), rnd.uniform(0, s * 0.72)
        r = rnd.uniform(0.006, 0.016) * s
        alpha = rnd.randint(90, 230)
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 240, 200, alpha))

    # Gold premium ring
    pad = s * 0.045
    d.ellipse([pad, pad, s - pad, s - pad], outline=(245, 196, 81, 255),
              width=max(2, int(s * 0.022)))

    # Gold star (top)
    cx, cy, R = s * 0.5, s * 0.20, s * 0.085
    pts = []
    for i in range(10):
        ang = -math.pi / 2 + i * math.pi / 5
        rad = R if i % 2 == 0 else R * 0.45
        pts.append((cx + rad * math.cos(ang), cy + rad * math.sin(ang)))
    d.polygon(pts, fill=(255, 217, 110, 255))

    # Slime body (dome)
    x0, y0, x1, y1 = s * 0.20, s * 0.34, s * 0.80, s * 0.88
    # Dome mask filled with a smooth vertical gradient
    mask = Image.new("L", (s, s), 0)
    md = ImageDraw.Draw(mask)
    md.pieslice([x0, y0, x1, y0 + (x1 - x0)], 180, 360, fill=255)
    md.rectangle([x0, y0 + (x1 - x0) / 2, x1, y1 - (y1 - y0) * 0.08], fill=255)
    md.ellipse([x0, y1 - (y1 - y0) * 0.16, x1, y1], fill=255)
    grad = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    gd = ImageDraw.Draw(grad)
    for y in range(s):
        t = min(1.0, max(0.0, (y - y0) / (y1 - y0)))
        gd.line([(0, y), (s, y)], fill=lerp((150, 240, 170), (46, 168, 92), t) + (255,))
    base = img.convert("RGBA")
    base.paste(grad, (0, 0), mask)
    img = base.convert("RGB")
    d = ImageDraw.Draw(img, "RGBA")

    # Glossy highlight
    hl = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    hd = ImageDraw.Draw(hl)
    hd.ellipse([s * 0.30, s * 0.40, s * 0.52, s * 0.56], fill=(255, 255, 255, 110))
    hl = hl.filter(ImageFilter.GaussianBlur(s * 0.02))
    img.paste(Image.alpha_composite(img.convert("RGBA"), hl).convert("RGB"), (0, 0))
    d = ImageDraw.Draw(img, "RGBA")

    # Eyes + smile
    for ex in (0.40, 0.60):
        d.ellipse([s * (ex - 0.035), s * 0.60, s * (ex + 0.035), s * 0.70],
                  fill=(16, 40, 26, 255))
        d.ellipse([s * (ex - 0.012), s * 0.615, s * (ex + 0.014), s * 0.645],
                  fill=(255, 255, 255, 255))
    d.arc([s * 0.43, s * 0.66, s * 0.57, s * 0.78], 15, 165,
          fill=(16, 40, 26, 255), width=max(2, int(s * 0.018)))
    # Blush
    for bx in (0.29, 0.71):
        d.ellipse([s * (bx - 0.045), s * 0.68, s * (bx + 0.045), s * 0.735],
                  fill=(255, 140, 160, 110))

    return img.resize((size, size), Image.LANCZOS)


for density, px in SIZES.items():
    out_dir = os.path.join(BASE, "res", f"mipmap-{density}")
    os.makedirs(out_dir, exist_ok=True)
    make(px).save(os.path.join(out_dir, "ic_launcher.png"))
    print(density, px)
print("ICONS_OK")
