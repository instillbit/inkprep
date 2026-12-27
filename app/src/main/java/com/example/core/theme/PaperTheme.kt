package com.example.core.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val PaperShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

@Composable
fun PaperTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val colors = colorsForMode(themeMode)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !colors.isDark
                controller.isAppearanceLightNavigationBars = !colors.isDark
            }
        }
    }

    val m3Scheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.splashBlue,
            onPrimary = colors.onSplashSolid,
            secondary = colors.inkPrimary,
            onSecondary = colors.background,
            background = colors.background,
            onBackground = colors.inkPrimary,
            surface = colors.surface,
            onSurface = colors.inkPrimary,
            surfaceVariant = colors.surfaceMuted,
            onSurfaceVariant = colors.inkSecondary,
            outline = colors.borderInk,
            error = colors.splashRed,
            onError = colors.onSplashSolid
        )
    } else {
        lightColorScheme(
            primary = colors.splashBlue,
            onPrimary = colors.onSplashSolid,
            secondary = colors.inkPrimary,
            onSecondary = colors.background,
            background = colors.background,
            onBackground = colors.inkPrimary,
            surface = colors.surface,
            onSurface = colors.inkPrimary,
            surfaceVariant = colors.surfaceMuted,
            onSurfaceVariant = colors.inkSecondary,
            outline = colors.borderInk,
            error = colors.splashRed,
            onError = colors.onSplashSolid
        )
    }

    CompositionLocalProvider(LocalPaperColors provides colors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = PaperTypography,
            shapes = PaperShapes,
            content = content
        )
    }
}
