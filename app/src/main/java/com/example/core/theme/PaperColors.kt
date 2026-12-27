package com.example.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PaperColors(
    val background: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val borderInk: Color,
    val splashBlue: Color,      // Muted slate ink accent
    val splashBlueTint: Color,
    val splashGreen: Color,     // Muted sage olive accent
    val splashGreenTint: Color,
    val splashRed: Color,       // Muted terracotta clay accent
    val splashRedTint: Color,
    val onSplashSolid: Color,
    val isDark: Boolean
)

/** Cotton rag off-white paper, warm charcoal ink, subtle earthy accents */
val LightPaperColors = PaperColors(
    background = Color(0xFFF6F4EF),
    surface = Color(0xFFFCFBF7),
    surfaceMuted = Color(0xFFEAE5DB),
    inkPrimary = Color(0xFF242320),
    inkSecondary = Color(0xFF5F5B53),
    borderInk = Color(0xFF3A3731),
    splashBlue = Color(0xFF3E5C76),      // Muted slate blue
    splashBlueTint = Color(0xFFE8EEF2),
    splashGreen = Color(0xFF4A6B53),     // Muted sage olive
    splashGreenTint = Color(0xFFE8EFE9),
    splashRed = Color(0xFF9E4A3B),       // Muted terracotta clay
    splashRedTint = Color(0xFFF5EAE6),
    onSplashSolid = Color(0xFFFCFBF7),
    isDark = false
)

/** Warm archival newsprint, espresso charcoal ink, earthy sepia accents */
val BeigePaperColors = PaperColors(
    background = Color(0xFFEFE7D8),
    surface = Color(0xFFF7F1E5),
    surfaceMuted = Color(0xFFE2D6C2),
    inkPrimary = Color(0xFF2B251D),
    inkSecondary = Color(0xFF665B4B),
    borderInk = Color(0xFF3D3428),
    splashBlue = Color(0xFF3B5368),      // Muted steel denim
    splashBlueTint = Color(0xFFE2E7EB),
    splashGreen = Color(0xFF456248),     // Muted moss leaf
    splashGreenTint = Color(0xFFE2E9E1),
    splashRed = Color(0xFF8F4132),       // Muted ochre rust
    splashRedTint = Color(0xFFF0DFD9),
    onSplashSolid = Color(0xFFF7F1E5),
    isDark = false
)

/** Warm matte charcoal blotter, soft chalk paper ink, dusty mineral accents */
val DarkPaperColors = PaperColors(
    background = Color(0xFF191816),
    surface = Color(0xFF22201D),
    surfaceMuted = Color(0xFF2D2A26),
    inkPrimary = Color(0xFFEAE5DA),
    inkSecondary = Color(0xFFA8A093),
    borderInk = Color(0xFF5A544A),
    splashBlue = Color(0xFF8FAAC2),      // Muted dusty slate
    splashBlueTint = Color(0xFF242D35),
    splashGreen = Color(0xFF8FB096),     // Muted sage chalk
    splashGreenTint = Color(0xFF232E26),
    splashRed = Color(0xFFD08C7E),       // Muted clay terracotta
    splashRedTint = Color(0xFF352522),
    onSplashSolid = Color(0xFF191816),
    isDark = true
)

val LocalPaperColors = staticCompositionLocalOf { LightPaperColors }

fun colorsForMode(mode: ThemeMode): PaperColors = when (mode) {
    ThemeMode.LIGHT -> LightPaperColors
    ThemeMode.BEIGE -> BeigePaperColors
    ThemeMode.DARK -> DarkPaperColors
}
