package com.linuxlingo.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LinuxColorScheme = darkColorScheme(
    primary = LinuxPurple,
    onPrimary = Color.White,
    primaryContainer = LinuxPurpleGlow,
    onPrimaryContainer = LinuxPurpleLight,
    secondary = LinuxAccent,
    onSecondary = LinuxBackground,
    background = LinuxBackground,
    onBackground = TextPrimary,
    surface = LinuxSurface,
    onSurface = TextPrimary,
    surfaceVariant = LinuxCard,
    onSurfaceVariant = TextSecondary,
    outline = LinuxBorder,
    error = RedHeart,
    onError = Color.White
)

@Composable
fun LinuxLingoTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = LinuxBackground.toArgb()
            window.navigationBarColor = LinuxBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = LinuxColorScheme,
        content = content
    )
}
