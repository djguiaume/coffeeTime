"""Turns the pictures from pictures.mjs into the app's images. pip install pillow, then python3 pictures.py"""
import pathlib
from PIL import Image, ImageChops
root = pathlib.Path(__file__).parents[1]
out = root / "app/src/main/res/drawable-nodpi"
for f in sorted((root / "build/pictures").glob("*.png")):
    im = Image.open(f).convert("RGBA")
    if f.stem in ("ic_cup", "ic_mug_mono"):
        # Android colours these itself: keep only the dark lines, as transparency
        flat = Image.new("RGBA", im.size, "white"); flat.alpha_composite(im)
        dark = ImageChops.invert(flat.convert("L"))
        im = Image.merge("RGBA", [Image.new("L", im.size, 0)] * 3 + [dark])
    folder = out
    if f.stem.endswith("_fr"):
        folder = out.with_name("drawable-fr-nodpi")
        folder.mkdir(exist_ok=True)
    im.save(folder / f"{f.stem.removesuffix('_fr')}.webp", lossless=True)
