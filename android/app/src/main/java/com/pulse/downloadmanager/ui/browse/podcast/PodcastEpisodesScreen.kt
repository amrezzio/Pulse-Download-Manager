package com.pulse.downloadmanager.ui.browse.podcast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.browse.PaneHeader

@Composable
fun PodcastEpisodesScreen(
    viewModel: PodcastViewModel,
    title: String,
    author: String,
    feedUrl: String,
    artworkUrl: String?,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val playing by viewModel.playbackState.collectAsStateWithLifecycle()

    LaunchedEffect(feedUrl) {
        viewModel.loadEpisodes(feedUrl)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PaneHeader(
            title = stringResource(R.string.episodes),
            onBack = onBack
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(artworkUrl)
                        .addHeader(
                            "User-Agent",
                            "Mozilla/5.0 (Android) Pulse Download Manager"
                        )
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (author.isNotBlank()) {
                    Text(
                        text = author,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (state.episodesLoading) {
            Text(stringResource(R.string.loading))
        }

        state.episodesError?.let { errorMessage ->
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = state.episodes,
                key = { it.audioUrl }
            ) { episode ->
                val isCurrent = playing.url == episode.audioUrl

                PulseGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = episode.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        val metadata = listOfNotNull(
                            episode.publishedAt.takeIf { it.isNotBlank() },
                            episode.durationSec?.let { formatDuration(it) }
                        ).joinToString(" · ")

                        if (metadata.isNotBlank()) {
                            Text(
                                text = metadata,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isCurrent && playing.buffering) {
                            Text(
                                text = stringResource(R.string.loading),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.togglePlayback(
                                        url = episode.audioUrl,
                                        title = episode.title,
                                        artworkUrl = artworkUrl
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null
                                )

                                Text(
                                    stringResource(
                                        if (isCurrent && playing.playing) {
                                            R.string.pause
                                        } else {
                                            R.string.play
                                        }
                                    )
                                )
                            }

                            TextButton(
                                onClick = {
                                    viewModel.downloadEpisode(
                                        episode = episode,
                                        podcastTitle = title
                                    )
                                }
                            ) {
                                Text(stringResource(R.string.download_chapter))
                            }

                            if (episode.chaptersUrl != null) {
                                TextButton(
                                    onClick = {
                                        viewModel.openChapters(episode)
                                    }
                                ) {
                                    Text(stringResource(R.string.podcast_chapters))
                                }
                            }

                            if (episode.transcriptUrl != null) {
                                TextButton(
                                    onClick = {
                                        viewModel.openTranscript(episode)
                                    }
                                ) {
                                    Text(stringResource(R.string.podcast_transcript))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val chaptersEpisode = state.chaptersEpisode

    if (chaptersEpisode != null) {
        AlertDialog(
            onDismissRequest = viewModel::closeChapters,
            title = {
                Text(stringResource(R.string.podcast_chapters))
            },
            text = {
                if (state.chaptersLoading) {
                    Text(stringResource(R.string.loading))
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        items(
                            items = state.chapters,
                            key = { it.startSec }
                        ) { chapter ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (playing.url != chaptersEpisode.audioUrl) {
                                            viewModel.togglePlayback(
                                                url = chaptersEpisode.audioUrl,
                                                title = chaptersEpisode.title,
                                                artworkUrl = artworkUrl
                                            )
                                        }

                                        viewModel.seekTo(
                                            (chapter.startSec * 1000).toLong()
                                        )

                                        viewModel.closeChapters()
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDuration(chapter.startSec.toLong()),
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Spacer(Modifier.width(12.dp))

                                Text(
                                    text = chapter.title,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::closeChapters
                ) {
                    Text(stringResource(R.string.done))
                }
            }
        )
    }

    val transcriptEpisode = state.transcriptEpisode

    if (transcriptEpisode != null) {
        AlertDialog(
            onDismissRequest = viewModel::closeTranscript,
            title = {
                Text(stringResource(R.string.podcast_transcript))
            },
            text = {
                if (state.transcriptLoading) {
                    Text(stringResource(R.string.loading))
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        items(
                            items = state.transcript,
                            key = { it.startSec }
                        ) { cue ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (playing.url != transcriptEpisode.audioUrl) {
                                            viewModel.togglePlayback(
                                                url = transcriptEpisode.audioUrl,
                                                title = transcriptEpisode.title,
                                                artworkUrl = artworkUrl
                                            )
                                        }

                                        viewModel.seekTo(
                                            (cue.startSec * 1000).toLong()
                                        )
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = formatDuration(cue.startSec.toLong()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(Modifier.width(10.dp))

                                Text(
                                    text = cue.text,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::closeTranscript
                ) {
                    Text(stringResource(R.string.done))
                }
            }
        )
    }
}