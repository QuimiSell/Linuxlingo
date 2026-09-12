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
    val screenWidthDp: Int
) {
    val isTablet: Boolean get() = deviceType == DeviceType.Tablet
    val contentMaxWidth: Dp = when (widthClass) {
        WindowWidthClass.Compact -> Dp.Unspecified
        WindowWidthClass.Medium -> 720.dp
        WindowWidthClass.Expanded -> 960.dp
    }
    val horizontalPadding: Dp = when (widthClass) {
        WindowWidthClass.Compact -> 20.dp
        WindowWidthClass.Medium -> 32.dp
        WindowWidthClass.Expanded -> 48.dp
    }
    val lessonNodeWidth: Dp = when (widthClass) {
        WindowWidthClass.Compact -> 200.dp
        WindowWidthClass.Medium -> 260.dp
        WindowWidthClass.Expanded -> 300.dp
    }
}

@Composable
fun rememberWindowInfo(): WindowInfo {
    val config = LocalConfiguration.current
    return remember(config.screenWidthDp) {
        val width = config.screenWidthDp
        val widthClass = when {
            width >= 840 -> WindowWidthClass.Expanded
            width >= 600 -> WindowWidthClass.Medium
            else -> WindowWidthClass.Compact
        }
        val deviceType = if (width >= 600) DeviceType.Tablet else DeviceType.Phone
        WindowInfo(deviceType, widthClass, width)
    }
}
