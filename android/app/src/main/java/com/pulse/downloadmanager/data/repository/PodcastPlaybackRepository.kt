package com.pulse.downloadmanager.data.repository

import androidx.annotation.MainThread
import com.pulse.downloadmanager.engine.PlayingState
import com.pulse.downloadmanager.engine.PodcastPlayer
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PodcastPlaybackRepository @Inject constructor() {

    val state: StateFlow<PlayingState>
        get() = PodcastPlayer.state

    @MainThread
    fun toggle(
        url: String,
        title: String? = null,
        artworkUrl: String? = null
    ) {
        PodcastPlayer.toggle(
            url = url,
            title = title,
            artworkUrl = artworkUrl
        )
    }

    @MainThread
    fun pause() {
        PodcastPlayer.pause()
    }

    @MainThread
    fun seekTo(positionMs: Long) {
        PodcastPlayer.seekTo(positionMs)
    }

    @MainThread
    fun setSpeed(rate: Float) {
        PodcastPlayer.setSpeed(rate)
    }

    @MainThread
    fun stop() {
        PodcastPlayer.stop()
    }
}