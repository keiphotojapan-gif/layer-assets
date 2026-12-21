package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// LAYER 3.0 — Digital Pop Culture Palette

// Neutral Achromatic Light Mode
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSecondary = Color(0xFFF2F5FA)
val LightSurfaceElevated = Color(0xFFFFFFFF)
val LightTextPrimary = Color(0xFF171C29)
val LightTextSecondary = Color(0xFF5B6475)
val LightTextTertiary = Color(0xFF626B7B)
val LightDivider = Color(0xFFE5E5EA)
val LightOutline = Color(0xFFD1D1D6)

// Neutral Achromatic Dark Mode
val DarkBackground = Color(0xFF101218)
val DarkSurface = Color(0xFF171B25)
val DarkSurfaceSecondary = Color(0xFF222835)
val DarkSurfaceElevated = Color(0xFF2D3544)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFFB0B8C8)
val DarkTextTertiary = Color(0xFF9BA6B9)
val DarkDivider = Color(0xFF303033)
val DarkOutline = Color(0xFF48484A)

// Brand Accents (used strictly for primary actions, active states, 3D assets, stickers, motion)
val ElectricBlue = Color(0xFF2859FF)
val AcidLime = Color(0xFFB9EF43)
val HotPink = Color(0xFFFF478D)
val HyperViolet = Color(0xFF885EFF)
val CyberCyan = Color(0xFF37D3F1)
val VividOrange = Color(0xFFFF542E)

// Material / Chrome Specular Stops (reserved for 3D reflections, metal, glass, resin)
val ChromeWhite = Color(0xFFF4F6FA)
val ChromeSilver = Color(0xFFB8C0CC)
val ChromeGraphite = Color(0xFF474E5A)
val ChromeShadow = Color(0xFF161920)

// Semantic Feedback (verified WCAG contrast)
val SemanticErrorLight = Color(0xFFD91E43)
val SemanticErrorDark = Color(0xFFFF5C7C)
val SemanticErrorContainerLight = Color(0xFFFFEBF0)
val SemanticErrorContainerDark = Color(0xFF3B141D)
val SemanticSuccess = Color(0xFF12B76A)
val SemanticWarning = Color(0xFFF79009)

// Fixed high-contrast ink/white strictly for explicit brand-color foreground pairings
val BrandInk = Color(0xFF101218)
val BrandWhite = Color(0xFFFFFFFF)

// Compatibility aliases mapped cleanly to Digital Pop Culture tokens (zero cream/pastel leaks)
val LayerLime = AcidLime
val LayerBubblegum = HotPink
val LayerGrape = HyperViolet
val LayerSoda = CyberCyan
val LayerOrange = VividOrange
val LayerBanana = AcidLime
val LayerMint = Color(0xFF14D990)
val LayerInk = BrandInk
val LayerWhite = BrandWhite
val LayerDanger = SemanticErrorLight
val LayerDangerContainer = SemanticErrorContainerLight
val LayerSuccess = SemanticSuccess
val LayerWarning = SemanticWarning
val LayerLavender = HyperViolet
val LayerCoral = HotPink
val LayerCyan = CyberCyan
val LayerYellow = AcidLime

// LAYER 4.0: blue remains the action identity across appearances.
val ElectricBlueDark = Color(0xFF9CB2FF)
val DarkOnAction = Color(0xFF101218)
