package com.pulse.downloadmanager.data.repository

import android.net.Uri
import com.pulse.downloadmanager.engine.FtpConnection
import com.pulse.downloadmanager.engine.FtpEngine
import com.pulse.downloadmanager.engine.FtpEntry
import com.pulse.downloadmanager.model.TaskItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FtpRepository @Inject constructor() {

    suspend fun list(
        connection: FtpConnection,
        path: String
    ): List<FtpEntry> {
        return FtpEngine.list(connection, path)
    }

    fun startDownload(
        connection: FtpConnection,
        remotePath: String
    ): TaskItem {
        return FtpEngine.startDownload(connection, remotePath)
    }

    fun startUpload(
        connection: FtpConnection,
        remotePath: String,
        localUri: Uri,
        fileName: String,
        size: Long
    ): TaskItem {
        return FtpEngine.startUpload(
            conn = connection,
            remotePath = remotePath,
            localUri = localUri,
            fileName = fileName,
            size = size
        )
    }
}