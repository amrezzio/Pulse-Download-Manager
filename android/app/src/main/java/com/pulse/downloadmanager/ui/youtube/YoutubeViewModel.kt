package com.pulse.downloadmanager.ui.youtube

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.YoutubeRepository
import com.pulse.downloadmanager.engine.PlaylistEntry
import com.yausername.youtubedl_android.mapper.VideoInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import javax.inject.Inject

sealed interface YoutubeEvent {
    data class CookiesImported(val count: Int) : YoutubeEvent
    data class OperationFailed(val message: String) : YoutubeEvent
}

@HiltViewModel
class YoutubeViewModel @Inject constructor(
    private val youtubeRepository: YoutubeRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<YoutubeEvent>(
        extraBufferCapacity = 1
    )
    val events: SharedFlow<YoutubeEvent> = _events.asSharedFlow()

    val ready = youtubeRepository.ready
    val initError = youtubeRepository.initError
    val state = youtubeRepository.state
    val updateState = youtubeRepository.updateState

    var url by mutableStateOf("")
        private set

    var info by mutableStateOf<VideoInfo?>(null)
        private set

    var infoLoading by mutableStateOf(false)
        private set

    var infoError by mutableStateOf<String?>(null)
        private set

    var entries by mutableStateOf<List<PlaylistEntry>>(emptyList())
        private set

    var selectedIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var selectedSelector by mutableStateOf<String?>(null)
        private set

    var selectedAudioOnly by mutableStateOf(false)
        private set

    var hasCookies by mutableStateOf(youtubeRepository.hasCookies())
        private set

    fun refreshCookies() {
        hasCookies = youtubeRepository.hasCookies()
    }

    fun clearCookies() {
        youtubeRepository.clearCookies()
        refreshCookies()
    }

    fun importCookies(bytes: ByteArray) {
        viewModelScope.launch {
            try {
                val count = withContext(Dispatchers.IO) {
                    youtubeRepository.importCookies(
                        ByteArrayInputStream(bytes)
                    )
                }

                refreshCookies()
                _events.emit(YoutubeEvent.CookiesImported(count))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.emit(
                    YoutubeEvent.OperationFailed(
                        e.message ?: "Import failed"
                    )
                )
            }
        }
    }

    fun updateUrl(value: String) {
        url = value
    }

    fun loadInfo() {
        val target = url.trim()

        if (target.isEmpty() || infoLoading || !ready.value) return

        infoLoading = true
        infoError = null
        info = null
        entries = emptyList()
        selectedIds = emptySet()
        selectedSelector = null
        selectedAudioOnly = false

        viewModelScope.launch {
            try {
                if (youtubeRepository.isPlaylistUrl(target)) {
                    val list = youtubeRepository.playlist(target)

                    if (list.size > 1) {
                        entries = list
                        selectedIds = list.map { it.id }.toSet()

                        selectedSelector =
                            "bestvideo[height<=720][ext=mp4]+bestaudio[ext=m4a]/" +
                                    "bestvideo[height<=720]+bestaudio/best[height<=720]"

                        selectedAudioOnly = false
                    } else {
                        loadSingleInfo(target)
                    }
                } else {
                    loadSingleInfo(target)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                infoError = (e.message ?: e.javaClass.simpleName).take(400)
            } finally {
                infoLoading = false
            }
        }
    }

    private suspend fun loadSingleInfo(target: String) {
        val single = youtubeRepository.info(target)

        info = single

        val firstOption = ytFormatOptions(single).firstOrNull()

        selectedSelector = firstOption?.selector
        selectedAudioOnly = firstOption?.audioOnly ?: false
    }

    fun selectFormat(
        selector: String,
        audioOnly: Boolean
    ) {
        selectedSelector = selector
        selectedAudioOnly = audioOnly
    }

    fun setEntrySelected(
        id: String,
        checked: Boolean
    ) {
        if (entries.none { it.id == id }) return

        selectedIds = if (checked) {
            selectedIds + id
        } else {
            selectedIds - id
        }
    }

    fun downloadSelected() {
        if (state.value.running) return

        val selector = selectedSelector ?: return

        if (entries.isNotEmpty()) {
            val chosen = entries
                .filter { it.id in selectedIds }
                .map { it.url }

            if (chosen.isEmpty()) return

            youtubeRepository.downloadPlaylist(
                urls = chosen,
                selector = selector,
                audioOnly = selectedAudioOnly
            )
        } else {
            val target = url.trim()

            if (target.isEmpty()) return

            youtubeRepository.download(
                url = target,
                selector = selector,
                audioOnly = selectedAudioOnly
            )
        }
    }

    fun downloadVideo(audioOnly: Boolean) {
        if (state.value.running) return

        val target = url.trim()

        if (target.isEmpty()) return

        youtubeRepository.download(
            url = target,
            audioOnly = audioOnly
        )
    }

    fun cancelDownload() {
        youtubeRepository.cancel()
    }

    fun updateYtDlp() {
        youtubeRepository.updateYtDlp()
    }
}