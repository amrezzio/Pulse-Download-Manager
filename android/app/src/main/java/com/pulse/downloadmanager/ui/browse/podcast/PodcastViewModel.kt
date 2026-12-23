package com.pulse.downloadmanager.ui.browse.podcast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.DownloadRepository
import com.pulse.downloadmanager.data.repository.PodcastPlaybackRepository
import com.pulse.downloadmanager.data.repository.PodcastRepository
import com.pulse.downloadmanager.engine.PlayingState
import com.pulse.downloadmanager.engine.PodcastChapter
import com.pulse.downloadmanager.engine.PodcastEpisode
import com.pulse.downloadmanager.engine.PodcastShow
import com.pulse.downloadmanager.engine.TranscriptCue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PodcastUiState(
    val query: String = "",
    val shows: List<PodcastShow> = emptyList(),
    val browseLoading: Boolean = false,
    val browseError: String? = null,
    val suggestionsLoaded: Boolean = false,

    val episodesFeedUrl: String? = null,
    val episodes: List<PodcastEpisode> = emptyList(),
    val episodesLoading: Boolean = false,
    val episodesError: String? = null,
    val episodesLoaded: Boolean = false,

    val chaptersEpisode: PodcastEpisode? = null,
    val chapters: List<PodcastChapter> = emptyList(),
    val chaptersLoading: Boolean = false,

    val transcriptEpisode: PodcastEpisode? = null,
    val transcript: List<TranscriptCue> = emptyList(),
    val transcriptLoading: Boolean = false
)

@HiltViewModel
class PodcastViewModel @Inject constructor(
    private val podcastRepository: PodcastRepository,
    private val playbackRepository: PodcastPlaybackRepository,
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PodcastUiState())
    val uiState: StateFlow<PodcastUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlayingState>
        get() = playbackRepository.state

    fun onQueryChanged(value: String) {
        _uiState.update { current ->
            current.copy(query = value)
        }
    }

    fun loadSuggestions() {
        val current = uiState.value

        if (current.suggestionsLoaded || current.browseLoading) {
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    browseLoading = true,
                    browseError = null
                )
            }

            try {
                val shows = podcastRepository.suggestions()

                _uiState.update { state ->
                    state.copy(
                        shows = shows,
                        browseLoading = false,
                        suggestionsLoaded = true
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { state ->
                    state.copy(
                        browseLoading = false,
                        browseError = errorMessage(error)
                    )
                }
            }
        }
    }

    fun searchShows() {
        val query = uiState.value.query.trim()

        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    browseLoading = true,
                    browseError = null
                )
            }

            try {
                val shows = podcastRepository.search(query)

                _uiState.update { current ->
                    current.copy(
                        shows = shows,
                        browseLoading = false
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { current ->
                    current.copy(
                        browseLoading = false,
                        browseError = errorMessage(error)
                    )
                }
            }
        }
    }

    fun loadEpisodes(feedUrl: String) {
        val current = uiState.value

        if (current.episodesFeedUrl == feedUrl &&
            (current.episodesLoaded || current.episodesLoading)
        ) {
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    episodesFeedUrl = feedUrl,
                    episodes = emptyList(),
                    episodesLoading = true,
                    episodesError = null,
                    episodesLoaded = false,
                    chaptersEpisode = null,
                    chapters = emptyList(),
                    transcriptEpisode = null,
                    transcript = emptyList()
                )
            }

            try {
                val episodes = podcastRepository.episodes(feedUrl)

                _uiState.update { state ->
                    state.copy(
                        episodes = episodes,
                        episodesLoading = false,
                        episodesLoaded = true
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { current ->
                    current.copy(
                        episodesLoading = false,
                        episodesError = errorMessage(error)
                    )
                }
            }
        }
    }

    fun openChapters(episode: PodcastEpisode) {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    chaptersEpisode = episode,
                    chapters = emptyList(),
                    chaptersLoading = true
                )
            }

            try {
                val chapters = podcastRepository.chapters(episode)

                _uiState.update { current ->
                    current.copy(
                        chapters = chapters,
                        chaptersLoading = false
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { current ->
                    current.copy(
                        chapters = emptyList(),
                        chaptersLoading = false
                    )
                }
            }
        }
    }

    fun closeChapters() {
        _uiState.update { current ->
            current.copy(
                chaptersEpisode = null,
                chapters = emptyList(),
                chaptersLoading = false
            )
        }
    }

    fun openTranscript(episode: PodcastEpisode) {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    transcriptEpisode = episode,
                    transcript = emptyList(),
                    transcriptLoading = true
                )
            }

            try {
                val transcript = podcastRepository.transcript(episode)

                _uiState.update { current ->
                    current.copy(
                        transcript = transcript,
                        transcriptLoading = false
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { current ->
                    current.copy(
                        transcript = emptyList(),
                        transcriptLoading = false
                    )
                }
            }
        }
    }

    fun closeTranscript() {
        _uiState.update { current ->
            current.copy(
                transcriptEpisode = null,
                transcript = emptyList(),
                transcriptLoading = false
            )
        }
    }

    fun togglePlayback(
        url: String,
        title: String?,
        artworkUrl: String?
    ) {
        playbackRepository.toggle(
            url = url,
            title = title,
            artworkUrl = artworkUrl
        )
    }

    fun seekTo(positionMs: Long) {
        playbackRepository.seekTo(positionMs)
    }

    fun setPlaybackSpeed(rate: Float) {
        playbackRepository.setSpeed(rate)
    }

    fun stopPlayback() {
        playbackRepository.stop()
    }

    fun downloadEpisode(
        episode: PodcastEpisode,
        podcastTitle: String
    ) {
        downloadRepository.add(
            url = episode.audioUrl,
            fileName = episodeFileName(
                title = episode.title,
                audioUrl = episode.audioUrl
            ),
            connections = 4,
            subFolder = "Podcasts/$podcastTitle"
        )
    }

    fun downloadCurrentEpisode() {
        val playing = playbackState.value
        val url = playing.url ?: return

        downloadRepository.add(
            url = url,
            fileName = episodeFileName(
                title = playing.title ?: "episode",
                audioUrl = url
            ),
            connections = 4,
            subFolder = "Podcasts/${playing.title ?: "episode"}"
        )
    }

    private fun errorMessage(error: Exception): String {
        return (error.message ?: error.javaClass.simpleName).take(300)
    }
}