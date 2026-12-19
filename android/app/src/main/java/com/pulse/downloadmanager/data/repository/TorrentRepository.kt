package com.pulse.downloadmanager.data.repository

import com.pulse.downloadmanager.engine.PendingSelection
import com.pulse.downloadmanager.engine.TorrentEngine
import com.pulse.downloadmanager.engine.TorrentUi
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TorrentRepository @Inject constructor() {

    val torrents: StateFlow<List<TorrentUi>>
        get() = TorrentEngine.torrents

    val busy: StateFlow<Boolean>
        get() = TorrentEngine.busy

    val error: StateFlow<String?>
        get() = TorrentEngine.error

    val pending: StateFlow<PendingSelection?>
        get() = TorrentEngine.pending

    fun ensureStarted() {
        TorrentEngine.ensureStarted()
    }

    fun addMagnet(magnet: String) {
        TorrentEngine.addMagnet(magnet)
    }

    fun addTorrentBytes(bytes: ByteArray) {
        TorrentEngine.addTorrentBytes(bytes)
    }

    fun prepareMagnet(magnet: String) {
        TorrentEngine.prepareMagnet(magnet)
    }

    fun prepareTorrentBytes(bytes: ByteArray) {
        TorrentEngine.prepareTorrentBytes(bytes)
    }

    fun confirmPending(selected: Set<Int>) {
        TorrentEngine.confirmPending(selected)
    }

    fun cancelPending() {
        TorrentEngine.cancelPending()
    }

    fun pause(hash: String) {
        TorrentEngine.pause(hash)
    }

    fun resume(hash: String) {
        TorrentEngine.resume(hash)
    }

    fun remove(hash: String) {
        TorrentEngine.remove(hash)
    }
}