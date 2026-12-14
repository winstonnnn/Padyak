package com.padyak.core.common.format

import java.util.Locale

/** Small helpers to turn numbers into the text we show on screen. */
object Formatters {

    /** 6480 -> "1h 48m" */
    fun shortDuration(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
    }

    /** 3138 -> "00:52:18" */
    fun clock(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    /** 42.63 -> "42.6" */
    fun oneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)

    /** 2840 -> "2,840" */
    fun thousands(value: Int): String = String.format(Locale.US, "%,d", value)
}
