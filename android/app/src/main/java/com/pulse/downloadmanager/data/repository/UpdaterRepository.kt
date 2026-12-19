package com.pulse.downloadmanager.data.repository

import android.content.Context
import com.pulse.downloadmanager.engine.Updater
import com.pulse.downloadmanager.engine.UpdateInfo
import com.pulse.downloadmanager.engine.UpdateState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdaterRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    val state: StateFlow<UpdateState>
        get() = Updater.state

    fun currentVersion(): String {
        return Updater.currentVersion()
    }

    fun compareVersions(a: String, b: String): Int {
        return Updater.compareVersions(a, b)
    }

    suspend fun check(force: Boolean = false): UpdateInfo? {
        return Updater.check(force)
    }

    suspend fun download(): String? {
        return Updater.download(context)
    }

    fun install(): Boolean {
        return Updater.install(context)
    }

    fun openInstallPermissionSettings() {
        Updater.openInstallPermissionSettings(context)
    }
}