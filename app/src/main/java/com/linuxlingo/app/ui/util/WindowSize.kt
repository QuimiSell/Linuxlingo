package com.linuxlingo.app.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceType { Phone, Tablet }

enum class WindowWidthClass { Compact, Medium, Expanded }

data class WindowInfo(
    val deviceType: DeviceType,
    val widthClass: WindowWidthClass,
    val screenWidthDp: Int,
    val screenHeightDp: Int = 900,
    val uiScale: Float = 1.0f,
    val contentMaxWidth: Dp = Dp.Unspecified,
    val horizontalPadding: Dp = 22.dp,
    val lessonNodeWidth: Dp = 210.dp
) {
    val isTablet: Boolean get() = deviceType == DeviceType.Tablet
    val isPortrait: Boolean get() = screenHeightDp >= screenWidthDp
    val isTabletPortrait: Boolean get() = isTablet && isPortrait
    val isTabletLandscape: Boolean get() = isTablet && !isPortrait

    /**
     * Only use a side NavigationRail on landscape tablets.
     * On vertical (portrait) tablets, a centered bottom NavigationBar keeps the entire
     * UI symmetrical and safely centered inside 9:16 video crops (e.g. TikTok/Reels).
     */
    val useNavigationRail: Boolean get() = isTabletLandscape
}

/**
 * Pure layout calculation for responsive ergonomics, vertical tablet scaling,
 * and centered TikTok/9:16 edge-crop protection.
 */
fun computeWindowInfo(screenWidthDp: Int, screenHeightDp: Int): WindowInfo {
    val smallestWidthDp = minOf(screenWidthDp, screenHeightDp)
    val isPortrait = screenHeightDp >= screenWidthDp
    val deviceType = if (smallestWidthDp >= 600) DeviceType.Tablet else DeviceType.Phone
    val widthClass = when {
        screenWidthDp >= 840 -> WindowWidthClass.Expanded
        screenWidthDp >= 600 -> WindowWidthClass.Medium
        else -> WindowWidthClass.Compact
    }

    val isTabletPortrait = deviceType == DeviceType.Tablet && isPortrait
    val isTabletLandscape = deviceType == DeviceType.Tablet && !isPortrait

    // Scale up UI cleanly on vertical tablets so text, terminal, and buttons stay large
    // and clearly legible during study and vertical screen recordings.
    val uiScale = when {
        isTabletPortrait -> (screenWidthDp / 540f).coerceIn(1.16f, 1.36f)
        isTabletLandscape -> 1.08f
        else -> 1.0f
    }

    val scaledWidth = screenWidthDp / uiScale
    val scaledHeight = screenHeightDp / uiScale

    val contentMaxWidth: Dp = when {
        isTabletPortrait -> {
            // Keep all content centered well inside a 9:16 vertical video frame with extra
            // symmetric side gutters so TikTok's side crop & UI overlays never clip content.
            val nineSixteenScaledWidth = scaledHeight * (9f / 16f)
            val safeCorridor = minOf(
                scaledWidth * 0.84f,
                nineSixteenScaledWidth * 0.90f
            ).coerceIn(360f, 470f)
            safeCorridor.dp
        }
        isTabletLandscape -> 860.dp
        isPortrait -> {
            // Subtle symmetric side inset on portrait phones to protect edges on TikTok
            val safePhoneWidth = (scaledWidth - 12f).coerceIn(320f, 460f)
            safePhoneWidth.dp
        }
        else -> 680.dp
    }

    val horizontalPadding: Dp = when {
        isTabletPortrait -> 20.dp
        isTabletLandscape -> 32.dp
        else -> 22.dp
    }

    val lessonNodeWidth: Dp = when {
        isTabletPortrait -> 236.dp
        isTabletLandscape -> 280.dp
        else -> 220.dp
    }

    return WindowInfo(
        deviceType = deviceType,
        widthClass = widthClass,
        screenWidthDp = screenWidthDp,
        screenHeightDp = screenHeightDp,
        uiScale = uiScale,
        contentMaxWidth = contentMaxWidth,
        horizontalPadding = horizontalPadding,
        lessonNodeWidth = lessonNodeWidth
    )
}

@Composable
fun rememberWindowInfo(): WindowInfo {
    val config = LocalConfiguration.current
    return remember(config.screenWidthDp, config.screenHeightDp) {
        computeWindowInfo(config.screenWidthDp, config.screenHeightDp)
    }
}
