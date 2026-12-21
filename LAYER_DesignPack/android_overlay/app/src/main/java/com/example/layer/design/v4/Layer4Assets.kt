package com.example.layer.design.v4

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

// Composition root should provide the existing preferences.reducedMotion flag.
val LocalLayer4ReducedMotion = staticCompositionLocalOf { false }
@Composable fun layer4ReducedMotion(explicit: Boolean = false): Boolean = explicit ||
    LocalLayer4ReducedMotion.current || (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled())

enum class Layer4Asset(val key: String, @DrawableRes val poster: Int) {
    BELL("bell", R.drawable.layer4_3d_bell),
    DROP("drop", R.drawable.layer4_3d_drop),
    PICK("pick", R.drawable.layer4_3d_pick),
    CHAT("chat", R.drawable.layer4_3d_chat),
    HEART("heart", R.drawable.layer4_3d_heart),
    STAR("star", R.drawable.layer4_3d_star),
    FLAME("flame", R.drawable.layer4_3d_flame),
    PHOTO("photo", R.drawable.layer4_3d_photo),
    VIDEO("video", R.drawable.layer4_3d_video),
    FILE("file", R.drawable.layer4_3d_file),
    PDF("pdf", R.drawable.layer4_3d_pdf),
    ZIP("zip", R.drawable.layer4_3d_zip),
    PACKAGE("package", R.drawable.layer4_3d_package),
    COLLECTION("collection", R.drawable.layer4_3d_collection),
    CAPSULE("capsule", R.drawable.layer4_3d_capsule),
    MUSIC("music", R.drawable.layer4_3d_music),
    AUDIO("audio", R.drawable.layer4_3d_audio),
    CAMERA("camera", R.drawable.layer4_3d_camera),
    FRIENDS("friends", R.drawable.layer4_3d_friends),
    PROFILE("profile", R.drawable.layer4_3d_profile),
    MAP("map", R.drawable.layer4_3d_map),
    LOCATION("location", R.drawable.layer4_3d_location),
    LOCK("lock", R.drawable.layer4_3d_lock),
    PRIVACY("privacy", R.drawable.layer4_3d_privacy),
    SEARCH("search", R.drawable.layer4_3d_search),
    LINK("link", R.drawable.layer4_3d_link),
    SUCCESS("success", R.drawable.layer4_3d_success),
    ERROR("error", R.drawable.layer4_3d_error),
    LOGO("logo", R.drawable.layer4_3d_logo),
    MASCOT("mascot", R.drawable.layer4_3d_mascot);
    val atlasPath get() = "layer/motion/$key.webp"
    val modelPath get() = "layer/models/$key.glb"
}
enum class Layer4Playback { IDLE, ONCE, LOOP }

// Lossless alpha sprite sheets: 24 frames, six columns, four rows, 144px/frame, 960ms.
private const val FRAME_COUNT = 24
private const val COLS = 6
private const val CELL = 144
private const val DURATION_NS = 960_000_000L
private val cache = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}
private suspend fun loadAtlas(context: Context, asset: Layer4Asset): Bitmap? = withContext(Dispatchers.IO) {
    cache.get(asset.key) ?: runCatching {
        context.assets.open(asset.atlasPath).use { BitmapFactory.decodeStream(it) }
    }.getOrNull()?.also { cache.put(asset.key, it) }
}

@Composable private fun lifecycleResumed(): Boolean {
    val owner = LocalLifecycleOwner.current
    var active by remember(owner) { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, _ -> active = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    return active
}

/** Transparent 3D-rendered frame playback. The loop is started only by actual UI state. */
@Composable
fun Layer4Object(
    asset: Layer4Asset, modifier: Modifier = Modifier, size: Dp = 56.dp,
    description: String? = null, playback: Layer4Playback = Layer4Playback.IDLE,
    eventId: Long = 0L, reducedMotion: Boolean = false
) {
    val reduced = layer4ReducedMotion(reducedMotion)
    val resumed = lifecycleResumed()
    val ctx = LocalContext.current.applicationContext
    val wantsMotion = !reduced && resumed && playback != Layer4Playback.IDLE &&
        (playback == Layer4Playback.LOOP || eventId != 0L)
    val loaded by produceState<Pair<String, Bitmap?>?>(null, asset, wantsMotion) {
        value = asset.key to if (wantsMotion) loadAtlas(ctx, asset) else null
    }
    val atlas = loaded?.takeIf { it.first == asset.key }?.second
    val ready = atlas?.let { it.width == COLS * CELL && it.height == 4 * CELL } == true
    val image = remember(atlas) { atlas?.asImageBitmap() }
    var frame by remember(asset) { mutableIntStateOf(0) }
    var running by remember(asset) { mutableStateOf(false) }
    var consumed by remember(asset) { mutableLongStateOf(Long.MIN_VALUE) }
    LaunchedEffect(asset, playback, eventId, wantsMotion, ready) {
        running = false
        if (!wantsMotion || !ready) return@LaunchedEffect
        if (playback == Layer4Playback.ONCE && consumed == eventId) return@LaunchedEffect
        if (playback == Layer4Playback.ONCE) consumed = eventId
        val start = withFrameNanos { it }
        running = true
        try {
            while (true) {
                val elapsed = withFrameNanos { it } - start
                if (playback == Layer4Playback.ONCE && elapsed >= DURATION_NS) break
                frame = (((elapsed % DURATION_NS) * FRAME_COUNT) / DURATION_NS).toInt().coerceIn(0, FRAME_COUNT - 1)
            }
        } finally { running = false; frame = 0 }
    }
    val sem = if (description == null) modifier else modifier.semantics { contentDescription = description }
    if (running && image != null && ready) {
        Canvas(sem.size(size)) {
            val side = this.size.minDimension.roundToInt().coerceAtLeast(1)
            val dest = IntOffset(((this.size.width - side) / 2).roundToInt(), ((this.size.height - side) / 2).roundToInt())
            drawImage(image = requireNotNull(image), srcOffset = IntOffset((frame % COLS) * CELL, (frame / COLS) * CELL),
                srcSize = IntSize(CELL, CELL), dstOffset = dest, dstSize = IntSize(side, side),
                filterQuality = FilterQuality.Medium)
        }
    } else {
        Image(painterResource(asset.poster), contentDescription = null, modifier = sem.size(size), contentScale = ContentScale.Fit)
    }
}
