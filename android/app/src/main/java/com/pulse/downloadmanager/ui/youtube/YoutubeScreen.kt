package com.pulse.downloadmanager.ui.youtube

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import com.pulse.downloadmanager.ui.utils.openExternalFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun YoutubeScreen(
    viewModel: YoutubeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is YoutubeEvent.CookiesImported -> {
                    Toast.makeText(
                        context,
                        context.getString(
                            R.string.cookies_saved_count,
                            event.count
                        ),
                        Toast.LENGTH_LONG
                    ).show()
                }

                is YoutubeEvent.OperationFailed -> {
                    Toast.makeText(
                        context,
                        event.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val url = viewModel.url
    val info = viewModel.info
    val infoLoading = viewModel.infoLoading
    val infoError = viewModel.infoError

    val entries = viewModel.entries
    val selectedIds = viewModel.selectedIds
    val selectedSelector = viewModel.selectedSelector
    val selectedAudioOnly = viewModel.selectedAudioOnly

    val ready by viewModel.ready.collectAsStateWithLifecycle()
    val initError by viewModel.initError.collectAsStateWithLifecycle()
    val yt by viewModel.state.collectAsStateWithLifecycle()
    val ytUpdate by viewModel.updateState.collectAsStateWithLifecycle()
    val hasCookies = viewModel.hasCookies
    val unavailableHint = stringResource(R.string.youtube_unavailable_hint)
    val loginLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        viewModel.refreshCookies()
    }
    val cookiesImportLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    try {
                        val bytes = withContext(Dispatchers.IO) {
                            context.contentResolver
                                .openInputStream(uri)
                                ?.use { it.readBytes() }
                        }

                        if (bytes != null) {
                            viewModel.importCookies(bytes)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            e.message ?: "Import failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PulseScreenHeader(title = stringResource(R.string.nav_video))
        PulseGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = viewModel::updateUrl,
                label = { Text(stringResource(R.string.url_label)) },
                placeholder = { Text(stringResource(R.string.url_hint)) },
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = {
                    loginLauncher.launch(
                        Intent(context, YoutubeLoginActivity::class.java)
                    )
                }) { Text(stringResource(R.string.youtube_sign_in)) }
                TextButton(onClick = {
                    cookiesImportLauncher.launch(arrayOf("text/plain", "text/*", "*/*"))
                }) { Text(stringResource(R.string.youtube_import_cookies)) }
                if (hasCookies) {
                    TextButton(
                        onClick = viewModel::clearCookies
                    ) {
                        Text(stringResource(R.string.youtube_clear_cookies))
                    }
                }
            }
            if (hasCookies) {
                Text(stringResource(R.string.youtube_cookies_on), style = MaterialTheme.typography.bodySmall)
            }
        }
        if (!ready) {
            Text(stringResource(R.string.youtube_preparing), style = MaterialTheme.typography.bodyMedium)
            if (!initError.isNullOrBlank()) {
                Text(initError ?: "", color = MaterialTheme.colorScheme.error)
            }
        }
        if (ytUpdate.updateAvailable) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.ytdlp_update_available, ytUpdate.latestVersion ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    enabled = !ytUpdate.updating,
                    onClick = viewModel::updateYtDlp
                ) { Text(stringResource(R.string.ytdlp_update_now)) }
            }
        }
        if (ytUpdate.updating) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(stringResource(R.string.ytdlp_updating), style = MaterialTheme.typography.bodySmall)
        } else if (!ytUpdate.message.isNullOrBlank() && ready) {
            Text(
                ytUpdate.message ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = ready && !infoLoading && url.trim().isNotBlank(),
                onClick = viewModel::loadInfo
            ) {
                Text(stringResource(R.string.youtube_get_info))
            }
        }
        if (infoLoading) {
            Text(stringResource(R.string.loading))
        }
        if (!infoError.isNullOrBlank()) {
            Text(infoError ?: "", color = MaterialTheme.colorScheme.error)
            val msg = infoError ?: ""
            if (msg.contains("unavailable", ignoreCase = true) ||
                msg.contains("Sign in to confirm", ignoreCase = true)
            ) {
                Text(
                    unavailableHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        val current = info
        if (current != null) {
            PulseGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val thumb = current.thumbnail
                    if (!thumb.isNullOrBlank()) {
                        AsyncImage(
                            model = thumb,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(180.dp)
                        )
                    }
                    Text(current.title ?: "", style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(
                            current.uploader,
                            if (current.duration > 0) "${current.duration}s" else null
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        val currentInfo = info
        if (currentInfo != null) {
            val options = ytFormatOptions(currentInfo)
            if (options.isNotEmpty()) {
                Text(stringResource(R.string.youtube_quality), style = MaterialTheme.typography.titleSmall)
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp).verticalScroll(rememberScrollState())
                ) {
                    options.forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedSelector == option.selector && selectedAudioOnly == option.audioOnly,
                                onClick = {
                                    viewModel.selectFormat(
                                        selector = option.selector,
                                        audioOnly = option.audioOnly
                                    )
                                }
                            )
                            Text(option.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        if (entries.isNotEmpty()) {
            Text(
                stringResource(R.string.youtube_playlist_count, entries.size),
                style = MaterialTheme.typography.titleSmall
            )
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).verticalScroll(rememberScrollState())
            ) {
                entries.forEach { entry ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = entry.id in selectedIds,
                            onCheckedChange = { checked ->
                                viewModel.setEntrySelected(
                                    id = entry.id,
                                    checked = checked
                                )
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (entry.durationSec > 0) {
                                Text(
                                    "${entry.durationSec}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            // A playlist has no single format list; offer the same quality
            // choices through fixed selectors.
            Text(stringResource(R.string.youtube_quality), style = MaterialTheme.typography.titleSmall)
            fun fixedQuality(height: Int): String =
                "bestvideo[height<=$height][ext=mp4]+bestaudio[ext=m4a]/" +
                        "bestvideo[height<=$height]+bestaudio/best[height<=$height]"
            val playlistOptions = listOf(
                YtFormatOption("1080p mp4", fixedQuality(1080), false),
                YtFormatOption("720p mp4", fixedQuality(720), false),
                YtFormatOption("480p mp4", fixedQuality(480), false),
                YtFormatOption("360p mp4", fixedQuality(360), false),
                YtFormatOption(stringResource(R.string.youtube_download_audio), "bestaudio/best", true)
            )
            playlistOptions.forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedSelector == option.selector,
                        onClick = {
                            viewModel.selectFormat(
                                selector = option.selector,
                                audioOnly = option.audioOnly
                            )
                        }
                    )
                    Text(option.label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (ready) {
            if (entries.isNotEmpty()) {
                Button(
                    enabled = !yt.running &&
                            selectedIds.isNotEmpty() &&
                            selectedSelector != null,
                    onClick = viewModel::downloadSelected,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.youtube_download_playlist, selectedIds.size))
                }
            } else {
                Button(
                    enabled = !yt.running &&
                            url.trim().isNotBlank() &&
                            selectedSelector != null,
                    onClick = viewModel::downloadSelected,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.youtube_download_selected))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !yt.running && url.trim().isNotBlank(),
                    onClick = { viewModel.downloadVideo(audioOnly = false) }
                ) { Text(stringResource(R.string.youtube_download_video)) }
                Button(
                    enabled = !yt.running && url.trim().isNotBlank(),
                    onClick = { viewModel.downloadVideo(audioOnly = true) }
                ) { Text(stringResource(R.string.youtube_download_audio)) }
            }
        } else {
            Text(stringResource(R.string.youtube_not_ready))
        }
        if (yt.running) {
            LinearProgressIndicator(
                progress = { yt.progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Text("${(yt.progress * 100).toInt()}%")
            if (yt.itemTotal > 0) {
                Text("${yt.itemIndex}/${yt.itemTotal}", style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = viewModel::cancelDownload) {
                Text(stringResource(R.string.youtube_cancel))
            }
        }
        if (!yt.error.isNullOrBlank()) {
            Text(yt.error ?: "", color = MaterialTheme.colorScheme.error)
            val msg = yt.error ?: ""
            if (msg.contains("unavailable", ignoreCase = true) ||
                msg.contains("Sign in to confirm", ignoreCase = true)
            ) {
                Text(
                    unavailableHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (!yt.filePath.isNullOrBlank()) {
            Text(yt.filePath ?: "", style = MaterialTheme.typography.bodySmall)
            TextButton(
                onClick = {
                    openExternalFile(
                        context = context,
                        path = yt.filePath.orEmpty()
                    )
                }
            ) {
                Text(stringResource(R.string.open_action))
            }
        }
    }
}