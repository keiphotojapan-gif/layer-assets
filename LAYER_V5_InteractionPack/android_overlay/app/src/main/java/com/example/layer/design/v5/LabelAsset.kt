package com.example.layer.design.v5

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Only fixed, decorative Japanese labels. Dynamic/localized/accessibility text stays native.
 * Generated resources are local, pinned build inputs; no network access at runtime.
 */
enum class FixedLabel(val key: String, val japanese: String) {
    MAP("map","マップ"), FRIENDS("friends","友達"), DROP("drop","置く"),
    CHAT("chat","トーク"), LIBRARY("library","コレクション"),
    NOTIFICATIONS("notifications","通知"), SETTINGS("settings","設定"),
    PROFILE("profile","プロフィール"), PICK("pick","受け取る")
}

@Composable
fun Layer5FixedLabel(label: FixedLabel, color: Color, modifier: Modifier = Modifier,
    useArtwork: Boolean = true) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val id = context.resources.getIdentifier("layer5_label_"+label.key,"drawable",context.packageName)
    if (!useArtwork || id == 0 || density.fontScale > 1.15f ||
        !context.resources.configuration.locales[0].language.equals("ja")) {
        Text(label.japanese, color = color, fontSize = 12.sp, modifier = modifier)
    } else {
        Image(painterResource(id), label.japanese,
            modifier.height(16.dp).widthIn(max = 104.dp),
            colorFilter = ColorFilter.tint(color))
    }
}
