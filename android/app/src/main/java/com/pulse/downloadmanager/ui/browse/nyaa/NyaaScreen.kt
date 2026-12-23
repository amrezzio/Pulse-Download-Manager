package com.pulse.downloadmanager.ui.browse.nyaa

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.browse.PaneHeader
import com.pulse.downloadmanager.ui.browse.SearchRow

@Composable
fun NyaaScreen(
    onBack: () -> Unit,
    viewModel: NyaaViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadInitialFeed()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                NyaaEvent.TorrentAdded -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.add_to_torrents),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is NyaaEvent.OperationFailed -> {
                    Toast.makeText(
                        context,
                        event.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PaneHeader(
            title = stringResource(R.string.nyaa_title),
            onBack = onBack
        )

        SearchRow(
            value = state.query,
            onValueChange = viewModel::onQueryChanged,
            hint = stringResource(R.string.nyaa_search_hint),
            onSearch = viewModel::search
        )

        if (state.loading) {
            Text(stringResource(R.string.loading))
        }

        state.error?.let { errorMessage ->
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = state.items,
                key = { item ->
                    item.id + item.title
                }
            ) { item ->
                PulseGlassCard(
                    onClick = {
                        viewModel.selectItem(item)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = listOfNotNull(
                                item.category.takeIf { it.isNotBlank() },
                                item.size.takeIf { it.isNotBlank() },
                                "S ${item.seeders} · P ${item.leechers}"
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    val selectedItem = state.selectedItem

    if (selectedItem != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissSelectedItem,
            title = {
                Text(
                    text = selectedItem.title,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = listOfNotNull(
                            selectedItem.category.takeIf { it.isNotBlank() },
                            selectedItem.size.takeIf { it.isNotBlank() },
                            "S ${selectedItem.seeders} · " +
                                    "P ${selectedItem.leechers} · " +
                                    "D ${selectedItem.downloads}"
                        ).joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (selectedItem.publishedAt.isNotBlank()) {
                        Text(
                            text = selectedItem.publishedAt,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (state.addingToTorrents) {
                        Text(
                            text = stringResource(R.string.loading),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                Row {
                    TextButton(
                        enabled = !state.addingToTorrents,
                        onClick = {
                            viewModel.addToTorrents(selectedItem)
                        }
                    ) {
                        Text(stringResource(R.string.add_to_torrents))
                    }

                    TextButton(
                        enabled = !state.addingToTorrents,
                        onClick = {
                            clipboard.setText(
                                AnnotatedString(selectedItem.torrentUrl)
                            )

                            Toast.makeText(
                                context,
                                context.getString(R.string.magnet_copied),
                                Toast.LENGTH_SHORT
                            ).show()

                            viewModel.dismissSelectedItem()
                        }
                    ) {
                        Text(stringResource(R.string.copy_magnet))
                    }
                }
            },
            dismissButton = {
                Row {
                    if (selectedItem.viewUrl.isNotBlank()) {
                        TextButton(
                            enabled = !state.addingToTorrents,
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(selectedItem.viewUrl)
                                        )
                                    )
                                } catch (_: Exception) {
                                }

                                viewModel.dismissSelectedItem()
                            }
                        ) {
                            Text(stringResource(R.string.open_link))
                        }
                    }

                    TextButton(
                        enabled = !state.addingToTorrents,
                        onClick = viewModel::dismissSelectedItem
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            }
        )
    }
}