#!/usr/bin/env python3
"""Patch LAYER V5 export in place. Never upload the app's credentials or private files.
Usage: python3 apply_v6.py /path/to/extracted/layer
Checks every anchor before writing. Rerun on a fresh export, not twice.
"""
from pathlib import Path
import sys,re,shutil,json,hashlib
root=Path(sys.argv[1]).resolve() if len(sys.argv)==2 else None
if root is None or not (root/"app/src/main/java/com/example/MainActivity.kt").is_file():
    raise SystemExit("Usage: apply_v6.py EXTRACTED_LAYER_ROOT")
pack=Path(__file__).resolve().parent
src=Path("app/src/main/java/com/example")
pending={}
def read(p): return pending.get(p,(root/p).read_text(encoding="utf-8"))
def put(p,s): pending[p]=s
def replace(s,a,b):
    if s.count(a)!=1: raise ValueError("Anchor not unique: "+a[:100])
    return s.replace(a,b,1)
def import_at(s,imp):
    if imp in s: return s
    return s.replace("\n\nimport ","\n\nimport "+imp+"\nimport ",1)
main=src/"MainActivity.kt"
s=read(main)
s=import_at(s,"com.example.layer.design.v6.*")
s=s.replace("import com.example.layer.design.v5.FixedLabel\n","").replace("import com.example.layer.design.v5.Layer5FixedLabel\n","")
s=replace(s,"var activeChatRoomId by remember { mutableStateOf<String?>(null) }",
    "var activeChatRoomId by remember { mutableStateOf<String?>(null) }\n    var mapMenuOpen by remember { mutableStateOf(false) }\n    LaunchedEffect(activeTab, overlay) { if (activeTab != MainTab.MAP || overlay != OverlayScreen.NONE) mapMenuOpen = false }")
start=s.index("            // V5 Weighted 80dp Bottom Navigation Bar")
end=s.index("            // Non-blocking confirmed particle",start)
s=s[:start]+'''            // No persistent bottom tab bar. Floating map controls only.
            if (overlay == OverlayScreen.NONE && !crosshair) {
                if (activeTab == MainTab.MAP) {
                    Layer6MapControls(
                        onFriends = { activeTab = MainTab.FRIENDS },
                        onChat = { activeChatRoomId = null; activeTab = MainTab.CHAT },
                        onLibrary = { activeTab = MainTab.LIBRARY },
                        onDrop = { viewModel.openDropSheet(null) },
                        onDropPositioned = { dropAnchorPx = it },
                        onLibraryPositioned = { libraryAnchorPx = it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                        expanded = mapMenuOpen,
                        onExpandedChange = { mapMenuOpen = it }
                    )
                } else if (activeTab != MainTab.CHAT || activeChatRoomId == null) {
                    Layer6MapBack({ activeTab = MainTab.MAP }, Modifier.align(Alignment.BottomEnd))
                }
            }

'''+s[end:]
s=s[:s.index("@Composable\nprivate fun LayerBottomNavBar(")].rstrip()+"\n"
# Direction is based on map -> panel / panel -> map, not enum number.
s=replace(s,"""val forward = (targetState.overlay.order > initialState.overlay.order) ||
                        (targetState.overlay == initialState.overlay && targetState.tab.order >= initialState.tab.order)""",
"""val forward = !(targetState.tab == MainTab.MAP && targetState.overlay == OverlayScreen.NONE)""")
s=replace(s,"Layer5Motion.enter(forward, prefs.reducedMotion) togetherWith\n                        Layer5Motion.exit(forward, prefs.reducedMotion)",
    "Layer5Motion.enter(forward, prefs.reducedMotion) togetherWith\n                        Layer5Motion.exit(forward, prefs.reducedMotion)")
# The map still stays mounted. Close menu before switching routes.
put(main,s)
mapfile=src/"layer/features/map/MapScreen.kt"
s=read(mapfile);s=import_at(s,"com.example.layer.design.v6.*");s=import_at(s,"androidx.compose.runtime.key")
s=s.replace("import com.example.layer.design.stickers.ClusterSticker\n","")
start=s.index("            // Spatial object clusters")
end=s.index("            // Friends presence stickers",start)
s=s[:start]+'''            // Every in-viewport item has its own identity and actual geographic anchor.
            val viewportW = mapView.width.toFloat()
            val viewportH = mapView.height.toFloat()
            val gapPx = with(density) { 52.dp.toPx() }
            val objectById = visibleObjects.associateBy { it.id }
            val projected = visibleObjects.mapNotNull { obj ->
                val p = runCatching { map.projection.toScreenLocation(LatLng(obj.latitude,obj.longitude)) }.getOrNull()
                    ?: return@mapNotNull null
                if (!p.x.isFinite() || !p.y.isFinite() ||
                    p.x !in -gapPx..(viewportW+gapPx) || p.y !in -gapPx..(viewportH+gapPx)) null
                else Layer6Pin(obj.id,Offset(p.x,p.y))
            }
            val placed = spreadLayer6Pins(projected,viewportW,viewportH,gapPx)
            Canvas(Modifier.fillMaxSize()) {
                placed.forEach { pin ->
                    if ((pin.actual-pin.visual).getDistance() > 1f) {
                        drawLine(Color(0xFF8294B0).copy(alpha=.68f),pin.actual,pin.visual,strokeWidth=1.5.dp.toPx())
                        drawCircle(Color(0xFF8294B0),2.5.dp.toPx(),pin.actual)
                    }
                }
            }
            placed.forEach { pin ->
                val obj = objectById[pin.id] ?: return@forEach
                key(obj.id) {
                    val halfPx = with(density) { 32.dp.roundToPx() }
                    val dist = currentPosition?.let {
                        SpatialEngine.distanceMeters(it.latitude,it.longitude,obj.latitude,obj.longitude)
                    }
                    val nearby = obj.accessRadius <= 0.0 || (dist != null && dist <= obj.accessRadius)
                    SpatialObjectSticker(
                        objectType = ObjectType.fromRaw(obj.objectType),
                        selected = selectedObject?.id == obj.id, nearby = nearby, titleHint = obj.title,
                        onClick = { onSelectObject(obj) },
                        modifier = Modifier.offset {
                            IntOffset(pin.visual.x.roundToInt()-halfPx,pin.visual.y.roundToInt()-halfPx)
                        }.testTag("sticker_"+obj.id)
                    )
                }
            }

'''+s[end:]
s=replace(s,"pr.userId !in blockedUserIds &&\n                            !pr.ghostMode &&",
    "pr.userId !in blockedUserIds &&\n                            pr.userId in resolvedProfiles &&\n                            !pr.ghostMode &&")
put(mapfile,s)
logo=src/"layer/design/logo/LayerLogo.kt"
s=read(logo);s=import_at(s,"com.example.layer.design.v6.Layer6BrandMark")
s=replace(s,'Image(painterResource(R.drawable.layer4_logo_color), "LAYER", modifier.size(size), contentScale = ContentScale.Fit)',
    'Layer6BrandMark(modifier, size)')
# Wordmark remains existing original lettering, with animated vector brand mark adjacent.
s=import_at(s,"androidx.compose.foundation.layout.Row");s=import_at(s,"androidx.compose.foundation.layout.Spacer")
s=import_at(s,"androidx.compose.ui.Alignment")
s=replace(s,'''Image(painterResource(if (textColor.luminance() > 0.5f) R.drawable.layer4_wordmark_white else R.drawable.layer4_wordmark_color),
        "LAYER", modifier.height(markSize).width(markSize * 4.92f), contentScale = ContentScale.Fit)''',
'''Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Layer6BrandMark(markSize = markSize)
        Spacer(Modifier.width(8.dp))
        Image(painterResource(if (textColor.luminance() > 0.5f) R.drawable.layer4_wordmark_white else R.drawable.layer4_wordmark_color),
            null, Modifier.height(markSize).width(markSize * 4.92f), contentScale = ContentScale.Fit)
    }''')
put(logo,s)
for rel in ["drop/DropSheet.kt","pick/ObjectDetailSheet.kt"]:
    p=src/("layer/features/"+rel);s=read(p)
    s=replace(s,"rememberModalBottomSheetState(skipPartiallyExpanded = true)","rememberModalBottomSheetState(skipPartiallyExpanded = false)")
    s=replace(s,"containerColor = colors.background,","containerColor = colors.background.copy(alpha = 0.96f),")
    s=replace(s,"shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),","shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),")
    put(p,s)
chat=src/"layer/features/chat/ChatScreen.kt"
s=read(chat);s=import_at(s,"androidx.compose.foundation.layout.navigationBarsPadding")
s=replace(s,".imePadding()\n            .padding(bottom = 80.dp)",".imePadding()\n            .navigationBarsPadding()")
put(chat,s)
library=src/"layer/features/library/LibraryScreen.kt"
s=read(library);s=import_at(s,"com.example.layer.design.v6.Layer6Label")
s=replace(s,"""Text(
                text = "コレクション",""","""Layer6Label(
                text = "コレクション",""")
s=replace(s,"""Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(""","""Layer6Label(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(""")
put(library,s)
# Convert only explicit fixed UI literals from the allowlist; never user content or input fields.
labels=json.loads((pack/"labels/labels.json").read_text(encoding="utf-8"))
allowed=set(labels)
for p_abs in (root/src/"layer/features").rglob("*.kt"):
    p=p_abs.relative_to(root);s=read(p)
    # Only named text literals, not editable TextField labels and not dynamic user strings.
    def convert(m): return m.group(0).replace("Text(","Layer6Label(",1) if m.group(1) in allowed else m.group(0)
    updated=re.sub(r'(?<![\w.])Text\(\s*text\s*=\s*"([^"\\\n]+)"',convert,s)
    if updated!=s: put(p,import_at(updated,"com.example.layer.design.v6.Layer6Label"))
gradle=Path("app/build.gradle.kts")
s=read(gradle)
s=replace(s,"versionCode = 5\n    versionName = \"5.0\"","versionCode = 6\n    versionName = \"6.0\"")
s=replace(s,"implementation(platform(libs.androidx.compose.bom))","implementation(platform(libs.androidx.compose.bom))\n  implementation(\"androidx.compose.animation:animation\")")
# Do not lower minimum API without checking resolved dependencies. Keep no ABI filters/splits.
put(gradle,s)
for source,dest in [
    ("kotlin/Layer5Motion.kt",src/"layer/design/v5/Layer5Motion.kt"),
    ("kotlin/Layer6Chrome.kt",src/"layer/design/v6/Layer6Chrome.kt"),
    ("drawable/layer6_brand.xml",Path("app/src/main/res/drawable/layer6_brand.xml"))]:
    put(dest,(pack/source).read_text(encoding="utf-8"))
p=Path("app/src/main/res/drawable/ic_launcher_foreground.xml")
s=read(p);s=replace(s,"@drawable/layer4_logo_color","@drawable/layer6_brand");put(p,s)
# All anchors validated before writing. Keep original resources and private configuration.
for p,s in pending.items():
    dest=root/p;dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(s,encoding="utf-8")
print("Patched",len(pending),"files. Original assets untouched.")
print("Next: generate outlined labels, build/lint/test, diagnose the actual failing APK.")
