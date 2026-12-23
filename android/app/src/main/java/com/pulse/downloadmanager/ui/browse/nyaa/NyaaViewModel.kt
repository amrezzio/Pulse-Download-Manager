package com.pulse.downloadmanager.ui.browse.nyaa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.NyaaRepository
import com.pulse.downloadmanager.data.repository.TorrentRepository
import com.pulse.downloadmanager.engine.NyaaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NyaaUiState(
    val query: String = "",
    val items: List<NyaaItem> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val selectedItem: NyaaItem? = null,
    val addingToTorrents: Boolean = false,
    val feedLoaded: Boolean = false
)

sealed interface NyaaEvent {
    data object TorrentAdded : NyaaEvent

    data class OperationFailed(
        val message: String
    ) : NyaaEvent
}

@HiltViewModel
class NyaaViewModel @Inject constructor(
    private val nyaaRepository: NyaaRepository,
    private val torrentRepository: TorrentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NyaaUiState())
    val uiState: StateFlow<NyaaUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<NyaaEvent>(
        extraBufferCapacity = 1
    )
    val events: SharedFlow<NyaaEvent> = _events.asSharedFlow()

    fun onQueryChanged(value: String) {
        _uiState.update { current ->
            current.copy(query = value)
        }
    }

    fun loadInitialFeed() {
        if (uiState.value.feedLoaded || uiState.value.loading) {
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

    fun selectItem(item: NyaaItem) {
        _uiState.update { current ->
            current.copy(selectedItem = item)
        }
    }

    fun dismissSelectedItem() {
        _uiState.update { current ->
            current.copy(selectedItem = null)
        }
    }

    fun addToTorrents(item: NyaaItem) {
        if (uiState.value.addingToTorrents) {
            return
        }

        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    addingToTorrents = true,
                    selectedItem = null
                )
            }

            try {
                if (item.torrentUrl.startsWith("magnet:")) {
                    torrentRepository.addMagnet(item.torrentUrl)
                } else {
                    val bytes = nyaaRepository.fetchTorrentBytes(item.torrentUrl)
                    torrentRepository.addTorrentBytes(bytes)
                }

                _events.emit(NyaaEvent.TorrentAdded)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _events.emit(
                    NyaaEvent.OperationFailed(
                        message = error.message
                            ?: error.javaClass.simpleName
                    )
                )
            } finally {
                _uiState.update { current ->
                    current.copy(addingToTorrents = false)
                }
            }
        }
    }

    private fun loadFeed(
        term: String,
        markAsInitialLoad: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    loading = true,
                    error = null
                )
            }

            try {
                val items = nyaaRepository.feed(term)

                _uiState.update { current ->
                    current.copy(
                        items = items,
                        loading = false,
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