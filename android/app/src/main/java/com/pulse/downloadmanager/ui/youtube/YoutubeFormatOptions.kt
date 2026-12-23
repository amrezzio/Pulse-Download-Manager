package com.pulse.downloadmanager.ui.youtube

import com.yausername.youtubedl_android.mapper.VideoInfo

internal data class YtFormatOption(
    val label: String,
    val selector: String,
    val audioOnly: Boolean
)

private fun ytSize(bytes: Long): String {
    if (bytes <= 0) return ""
    val units = arrayOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024.0 && unit < units.size - 1) {
        value /= 1024.0
        unit++
    }
    return " · %.1f %s".format(value, units[unit])
}

internal fun ytFormatOptions(info: VideoInfo): List<YtFormatOption> {
    val formats = info.formats.orEmpty()
    fun hasVideo(f: com.yausername.youtubedl_android.mapper.VideoFormat): Boolean =
        !f.vcodec.isNullOrBlank() && f.vcodec != "none"
    fun hasAudio(f: com.yausername.youtubedl_android.mapper.VideoFormat): Boolean =
        !f.acodec.isNullOrBlank() && f.acodec != "none"
    val out = ArrayList<YtFormatOption>()
    // Video-only streams, best mp4 per height, merged with best audio at download time.
    formats.filter { hasVideo(it) && !hasAudio(it) }
        .sortedWith(
            compareByDescending<com.yausername.youtubedl_android.mapper.VideoFormat> { it.height }
                .thenBy { if (it.ext == "mp4") 0 else 1 }
                .thenByDescending { it.tbr }
        )
        .groupBy { it.height }
        .entries.sortedByDescending { it.key }
        .forEach { (height, group) ->
            if (height <= 0) return@forEach
            val f = group.first()
            val size = ytSize(if (f.fileSize > 0) f.fileSize else f.fileSizeApproximate)
            // Fallbacks stay at the selected height. A final /best used to
            // silently download a lower resolution when YouTube hid this one.
            val selector = "${f.formatId}+bestaudio[ext=m4a]/${f.formatId}+bestaudio/" +
                    "bestvideo[height=$height]+bestaudio[ext=m4a]/" +
                    "bestvideo[height=$height]+bestaudio/best[height=$height]"
            out.add(YtFormatOption("${height}p · ${f.ext}$size", selector, false))
        }
    // Combined video+audio formats (usually up to 720p).
    formats.filter { hasVideo(it) && hasAudio(it) }
        .sortedWith(
            compareByDescending<com.yausername.youtubedl_android.mapper.VideoFormat> { it.height }
                .thenBy { if (it.ext == "mp4") 0 else 1 }
                .thenByDescending { it.tbr }
        )
        .groupBy { it.height }
        .entries.sortedByDescending { it.key }
        .forEach { (height, group) ->
            if (height <= 0) return@forEach
            val f = group.first()
            if (out.any { it.label.startsWith("${height}p") }) return@forEach
            val size = ytSize(if (f.fileSize > 0) f.fileSize else f.fileSizeApproximate)
            out.add(YtFormatOption("${height}p · ${f.ext}$size", f.formatId ?: return@forEach, false))
        }
    // Audio-only streams, best quality per container.
    formats.filter { hasAudio(it) && !hasVideo(it) }
        .sortedByDescending { it.abr }
        .groupBy { it.ext }
        .values
        .forEach { group ->
            val f = group.first()
            val size = ytSize(if (f.fileSize > 0) f.fileSize else f.fileSizeApproximate)
            out.add(YtFormatOption("Audio · ${f.ext} · ${f.abr}kbps$size", f.formatId ?: return@forEach, true))
        }
    return out
}