package com.example.layer.design.logo
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ElectricBlue
@Composable
fun LayerBrandMark(modifier: Modifier = Modifier, size: Dp = 36.dp, primaryColor: Color = ElectricBlue) {
    Image(painterResource(R.drawable.layer4_logo_color), "LAYER", modifier.size(size), contentScale = ContentScale.Fit)
}
@Composable
fun LayerWordmark(modifier: Modifier = Modifier, markSize: Dp = 32.dp, fontSize: TextUnit = 22.sp,
    textColor: Color = MaterialTheme.colorScheme.onBackground) {
    Image(painterResource(if (textColor.luminance() > 0.5f) R.drawable.layer4_wordmark_white else R.drawable.layer4_wordmark_color),
        "LAYER", modifier.height(markSize).width(markSize * 4.92f), contentScale = ContentScale.Fit)
}
