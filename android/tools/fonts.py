"""Cuts the page's handwriting into the two fonts the widget draws with. pip install fonttools brotli, then python3 fonts.py"""
import pathlib
from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer
root = pathlib.Path(__file__).parents[1]
# the page's own settings: h1, and the small words
for name, axes in {"shantell_bold": dict(wght=800, BNCE=14, INFM=80), "shantell": dict(wght=600, BNCE=6, INFM=60)}.items():
    font = TTFont(root.parent / "src" / "ShantellSans.woff2")
    font = instancer.instantiateVariableFont(font, {a.axisTag: axes.get(a.axisTag, a.defaultValue) for a in font["fvar"].axes})
    cut = subset.Subsetter(subset.Options(layout_features=["*"]))
    cut.populate(unicodes=[*range(0x20, 0x7F), *range(0xA0, 0x180), 0x2019])
    cut.subset(font)
    font.flavor = None
    font.save(root / "app/src/main/res/font" / f"{name}.ttf")
