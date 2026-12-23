package com.pulse.downloadmanager.ui.downloads

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.pulse.downloadmanager.data.repository.DownloadRepository
import com.pulse.downloadmanager.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

enum class TaskFilter {
    ALL,
    ACTIVE,
    COMPLETED,
    FAILED
}

data class AddDownloadState(
    val url: String = "",
    val name: String = "",
    val connections: Int = 8,
    val showError: Boolean = false
)

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val tasks = downloadRepository.tasks

    var filter by mutableStateOf(TaskFilter.ALL)
        private set

    var addState by mutableStateOf<AddDownloadState?>(null)
        private set

    var selectedId by mutableStateOf<String?>(null)
        private set

    var deleteId by mutableStateOf<String?>(null)
        private set

    private var handledSharedEventId: String? = null

    var lastClipboardLinks by mutableStateOf("")
        private set

    fun onFilterChange(value: TaskFilter) {
        filter = value
    }

    fun openAddDialog(initialUrl: String = "") {
        addState = AddDownloadState(
            url = initialUrl,
            connections = settingsRepository.connections().coerceIn(1, 16)
        )
    }

    fun dismissAddDialog() {
        addState = null
    }

    fun updateUrl(value: String) {
        val current = addState ?: return
        val hasMultipleLinks = extractLinks(value).size > 1

        addState = current.copy(
            url = value,
            name = if (hasMultipleLinks) "" else current.name,
            showError = false
        )
    }

    fun updateName(value: String) {
        val current = addState ?: return

        if (extractLinks(current.url).size > 1) return

        addState = current.copy(name = value)
    }

    fun updateConnections(value: Int) {
        addState = addState?.copy(connections = value.coerceIn(1, 16))
    }

    fun confirmAdd(): Int {
        val current = addState ?: return 0
        val links = extractLinks(current.url)

        if (links.isEmpty()) {
            addState = current.copy(showError = true)
            return 0
        }

        links.forEach { link ->
            downloadRepository.add(
                url = link,
                fileName = if (links.size == 1) {
                    current.name.trim().ifBlank { null }
                } else {
                    null
                },
                connections = current.connections
            )
        }

        addState = null
        return links.size
    }

    fun showDetails(id: String) {
        selectedId = id
    }

    fun dismissDetails() {
        selectedId = null
    }

    fun requestDelete(id: String) {
        selectedId = null
        deleteId = id
    }

    fun dismissDelete() {
        deleteId = null
    }

    fun confirmDelete() {
        val id = deleteId ?: return
        downloadRepository.remove(id)
        deleteId = null
    }

    fun pause(id: String) {
        downloadRepository.pause(id)
    }

    fun resume(id: String) {
        downloadRepository.resume(id)
    }

    fun handleSharedText(
        eventId: String,
        text: String
    ) {
        if (eventId == handledSharedEventId) return

        val sharedLinks = extractLinks(text)
        if (sharedLinks.isEmpty()) return

        handledSharedEventId = eventId

        val current = addState

        if (current == null) {
            openAddDialog(sharedLinks.joinToString("\n"))
            return
        }

        val existingLinks = extractLinks(current.url).toSet()

        val newLinks = sharedLinks
            .distinct()
            .filterNot { it in existingLinks }

        if (newLinks.isEmpty()) return

        val separator = when {
            current.url.isEmpty() -> ""
            current.url.endsWith("\n") -> ""
            else -> "\n"
        }

        updateUrl(current.url + separator + newLinks.joinToString("\n"))
    }

    fun handleClipboardLinks(links: List<String>) {
        val key = links.joinToString("\n")
        if (key.isEmpty() || key == lastClipboardLinks) return

        val previousClip = lastClipboardLinks
        val current = addState

        if (current != null) {
            if (previousClip.isNotEmpty()) {
                val existing = extractLinks(current.url)
                updateUrl((existing + links).distinct().joinToString("\n"))
            }
        } else {
            openAddDialog(key)
        }

        lastClipboardLinks = key
    }

    fun handleClipboardText(text: String) {
        handleClipboardLinks(extractLinks(text))
    }
}