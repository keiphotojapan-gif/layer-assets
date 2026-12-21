#!/usr/bin/env python3
"""Generate real path-only Android VectorDrawables from a licensed Japanese font.
python -m pip install fonttools
python build_labels.py APP_ROOT /path/to/NotoSansCJKjp-Bold.otf [TTC_INDEX]
Do not redistribute the font binary. Record license and exact font SHA.
"""
from pathlib import Path
import json,sys,hashlib
from fontTools.ttLib import TTFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
if len(sys.argv) not in (3,4): raise SystemExit(__doc__)
root=Path(sys.argv[1]);source=Path(sys.argv[2]);index=int(sys.argv[3]) if len(sys.argv)==4 else 0
font=TTFont(source,fontNumber=index);glyphs=font.getGlyphSet(); cmap=font.getBestCmap()
units=font["head"].unitsPerEm
labels=json.loads((Path(__file__).parent/"labels/labels.json").read_text(encoding="utf-8"))
out=root/"app/src/main/res/drawable";out.mkdir(parents=True,exist_ok=True)
def jhash(s):
    n=0;b=s.encode("utf-16-be")
    for i in range(0,len(b),2): n=(31*n+int.from_bytes(b[i:i+2],"big"))&0xffffffff
    return format(n,"x")
manifest=[]
for label in labels:
    pen=SVGPathPen(glyphs); x=0
    for c in label:
        name=cmap.get(ord(c))
        if name is None: raise ValueError("Missing glyph "+c)
        glyphs[name].draw(TransformPen(pen,(1/units,0,0,-1/units,x/units+.05,.94)))
        x+=font["hmtx"].metrics[name][0]
    w=x/units+.1
    path=pen.getCommands()
    xml=f'<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="{w*24:.4f}dp" android:height="28.8dp" android:viewportWidth="{w:.5f}" android:viewportHeight="1.2"><path android:fillColor="#FFFFFFFF" android:pathData="{path}"/></vector>\n'
    file=out/("layer6_label_"+jhash(label)+".xml")
    file.write_text(xml,encoding="utf-8");manifest.append({"label":label,"file":file.name,"sha256":hashlib.sha256(file.read_bytes()).hexdigest()})
print(json.dumps({"font":str(source.name),"fontSha256":hashlib.sha256(source.read_bytes()).hexdigest(),"labels":manifest},ensure_ascii=False,indent=2))
