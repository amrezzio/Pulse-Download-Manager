package com.pulse.downloadmanager.data.repository

import android.content.Context
import com.pulse.downloadmanager.engine.PlaylistEntry
import com.pulse.downloadmanager.engine.YoutubeCookies
import com.pulse.downloadmanager.engine.YoutubeEngine
import com.pulse.downloadmanager.engine.YtDlpUpdateState
import com.pulse.downloadmanager.engine.YtState
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.flow.StateFlow
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YoutubeRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    val ready: StateFlow<Boolean>
        get() = YoutubeEngine.ready

    val initError: StateFlow<String?>
        get() = YoutubeEngine.initError

    val state: StateFlow<YtState>
        get() = YoutubeEngine.state

    val updateState: StateFlow<YtDlpUpdateState>
        get() = YoutubeEngine.updateState

    suspend fun info(url: String): VideoInfo {
        return YoutubeEngine.info(url)
    }

    suspend fun playlist(url: String): List<PlaylistEntry> {
        return YoutubeEngine.playlist(url)
    }

    fun isPlaylistUrl(url: String): Boolean {
        return YoutubeEngine.isPlaylistUrl(url)
    }

    fun download(
        url: String,
        selector: String,
        audioOnly: Boolean
    ) {
        YoutubeEngine.download(url, selector, audioOnly)
    }

    fun download(
        url: String,
        audioOnly: Boolean
    ) {
        YoutubeEngine.download(url, audioOnly)
    }

    fun downloadPlaylist(
        urls: List<String>,
        selector: String,
        audioOnly: Boolean
    ) {
        YoutubeEngine.downloadPlaylist(urls, selector, audioOnly)
    }

    fun cancel() {
        YoutubeEngine.cancel()
    }

    fun currentYtDlpVersion(): String? {
        return YoutubeEngine.currentYtDlpVersion()
    }

    suspend fun checkYtDlpUpdate() {
        YoutubeEngine.checkYtDlpUpdate()
    }

    fun updateYtDlp() {
        YoutubeEngine.updateYtDlp()
    }

    fun hasCookies(): Boolean {
        return YoutubeCookies.hasCookies(context)
    }

    fun importCookies(input: InputStream): Int {
        return YoutubeCookies.importFrom(context, input)
    }

    fun exportCookiesFromWebView(): Int {
        return YoutubeCookies.exportFromWebView(context)
    }

    fun clearCookies() {
        YoutubeCookies.clear(context)
    }
}