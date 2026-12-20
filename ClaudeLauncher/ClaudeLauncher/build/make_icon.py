"""Génère l'icône du launcher (PNG + ICO) : un rond orange "C" sur fond arrondi."""
import math
import os
from PIL import Image, ImageDraw

SIZE = 1024
ACCENT = (217, 119, 87, 255)
DARK = (26, 21, 18, 255)

img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

# Fond arrondi
d.rounded_rectangle((0, 0, SIZE - 1, SIZE - 1), radius=int(SIZE * 0.25), fill=ACCENT)

# "C" dessiné comme un arc épais avec extrémités rondes
cx = cy = SIZE // 2
r = int(SIZE * 0.25)
w = int(SIZE * 0.11)
start, end = 42, 318  # degrés (ouverture à droite)

d.arc((cx - r, cy - r, cx + r, cy + r), start=start, end=end, fill=DARK, width=w * 2)
for ang in (start, end):
    a = math.radians(ang)
    px = cx + (r - w // 2 * 0) * math.cos(a)
    py = cy + (r - w // 2 * 0) * math.sin(a)
    rr = w
    d.ellipse((px - rr, py - rr, px + rr, py + rr), fill=DARK)

out_dir = os.path.dirname(os.path.abspath(__file__))
assets = os.path.join(out_dir, "..", "src", "renderer", "assets")
os.makedirs(assets, exist_ok=True)

img.resize((512, 512), Image.LANCZOS).save(os.path.join(assets, "icon.png"))
img.save(
    os.path.join(out_dir, "icon.ico"),
    sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)],
)
print("Icônes générées.")
