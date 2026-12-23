package com.pulse.downloadmanager.ui.ftp

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import com.pulse.downloadmanager.ui.utils.formatBytes

@Composable
fun FtpScreen(
    viewModel: FtpViewModel = hiltViewModel()
) {
    val host = viewModel.host
    val port = viewModel.port
    val user = viewModel.username
    val password = viewModel.password
    val tls = viewModel.useFtps
    val conn = viewModel.connection
    val path = viewModel.path
    val entries = viewModel.entries
    val loading = viewModel.loading
    val error = viewModel.error

    val uploadLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.startUpload(
                localUri = uri,
                remoteDirectory = path
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PulseScreenHeader(title = stringResource(R.string.ftp_title))
        PulseGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = viewModel::updateHost,
                        label = { Text(stringResource(R.string.ftp_host)) },
                        singleLine = true,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = port,
                        onValueChange = viewModel::updatePort,
                        label = { Text(stringResource(R.string.ftp_port)) },
                        singleLine = true,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        modifier = Modifier.width(96.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = user,
                        onValueChange = viewModel::updateUsername,
                        label = { Text(stringResource(R.string.ftp_username)) },
                        singleLine = true,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = viewModel::updatePassword,
                        label = { Text(stringResource(R.string.ftp_password)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = tls,
                        onCheckedChange = viewModel::updateUseFtps
                    )
                    Text(stringResource(R.string.ftp_tls))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = host.trim().isNotBlank() && !loading,
                        onClick = viewModel::connect
                    ) { Text(stringResource(R.string.ftp_connect)) }
                    if (conn != null) {
                        TextButton(onClick = viewModel::disconnect) {
                            Text(stringResource(R.string.ftp_disconnect))
                        }
                    }
                }
            }
        }
        if (!error.isNullOrBlank()) {
            Text(error ?: "", color = MaterialTheme.colorScheme.error)
        }
        val active = conn
        if (active != null) {
            Text(path, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (path != "/") {
                    TextButton(
                        onClick = { viewModel.load(parentPath(path)) }
                    ) {
                        Text("..")
                    }
                }
                TextButton(onClick = { uploadLauncher.launch(arrayOf("*/*")) }) {
                    Text(stringResource(R.string.ftp_upload_file))
                }
            }
            if (loading) {
                Text(stringResource(R.string.loading))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(entries, key = { it.name }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (entry.isDirectory) {
                                    viewModel.load(joinPath(path, entry.name))
                                } else {
                                    viewModel.startDownload(joinPath(path, entry.name))
                                }
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                entry.name,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!entry.isDirectory) {
                                Text(
                                    formatBytes(entry.size.coerceAtLeast(0L)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!entry.isDirectory) {
                            Text(stringResource(R.string.download_chapter), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}