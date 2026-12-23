package com.pulse.downloadmanager.ui.share

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.engine.ShareTransfer
import com.pulse.downloadmanager.ui.components.PulseGlassCard

private fun shareStatusLabel(status: String, direction: String): String = status

@Composable
internal fun shareStatusText(status: String, direction: String): String {
    return when (status) {
        "preparing" -> stringResource(R.string.share_preparing)
        "waiting" -> stringResource(R.string.share_waiting)
        "transferring" -> stringResource(
            if (direction == "send") R.string.share_sending else R.string.share_receiving
        )
        "completed" -> stringResource(R.string.share_completed)
        "failed" -> stringResource(R.string.share_failed)
        "rejected" -> stringResource(R.string.share_rejected)
        "canceled" -> stringResource(R.string.share_canceled)
        else -> shareStatusLabel(status, direction)
    }
}

@Composable
internal fun ShareTransferRow(
    transfer: ShareTransfer,
    onCancel: () -> Unit,
    onOpen: (() -> Unit)?
) {
    PulseGlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        onClick = onOpen,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                transfer.fileNames.joinToString(", "),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${formatShareBytes(transfer.doneBytes)} / ${formatShareBytes(transfer.totalSize)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { transfer.progress },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${transfer.peerAlias} · ${shareStatusText(transfer.status, transfer.direction)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.share_cancel))
            }
        }
    }
}

/** Global prompt shown on every tab while a peer waits to send files. */
@Composable
fun ShareIncomingDialog(
    viewModel: ShareViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val incoming = state.incoming ?: return
    AlertDialog(
        onDismissRequest = {
            viewModel.respond(
                promptId = incoming.promptId,
                accept = false
            )
        },
        title = { Text(stringResource(R.string.share_incoming_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.share_incoming_from, incoming.fromAlias)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    incoming.files.forEach { file ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                file.fileName,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                formatShareBytes(file.size),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    "${stringResource(R.string.share_total)}: ${formatShareBytes(incoming.totalSize)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    viewModel.respond(
                        promptId = incoming.promptId,
                        accept = true
                    )
                }
            ) {
                Text(stringResource(R.string.share_accept))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    viewModel.respond(
                        promptId = incoming.promptId,
                        accept = false
                    )
                }
            ) {
                Text(stringResource(R.string.share_reject))
            }
        }
    )
}