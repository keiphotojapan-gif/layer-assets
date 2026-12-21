#!/usr/bin/env python3
"""Export original SVG label sources into Android drawable-nodpi PNGs.
Requires Inkscape + an appropriately licensed installed Japanese font.
Run from the pack: python3 tools/build_labels.py /path/to/real/app/src/main/res/drawable-nodpi
Pin this pack's commit and review the generated hash manifest before shipping.
"""
import hashlib
import json
import pathlib
import shutil
import subprocess
import sys

root = pathlib.Path(__file__).resolve().parents[1]
labels = root / "labels"
if len(sys.argv) != 2:
    raise SystemExit("Usage: build_labels.py TARGET_DRAWABLE_NODPI")
out = pathlib.Path(sys.argv[1]).resolve()
inkscape = shutil.which("inkscape")
fc_match = shutil.which("fc-match")
if not inkscape or not fc_match:
    raise SystemExit("Install Inkscape and fontconfig first.")
family = subprocess.check_output([fc_match, "-f", "%{family}", "Noto Sans CJK JP:lang=ja"], text=True)
if not any(x in family for x in ("Noto Sans CJK JP", "Noto Sans JP")):
    raise SystemExit("Install a licensed Noto Sans CJK JP or Noto Sans JP font. No silent substitution.")
out.mkdir(parents=True, exist_ok=True)
data = json.loads((labels / "manifest.json").read_text(encoding="utf-8"))
hashes = []
for entry in data["labels"]:
    src = labels / entry["source"]
    dst = out / (entry["androidResource"] + ".png")
    subprocess.run([inkscape, str(src), "--export-area-page", "--export-height=144",
                    "--export-background-opacity=0", "--export-type=png",
                    "--export-filename="+str(dst)], check=True)
    digest = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()
    hashes.append({"key":entry["key"], "sourceSha256":digest(src), "pngSha256":digest(dst)})
print(json.dumps({"font":family,"labels":hashes}, ensure_ascii=False, indent=2))
