package com.linuxlingo.app.ui.util

fun formatHeartCountdown(millis: Long): String {
    if (millis <= 0L) return "00:00"
    val totalSeconds = (millis + 999L) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
