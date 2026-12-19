package com.pulse.downloadmanager.data.repository

import com.pulse.downloadmanager.engine.PodcastChapter
import com.pulse.downloadmanager.engine.PodcastEngine
import com.pulse.downloadmanager.engine.PodcastEpisode
import com.pulse.downloadmanager.engine.PodcastShow
import com.pulse.downloadmanager.engine.TranscriptCue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PodcastRepository @Inject constructor() {

    suspend fun search(query: String): List<PodcastShow> {
        return PodcastEngine.search(query)
    }

    suspend fun suggestions(): List<PodcastShow> {
        return PodcastEngine.suggestions()
    }

    suspend fun episodes(
        feedUrl: String
    ): List<PodcastEpisode> = withContext(Dispatchers.IO) {
        PodcastEngine.episodes(feedUrl)
    }

    suspend fun chapters(
        episode: PodcastEpisode
    ): List<PodcastChapter> = withContext(Dispatchers.IO) {
        PodcastEngine.chapters(episode)
    }

    suspend fun transcript(
        episode: PodcastEpisode
    ): List<TranscriptCue> = withContext(Dispatchers.IO) {
        PodcastEngine.transcript(episode)
    }
}