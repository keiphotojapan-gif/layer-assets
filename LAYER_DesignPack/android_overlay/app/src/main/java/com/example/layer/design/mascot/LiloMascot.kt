package com.example.layer.design.mascot
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.layer.design.v4.*

enum class LiloMood { NORMAL, HAPPY, SURPRISED, WAITING, MOVING, DISCOVERED, HOLDING, SLEEPING, ERROR, LOCATING }
@Composable
fun LiloMascot(mood: LiloMood = LiloMood.NORMAL, modifier: Modifier = Modifier, size: Dp = 112.dp,
    reducedMotion: Boolean = false) {
    val mode = when(mood) {
        LiloMood.WAITING, LiloMood.LOCATING, LiloMood.MOVING -> Layer4Playback.LOOP
        LiloMood.SLEEPING, LiloMood.NORMAL -> Layer4Playback.IDLE
        else -> Layer4Playback.ONCE
    }
    Layer4Object(if (mood == LiloMood.ERROR) Layer4Asset.ERROR else Layer4Asset.MASCOT,
        modifier, size, null, mode, mood.ordinal.toLong() + 1L, reducedMotion)
}
