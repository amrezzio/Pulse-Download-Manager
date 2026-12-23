package com.pulse.downloadmanager.ui.share

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.components.PulseScreenHeader

@Composable
fun ShareScreen(
    viewModel: ShareViewModel
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pending = viewModel.pendingFiles
    val aliasDraft = viewModel.aliasDraft
    val manualIp = viewModel.manualIp
    val probing = viewModel.probing

    val pickFiles = stringResource(R.string.share_pick_first)
    val deviceFound = stringResource(R.string.share_device_found)
    val deviceNotFound = stringResource(R.string.share_device_not_found)
    val openFailed = stringResource(R.string.share_open_failed)

    LaunchedEffect(viewModel.probeResult) {
        val result = viewModel.probeResult ?: return@LaunchedEffect

        Toast.makeText(
            context,
            if (result) deviceFound else deviceNotFound,
            Toast.LENGTH_SHORT
        ).show()

        viewModel.consumeProbeResult()
    }

    LaunchedEffect(viewModel.operationError) {
        val message = viewModel.operationError
            ?: return@LaunchedEffect

        Toast.makeText(
            context,
            message.ifBlank { openFailed },
            Toast.LENGTH_LONG
        ).show()

        viewModel.consumeOperationError()
    }

    DisposableEffect(viewModel) {
        viewModel.startDiscovery()

        onDispose {
            viewModel.stopDiscovery()
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }

            viewModel.addFiles(uris)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PulseScreenHeader(
            title = stringResource(R.string.nav_share),
            subtitle = stringResource(R.string.share_subtitle)
        )

        PulseGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.share_this_device),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            if (!state.running && !state.error.isNullOrBlank()) {
                Text(
                    state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else {
                Text(
                    stringResource(R.string.share_listening),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (state.ips.isNotEmpty()) {
                    Text(
                        state.ips.joinToString("  ·  "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = aliasDraft,
                    onValueChange = viewModel::updateAliasDraft,
                    label = { Text(stringResource(R.string.share_device_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = viewModel::saveAlias,
                    shape = RoundedCornerShape(16.dp)
                ) { Text(stringResource(R.string.share_save)) }
            }
            if (state.fingerprint.isNotBlank()) {
                Text(
                    "ID: ${state.fingerprint.take(8)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        PulseGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.share_files_to_send),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (pending.isNotEmpty()) {
                    TextButton(onClick = viewModel::clearPendingFiles) {
                        Text(stringResource(R.string.share_clear))
                    }
                }
            }
            Button(
                onClick = { fileLauncher.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text(stringResource(R.string.share_choose_files)) }
            if (pending.isEmpty()) {
                Text(
                    stringResource(R.string.share_send_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                val total = pending.sumOf { it.size }
                Text(
                    "${pending.size} · ${formatShareBytes(total)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
                pending.forEach { file ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            file.name,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            formatShareBytes(file.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                viewModel.removePendingFile(file.uri)
                            }
                        ) { Text(stringResource(R.string.share_remove)) }
                    }
                }
            }
        }

        PulseGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.share_nearby),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = viewModel::discoverNow) {
                    Text(stringResource(R.string.share_refresh))
                }
            }
            if (state.devices.isEmpty()) {
                Text(
                    stringResource(R.string.share_no_devices),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    stringResource(R.string.share_no_devices_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                state.devices.forEach { device ->
                    PulseGlassCard(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        onClick = {
                            if (pending.isEmpty()) {
                                Toast.makeText(context, pickFiles, Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.sendFiles(device)
                            }
                        },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    device.alias.trim().firstOrNull()?.uppercase() ?: "?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(
                                modifier = Modifier.padding(start = 12.dp).weight(1f)
                            ) {
                                Text(
                                    device.alias,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    listOfNotNull(device.deviceModel, device.ip).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = manualIp,
                    onValueChange = viewModel::updateManualIp,
                    label = { Text(stringResource(R.string.share_manual_ip)) },
                    placeholder = { Text("192.168.1.20") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = manualIp.isNotBlank() && !probing,
                    onClick = viewModel::probeManualIp,
                    shape = RoundedCornerShape(16.dp)
                ) { Text(stringResource(R.string.share_add)) }
            }
        }

        Text(
            stringResource(R.string.share_transfers),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (state.transfers.isEmpty()) {
            Text(
                stringResource(R.string.share_no_transfers),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            state.transfers.forEach { transfer ->
                ShareTransferRow(
                    transfer = transfer,
                    onCancel = {
                        viewModel.cancelTransfer(transfer.id)
                    },
                    onOpen = null
                )
            }
        }

        Text(
            stringResource(R.string.share_history),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (state.history.isEmpty()) {
            Text(
                stringResource(R.string.share_no_history),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            state.history.forEach { item ->
                PulseGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    onClick = item.localPath?.let { path ->
                        {
                            openPublishedFile(context, path, openFailed)
                        }
                    },
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.fileNames.joinToString(", "),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${item.peerAlias} · ${formatShareBytes(item.totalSize)} · " +
                                    shareStatusText(item.status, item.direction),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!item.error.isNullOrBlank()) {
                                Text(
                                    item.error ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (item.localPath != null) {
                            Text(
                                stringResource(R.string.share_open),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}