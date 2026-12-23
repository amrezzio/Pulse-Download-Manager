package com.pulse.downloadmanager.ui.browse.manhwa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.ManhwaRepository
import com.pulse.downloadmanager.engine.MangaChapter
import com.pulse.downloadmanager.engine.MangaDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MangaDetailsUiState(
    val details: MangaDetails? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val enqueuingChapterKey: String? = null
)

@HiltViewModel
class MangaDetailsViewModel @Inject constructor(
    private val manhwaRepository: ManhwaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MangaDetailsUiState())
    val uiState: StateFlow<MangaDetailsUiState> = _uiState.asStateFlow()

    private var loadedSlug: String? = null
    private var loadedSourceId: String? = null

    fun loadDetails(
        slug: String,
        sourceId: String?
    ) {
        val current = uiState.value

        if (
            current.details != null &&
            loadedSlug == slug &&
            loadedSourceId == sourceId
        ) {
            return
        }

        if (current.loading) {
            return
        }

        loadedSlug = slug
        loadedSourceId = sourceId

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    details = null,
                    loading = true,
                    error = null
                )
            }

            try {
                val details = manhwaRepository.details(
                    slug = slug,
                    sourceId = sourceId
                )

                _uiState.update { state ->
                    state.copy(
                        details = details,
                        loading = false,
                        error = null
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { state ->
                    state.copy(
                        loading = false,
                        error = error.message
                            ?: error.javaClass.simpleName
                    )
                }
            }
        }
    }

    fun enqueueChapter(chapter: MangaChapter) {
        val details = uiState.value.details ?: return

        if (uiState.value.enqueuingChapterKey != null) {
            return
        }

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    enqueuingChapterKey = chapter.key,
                    error = null
                )
            }

            try {
                manhwaRepository.enqueueChapter(
                    details = details,
                    chapter = chapter
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { state ->
                    state.copy(
                        error = error.message
                            ?: error.javaClass.simpleName
                    )
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        enqueuingChapterKey = null
                    )
                }
            }
        }
    }
}