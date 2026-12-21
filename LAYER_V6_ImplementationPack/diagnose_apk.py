#!/usr/bin/env python3
"""Read-only diagnostic for real APK and connected failing device. Never uninstalls.
Usage: python diagnose_apk.py path.apk [--install]
Requires Android SDK apkanalyzer, apksigner, adb on PATH for complete results.
"""
import sys,zipfile,subprocess,shutil,re
from pathlib import Path
if len(sys.argv)<2: raise SystemExit(__doc__)
p=Path(sys.argv[1])
with zipfile.ZipFile(p) as z:
    bad=z.testzip()
    if bad: raise SystemExit("Corrupt entry: "+bad)
    files=z.namelist()
    abis=sorted({n.split("/")[1] for n in files if re.match(r"lib/[^/]+/[^/]+\.so$",n)})
    print("Native ABI:",abis or "no native code","; split metadata:",any("split_config" in n for n in files))
def run(args):
    if not shutil.which(args[0]): print("MISSING TOOL",args[0]); return ""
    r=subprocess.run(args,text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
    print("$",*args,"\n",r.stdout,"exit=",r.returncode)
    return r.stdout
run(["apkanalyzer","manifest","min-sdk",str(p)])
run(["apkanalyzer","manifest","target-sdk",str(p)])
run(["apkanalyzer","manifest","application-id",str(p)])
run(["apksigner","verify","--verbose","--print-certs",str(p)])
for prop in ["ro.build.version.sdk","ro.product.cpu.abilist","ro.product.model"]:
    run(["adb","shell","getprop",prop])
run(["adb","shell","getconf","PAGE_SIZE"])
if "--install" in sys.argv:
    run(["adb","install","-r",str(p)])
