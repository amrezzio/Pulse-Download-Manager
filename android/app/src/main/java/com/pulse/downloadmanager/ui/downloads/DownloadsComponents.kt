package com.pulse.downloadmanager.ui.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.model.TaskItem
import com.pulse.downloadmanager.model.TaskStatus
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.components.rememberPulseGlassPalette
import com.pulse.downloadmanager.ui.utils.formatBytes

@Composable
internal fun DownloadTaskCard(
    task: TaskItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onDetails: () -> Unit,
    onOpen: () -> Unit
) {
    val unknownSize = stringResource(R.string.size_unknown)
    val sizeText = if (task.size > 0) {
        "${formatBytes(task.downloaded)} / ${formatBytes(task.size)}"
    } else {
        "${formatBytes(task.downloaded)} · $unknownSize"
    }
    val speedText = if (task.speed > 0) " · ${formatBytes(task.speed)}/s" else ""
    val palette = rememberPulseGlassPalette()
    val badgeShape = RoundedCornerShape(14.dp)
    val statusColor = when (task.status) {
        TaskStatus.DOWNLOADING, TaskStatus.PREPARING, TaskStatus.QUEUED, TaskStatus.COMPLETED ->
            MaterialTheme.colorScheme.primary
        TaskStatus.ERROR -> MaterialTheme.colorScheme.error
        TaskStatus.PAUSED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    PulseGlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onDetails,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(badgeShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                            )
                        )
                    )
                    .border(1.dp, palette.borderTop, badgeShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.List,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.fileName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${downloadStatusLabel(task.status)} · $sizeText$speedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor
                )
            }
        }
        if (task.status == TaskStatus.ERROR && !task.error.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                task.error ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(10.dp))
        val fraction = task.progressFraction
        if (fraction != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.track)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                )
            }
        } else if (task.isActive) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = palette.track
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (task.status) {
                TaskStatus.DOWNLOADING, TaskStatus.PREPARING, TaskStatus.QUEUED -> {
                    TextButton(onClick = onPause) {
                        Text(stringResource(R.string.pause))
                    }
                }
                TaskStatus.PAUSED -> {
                    TextButton(onClick = onResume) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(stringResource(R.string.resume))
                    }
                }
                TaskStatus.ERROR -> {
                    TextButton(onClick = onResume) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(stringResource(R.string.retry))
                    }
                }
                TaskStatus.COMPLETED -> {
                    TextButton(onClick = onOpen) { Text(stringResource(R.string.open_action)) }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun downloadStatusLabel(status: TaskStatus): String = when (status) {
    TaskStatus.QUEUED -> stringResource(R.string.status_queued)
    TaskStatus.PREPARING -> stringResource(R.string.status_preparing)
    TaskStatus.DOWNLOADING -> stringResource(R.string.status_downloading)
    TaskStatus.PAUSED -> stringResource(R.string.status_paused)
    TaskStatus.COMPLETED -> stringResource(R.string.status_completed)
    TaskStatus.ERROR -> stringResource(R.string.status_error)
}