package com.example.layer.design.v5

import android.graphics.BitmapFactory
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.layer.design.v4.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.math.*
import kotlin.random.Random

object Layer5Motion {
    val press = spring<Float>(dampingRatio = .66f, stiffness = 520f)
    val settle = spring<Float>(dampingRatio = .82f, stiffness = 300f)
    fun enter(forward: Boolean, reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None else
            slideInVertically(spring(dampingRatio = .86f, stiffness = 330f)) {
                (it * if (forward) .86f else -.06f).roundToInt()
            } + scaleIn(spring(dampingRatio = .86f, stiffness = 330f), initialScale = if (forward) .94f else .99f) +
            fadeIn(tween(140))
    fun exit(forward: Boolean, reduced: Boolean): ExitTransition =
        if (reduced) ExitTransition.None else
            slideOutVertically(spring(dampingRatio = .90f, stiffness = 380f)) {
                (it * if (forward) -.06f else .85f).roundToInt()
            } + scaleOut(tween(180), targetScale = .97f) + fadeOut(tween(160))
}

data class Layer5StampItem(val code: String, val labelJa: String, val asset: Layer4Asset)
val layer5StampPalette = listOf(
    Layer5StampItem("HEART","ハート",Layer4Asset.HEART),
    Layer5StampItem("STAR","スター",Layer4Asset.STAR),
    Layer5StampItem("FLAME","炎",Layer4Asset.FLAME),
    Layer5StampItem("HERE","ここ",Layer4Asset.LOCATION),
    Layer5StampItem("VIBE","グッド",Layer4Asset.HEART),
    Layer5StampItem("SECRET","秘密",Layer4Asset.LOCK),
    Layer5StampItem("SPARK","きらきら",Layer4Asset.STAR),
    Layer5StampItem("WAVE","ウェーブ",Layer4Asset.CHAT),
    Layer5StampItem("PING","ピン",Layer4Asset.BELL)
)
fun stampAsset(code: String): Layer4Asset? = layer5StampPalette.firstOrNull { it.code == code.uppercase() }?.asset

@Composable
fun Layer5VisiblePoster(asset: Layer4Asset, visualSize: Dp, description: String?,
    modifier: Modifier = Modifier) {
    Layer4Object(asset,modifier,visualSize,description)
}

data class Layer5Burst(val id: String, val scope: String, val stampCode: String,
    val count: Int, val originX: Float, val originY: Float)
private data class Particle(val art: Layer4Asset,val birth: Long,val lifetime: Float,val origin: Offset,
    val velocity: Offset,val spin: Float,val side: Float,val angle: Float)
@Composable
fun Layer5BurstOverlay(events: Flow<Layer5Burst>, activeScope: String?,
    modifier: Modifier = Modifier, enabled: Boolean = true, particleCap: Int = 80,
    clearSignal: Any? = null, onActiveCountChanged: (Int) -> Unit = {}) {
    val context = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    val reduced = layer4ReducedMotion()
    val cap = particleCap.coerceIn(1,80)
    val callback by rememberUpdatedState(onActiveCountChanged)
    val arts by produceState<Map<Layer4Asset,ImageBitmap>>(emptyMap(),context,enabled,reduced) {
        value = if (!enabled || reduced) emptyMap() else withContext(Dispatchers.IO) {
            layer5StampPalette.map { it.asset }.distinct().mapNotNull { asset ->
                BitmapFactory.decodeResource(context.resources,asset.poster,
                    BitmapFactory.Options().apply { inScaled = false })?.let {
                    asset to cropBitmapByAlpha(it,4).asImageBitmap()
                }
            }.toMap()
        }
    }
    var particles by remember(activeScope) { mutableStateOf(emptyList<Particle>()) }
    var now by remember { mutableLongStateOf(0L) }
    val seen = remember(activeScope) { LinkedHashSet<String>() }
    LaunchedEffect(clearSignal) { particles = emptyList() }
    LaunchedEffect(activeScope,events,enabled,reduced,owner,cap) {
        particles = emptyList()
        if (!enabled || reduced || activeScope == null) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                events.collect { event ->
                    val art = stampAsset(event.stampCode)
                    if (event.scope != activeScope || event.id.isBlank() || art == null ||
                        event.count !in 1..20 || !event.originX.isFinite() || !event.originY.isFinite() ||
                        !seen.add(event.id)) return@collect
                    if (seen.size > 1024) seen.remove(seen.first())
                    val random = Random(event.id.hashCode())
                    now = System.nanoTime()
                    val added = List((event.count*4).coerceAtMost(cap)) {
                        Particle(art,now + random.nextInt(160)*1_000_000L,
                            1.3f+random.nextFloat()*1.05f,
                            Offset(event.originX.coerceIn(.08f,.92f),event.originY.coerceIn(.1f,.9f)),
                            Offset((random.nextFloat()-.5f)*1.35f,-.45f-random.nextFloat()*.55f),
                            (random.nextFloat()-.5f)*490f,34f+random.nextFloat()*46f,
                            (random.nextFloat()-.5f)*60f)
                    }
                    particles = (particles+added).takeLast(cap)
                }
            } finally { particles = emptyList() }
        }
    }
    LaunchedEffect(particles.size) { callback(particles.size) }
    DisposableEffect(Unit) { onDispose { callback(0) } }
    LaunchedEffect(particles.isNotEmpty(),activeScope) {
        while (particles.isNotEmpty()) {
            withFrameNanos { now = System.nanoTime() }
            val current = particles
            if (current.any { (now-it.birth)/1e9f >= it.lifetime })
                particles = current.filter { (now-it.birth)/1e9f < it.lifetime }
        }
    }
    if (enabled && !reduced) Canvas(modifier.fillMaxSize()) {
        val frame = now
        particles.forEach { p ->
            val img = arts[p.art] ?: return@forEach
            val t = (frame-p.birth)/1e9f
            if (t < 0f || t >= p.lifetime) return@forEach
            val progress = t/p.lifetime
            val x = (p.origin.x+p.velocity.x*t).coerceIn(.04f,.96f)
            val rawY = p.origin.y+p.velocity.y*t+.60f*t*t
            val y = if(rawY <= .91f) rawY else .91f-min(.12f,(rawY-.91f)*.35f)*exp(-t)
            val center = Offset(x*size.width,y*size.height)
            val scale = p.side.dp.toPx()/max(img.width,img.height)
            val w = (img.width*scale).roundToInt().coerceAtLeast(1)
            val h = (img.height*scale).roundToInt().coerceAtLeast(1)
            val a = ((1-progress)/.22f).coerceIn(0f,1f)*(t/.08f).coerceIn(0f,1f)
            rotate(p.angle+p.spin*t,center) {
                drawImage(img,dstOffset=IntOffset((center.x-w/2f).roundToInt(),(center.y-h/2f).roundToInt()),
                    dstSize=IntSize(w,h),alpha=a,filterQuality=FilterQuality.Medium)
            }
        }
    }
}
