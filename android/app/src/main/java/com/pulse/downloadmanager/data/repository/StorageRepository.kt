package com.pulse.downloadmanager.data.repository

import android.content.Context
import android.net.Uri
import android.os.StatFs
import com.pulse.downloadmanager.engine.Storage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun locationLabel(): String {
        return Storage.locationLabel(context)
    }

    fun hasCustomTree(): Boolean {
        return Storage.hasCustomTree(context)
    }

    fun updateCustomTree(uri: Uri?) {
        Storage.setCustomTree(context, uri)
    }

    fun availableBytes(): Long {
        val stagingDirectory = Storage.stagingDir(context)

        return StatFs(stagingDirectory.absolutePath).availableBytes
    }
}