package com.pulse.downloadmanager.ui.torrents

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.pulse.downloadmanager.ui.utils.formatBytes

@Composable
fun TorrentScreen(
    viewModel: TorrentViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val magnet = viewModel.magnet
    val torrents by viewModel.torrents.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val pending by viewModel.pending.collectAsStateWithLifecycle()

    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val bytes = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.readBytes()
                    }
                    if (bytes != null) {
                        viewModel.prepareTorrentBytes(bytes)
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, e.message ?: "Torrent read failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PulseScreenHeader(title = stringResource(R.string.torrent_title))
        PulseGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = magnet,
                    onValueChange = viewModel::updateMagnet,
                    label = { Text(stringResource(R.string.torrent_magnet_hint)) },
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = magnet.trim().startsWith("magnet:?"),
                    onClick = viewModel::prepareMagnet
                ) { Text(stringResource(R.string.torrent_add_magnet)) }
            }
            TextButton(onClick = { fileLauncher.launch(arrayOf("*/*")) }) {
                Text(stringResource(R.string.torrent_add_file))
            }
        }
        if (busy) {
            Text(stringResource(R.string.torrent_fetching))
        }
        if (!error.isNullOrBlank()) {
            Text(error ?: "", color = MaterialTheme.colorScheme.error)
        }
        if (torrents.isEmpty() && !busy) {
            Text(stringResource(R.string.nothing_found), style = MaterialTheme.typography.bodyMedium)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(torrents, key = { it.hash }) { torrent ->
                PulseGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            torrent.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (torrent.stateName == "fetching") {
                            Text(stringResource(R.string.torrent_fetching), style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        } else {
                            Text(
                                "${formatBytes(torrent.totalDone)} / ${formatBytes(torrent.totalWanted)} · " +
                                        "${formatBytes(torrent.downloadRate.toLong())}/s · " +
                                        stringResource(
                                            R.string.torrent_seeds_peers,
                                            torrent.seeds,
                                            torrent.peers
                                        ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { torrent.progress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!torrent.finished && torrent.stateName != "fetching") {
                                if (torrent.paused) {
                                    TextButton(onClick = { viewModel.resume(torrent.hash) }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                        Text(stringResource(R.string.resume))
                                    }
                                } else {
                                    TextButton(onClick = { viewModel.pause(torrent.hash) }) {
                                        Text(stringResource(R.string.pause))
                                    }
                                }
                            }
                            IconButton(onClick = { viewModel.remove(torrent.hash) }) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        }
    }

    val current = pending

    if (current != null) {
        val selected = viewModel.selectedFilesFor(current)
        AlertDialog(
            onDismissRequest = viewModel::cancelPending,
            title = { Text(stringResource(R.string.torrent_select_files)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(current.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        itemsIndexed(current.files, key = { index, _ -> "$index" }) { index, file ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = index in selected,
                                    onCheckedChange = { checked ->
                                        viewModel.setFileSelected(index, checked)
                                    }
                                )
                                Column {
                                    Text(file.path, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        formatBytes(file.size.coerceAtLeast(0L)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmPending) {
                    Text(stringResource(R.string.add_action))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelPending) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}