package com.pulse.downloadmanager.ui.ftp

internal fun joinPath(parent: String, name: String): String =
    if (parent.endsWith("/")) "$parent$name" else "$parent/$name"

internal fun parentPath(path: String): String {
    val trimmed = path.trimEnd('/')
    val idx = trimmed.lastIndexOf('/')
    return if (idx <= 0) "/" else trimmed.substring(0, idx)
}