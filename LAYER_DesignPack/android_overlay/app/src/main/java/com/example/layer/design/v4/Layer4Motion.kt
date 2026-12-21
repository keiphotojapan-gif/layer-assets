package com.example.layer.design.v4

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.*

object Layer4MotionTokens {
    val ease = CubicBezierEasing(0.22f, 0.85f, 0.26f, 1f)
    val tactileSpring = spring<Float>(dampingRatio = 0.70f, stiffness = 520f)
    val transitionSpring = spring<Float>(dampingRatio = 0.82f, stiffness = 300f)
    const val FLIGHT_MS = 820
    const val DROP_MS = 720
}

/** Utility control with a 48dp touch target; art itself has no background. */
@Composable
fun Layer4ObjectButton(asset: Layer4Asset, description: String, onClick: () -> Unit,
    modifier: Modifier = Modifier, artSize: Dp = 42.dp, eventId: Long = 0L,
    selected: Boolean = false, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduced = layer4ReducedMotion()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(if (pressed && !reduced) .88f else if (selected && !reduced) 1.05f else 1f,
        animationSpec = Layer4MotionTokens.tactileSpring, label = "layer4_button_scale")
    Box(modifier.size(maxOf(48.dp, artSize)).clickable(interactionSource = source, indication = null,
        role = Role.Button, enabled = enabled) {
        if (!reduced) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClick()
    }, contentAlignment = Alignment.Center) {
        Layer4Object(asset, Modifier.graphicsLayer { scaleX = scale; scaleY = scale; alpha = if(enabled) 1f else .48f }, artSize,
            description, if(eventId != 0L) Layer4Playback.ONCE else Layer4Playback.IDLE, eventId)
    }
}

enum class Layer4FlightKind { DROP, PICK, REACTION, OPEN }
/** Coordinates must be measured in the same root using boundsInRoot(). Never accept fake success events. */
data class Layer4FlightEvent(val id: Long, val asset: Layer4Asset, val kind: Layer4FlightKind,
    val startPx: Offset, val endPx: Offset, val startSize: Dp = 72.dp, val endSize: Dp = 42.dp,
    val committed: Boolean = false)

private fun bezier(a: Offset, c: Offset, b: Offset, t: Float): Offset {
    val u = 1f - t
    return a * (u*u) + c * (2f*u*t) + b * (t*t)
}

/**
 * One interruptible, non-clickable overlay for confirmed drop/pick/reaction and screen-open events.
 * Put it at the top of the root Box. Give each committed event a unique id.
 * No mutation of repository data is done here. When a newer event arrives the old animation cancels.
 */
@Composable
fun Layer4MotionOverlay(event: Layer4FlightEvent?, modifier: Modifier = Modifier,
    onFinished: (Long) -> Unit = {}) {
    val reduced = layer4ReducedMotion()
    val progress = remember { Animatable(0f) }
    val haptic = LocalHapticFeedback.current
    val onFinishedLatest by rememberUpdatedState(onFinished)
    var played by remember { mutableLongStateOf(Long.MIN_VALUE) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(event?.id, event?.committed, reduced) {
        visible = false
        if (event == null || !event.committed || played == event.id) return@LaunchedEffect
        played = event.id
        if (reduced) { onFinishedLatest(event.id); return@LaunchedEffect }
        progress.snapTo(0f)
        visible = true
        try {
            progress.animateTo(1f, tween(if(event.kind == Layer4FlightKind.DROP) Layer4MotionTokens.DROP_MS else Layer4MotionTokens.FLIGHT_MS,
                easing = LinearEasing))
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onFinishedLatest(event.id)
        } finally { visible = false }
    }
    if (!visible || event == null || reduced) return
    val p = progress.value
    val dp = LocalDensity.current
    val start = event.startPx
    val end = event.endPx
    val drop = event.kind == Layer4FlightKind.DROP
    val travel = if (drop) (p / .72f).coerceIn(0f,1f) else (p / .93f).coerceIn(0f,1f)
    val t = Layer4MotionTokens.ease.transform(travel)
    val arc = min(180f * dp.density, max(46f * dp.density, abs(end.x-start.x)*.20f+abs(end.y-start.y)*.10f))
    val control = Offset((start.x+end.x)*.5f, min(start.y,end.y)-arc)
    val pos = bezier(start,control,end,t)
    val post = ((p-.72f)/.28f).coerceIn(0f,1f)
    val bounce = if(drop && p>.72f) sin(post*PI.toFloat())*(1f-post)*25f*dp.density else 0f
    val squeeze = if(drop && p>.64f) sin(((p-.64f)/.36f).coerceIn(0f,1f)*PI.toFloat())*.18f else 0f
    val artDp = event.startSize + (event.endSize-event.startSize)*t
    val artPx = with(dp) { artDp.toPx() }
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            // Contact shadow and short-lived light particles; no permanent icon backdrop.
            drawCircle(Color.Black.copy(alpha = .12f*(1f-p)), radius = artPx*.31f, center = Offset(pos.x, end.y + artPx*.22f))
            if(p>.68f) {
                val q = ((p-.68f)/.32f).coerceIn(0f,1f)
                drawCircle(Color(0xFF2859FF).copy(alpha = (1f-q)*.60f), radius = artPx*(.35f+q*1.35f),
                    center = end, style = Stroke(width = 2.dp.toPx()))
                val palette = listOf(Color(0xFF2859FF), Color(0xFF37D3F1), Color(0xFFFF478D), Color(0xFFFFCD4D))
                repeat(12) { i ->
                    val a = (i*2.0*PI/12).toFloat()
                    val d = artPx*(.25f+q*1.25f)
                    drawCircle(palette[i%4].copy(alpha = (1f-q)*.9f), 2.8.dp.toPx()*(1f-q*.55f),
                        center = end + Offset(cos(a)*d,sin(a)*d))
                }
            }
        }
        Layer4Object(event.asset, Modifier.offset { IntOffset((pos.x-artPx*.5f).roundToInt(),
            (pos.y-artPx*.5f-bounce).roundToInt()) }.graphicsLayer {
                rotationZ = sin(t*PI.toFloat()) * if(drop) -16f else 24f
                rotationY = sin(t*PI.toFloat())*22f
                cameraDistance = 12f*density
                scaleX = 1f+squeeze; scaleY = 1f-squeeze
                alpha = if(!drop && p>.93f) (1f-p)/.07f else 1f
            }, artDp, null, Layer4Playback.ONCE, event.id)
    }
}
