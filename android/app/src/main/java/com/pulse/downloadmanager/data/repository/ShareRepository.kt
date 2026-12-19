package com.pulse.downloadmanager.data.repository

import android.content.Context
import android.net.Uri
import com.pulse.downloadmanager.engine.PulseShare
import com.pulse.downloadmanager.engine.ShareUiState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShareRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    val state: StateFlow<ShareUiState>
        get() = PulseShare.state

    fun start() {
        PulseShare.start(context)
    }

    fun discoverNow() {
        PulseShare.discoverNow()
    }

    suspend fun probeIp(ipRaw: String): Boolean {
        return PulseShare.probeIp(ipRaw)
    }

    fun currentAlias(): String {
        return PulseShare.currentAlias()
    }

    fun setAlias(alias: String) {
        PulseShare.setAlias(alias)
    }

    fun displayName(uri: Uri): String {
        return PulseShare.displayName(context, uri)
    }

    fun uriSize(uri: Uri): Long {
        return PulseShare.uriSize(context, uri)
    }

    suspend fun sendFiles(
        deviceId: String,
        uris: List<Uri>
    ) {
        PulseShare.sendFiles(deviceId, uris)
    }

    fun cancelTransfer(transferId: String) {
        PulseShare.cancelTransfer(transferId)
    }

    fun respond(
        promptId: String,
        accept: Boolean
    ): Boolean {
        return PulseShare.respond(promptId, accept)
    }
}