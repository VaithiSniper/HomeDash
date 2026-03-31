package com.example.homedash.ui.util

import java.util.Locale

object FormatUtils {
    fun formatSpeed(bytesPerSecond: Long): String {
        if (bytesPerSecond <= 0) return "0 B/s"
        val units = arrayOf("B/s", "KB/s", "MB/s", "GB/s")
        var speed = bytesPerSecond.toDouble()
        var unitIndex = 0
        while (speed >= 1024 && unitIndex < units.size - 1) {
            speed /= 1024
            unitIndex++
        }
        return String.format(Locale.US, "%.1f %s", speed, units[unitIndex])
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var size = bytes.toDouble()
        var unitIndex = 0
        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }
        return String.format(Locale.US, "%.1f %s", size, units[unitIndex])
    }

    fun formatEta(seconds: Long): String {
        if (seconds <= 0 || seconds >= 8640000) return "∞"
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return when {
            hours > 0 -> String.format(Locale.US, "%dh %dm", hours, minutes)
            minutes > 0 -> String.format(Locale.US, "%dm %ds", minutes, secs)
            else -> String.format(Locale.US, "%ds", secs)
        }
    }

    fun formatProgress(progress: Float): String {
        return String.format(Locale.US, "%.1f%%", progress * 100)
    }
}

