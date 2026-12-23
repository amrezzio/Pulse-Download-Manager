package com.pulse.downloadmanager.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.SettingsRepository
import com.pulse.downloadmanager.data.repository.ShareRepository
import com.pulse.downloadmanager.data.repository.UpdaterRepository
import com.pulse.downloadmanager.engine.UpdateState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PulseRootViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val updaterRepository: UpdaterRepository,
    private val shareRepository: ShareRepository
) : ViewModel() {

    val updateState: StateFlow<UpdateState>
        get() = updaterRepository.state

    var updateDismissed by mutableStateOf(false)
        private set

    var supportPromptVisible by mutableStateOf(false)
        private set

    private var startupChecksStarted = false

    fun startStartupChecks() {
        if (startupChecksStarted) return

        startupChecksStarted = true

        shareRepository.start()

        viewModelScope.launch {
            checkAutomaticUpdate()
        }

        viewModelScope.launch {
            delay(2600L)

            if (!settingsRepository.supportPromptSeen()) {
                settingsRepository.setSupportPromptSeen(true)
                supportPromptVisible = true
            }
        }
    }

    private suspend fun checkAutomaticUpdate() {
        if (!settingsRepository.autoCheckUpdates()) return

        val now = System.currentTimeMillis()
        val lastCheck = settingsRepository.lastUpdateCheck()
        val oneDayMillis = 24L * 60L * 60L * 1000L

        if (now - lastCheck <= oneDayMillis) return

        settingsRepository.setLastUpdateCheck(now)
        updaterRepository.check()
    }

    fun dismissUpdateDialog() {
        updateDismissed = true
    }

    fun dismissSupportPrompt() {
        supportPromptVisible = false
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

    fun shouldWatchClipboard(): Boolean {
        return settingsRepository.clipboardWatch()
    }
}