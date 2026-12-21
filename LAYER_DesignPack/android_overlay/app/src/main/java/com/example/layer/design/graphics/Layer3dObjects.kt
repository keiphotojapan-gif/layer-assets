package com.example.layer.design.graphics

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.layer.design.v4.*
import com.example.ui.theme.HyperViolet

@Composable
fun ChromeBell3D(modifier: Modifier = Modifier, size: Dp = 84.dp, ringTrigger: Long = 0L,
    hasUnread: Boolean = false, reducedMotion: Boolean = false, onClick: (() -> Unit)? = null) {
    val click = if (onClick == null) modifier else modifier.clickable(onClick = onClick)
    Layer4Object(Layer4Asset.BELL, click, size, if (hasUnread) "未読の通知" else "通知",
        Layer4Playback.ONCE, ringTrigger, reducedMotion)
}
@Composable
fun DropCapsule3D(modifier: Modifier = Modifier, size: Dp = 56.dp, elevated: Boolean = false, tiltDeg: Float = 0f) {
    // elevated is visual state, not evidence of successful placement; no endless autoplay on nav.
    Layer4Object(Layer4Asset.DROP, modifier.graphicsLayer { rotationZ = tiltDeg }, size, "置く",
        Layer4Playback.IDLE, 0L)
}
@Composable
fun DigitalPackage3D(modifier: Modifier = Modifier, size: Dp = 96.dp, cornerRadius: Dp = 20.dp) {
    Layer4Object(Layer4Asset.PACKAGE, modifier, size, "ファイル")
}
@Composable
fun VinylDisc3D(modifier: Modifier = Modifier, size: Dp = 76.dp, isPlaying: Boolean = false,
    accent: Color = HyperViolet, reducedMotion: Boolean = false) {
    Layer4Object(Layer4Asset.MUSIC, modifier, size, "音楽", if (isPlaying) Layer4Playback.LOOP else Layer4Playback.IDLE,
        reducedMotion = reducedMotion)
}
@Composable
fun GlassPhotoFrame3D(imageModel: Any?, contentDescription: String?, modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp) {
    // User-provided photo remains a photo; never bake an opaque background into icon artwork.
    Box(modifier, contentAlignment = Alignment.Center) {
        if (imageModel == null) Layer4Object(Layer4Asset.PHOTO, size = 72.dp, description = contentDescription)
        else AsyncImage(model = imageModel, contentDescription = contentDescription,
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(cornerRadius)))
    }
}
@Composable
fun OpticalPrivacyPrism3D(modifier: Modifier = Modifier, size: Dp = 44.dp, hidden: Boolean = false) {
    Layer4Object(Layer4Asset.PRIVACY, modifier, size, if (hidden) "位置情報は非公開" else "位置共有設定",
        Layer4Playback.ONCE, if (hidden) 1L else 2L)
}
@Composable
fun ResinHeart3D(modifier: Modifier = Modifier, size: Dp = 48.dp, pulseKey: Long = 0L, reducedMotion: Boolean = false) {
    Layer4Object(Layer4Asset.HEART, modifier, size, "リアクション", Layer4Playback.ONCE, pulseKey, reducedMotion)
}
