package com.pulse.downloadmanager.ui.utils

fun formatBytes(value: Long): String {
    var size = value.toDouble()
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var unit = 0

    while (size >= 1024.0 && unit < units.size - 1) {
        size /= 1024.0
        unit++
    }

    val text = when {
        size >= 100 || unit == 0 -> size.toInt().toString()
        size >= 10 -> String.format("%.1f", size)
        else -> String.format("%.2f", size)
    }

    return "$text ${units[unit]}"
}