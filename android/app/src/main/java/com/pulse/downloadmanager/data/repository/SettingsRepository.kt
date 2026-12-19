package com.pulse.downloadmanager.data.repository

import android.content.Context
import com.pulse.downloadmanager.ui.Prefs
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun language(): String = Prefs.language(context)
    fun setLanguage(value: String) = Prefs.setLanguage(context, value)

    fun theme(): String = Prefs.theme(context)
    fun setTheme(value: String) = Prefs.setTheme(context, value)

    fun connections(): Int = Prefs.connections(context)
    fun setConnections(value: Int) = Prefs.setConnections(context, value)

    fun maxConcurrent(): Int = Prefs.maxConcurrent(context)

    fun speedLimitKBs(): Int = Prefs.speedLimitKBs(context)

    fun proxy(): String = Prefs.proxy(context)
    fun setProxy(value: String) = Prefs.setProxy(context, value)

    fun notifyOnComplete(): Boolean = Prefs.notifyOnComplete(context)
    fun setNotifyOnComplete(value: Boolean) =
        Prefs.setNotifyOnComplete(context, value)

    fun focusMode(): Boolean = Prefs.focusMode(context)
    fun setFocusMode(value: Boolean) = Prefs.setFocusMode(context, value)

    fun autoResume(): Boolean = Prefs.autoResume(context)
    fun setAutoResume(value: Boolean) = Prefs.setAutoResume(context, value)

    fun autoOrganize(): Boolean = Prefs.autoOrganize(context)
    fun setAutoOrganize(value: Boolean) = Prefs.setAutoOrganize(context, value)

    fun clipboardWatch(): Boolean = Prefs.clipboardWatch(context)
    fun setClipboardWatch(value: Boolean) =
        Prefs.setClipboardWatch(context, value)

    fun autoCheckUpdates(): Boolean = Prefs.autoCheckUpdates(context)
    fun setAutoCheckUpdates(value: Boolean) =
        Prefs.setAutoCheckUpdates(context, value)

    fun lastUpdateCheck(): Long = Prefs.lastUpdateCheck(context)
    fun setLastUpdateCheck(value: Long) =
        Prefs.setLastUpdateCheck(context, value)

    fun torrentSeedAfterComplete(): Boolean =
        Prefs.torrentSeedAfterComplete(context)

    fun setTorrentSeedAfterComplete(value: Boolean) =
        Prefs.setTorrentSeedAfterComplete(context, value)

    fun torrentSeedRatioTenths(): Int =
        Prefs.torrentSeedRatioTenths(context)

    fun setTorrentSeedRatioTenths(value: Int) =
        Prefs.setTorrentSeedRatioTenths(context, value)

    fun ytDlpAutoCheck(): Boolean = Prefs.ytDlpAutoCheck(context)
    fun setYtDlpAutoCheck(value: Boolean) =
        Prefs.setYtDlpAutoCheck(context, value)

    fun supportPromptSeen(): Boolean = Prefs.supportPromptSeen(context)
    fun setSupportPromptSeen(value: Boolean) =
        Prefs.setSupportPromptSeen(context, value)
}