package com.pulse.downloadmanager.ui.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pulse.downloadmanager.R

@Composable
internal fun AddDownloadDialog(
    state: AddDownloadState,
    onUrlChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onConnectionsChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onAdd: () -> Unit
) {
    val links = extractLinks(state.url)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.url,
                    onValueChange = onUrlChange,
                    label = { Text(stringResource(R.string.url_label)) },
                    placeholder = { Text(stringResource(R.string.url_hint)) },
                    maxLines = 4,
                    isError = state.showError,
                    modifier = Modifier.fillMaxWidth()
                )

                if (links.size > 1) {
                    Text(
                        stringResource(R.string.links_detected, links.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (state.showError) {
                    Text(
                        stringResource(R.string.invalid_url),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChange,
                    enabled = links.size <= 1,
                    label = {
                        Text(stringResource(R.string.file_name_label))
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text(
                        "${stringResource(R.string.connections_label)}: ${state.connections}"
                    )
                    Slider(
                        value = state.connections.toFloat(),
                        onValueChange = {
                            onConnectionsChange(it.toInt())
                        },
                        valueRange = 1f..16f,
                        steps = 14
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAdd) {
                Text(stringResource(R.string.add_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}