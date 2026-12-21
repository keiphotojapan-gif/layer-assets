package com.example.layer.design.stickers

import com.example.layer.design.v4.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.layer.core.protocol.LayerStamp
import com.example.layer.core.protocol.ObjectType
import com.example.ui.theme.LayerBanana
import com.example.ui.theme.LayerBubblegum
import com.example.ui.theme.BrandWhite
import com.example.ui.theme.LayerGrape
import com.example.ui.theme.LayerInk
import com.example.ui.theme.LayerLime
import com.example.ui.theme.LayerMint
import com.example.ui.theme.LayerOrange
import com.example.ui.theme.LayerSoda
import com.example.ui.theme.LayerWhite

/**
 * Playful spatial sticker illustrations with soft shapes, subtle tilt,
 * elastic selection lift, and zero harsh borders.
 */
@Composable
fun SpatialSticker(type: ObjectType, modifier: Modifier = Modifier, size: Dp = 56.dp, selected: Boolean = false) {
    val asset = when(type) {
        ObjectType.TEXT, ObjectType.MESSAGE -> Layer4Asset.CHAT
        ObjectType.PHOTO -> Layer4Asset.PHOTO
        ObjectType.VIDEO -> Layer4Asset.VIDEO
        ObjectType.AUDIO -> Layer4Asset.AUDIO
        ObjectType.PDF -> Layer4Asset.PDF
        ObjectType.ZIP -> Layer4Asset.ZIP
        ObjectType.FILE -> Layer4Asset.FILE
        ObjectType.URL -> Layer4Asset.LINK
        ObjectType.MUSIC_LINK -> Layer4Asset.MUSIC
        ObjectType.STAMP -> Layer4Asset.HEART
        ObjectType.DIGITAL_CARD -> Layer4Asset.PACKAGE
        ObjectType.PROFILE_CARD -> Layer4Asset.PROFILE
        ObjectType.TIME_CAPSULE -> Layer4Asset.CAPSULE
    }
    Layer4Object(asset, modifier, size, type.labelJa,
        if (selected) Layer4Playback.ONCE else Layer4Playback.IDLE, if (selected) 1L else 0L)
}

@Composable
fun StampBadgeSticker(stamp: LayerStamp, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    val asset = when(stamp) {
        LayerStamp.HERE -> Layer4Asset.LOCATION
        LayerStamp.VIBE -> Layer4Asset.HEART
        LayerStamp.SECRET -> Layer4Asset.LOCK
        LayerStamp.SPARK -> Layer4Asset.STAR
        LayerStamp.WAVE -> Layer4Asset.CHAT
        LayerStamp.PING -> Layer4Asset.BELL
    }
    Layer4Object(asset, modifier, size, stamp.labelJa)
}

@Composable
fun SpatialObjectSticker(
    objectType: ObjectType,
    selected: Boolean,
    nearby: Boolean,
    titleHint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(56.dp)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        if (nearby) {
            Canvas(modifier = Modifier.size(56.dp)) {
                drawCircle(
                    color = LayerLime.copy(alpha = 0.32f),
                    radius = size.minDimension * 0.49f
                )
            }
        }
        SpatialSticker(
            type = objectType,
            size = if (selected) 52.dp else 44.dp,
            selected = selected
        )
    }
}

@Composable
fun ClusterSticker(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.CircleShape,
        color = LayerGrape,
        shadowElevation = 6.dp,
        modifier = modifier.size(48.dp)
    ) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
            androidx.compose.material3.Text(
                text = count.toString(),
                color = LayerWhite,
                fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun FriendAvatarSticker(
    displayName: String,
    accentHex: String,
    stale: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = remember(accentHex) {
        try {
            Color(android.graphics.Color.parseColor(accentHex))
        } catch (_: Exception) {
            LayerBubblegum
        }
    }
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.CircleShape,
        color = LayerWhite,
        shadowElevation = 6.dp,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer { alpha = if (stale) 0.65f else 1f }
    ) {
        androidx.compose.foundation.layout.Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(3.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = bg)
            }
            androidx.compose.material3.Text(
                text = displayName.trim().take(1).uppercase().ifBlank { "友" },
                color = LayerInk,
                fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}
