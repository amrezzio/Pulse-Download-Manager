package com.pulse.downloadmanager.ui.browse.manhwa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.cache.ManhwaImageCache
import com.pulse.downloadmanager.data.repository.ManhwaRepository
import com.pulse.downloadmanager.engine.MangaDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MangaReaderUiState(
    val details: MangaDetails? = null,
    val chapterIndex: Int = 0,
    val pages: List<String> = emptyList(),
    val loadingDetails: Boolean = false,
    val loadingPages: Boolean = false,
    val error: String? = null,
    val barsVisible: Boolean = true,
    val scrollOffset: Int = 0
)

@HiltViewModel
class MangaReaderViewModel @Inject constructor(
    private val manhwaRepository: ManhwaRepository,
    private val manhwaImageCache: ManhwaImageCache
) : ViewModel() {

    private val _uiState = MutableStateFlow(MangaReaderUiState())
    val uiState: StateFlow<MangaReaderUiState> = _uiState.asStateFlow()

    private var loadedSlug: String? = null
    private var loadedSourceId: String? = null
    private var loadedInitialChapterKey: String? = null

    private var pagesJob: Job? = null

    fun loadReader(
        slug: String,
        sourceId: String?,
        initialChapterKey: String
    ) {
        val current = uiState.value

        if (
            current.details != null &&
            loadedSlug == slug &&
            loadedSourceId == sourceId &&
            loadedInitialChapterKey == initialChapterKey
        ) {
            return
        }

        if (current.loadingDetails) {
            return
        }

        manhwaImageCache.clearPages(uiState.value.pages)

        loadedSlug = slug
        loadedSourceId = sourceId
        loadedInitialChapterKey = initialChapterKey

        viewModelScope.launch {
            _uiState.value = MangaReaderUiState(
                loadingDetails = true,
                scrollOffset = 0
            )

            try {
                val details = manhwaRepository.details(
                    slug = slug,
                    sourceId = sourceId
                )

                val initialIndex = details.chapters.indexOfFirst { chapter ->
                    chapter.key == initialChapterKey
                }.takeIf { index ->
                    index >= 0
                } ?: 0

                _uiState.update { state ->
                    state.copy(
                        details = details,
                        chapterIndex = initialIndex,
                        loadingDetails = false,
                        error = null
                    )
                }

                loadPages(
                    slug = slug,
                    chapterIndex = initialIndex
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { state ->
                    state.copy(
                        loadingDetails = false,
                        loadingPages = false,
                        pages = emptyList(),
                        error = error.message
                            ?: error.javaClass.simpleName
                    )
                }
            }
        }
    }

    fun nextChapter(
        slug: String
    ) {
        val details = uiState.value.details ?: return
        val nextIndex = uiState.value.chapterIndex + 1

        if (nextIndex > details.chapters.lastIndex) {
            return
        }

        selectChapter(
            slug = slug,
            index = nextIndex
        )
    }

    fun previousChapter(
        slug: String
    ) {
        val previousIndex = uiState.value.chapterIndex - 1

        if (previousIndex < 0) {
            return
        }

        selectChapter(
            slug = slug,
            index = previousIndex
        )
    }

    fun toggleBars() {
        _uiState.update { state ->
            state.copy(
                barsVisible = !state.barsVisible
            )
        }
    }

    fun onScrollChanged(offset: Int) {
        _uiState.update { state ->
            if (state.scrollOffset == offset) {
                state
            } else {
                state.copy(
                    scrollOffset = offset
                )
            }
        }
    }

    private fun selectChapter(
        slug: String,
        index: Int
    ) {
        val currentState = uiState.value
        val details = currentState.details ?: return
        val chapter = details.chapters.getOrNull(index) ?: return

        manhwaImageCache.clearPages(currentState.pages)

        _uiState.update { state ->
            state.copy(
                chapterIndex = index,
                pages = emptyList(),
                loadingPages = true,
                error = null,
                scrollOffset = 0
            )
        }

        loadPages(
            slug = slug,
            chapterIndex = index
        )
    }

    private fun loadPages(
        slug: String,
        chapterIndex: Int
    ) {
        val details = uiState.value.details ?: return
        val chapter = details.chapters.getOrNull(chapterIndex) ?: return

        pagesJob?.cancel()

        pagesJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    pages = emptyList(),
                    loadingPages = true,
                    error = null
                )
            }

            try {
                val pages = manhwaRepository.readChapter(
                    slug = slug,
                    chapterKey = chapter.key
                )

                _uiState.update { state ->
                    state.copy(
                        pages = pages,
                        loadingPages = false,
                        error = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { state ->
                    state.copy(
                        pages = emptyList(),
                        loadingPages = false,
                        error = error.message
                            ?: error.javaClass.simpleName
                    )
                }
            }
        }
    }

    override fun onCleared() {
        manhwaImageCache.clearPages(uiState.value.pages)
        super.onCleared()
    }
}