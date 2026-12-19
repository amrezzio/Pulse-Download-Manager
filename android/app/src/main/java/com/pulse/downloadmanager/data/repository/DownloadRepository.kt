package com.pulse.downloadmanager.data.repository

import com.pulse.downloadmanager.engine.DownloadEngine
import com.pulse.downloadmanager.model.TaskItem
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRepository @Inject constructor() {

    val tasks: StateFlow<List<TaskItem>>
        get() = DownloadEngine.tasks

    val maxConcurrent: Int
        get() = DownloadEngine.maxConcurrent

    val speedLimitBytesPerSec: Long
        get() = DownloadEngine.speedLimitBytesPerSec

    fun add(
        url: String,
        fileName: String?,
        connections: Int,
        subFolder: String = ""
    ): TaskItem {
        return DownloadEngine.add(
            url = url,
            fileName = fileName,
            connections = connections,
            subFolder = subFolder
        )
    }

    fun pause(id: String) {
        DownloadEngine.pause(id)
    }

    fun resume(id: String) {
        DownloadEngine.resume(id)
    }

    fun remove(id: String) {
        DownloadEngine.remove(id)
    }

    fun setMaxConcurrent(value: Int) {
        DownloadEngine.setMaxConcurrent(value)
    }

    fun setSpeedLimitKBs(value: Int) {
        DownloadEngine.setSpeedLimitKBs(value)
    }
}