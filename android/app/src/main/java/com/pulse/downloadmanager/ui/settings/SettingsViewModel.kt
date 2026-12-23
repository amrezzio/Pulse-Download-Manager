package com.pulse.downloadmanager.ui.settings

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.DownloadRepository
import com.pulse.downloadmanager.data.repository.SettingsRepository
import com.pulse.downloadmanager.data.repository.StorageRepository
import com.pulse.downloadmanager.data.repository.UpdaterRepository
import com.pulse.downloadmanager.data.repository.YoutubeRepository
import com.pulse.downloadmanager.engine.UpdateState
import com.pulse.downloadmanager.engine.YtDlpUpdateState
import com.pulse.downloadmanager.model.TaskItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsStorageInfo(
    val locationLabel: String,
    val hasCustomTree: Boolean,
    val availableBytes: Long?
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val downloadRepository: DownloadRepository,
    private val storageRepository: StorageRepository,
    private val updaterRepository: UpdaterRepository,
    private val youtubeRepository: YoutubeRepository
) : ViewModel() {

    companion object {
        val speedOptionsKBs = listOf(
            0,
            128,
            256,
            512,
            1024,
            2048,
            5120,
            10240,
            25600
        )
    }

    val tasks: StateFlow<List<TaskItem>>
        get() = downloadRepository.tasks

    val updateState: StateFlow<UpdateState>
        get() = updaterRepository.state

    val youtubeUpdateState: StateFlow<YtDlpUpdateState>
        get() = youtubeRepository.updateState

    val currentAppVersion: String
        get() = updaterRepository.currentVersion()

    val currentYtDlpVersion: String?
        get() = youtubeRepository.currentYtDlpVersion()

    var themePreference by mutableStateOf(settingsRepository.theme())
        private set

    var language by mutableStateOf(settingsRepository.language())
        private set

    var connections by mutableStateOf(settingsRepository.connections())
        private set

    var maxConcurrent by mutableStateOf(settingsRepository.maxConcurrent())
        private set

    var speedIndex by mutableStateOf(
        speedIndexFor(settingsRepository.speedLimitKBs())
    )
        private set

    var notifyComplete by mutableStateOf(settingsRepository.notifyOnComplete())
        private set

    var focusMode by mutableStateOf(settingsRepository.focusMode())
        private set

    var autoResume by mutableStateOf(settingsRepository.autoResume())
        private set

    var autoOrganize by mutableStateOf(settingsRepository.autoOrganize())
        private set

    var clipboardWatch by mutableStateOf(settingsRepository.clipboardWatch())
        private set

    var autoCheckUpdates by mutableStateOf(settingsRepository.autoCheckUpdates())
        private set

    var proxy by mutableStateOf(settingsRepository.proxy())
        private set

    var seedAfterComplete by mutableStateOf(
        settingsRepository.torrentSeedAfterComplete()
    )
        private set

    var seedRatioTenths by mutableStateOf(
        settingsRepository.torrentSeedRatioTenths()
    )
        private set

    var youtubeAutoCheck by mutableStateOf(
        settingsRepository.ytDlpAutoCheck()
    )
        private set

    var storageInfo by mutableStateOf(loadStorageInfo())
        private set

    fun updateTheme(value: String) {
        settingsRepository.setTheme(value)
        themePreference = value
    }

    fun updateLanguage(value: String) {
        settingsRepository.setLanguage(value)
        language = value
    }

    fun updateConnections(value: Int) {
        val normalized = value.coerceIn(1, 16)
        settingsRepository.setConnections(normalized)
        connections = normalized
    }

    fun updateMaxConcurrent(value: Int) {
        val normalized = value.coerceIn(0, 8)
        downloadRepository.setMaxConcurrent(normalized)
        maxConcurrent = normalized
    }

    fun updateSpeedIndex(index: Int) {
        val normalized = index.coerceIn(0, speedOptionsKBs.lastIndex)
        val speedKBs = speedOptionsKBs[normalized]

        downloadRepository.setSpeedLimitKBs(speedKBs)
        speedIndex = normalized
    }

    fun updateNotifyComplete(value: Boolean) {
        settingsRepository.setNotifyOnComplete(value)
        notifyComplete = value
    }

    fun updateFocusMode(value: Boolean) {
        settingsRepository.setFocusMode(value)
        focusMode = value
    }

    fun updateAutoResume(value: Boolean) {
        settingsRepository.setAutoResume(value)
        autoResume = value
    }

    fun updateAutoOrganize(value: Boolean) {
        settingsRepository.setAutoOrganize(value)
        autoOrganize = value
    }

    fun updateClipboardWatch(value: Boolean) {
        settingsRepository.setClipboardWatch(value)
        clipboardWatch = value
    }

    fun updateAutoCheckUpdates(value: Boolean) {
        settingsRepository.setAutoCheckUpdates(value)
        autoCheckUpdates = value
    }

    fun updateProxy(value: String) {
        settingsRepository.setProxy(value)
        proxy = value
    }

    fun updateSeedAfterComplete(value: Boolean) {
        settingsRepository.setTorrentSeedAfterComplete(value)
        seedAfterComplete = value
    }

    fun updateSeedRatioTenths(value: Int) {
        val normalized = value.coerceIn(0, 30)
        settingsRepository.setTorrentSeedRatioTenths(normalized)
        seedRatioTenths = normalized
    }

    fun updateYoutubeAutoCheck(value: Boolean) {
        settingsRepository.setYtDlpAutoCheck(value)
        youtubeAutoCheck = value
    }

    fun updateCustomTree(uri: Uri?) {
        storageRepository.updateCustomTree(uri)
        refreshStorageInfo()
    }

    fun refreshStorageInfo() {
        storageInfo = loadStorageInfo()
    }

    fun checkYtDlpUpdate() {
        viewModelScope.launch {
            youtubeRepository.checkYtDlpUpdate()
        }
    }

    fun updateYtDlp() {
        youtubeRepository.updateYtDlp()
    }

    fun checkForAppUpdates() {
        viewModelScope.launch {
            updaterRepository.check(force = true)
        }
    }

    fun downloadAppUpdate() {
        viewModelScope.launch {
            updaterRepository.download()
        }
    }

    fun installAppUpdate(): Boolean {
        return updaterRepository.install()
    }

    fun openInstallPermissionSettings() {
        updaterRepository.openInstallPermissionSettings()
    }

    private fun loadStorageInfo(): SettingsStorageInfo {
        val availableBytes = try {
            storageRepository.availableBytes()
        } catch (_: Exception) {
            null
        }

        return SettingsStorageInfo(
            locationLabel = storageRepository.locationLabel(),
            hasCustomTree = storageRepository.hasCustomTree(),
            availableBytes = availableBytes
        )
    }

    private fun speedIndexFor(value: Int): Int {
        return speedOptionsKBs
            .indexOf(value)
            .takeIf { it >= 0 }
            ?: 0
    }
}