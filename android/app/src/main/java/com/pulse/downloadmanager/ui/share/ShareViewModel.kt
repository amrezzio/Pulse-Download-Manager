package com.pulse.downloadmanager.ui.share

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.ShareRepository
import com.pulse.downloadmanager.engine.ShareDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PendingShareFile(
    val uri: Uri,
    val name: String,
    val size: Long
)

@HiltViewModel
class ShareViewModel @Inject constructor(
    private val shareRepository: ShareRepository
) : ViewModel() {

    val state = shareRepository.state

    var pendingFiles by mutableStateOf<List<PendingShareFile>>(emptyList())
        private set

    var aliasDraft by mutableStateOf("")
        private set

    var manualIp by mutableStateOf("")
        private set

    var probing by mutableStateOf(false)
        private set

    var probeResult by mutableStateOf<Boolean?>(null)
        private set

    var operationError by mutableStateOf<String?>(null)
        private set

    private var discoveryJob: Job? = null

    init {
        aliasDraft = shareRepository.currentAlias()
    }

    fun startDiscovery() {
        if (discoveryJob?.isActive == true) return

        discoveryJob = viewModelScope.launch {
            while (isActive) {
                shareRepository.discoverNow()
                delay(4000)
            }
        }
    }

    fun stopDiscovery() {
        discoveryJob?.cancel()
        discoveryJob = null
    }

    fun updateAliasDraft(value: String) {
        aliasDraft = value
    }

    fun saveAlias() {
        shareRepository.setAlias(aliasDraft)
        aliasDraft = shareRepository.currentAlias()
    }

    fun addFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return

        viewModelScope.launch {
            val picked = uris.map { uri ->
                val metadata = shareRepository.readFileMetadata(uri)

                PendingShareFile(
                    uri = uri,
                    name = metadata.fileName,
                    size = metadata.size
                )
            }

            pendingFiles = (pendingFiles + picked)
                .distinctBy { it.uri.toString() }
        }
    }

    fun clearPendingFiles() {
        pendingFiles = emptyList()
    }

    fun removePendingFile(uri: Uri) {
        pendingFiles = pendingFiles.filterNot {
            it.uri == uri
        }
    }

    fun discoverNow() {
        shareRepository.discoverNow()
    }

    fun sendFiles(device: ShareDevice) {
        if (pendingFiles.isEmpty()) return

        val uris = pendingFiles.map { it.uri }
        pendingFiles = emptyList()
        operationError = null

        viewModelScope.launch {
            try {
                shareRepository.sendFiles(
                    deviceId = device.id,
                    uris = uris
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                operationError = e.message
                    ?: e.javaClass.simpleName
            }
        }
    }

    fun updateManualIp(value: String) {
        manualIp = value
    }

    fun probeManualIp() {
        val target = manualIp.trim()

        if (target.isBlank() || probing) return

        probing = true
        probeResult = null

        viewModelScope.launch {
            val result = try {
                shareRepository.probeIp(target)
            } catch (_: Exception) {
                false
            }

            probing = false
            probeResult = result

            if (result) {
                manualIp = ""
            }
        }
    }

    fun consumeProbeResult() {
        probeResult = null
    }

    fun consumeOperationError() {
        operationError = null
    }

    fun cancelTransfer(transferId: String) {
        shareRepository.cancelTransfer(transferId)
    }

    fun respond(
        promptId: String,
        accept: Boolean
    ) {
        shareRepository.respond(
            promptId = promptId,
            accept = accept
        )
    }
}