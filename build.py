"""Builds the single page: puts the font inside src/index.html and writes index.html."""
import base64, pathlib
root = pathlib.Path(__file__).parent
font = base64.b64encode((root / "src" / "ShantellSans.woff2").read_bytes()).decode()
(root / "index.html").write_text((root / "src" / "index.html").read_text().replace("__FONT__", font))
