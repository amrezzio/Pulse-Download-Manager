package com.pulse.downloadmanager.ui.ftp

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.FtpRepository
import com.pulse.downloadmanager.engine.FtpConnection
import com.pulse.downloadmanager.engine.FtpEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FtpViewModel @Inject constructor(
    private val ftpRepository: FtpRepository
) : ViewModel() {

    var host by mutableStateOf("")
        private set

    var port by mutableStateOf("21")
        private set

    var username by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var useFtps by mutableStateOf(false)
        private set

    var connection by mutableStateOf<FtpConnection?>(null)
        private set

    var path by mutableStateOf("/")
        private set

    var entries by mutableStateOf<List<FtpEntry>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    private var loadJob: Job? = null

    fun updateHost(value: String) {
        host = value
    }

    fun updatePort(value: String) {
        port = value.filter { it.isDigit() }
    }

    fun updateUsername(value: String) {
        username = value
    }

    fun updatePassword(value: String) {
        password = value
    }

    fun updateUseFtps(value: Boolean) {
        useFtps = value

        if (port == "21" && value) {
            port = "990"
        } else if (port == "990" && !value) {
            port = "21"
        }
    }

    fun connect() {
        val cleanHost = host.trim()

        if (cleanHost.isBlank()) {
            error = "Host is required"
            return
        }

        val resolvedPort = port.toIntOrNull()
            ?: if (useFtps) 990 else 21

        val newConnection = FtpConnection(
            host = cleanHost,
            port = resolvedPort,
            user = username.trim().ifBlank { "anonymous" },
            password = password,
            tls = useFtps
        )

        connection = newConnection
        load("/")
    }

    fun load(target: String) {
        val activeConnection = connection ?: return

        loadJob?.cancel()

        loading = true
        error = null

        loadJob = viewModelScope.launch {
            try {
                entries = ftpRepository.list(
                    connection = activeConnection,
                    path = target
                )
                path = target
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = (e.message ?: e.javaClass.simpleName)
                    .take(300)
            } finally {
                if (loadJob === currentCoroutineContext()[Job]) {
                    loading = false
                }
            }
        }
    }

    fun startDownload(remotePath: String) {
        val activeConnection = connection ?: return

        viewModelScope.launch {
            try {
                ftpRepository.startDownload(
                    connection = activeConnection,
                    remotePath = remotePath
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = (e.message ?: e.javaClass.simpleName)
                    .take(300)
            }
        }
    }

    fun startUpload(
        localUri: Uri,
        remoteDirectory: String
    ) {
        val activeConnection = connection ?: return

        viewModelScope.launch {
            try {
                val metadata = ftpRepository.readFileMetadata(localUri)
                val remotePath = joinPath(
                    remoteDirectory,
                    metadata.fileName
                )

                ftpRepository.startUpload(
                    connection = activeConnection,
                    remotePath = remotePath,
                    localUri = localUri,
                    fileName = metadata.fileName,
                    size = metadata.size
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = (e.message ?: e.javaClass.simpleName)
                    .take(300)
            }
        }
    }

    fun disconnect() {
        loadJob?.cancel()
        loadJob = null

        connection = null
        entries = emptyList()
        path = "/"
        loading = false
        error = null
    }
}