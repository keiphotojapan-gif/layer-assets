package com.example.layer.design.v5

import android.graphics.BitmapFactory
import android.content.Context
import android.util.LruCache
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.layer.design.v4.Layer4Asset
import com.example.layer.design.v4.layer4ReducedMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.math.*
import kotlin.random.Random

/** Reference module. Wire it only to verified server events in the real app. */
object Layer5Motion {
    val press = spring<Float>(dampingRatio = .72f, stiffness = 500f)
    val settle = spring<Float>(dampingRatio = .83f, stiffness = 300f)
    val ease = CubicBezierEasing(.22f, .85f, .26f, 1f)
    fun enter(forward: Boolean, reduced: Boolean): EnterTransition =
        if (reduced) EnterTransition.None else
            fadeIn(tween(180)) + slideInHorizontally(tween(260, easing = ease)) {
                (it * if (forward) .12f else -.12f).roundToInt()
            } + scaleIn(tween(260, easing = ease), initialScale = .96f)
    fun exit(forward: Boolean, reduced: Boolean): ExitTransition =
        if (reduced) ExitTransition.None else
            fadeOut(tween(160)) + slideOutHorizontally(tween(240, easing = ease)) {
                (it * if (forward) -.08f else .08f).roundToInt()
            }
}

fun stampAsset(code: String): Layer4Asset? = when (code.uppercase()) {
    "HEART", "VIBE" -> Layer4Asset.HEART
    "STAR", "SPARK" -> Layer4Asset.STAR
    "FLAME" -> Layer4Asset.FLAME
    "HERE" -> Layer4Asset.LOCATION
    "SECRET" -> Layer4Asset.LOCK
    "WAVE" -> Layer4Asset.CHAT
    "PING" -> Layer4Asset.BELL
    else -> null
}

/** Crop coordinates are calculated, never modifying bundled source files. */
private data class Art(val image: ImageBitmap, val start: IntOffset, val extent: IntSize)
private val artCache = object : LruCache<String, Art>(16) {}
private suspend fun loadArt(context: Context, asset: Layer4Asset): Art? = withContext(Dispatchers.IO) {
    artCache.get(asset.key)?.let { return@withContext it }
    val bitmap = BitmapFactory.decodeResource(context.resources, asset.poster,
        BitmapFactory.Options().apply { inScaled = false }) ?: return@withContext null
    val w = bitmap.width
    val h = bitmap.height
    val row = IntArray(w)
    var left = w; var top = h; var right = -1; var bottom = -1
    for (y in 0 until h) {
        bitmap.getPixels(row, 0, w, 0, y, w, 1)
        for (x in 0 until w) {
            if ((row[x] ushr 24) > 16) {
                left = min(left, x); top = min(top, y)
                right = max(right, x); bottom = max(bottom, y)
            }
        }
    }
    if (right < left || bottom < top) return@withContext null
    // Retain a small border so faint antialiased edges are not clipped.
    left = (left - 4).coerceAtLeast(0); top = (top - 4).coerceAtLeast(0)
    right = (right + 4).coerceAtMost(w - 1); bottom = (bottom + 4).coerceAtMost(h - 1)
    Art(bitmap.asImageBitmap(), IntOffset(left, top), IntSize(right-left+1, bottom-top+1))
        .also { artCache.put(asset.key, it) }
}

private fun DrawScope.drawArt(art: Art, center: Offset, side: Float, opacity: Float = 1f) {
    val ratio = side / max(art.extent.width, art.extent.height)
    val w = (art.extent.width * ratio).roundToInt().coerceAtLeast(1)
    val h = (art.extent.height * ratio).roundToInt().coerceAtLeast(1)
    drawImage(art.image, srcOffset = art.start, srcSize = art.extent,
        dstOffset = IntOffset((center.x-w/2f).roundToInt(), (center.y-h/2f).roundToInt()),
        dstSize = IntSize(w,h), alpha = opacity.coerceIn(0f,1f))
}

@Composable
fun Layer5VisiblePoster(asset: Layer4Asset, visualSize: Dp, description: String?,
    modifier: Modifier = Modifier) {
    val ctx = LocalContext.current.applicationContext
    val result by produceState<Art?>(null, asset, ctx) { value = null; value = loadArt(ctx,asset) }
    val sem = if (description == null) modifier else modifier.semantics { contentDescription = description }
    Canvas(sem.size(visualSize)) {
        result?.let { drawArt(it, center, size.minDimension) }
    }
}

/** The caller supplies one event per committed burst, scoped to account + room.
 * Never emit from a cached/pending initial snapshot. Do not use client-only checks for authorization.
 * Origin is normalized to the root overlay [0..1] rather than screen px.
 */
data class Layer5Burst(val id: String, val scope: String, val stampCode: String,
    val count: Int, val originX: Float, val originY: Float)

private data class Particle(val asset: Layer4Asset, val born: Long, val duration: Float,
    val x: Float, val y: Float, val vx: Float, val vy: Float, val spin: Float,
    val sideDp: Float, val rotation: Float)

/** Bounded, touch-through Canvas. No pointer input, network operations or per-particle composables.
 * Use with a non-replaying flow of fresh confirmed events. Mount once at the app root.
 */
@Composable
fun Layer5BurstOverlay(events: Flow<Layer5Burst>, activeScope: String?,
    modifier: Modifier = Modifier, enabled: Boolean = true, particleCap: Int = 80) {
    val reduced = layer4ReducedMotion()
    val owner = LocalLifecycleOwner.current
    val ctx = LocalContext.current.applicationContext
    val cap = particleCap.coerceIn(1,80)
    val assets = remember { listOf(Layer4Asset.HEART, Layer4Asset.STAR, Layer4Asset.FLAME,
        Layer4Asset.LOCATION, Layer4Asset.LOCK, Layer4Asset.CHAT, Layer4Asset.BELL) }
    val arts by produceState<Map<Layer4Asset,Art>>(emptyMap(), ctx, enabled, reduced) {
        value = if (enabled && !reduced) assets.mapNotNull { a ->
            loadArt(ctx,a)?.let { a to it }
        }.toMap() else emptyMap()
    }
    var particles by remember(activeScope) { mutableStateOf(emptyList<Particle>()) }
    var frame by remember { mutableLongStateOf(0L) }
    val seen = remember(activeScope) { LinkedHashSet<String>() }
    LaunchedEffect(events, activeScope, enabled, reduced, owner, cap) {
        particles = emptyList()
        if (!enabled || reduced || activeScope == null) return@LaunchedEffect
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                events.collect { event ->
                    val asset = stampAsset(event.stampCode)
                    if (event.scope != activeScope || event.id.isBlank() || asset == null ||
                        event.count !in 1..20 || !event.originX.isFinite() || !event.originY.isFinite() ||
                        !seen.add(event.id)) return@collect
                    if (seen.size > 1024) seen.remove(seen.first())
                    val rng = Random(event.id.hashCode())
                    val now = System.nanoTime()
                    val count = (event.count * 4).coerceAtMost(cap)
                    val added = List(count) {
                        Particle(asset, now + (rng.nextInt(0,160) * 1_000_000L),
                            1.2f+rng.nextFloat()*1.15f,
                            event.originX.coerceIn(.06f,.94f), event.originY.coerceIn(.08f,.90f),
                            (rng.nextFloat()-.5f)*1.10f, -.40f-rng.nextFloat()*.45f,
                            (rng.nextFloat()-.5f)*480f, 32f+rng.nextFloat()*42f,
                            (rng.nextFloat()-.5f)*60f)
                    }
                    frame = now
                    particles = (particles + added).takeLast(cap)
                }
            } finally { particles = emptyList() }
        }
    }
    LaunchedEffect(particles.isNotEmpty(), activeScope) {
        while (particles.isNotEmpty()) {
            withFrameNanos { frame = System.nanoTime() }
            val current = particles
            if (current.any { (frame-it.born)/1e9f >= it.duration }) {
                particles = current.filter { (frame-it.born)/1e9f < it.duration }
            }
        }
    }
    if (enabled && !reduced) Canvas(modifier.fillMaxSize()) {
        val now = frame
        for (p in particles) {
            val art = arts[p.asset] ?: continue
            val t = (now-p.born)/1e9f
            if (t < 0f || t >= p.duration) continue
            val progress = t/p.duration
            val rawY = p.y + p.vy*t + .55f*t*t
            val floor = .88f
            val y = if (rawY <= floor) rawY else floor - min(.12f,(rawY-floor)*.24f)*exp(-t)
            val rawX = p.x + p.vx*t
            val x = rawX.coerceIn(.05f,.95f)
            val center = Offset(x*size.width,y*size.height)
            val alpha = ((1f-progress)/.25f).coerceIn(0f,1f) * (t/.08f).coerceIn(0f,1f)
            rotate(p.rotation+p.spin*t, center) { drawArt(art,center,p.sideDp.dp.toPx(),alpha) }
        }
    }
}
