package com.pulse.downloadmanager.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.pulse.downloadmanager.engine.FtpConnection
import com.pulse.downloadmanager.engine.FtpEngine
import com.pulse.downloadmanager.engine.FtpEntry
import com.pulse.downloadmanager.model.TaskItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class LocalFileMetadata(
    val fileName: String,
    val size: Long
)

@Singleton
class FtpRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun list(
        connection: FtpConnection,
        path: String
    ): List<FtpEntry> {
        return FtpEngine.list(connection, path)
    }

    suspend fun startDownload(
        connection: FtpConnection,
        remotePath: String
    ): TaskItem = withContext(Dispatchers.IO) {
        FtpEngine.startDownload(
            conn = connection,
            remotePath = remotePath
        )
    }

    suspend fun startUpload(
        connection: FtpConnection,
        remotePath: String,
        localUri: Uri,
        fileName: String,
        size: Long
    ): TaskItem = withContext(Dispatchers.IO) {
        FtpEngine.startUpload(
            conn = connection,
            remotePath = remotePath,
            localUri = localUri,
            fileName = fileName,
            size = size
        )
    }

    suspend fun readFileMetadata(
        uri: Uri
    ): LocalFileMetadata = withContext(Dispatchers.IO) {
        var fileName = "upload.bin"
        var size = -1L

        try {
            context.contentResolver.query(
                uri,
                arrayOf(
                    OpenableColumns.DISPLAY_NAME,
                    OpenableColumns.SIZE
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                    )
                    val sizeIndex = cursor.getColumnIndex(
                        OpenableColumns.SIZE
                    )

                    if (nameIndex >= 0) {
                        fileName = cursor.getString(nameIndex)
                            ?.takeIf { it.isNotBlank() }
                            ?: fileName
                    }

                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }
        } catch (_: Exception) {
            // Keep safe defaults when a provider does not expose metadata.
        }

        LocalFileMetadata(
            fileName = fileName,
            size = size
        )
    }
}