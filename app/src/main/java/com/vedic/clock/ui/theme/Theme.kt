package com.vedic.clock.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Vedic Clock always renders its own dark navy/gold/cyan palette,
 * regardless of the system light/dark setting — this is a deliberate
 * design choice (the whole UI is built around the dark theme), but we
 * still read [isSystemInDarkTheme] so this hook is ready if a future
 * "follow system theme" setting is added.
 */
private val VedicDarkColorScheme = darkColorScheme(
    background = BackgroundNavy,
    surface = SurfaceNavy,
    primary = PrimaryGold,
    secondary = AccentCyan,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onPrimary = BackgroundNavy,
    onSecondary = BackgroundNavy
)

@Composable
fun VedicClockTheme(
    dynamicColor: Boolean = false, // Vedic Clock intentionally ignores Material You dynamic color
    content: @Composable () -> Unit
) {
    val colorScheme = VedicDarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        val window = (view.context as? android.app.Activity)?.window
        if (window != null) {
            window.statusBarColor = BackgroundNavy.toArgb()
            window.navigationBarColor = BackgroundNavy.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
