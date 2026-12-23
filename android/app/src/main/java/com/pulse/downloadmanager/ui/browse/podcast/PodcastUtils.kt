package com.pulse.downloadmanager.ui.browse.podcast

internal fun episodeFileName(
    title: String,
    audioUrl: String
): String {
    val extension = audioUrl
        .substringBefore('?')
        .substringAfterLast(".", "mp3")
        .takeIf { it.length in 2..5 }
        ?: "mp3"

    val safeTitle = title
        .replace(Regex("[/\\\\:*?\"<>|]"), "_")
        .trim()
        .take(80)
        .ifBlank { "episode" }

    return "$safeTitle.$extension"
}

internal fun formatDuration(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return if (minutes >= 60) {
        "%d:%02d:%02d".format(
            minutes / 60,
            minutes % 60,
            seconds
        )
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}