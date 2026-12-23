package com.pulse.downloadmanager.ui.browse.podcast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.pulse.downloadmanager.ui.browse.PaneHeader
import com.pulse.downloadmanager.ui.components.pulseGlassBorderColor

@Composable
fun PodcastPlayerScreen(
    viewModel: PodcastViewModel,
    onBack: () -> Unit
) {
    val playing by viewModel.playbackState.collectAsStateWithLifecycle()
    val url = playing.url

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PaneHeader(
            title = stringResource(R.string.now_playing),
            onBack = onBack
        )

        if (url == null) {
            Text(
                text = stringResource(R.string.nothing_found),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            return@Column
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (!playing.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(playing.artworkUrl)
                        .addHeader(
                            "User-Agent",
                            "Mozilla/5.0 (Android) Pulse Download Manager"
                        )
                        .crossfade(true)
                        .build(),
                    contentDescription = playing.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(248.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.dp,
                            color = pulseGlassBorderColor(),
                            shape = RoundedCornerShape(28.dp)
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(248.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = playing.title ?: stringResource(R.string.episodes),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${formatDuration(playing.positionMs / 1000)} / " +
                        formatDuration(playing.durationMs / 1000),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        playing.error?.let { errorMessage ->
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Slider(
            value = playing.positionMs.toFloat(),
            onValueChange = { position ->
                viewModel.seekTo(position.toLong())
            },
            valueRange = 0f..playing.durationMs
                .coerceAtLeast(1L)
                .toFloat(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.seekTo(playing.positionMs - 30_000L)
                }
            ) {
                Text("−30s")
            }

            PlayerPlayButton(
                playing = playing.playing,
                size = 76.dp
            ) {
                viewModel.togglePlayback(
                    url = url,
                    title = playing.title,
                    artworkUrl = playing.artworkUrl
                )
            }

            OutlinedButton(
                onClick = {
                    viewModel.seekTo(playing.positionMs + 30_000L)
                }
            ) {
                Text("+30s")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            val rates = listOf(
                0.75f,
                1f,
                1.25f,
                1.5f,
                2f
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rates.forEach { rate ->
                    FilterChip(
                        selected = playing.speed == rate,
                        onClick = {
                            viewModel.setPlaybackSpeed(rate)
                        },
                        label = {
                            Text(
                                if (rate == 1f) {
                                    "1×"
                                } else {
                                    "${rate}×"
                                }
                            )
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = viewModel::downloadCurrentEpisode
            ) {
                Text(stringResource(R.string.download_chapter))
            }

            OutlinedButton(
                onClick = {
                    viewModel.stopPlayback()
                    onBack()
                }
            ) {
                Text(stringResource(R.string.stop))
            }
        }
    }
}