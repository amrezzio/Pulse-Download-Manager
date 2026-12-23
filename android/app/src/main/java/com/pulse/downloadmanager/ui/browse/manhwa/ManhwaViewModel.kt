package com.pulse.downloadmanager.ui.browse.manhwa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.ManhwaRepository
import com.pulse.downloadmanager.engine.MangaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManhwaUiState(
    val query: String = "",
    val items: List<MangaItem> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val feedLoaded: Boolean = false
)

@HiltViewModel
class ManhwaViewModel @Inject constructor(
    private val manhwaRepository: ManhwaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManhwaUiState())
    val uiState: StateFlow<ManhwaUiState> = _uiState.asStateFlow()

    fun onQueryChanged(value: String) {
        _uiState.update { current ->
            current.copy(query = value)
        }
    }

    fun loadInitialFeed() {
        val current = uiState.value

        if (current.feedLoaded || current.loading) {
            return
        }

        loadFeed(
            term = "",
            markAsInitialLoad = true
        )
    }

    fun search() {
        loadFeed(
            term = uiState.value.query.trim(),
            markAsInitialLoad = false
        )
    }

    private fun loadFeed(
        term: String,
        markAsInitialLoad: Boolean
    ) {
        if (uiState.value.loading) {
            return
        }

        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    loading = true,
                    error = null
                )
            }

            try {
                val items = manhwaRepository.search(term)

                _uiState.update { current ->
                    current.copy(
                        items = items,
                        loading = false,
                        error = null,
                        feedLoaded = markAsInitialLoad || current.feedLoaded
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update { current ->
                    current.copy(
                        loading = false,
                        error = error.message
                            ?: error.javaClass.simpleName
                    )
                }
            }
        }
    }
}