package com.pulse.downloadmanager.ui.share

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.util.Locale

internal fun formatShareBytes(value: Long): String {
    if (value < 1024) return "$value B"
    val units = arrayOf("KB", "MB", "GB", "TB")
    var v = value.toDouble()
    var unit = -1
    while (v >= 1024 && unit < units.lastIndex) {
        v /= 1024
        unit++
    }
    return String.format(Locale.US, "%.1f %s", v, units[unit])
}

internal fun openPublishedFile(context: android.content.Context, path: String, failureMessage: String) {
    try {
        val uri = Uri.parse(path)
        val type = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, type)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, failureMessage, Toast.LENGTH_LONG).show()
    }
}