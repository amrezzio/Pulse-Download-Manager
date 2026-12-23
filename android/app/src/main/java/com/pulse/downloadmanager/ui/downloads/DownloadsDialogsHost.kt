package com.pulse.downloadmanager.ui.downloads

import androidx.compose.runtime.Composable
import com.pulse.downloadmanager.model.TaskItem

@Composable
fun DownloadsDialogsHost(
    addState: AddDownloadState?,
    selectedTask: TaskItem?,
    deleteTask: TaskItem?,
    onUrlChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onConnectionsChange: (Int) -> Unit,
    onDismissAdd: () -> Unit,
    onConfirmAdd: () -> Unit,
    onDismissDetails: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onOpen: () -> Unit,
    onRequestDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    if (addState != null) {
        AddDownloadDialog(
            state = addState,
            onUrlChange = onUrlChange,
            onNameChange = onNameChange,
            onConnectionsChange = onConnectionsChange,
            onDismiss = onDismissAdd,
            onAdd = onConfirmAdd
        )
    }

    if (selectedTask != null) {
        DownloadDetailsDialog(
            task = selectedTask,
            onDismiss = onDismissDetails,
            onPause = onPause,
            onResume = onResume,
            onOpen = onOpen,
            onDelete = onRequestDelete
        )
    }

    if (deleteTask != null) {
        DownloadDeleteDialog(
            onDismiss = onDismissDelete,
            onConfirm = onConfirmDelete
        )
    }
}