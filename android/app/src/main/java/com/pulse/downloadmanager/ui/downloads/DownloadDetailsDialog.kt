package com.pulse.downloadmanager.ui.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.model.TaskItem
import com.pulse.downloadmanager.model.TaskStatus
import com.pulse.downloadmanager.ui.utils.formatBytes

@Composable
internal fun DownloadDetailsDialog(
    task: TaskItem,
    onDismiss: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val unknownSize = stringResource(R.string.size_unknown)
    val sizeText = if (task.size > 0) {
        "${formatBytes(task.downloaded)} / ${formatBytes(task.size)}"
    } else {
        "${formatBytes(task.downloaded)} · $unknownSize"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(task.fileName, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(task.url, style = MaterialTheme.typography.bodySmall)
                Text("${downloadStatusLabel(task.status)} · $sizeText")
                if (task.speed > 0) {
                    Text("${formatBytes(task.speed)}/s · ×${task.connections}")
                }
                if (task.status == TaskStatus.ERROR && !task.error.isNullOrBlank()) {
                    Text(task.error ?: "", color = MaterialTheme.colorScheme.error)
                }
                if (task.status == TaskStatus.COMPLETED && !task.filePath.isNullOrBlank()) {
                    Text(task.filePath ?: "", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Row {
                when (task.status) {
                    TaskStatus.DOWNLOADING, TaskStatus.PREPARING, TaskStatus.QUEUED -> {
                        TextButton(onClick = onPause) { Text(stringResource(R.string.pause)) }
                    }
                    TaskStatus.PAUSED -> {
                        TextButton(onClick = onResume) { Text(stringResource(R.string.resume)) }
                    }
                    TaskStatus.ERROR -> {
                        TextButton(onClick = onResume) { Text(stringResource(R.string.retry)) }
                    }
                    TaskStatus.COMPLETED -> {
                        TextButton(onClick = onOpen) { Text(stringResource(R.string.open_action)) }
                    }
                }
                TextButton(onClick = onDelete) { Text(stringResource(R.string.delete)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}