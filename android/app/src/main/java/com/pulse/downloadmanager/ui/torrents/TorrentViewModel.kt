package com.pulse.downloadmanager.ui.torrents

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.TorrentRepository
import com.pulse.downloadmanager.engine.PendingSelection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TorrentViewModel @Inject constructor(
    private val torrentRepository: TorrentRepository
) : ViewModel() {

    val torrents = torrentRepository.torrents
    val busy = torrentRepository.busy
    val error = torrentRepository.error
    val pending = torrentRepository.pending

    var magnet by mutableStateOf("")
        private set

    private var selectionHash by mutableStateOf<String?>(null)

    private var selectedFiles by mutableStateOf<Set<Int>>(emptySet())

    init {
        torrentRepository.ensureStarted()

        viewModelScope.launch {
            pending.collect { current ->
                val hash = current?.hash

                if (hash != selectionHash) {
                    selectionHash = hash
                    selectedFiles = current
                        ?.files
                        ?.indices
                        ?.toSet()
                        .orEmpty()
                }
            }
        }
    }

    fun updateMagnet(value: String) {
        magnet = value
    }

    fun prepareMagnet() {
        val value = magnet.trim()

        if (!value.startsWith("magnet:?")) return

        torrentRepository.prepareMagnet(value)
        magnet = ""
    }

    fun prepareTorrentBytes(bytes: ByteArray) {
        torrentRepository.prepareTorrentBytes(bytes)
    }

    fun selectedFilesFor(
        current: PendingSelection
    ): Set<Int> {
        return if (selectionHash == current.hash) {
            selectedFiles
        } else {
            current.files.indices.toSet()
        }
    }

    fun setFileSelected(
        index: Int,
        checked: Boolean
    ) {
        val current = pending.value ?: return

        if (index !in current.files.indices) return

        val selected = selectedFilesFor(current)

        selectionHash = current.hash
        selectedFiles = if (checked) {
            selected + index
        } else {
            selected - index
        }
    }

    fun confirmPending() {
        val current = pending.value ?: return

        torrentRepository.confirmPending(
            selectedFilesFor(current)
        )
    }

    fun cancelPending() {
        torrentRepository.cancelPending()
    }

    fun pause(hash: String) {
        torrentRepository.pause(hash)
    }

    fun resume(hash: String) {
        torrentRepository.resume(hash)
    }

    fun remove(hash: String) {
        torrentRepository.remove(hash)
    }
}