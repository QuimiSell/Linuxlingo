package com.linuxlingo.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LinuxColorScheme = darkColorScheme(
    primary = LinuxPurple,
    onPrimary = Color.White,
    primaryContainer = LinuxPurpleGlow,
    onPrimaryContainer = LinuxPurpleLight,
    secondary = LinuxAccent,
    onSecondary = TextOnAccent,
    background = LinuxBackground,
    onBackground = TextPrimary,
    surface = LinuxSurface,
    onSurface = TextPrimary,
    surfaceVariant = LinuxCard,
    surfaceContainerLowest = LinuxBackground,
    surfaceContainerLow = LinuxSurface,
    surfaceContainer = LinuxSurface,
    surfaceContainerHigh = LinuxCard,
    surfaceContainerHighest = LinuxCardHigh,
    onSurfaceVariant = TextSecondary,
    outline = LinuxBorder,
    error = RedHeart,
    onError = Color(0xFF2B0808)
)

@Composable
fun LinuxLingoTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = LinuxColorScheme,
        typography = LinuxTypography,
        content = content
    )
}
