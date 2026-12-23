package com.pulse.downloadmanager.ui.settings

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import com.pulse.downloadmanager.ui.utils.formatBytes

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLanguageApplied: () -> Unit,
    onBack: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val context = LocalContext.current
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val ytUpdate by viewModel.youtubeUpdateState.collectAsStateWithLifecycle()

    val storageInfo = viewModel.storageInfo
    val locationLabel = storageInfo.locationLabel
    val hasCustomTree = storageInfo.hasCustomTree
    val freeSpace = storageInfo.availableBytes
        ?.let(::formatBytes)
        ?: "—"

    val systemLabel = stringResource(R.string.theme_system)
    val speedOptions = SettingsViewModel.speedOptionsKBs

    val folderLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }

                viewModel.updateCustomTree(uri)
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PulseScreenHeader(
            title = stringResource(R.string.settings_title),
            onBack = onBack
        )

        // ---- General (desktop parity) ----
        SettingsGroup(stringResource(R.string.settings_general)) {
            Text(stringResource(R.string.save_location), style = MaterialTheme.typography.titleSmall)
            Text(locationLabel, style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.folder_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { folderLauncher.launch(null) }) {
                    Text(stringResource(R.string.change_folder))
                }
                if (hasCustomTree) {
                    TextButton(onClick = {
                        viewModel.updateCustomTree(null)
                    }) { Text(stringResource(R.string.reset_folder)) }
                }
            }
            SettingsSwitch(stringResource(R.string.auto_resume), viewModel.autoResume) { value ->
                viewModel.updateAutoResume(value)
            }

            SettingsSwitch(stringResource(R.string.auto_organize), viewModel.autoOrganize) { value ->
                viewModel.updateAutoOrganize(value)
            }

            SettingsSwitch(stringResource(R.string.notify_complete), viewModel.notifyComplete) { value ->
                viewModel.updateNotifyComplete(value)
            }

            SettingsSwitch(stringResource(R.string.focus_mode), viewModel.focusMode) { value ->
                viewModel.updateFocusMode(value)
            }

            SettingsSwitch(stringResource(R.string.clipboard_watch), viewModel.clipboardWatch) { value ->
                viewModel.updateClipboardWatch(value)
            }
        }

        // ---- Speed ----
        SettingsGroup(stringResource(R.string.settings_speed)) {
            Text(
                "${stringResource(R.string.max_concurrent)}: " +
                        if (viewModel.maxConcurrent == 0) stringResource(R.string.unlimited) else viewModel.maxConcurrent.toString(),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                stringResource(R.string.max_concurrent_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = viewModel.maxConcurrent.toFloat(),
                onValueChange = { value ->
                    viewModel.updateMaxConcurrent(value.toInt())
                },
                valueRange = 0f..8f,
                steps = 7
            )
            Text(
                "${stringResource(R.string.default_connections)}: $viewModel.connections",
                style = MaterialTheme.typography.titleSmall
            )
            Slider(
                value = viewModel.connections.toFloat(),
                onValueChange = { value ->
                    viewModel.updateConnections(value.toInt())
                },
                valueRange = 1f..16f,
                steps = 14
            )
            val speedKBs = speedOptions[viewModel.speedIndex]
            Text(
                "${stringResource(R.string.speed_limit)}: " +
                        if (speedKBs == 0) stringResource(R.string.unlimited) else "${formatBytes(speedKBs.toLong() * 1024)}/s",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                stringResource(R.string.speed_limit_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = viewModel.speedIndex.toFloat(),
                onValueChange = { value ->
                    viewModel.updateSpeedIndex(value.toInt())
                },
                valueRange = 0f..speedOptions.lastIndex.toFloat(),
                steps = speedOptions.size - 2
            )
        }

        // ---- Proxy ----
        SettingsGroup(stringResource(R.string.settings_proxy)) {
            OutlinedTextField(
                value = viewModel.proxy,
                onValueChange = viewModel::updateProxy,
                label = { Text(stringResource(R.string.settings_proxy)) },
                placeholder = { Text(stringResource(R.string.proxy_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(
                stringResource(R.string.proxy_restart_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---- Appearance ----
        SettingsGroup(stringResource(R.string.settings_appearance)) {
            Text(stringResource(R.string.language), style = MaterialTheme.typography.titleSmall)
            val languages = listOf(
                "" to systemLabel,
                "en" to "English",
                "fa" to "فارسی",
                "ja" to "日本語",
                "ru" to "Русский"
            )
            languages.forEach { (code, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = viewModel.language == code,
                        onClick = {
                            viewModel.updateLanguage(code)
                            onLanguageApplied()
                        }
                    )
                    Text(label)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.theme), style = MaterialTheme.typography.titleSmall)
            listOf(
                "system" to stringResource(R.string.theme_system),
                "light" to stringResource(R.string.theme_light),
                "dark" to stringResource(R.string.theme_dark)
            ).forEach { (code, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RadioButton(
                        selected = viewModel.themePreference == code,
                        onClick = {
                            viewModel.updateTheme(code)
                        }
                    )
                    Text(label)
                }
            }
        }

        // ---- Tools ----
        SettingsGroup(stringResource(R.string.settings_tools)) {
            SettingsSwitch(
                stringResource(R.string.torrent_seed_after),
                viewModel.seedAfterComplete
            ) { value ->
                viewModel.updateSeedAfterComplete(value)
            }
            Text(
                "${stringResource(R.string.seed_ratio)}: " +
                        if (viewModel.seedRatioTenths == 0) {
                            stringResource(R.string.seed_ratio_unlimited)
                        } else {
                            "%.1f".format(viewModel.seedRatioTenths / 10.0)
                        },
                style = MaterialTheme.typography.titleSmall
            )
            Slider(
                value = viewModel.seedRatioTenths.toFloat(),
                onValueChange = { value ->
                    viewModel.updateSeedRatioTenths(value.toInt())
                },
                valueRange = 0f..30f,
                steps = 29
            )
            val ytVersion = viewModel.currentYtDlpVersion
            Text(
                "${stringResource(R.string.ytdlp_current)}: " +
                        (ytUpdate.currentVersion ?: ytVersion ?: "—"),
                style = MaterialTheme.typography.bodyMedium
            )
            SettingsSwitch(
                stringResource(R.string.ytdlp_autocheck),
                viewModel.youtubeAutoCheck
            ) { value ->
                viewModel.updateYoutubeAutoCheck(value)
            }
            when {
                ytUpdate.updating -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.ytdlp_updating), style = MaterialTheme.typography.bodySmall)
                }
                ytUpdate.checking -> Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodySmall)
                ytUpdate.error != null -> Text(
                    ytUpdate.error ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                ytUpdate.updateAvailable -> Text(
                    stringResource(R.string.ytdlp_update_available, ytUpdate.latestVersion ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                ytUpdate.message != null -> Text(
                    ytUpdate.message ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ytUpdate.latestVersion != null -> Text(
                    stringResource(R.string.ytdlp_up_to_date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    enabled = !ytUpdate.checking && !ytUpdate.updating,
                    onClick = viewModel::checkYtDlpUpdate
                ) {
                    Text(stringResource(R.string.ytdlp_check))
                }
                Button(
                    enabled = !ytUpdate.updating && !ytUpdate.checking,
                    onClick = viewModel::updateYtDlp
                ) {
                    Text(stringResource(R.string.ytdlp_update_now))
                }
            }
        }

        // ---- About + updates + diagnostics ----
        SettingsGroup(stringResource(R.string.settings_about)) {
            Text(
                "${stringResource(R.string.app_version)}: ${viewModel.currentAppVersion}",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = { onNavigateToAbout() }) {
                Text(stringResource(R.string.about_project))
            }
            SettingsSwitch(
                stringResource(R.string.auto_check_updates),
                viewModel.autoCheckUpdates
            ) { value ->
                viewModel.updateAutoCheckUpdates(value)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !updateState.checking && !updateState.downloading,
                    onClick = viewModel::checkForAppUpdates
                ) {
                    Text(stringResource(R.string.check_updates))
                }
            }
            UpdateStatusText(updateState)
            val info = updateState.info
            if (info != null && info.hasUpdate && info.assetUrl != null) {
                Text(
                    "${stringResource(R.string.update_available)}: ${info.latest}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (updateState.downloading) {
                    LinearProgressIndicator(
                        progress = { updateState.progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(R.string.update_downloading), style = MaterialTheme.typography.bodySmall)
                } else if (updateState.downloadedPath != null) {
                    Button(
                        onClick = {
                            if (!viewModel.installAppUpdate()) {
                                viewModel.openInstallPermissionSettings()
                            }
                        }
                    ) {
                        Text(stringResource(R.string.install_update))
                    }
                } else {
                    Button(
                        onClick = viewModel::downloadAppUpdate
                    ) {
                        Text(stringResource(R.string.update_downloading))
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.diagnostics), style = MaterialTheme.typography.titleSmall)
            Text(
                "${stringResource(R.string.tasks_count)}: ${tasks.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${stringResource(R.string.free_space)}: $freeSpace",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${stringResource(R.string.save_location)}: $locationLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                stringResource(R.string.battery_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}