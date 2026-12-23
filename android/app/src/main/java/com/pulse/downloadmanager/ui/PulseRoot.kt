package com.pulse.downloadmanager.ui

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.browse.BrowseDestination
import com.pulse.downloadmanager.ui.browse.BrowseScreen
import com.pulse.downloadmanager.ui.browse.manhwa.MangaDetailsScreen
import com.pulse.downloadmanager.ui.browse.manhwa.MangaReaderScreen
import com.pulse.downloadmanager.ui.browse.manhwa.ManhwaScreen
import com.pulse.downloadmanager.ui.browse.nyaa.NyaaScreen
import com.pulse.downloadmanager.ui.browse.podcast.PodcastBrowseScreen
import com.pulse.downloadmanager.ui.browse.podcast.PodcastEpisodesScreen
import com.pulse.downloadmanager.ui.browse.podcast.PodcastMiniBar
import com.pulse.downloadmanager.ui.browse.podcast.PodcastPlayerScreen
import com.pulse.downloadmanager.ui.browse.podcast.PodcastViewModel
import com.pulse.downloadmanager.ui.components.PulseGlassIconButton
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import com.pulse.downloadmanager.ui.downloads.DownloadsDialogsHost
import com.pulse.downloadmanager.ui.downloads.DownloadsScreen
import com.pulse.downloadmanager.ui.downloads.DownloadsViewModel
import com.pulse.downloadmanager.ui.ftp.FtpScreen
import com.pulse.downloadmanager.ui.navigation.BrowseRoute
import com.pulse.downloadmanager.ui.navigation.PulseNavigation
import com.pulse.downloadmanager.ui.navigation.PulseNavigationChrome
import com.pulse.downloadmanager.ui.navigation.PulseNavigator
import com.pulse.downloadmanager.ui.navigation.PulseRoute
import com.pulse.downloadmanager.ui.navigation.rememberPulseNavigationState
import com.pulse.downloadmanager.ui.settings.SettingsScreen
import com.pulse.downloadmanager.ui.settings.SettingsViewModel
import com.pulse.downloadmanager.ui.settings.about.AboutScreen
import com.pulse.downloadmanager.ui.share.ShareIncomingDialog
import com.pulse.downloadmanager.ui.share.ShareScreen
import com.pulse.downloadmanager.ui.share.ShareViewModel
import com.pulse.downloadmanager.ui.theme.PulseTheme
import com.pulse.downloadmanager.ui.torrents.TorrentScreen
import com.pulse.downloadmanager.ui.utils.formatBytes
import com.pulse.downloadmanager.ui.utils.openExternalFile
import com.pulse.downloadmanager.ui.youtube.YoutubeScreen
import kotlinx.coroutines.delay

@Composable
fun PulseRoot(
    sharedTextEvent: SharedTextEvent?
) {
    val context = LocalContext.current

    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val rootViewModel: PulseRootViewModel = hiltViewModel()
    val downloadsViewModel: DownloadsViewModel = hiltViewModel()
    val shareViewModel: ShareViewModel = hiltViewModel()
    val podcastViewModel: PodcastViewModel = hiltViewModel()

    val themePreference = settingsViewModel.themePreference

    val darkTheme = when (themePreference) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    PulseTheme(dark = darkTheme) {
        val tasks by downloadsViewModel.tasks.collectAsStateWithLifecycle()
        val updateState by rootViewModel.updateState.collectAsStateWithLifecycle()

        val topLevelBackStack = rememberPulseNavigationState()
        val navigator = remember(topLevelBackStack) {
            PulseNavigator(topLevelBackStack)
        }

        val addState = downloadsViewModel.addState
        val selectedId = downloadsViewModel.selectedId
        val deleteId = downloadsViewModel.deleteId

        val selectedTask = tasks.firstOrNull { it.id == selectedId }
        val deleteTask = tasks.firstOrNull { it.id == deleteId }

        LaunchedEffect(Unit) {
            rootViewModel.startStartupChecks()
        }

        LaunchedEffect(sharedTextEvent?.id) {
            val event = sharedTextEvent ?: return@LaunchedEffect

            downloadsViewModel.handleSharedText(
                eventId = event.id,
                text = event.text
            )
        }

        BackHandler(
            enabled = topLevelBackStack.currentTopLevelRoute != PulseRoute.Downloads
        ) {
            navigator.goBack()
        }

        val podcastMiniBar: @Composable () -> Unit = {
            PodcastMiniBar(
                viewModel = podcastViewModel,
                onOpen = {
                    navigator.navigate(BrowseRoute.PodcastPlayer)
                }
            )
        }

        val entryProvider = entryProvider<NavKey> {
            entry<PulseRoute.Downloads> {
                DownloadsScreen(
                    tasks = tasks,
                    filter = downloadsViewModel.filter,
                    onFilterChange = downloadsViewModel::onFilterChange,
                    onAdd = downloadsViewModel::openAddDialog,
                    onPause = downloadsViewModel::pause,
                    onResume = downloadsViewModel::resume,
                    onDelete = downloadsViewModel::requestDelete,
                    onDetails = downloadsViewModel::showDetails,
                    onOpen = { task ->
                        task.filePath?.let { path ->
                            openExternalFile(context, path)
                        }
                    }
                )
            }

            entry<PulseRoute.Settings> {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onLanguageApplied = {
                        (context as? Activity)?.recreate()
                    },
                    onBack = navigator::goBack,
                    onNavigateToAbout = {
                        navigator.navigate(PulseRoute.AboutProject)
                    }
                )
            }

            entry<PulseRoute.AboutProject> {
                AboutScreen(
                    viewModel = hiltViewModel(),
                    onBack = navigator::goBack
                )
            }

            entry<PulseRoute.Video> {
                YoutubeScreen()
            }

            entry<PulseRoute.Torrents> {
                TorrentScreen()
            }

            entry<PulseRoute.Ftp> {
                FtpScreen()
            }

            entry<PulseRoute.Browse> {
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    BrowseScreen(
                        onNavigate = navigator::navigate
                    )
                }
            }

            entry<BrowseRoute.Manhwa> {
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    ManhwaScreen(
                        onBack = navigator::goBack,
                        onNavigate = navigator::navigate
                    )
                }
            }

            entry<BrowseRoute.MangaDetails> { route ->
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    MangaDetailsScreen(
                        slug = route.slug,
                        sourceId = route.sourceId,
                        title = route.title,
                        coverUrl = route.coverUrl,
                        onBack = navigator::goBack,
                        onNavigate = navigator::navigate
                    )
                }
            }

            entry<BrowseRoute.MangaReader> { route ->
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    MangaReaderScreen(
                        slug = route.slug,
                        sourceId = route.sourceId,
                        initialChapterKey = route.initialChapterKey,
                        onBack = navigator::goBack
                    )
                }
            }

            entry<BrowseRoute.Podcasts> {
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    PodcastBrowseScreen(
                        viewModel = podcastViewModel,
                        onBack = navigator::goBack,
                        onNavigate = navigator::navigate
                    )
                }
            }

            entry<BrowseRoute.PodcastEpisodes> { route ->
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    PodcastEpisodesScreen(
                        viewModel = podcastViewModel,
                        title = route.title,
                        author = route.author,
                        feedUrl = route.feedUrl,
                        artworkUrl = route.artworkUrl,
                        onBack = navigator::goBack
                    )
                }
            }

            entry<BrowseRoute.PodcastPlayer> {
                PodcastPlayerScreen(
                    viewModel = podcastViewModel,
                    onBack = navigator::goBack
                )
            }

            entry<BrowseRoute.Nyaa> {
                BrowseDestination(
                    bottomContent = podcastMiniBar
                ) {
                    NyaaScreen(
                        onBack = navigator::goBack
                    )
                }
            }

            entry<PulseRoute.Share> {
                ShareScreen(
                    viewModel = shareViewModel
                )
            }
        }

        val clipboard = LocalClipboardManager.current
        val lifecycleOwner = LocalLifecycleOwner.current
        var resumed by remember { mutableStateOf(true) }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START,
                    Lifecycle.Event.ON_RESUME -> resumed = true

                    Lifecycle.Event.ON_STOP,
                    Lifecycle.Event.ON_PAUSE -> resumed = false

                    else -> Unit
                }
            }

            lifecycleOwner.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        LaunchedEffect(Unit) {
            while (true) {
                delay(3000L)

                if (
                    resumed &&
                    rootViewModel.shouldWatchClipboard() &&
                    topLevelBackStack.currentTopLevelRoute != PulseRoute.Settings
                ) {
                    val text = clipboard.getText()?.text.orEmpty()
                    downloadsViewModel.handleClipboardText(text)
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (topLevelBackStack.currentTopLevelRoute == PulseRoute.Downloads) {
                PulseRootHeader(
                    tasks = tasks,
                    onSettings = {
                        navigator.navigate(PulseRoute.Settings)
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                PulseNavigation(
                    state = topLevelBackStack,
                    navigator = navigator,
                    entryProvider = entryProvider
                )
            }

            if (topLevelBackStack.currentTopLevelRoute != PulseRoute.Settings) {
                PulseNavigationChrome(
                    selectedRoute = topLevelBackStack.currentTopLevelRoute,
                    onSelect = navigator::navigate
                )
            }
        }

        DownloadsDialogsHost(
            addState = addState,
            selectedTask = selectedTask,
            deleteTask = deleteTask,
            onUrlChange = downloadsViewModel::updateUrl,
            onNameChange = downloadsViewModel::updateName,
            onConnectionsChange = downloadsViewModel::updateConnections,
            onDismissAdd = downloadsViewModel::dismissAddDialog,
            onConfirmAdd = {
                val count = downloadsViewModel.confirmAdd()

                if (count > 1) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.links_added, count),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismissDetails = downloadsViewModel::dismissDetails,
            onPause = {
                selectedTask?.let { downloadsViewModel.pause(it.id) }
            },
            onResume = {
                selectedTask?.let { downloadsViewModel.resume(it.id) }
            },
            onOpen = {
                selectedTask?.filePath?.let { path ->
                    openExternalFile(context, path)
                }
            },
            onRequestDelete = {
                selectedTask?.let { downloadsViewModel.requestDelete(it.id) }
            },
            onDismissDelete = downloadsViewModel::dismissDelete,
            onConfirmDelete = downloadsViewModel::confirmDelete
        )

        ShareIncomingDialog(
            viewModel = shareViewModel
        )

        val updateInfo = updateState.info
        val showUpdateDialog =
            updateInfo != null &&
                    updateInfo.hasUpdate &&
                    updateInfo.assetUrl != null &&
                    !rootViewModel.updateDismissed

        if (showUpdateDialog && updateInfo != null) {
            AlertDialog(
                onDismissRequest = rootViewModel::dismissUpdateDialog,
                title = {
                    Text(stringResource(R.string.update_available))
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "${updateInfo.releaseName} (${updateInfo.latest})"
                        )

                        if (updateInfo.notes.isNotBlank()) {
                            Text(
                                text = updateInfo.notes.take(500),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 8,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (updateState.downloading) {
                            LinearProgressIndicator(
                                progress = { updateState.progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                stringResource(R.string.update_downloading),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    if (updateState.downloadedPath != null) {
                        TextButton(
                            onClick = {
                                if (!rootViewModel.installAppUpdate()) {
                                    rootViewModel.openInstallPermissionSettings()
                                }
                                rootViewModel.dismissUpdateDialog()
                            }
                        ) {
                            Text(stringResource(R.string.install_update))
                        }
                    } else {
                        TextButton(
                            enabled = !updateState.downloading,
                            onClick = rootViewModel::downloadAppUpdate
                        ) {
                            Text(stringResource(R.string.download_update))
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = rootViewModel::dismissUpdateDialog
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        if (rootViewModel.supportPromptVisible && !showUpdateDialog) {
            AlertDialog(
                onDismissRequest = rootViewModel::dismissSupportPrompt,
                title = {
                    Text(stringResource(R.string.support_prompt_title))
                },
                text = {
                    Text(stringResource(R.string.support_prompt_body))
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            rootViewModel.dismissSupportPrompt()

                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        android.net.Uri.parse(
                                            "https://daramet.com/AziziWarmCorner"
                                        )
                                    )
                                )
                            } catch (_: Exception) {
                            }
                        }
                    ) {
                        Text(stringResource(R.string.support_prompt_support))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = rootViewModel::dismissSupportPrompt
                    ) {
                        Text(stringResource(R.string.support_prompt_dismiss))
                    }
                }
            )
        }
    }
}

@Composable
private fun PulseRootHeader(
    tasks: List<com.pulse.downloadmanager.model.TaskItem>,
    onSettings: () -> Unit
) {
    val activeCount = tasks.count { it.isActive }
    val totalSpeed = tasks
        .filter { it.isActive }
        .sumOf { it.speed }

    PulseScreenHeader(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        title = "Pulse",
        subtitle = if (activeCount > 0) {
            stringResource(
                R.string.header_speed,
                activeCount,
                formatBytes(totalSpeed)
            )
        } else {
            null
        },
        actions = {
            PulseGlassIconButton(
                onClick = onSettings,
                icon = androidx.compose.material.icons.Icons.Filled.Settings,
                contentDescription = stringResource(R.string.settings_title)
            )
        }
    )
}