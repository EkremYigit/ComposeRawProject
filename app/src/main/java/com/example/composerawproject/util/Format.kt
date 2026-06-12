package com.example.composerawproject.util

import java.util.Locale

fun Double.asPriceString(): String = String.format(Locale.US, "$%.2f", this)

// Formats a remaining duration (in millis) as HH:MM:SS, used by the flash-sale countdown.
fun formatCountdown(remainingMillis: Long): String {
    val safe = remainingMillis.coerceAtLeast(0L)
    val totalSeconds = safe / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}
