package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class LayerSemanticPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val outline: Color,
    val brandAction: Color,
    val onBrandAction: Color,
    val errorText: Color,
    val errorContainer: Color
)

private val LightSemanticPalette = LayerSemanticPalette(
    isDark = false,
    background = LightBackground,
    surface = LightSurface,
    surfaceSecondary = LightSurfaceSecondary,
    surfaceElevated = LightSurfaceElevated,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    divider = LightDivider,
    outline = LightOutline,
    brandAction = ElectricBlue,
    onBrandAction = BrandWhite,
    errorText = SemanticErrorLight,
    errorContainer = SemanticErrorContainerLight
)

private val DarkSemanticPalette = LayerSemanticPalette(
    isDark = true,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceSecondary = DarkSurfaceSecondary,
    surfaceElevated = DarkSurfaceElevated,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    divider = DarkDivider,
    outline = DarkOutline,
    brandAction = ElectricBlueDark,
    onBrandAction = DarkOnAction,
    errorText = SemanticErrorDark,
    errorContainer = SemanticErrorContainerDark
)

val LocalLayerColors = staticCompositionLocalOf { LightSemanticPalette }

object LayerThemeTokens {
    val colors: LayerSemanticPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalLayerColors.current
}

private val LayerLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = BrandWhite,
    primaryContainer = LightSurfaceSecondary,
    onPrimaryContainer = LightTextPrimary,
    secondary = HotPink,
    onSecondary = BrandInk,
    secondaryContainer = LightSurfaceSecondary,
    onSecondaryContainer = LightTextPrimary,
    tertiary = AcidLime,
    onTertiary = BrandInk,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceSecondary,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightBackground,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceSecondary,
    surfaceContainerHigh = LightSurfaceElevated,
    surfaceContainerHighest = LightDivider,
    outline = LightOutline,
    outlineVariant = LightDivider,
    error = SemanticErrorLight,
    onError = BrandWhite,
    errorContainer = SemanticErrorContainerLight,
    onErrorContainer = SemanticErrorLight
)

private val LayerDarkColorScheme = darkColorScheme(
    primary = ElectricBlueDark,
    onPrimary = DarkOnAction,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = DarkTextPrimary,
    secondary = HotPink,
    onSecondary = BrandInk,
    secondaryContainer = DarkSurfaceSecondary,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = CyberCyan,
    onTertiary = BrandInk,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceSecondary,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceSecondary,
    surfaceContainerHigh = DarkSurfaceElevated,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkDivider,
    error = SemanticErrorDark,
    onError = BrandInk,
    errorContainer = SemanticErrorContainerDark,
    onErrorContainer = SemanticErrorDark
)

// Tighter, refined geometry (12-20dp base; larger radii only on special sheets/pills)
val LayerShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LayerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LayerDarkColorScheme else LayerLightColorScheme
    val semanticPalette = if (darkTheme) DarkSemanticPalette else LightSemanticPalette
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalLayerColors provides semanticPalette,
        LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = LayerShapes
        ) {
            Surface(
                color = colorScheme.background,
                contentColor = colorScheme.onBackground,
                content = content
            )
        }
    }
}
