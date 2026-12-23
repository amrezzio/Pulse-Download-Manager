package com.pulse.downloadmanager.ui.settings.about

import androidx.lifecycle.ViewModel
import com.pulse.downloadmanager.data.repository.UpdaterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AboutViewModel @Inject constructor(
    private val updaterRepository: UpdaterRepository
) : ViewModel() {

    val currentVersion: String
        get() = updaterRepository.currentVersion()
}