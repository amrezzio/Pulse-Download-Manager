package com.pulse.downloadmanager.ui.browse.podcast

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.pulse.downloadmanager.ui.components.PulseGlassCard

@Composable
fun PodcastMiniBar(
    viewModel: PodcastViewModel,
    onOpen: () -> Unit
) {
    val playing by viewModel.playbackState.collectAsStateWithLifecycle()
    val url = playing.url ?: return
    PulseGlassCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.clickable { onOpen() }
            ) {
                if (!playing.artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(playing.artworkUrl)
                            .addHeader("User-Agent", "Mozilla/5.0 (Android) Pulse Download Manager")
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.now_playing),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        playing.title ?: stringResource(R.string.episodes),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${formatDuration(playing.positionMs / 1000)} / ${formatDuration(playing.durationMs / 1000)}" +
                                if (playing.speed != 1f) " · ${playing.speed}×" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PlayerPlayButton(playing = playing.playing, size = 48.dp) {
                    viewModel.togglePlayback(
                        url = url,
                        title = playing.title,
                        artworkUrl = playing.artworkUrl
                    )
                }
                TextButton(onClick = { viewModel.stopPlayback() }) { Text(stringResource(R.string.stop)) }
            }
            if (!playing.error.isNullOrBlank()) {
                Text(
                    playing.error ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Slider(
                value = playing.positionMs.toFloat(),
                onValueChange = { viewModel.seekTo(it.toLong()) },
                valueRange = 0f..playing.durationMs.coerceAtLeast(1L).toFloat(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = { viewModel.seekTo(playing.positionMs - 30_000L) }) {
                    Text(
                        "−30s"
                    )
                }
                TextButton(onClick = { viewModel.seekTo(playing.positionMs + 30_000L) }) {
                    Text(
                        "+30s"
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerPlayButton(playing: Boolean, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (playing) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.width(5.dp).height(18.dp).background(MaterialTheme.colorScheme.onPrimary))
                Box(modifier = Modifier.width(5.dp).height(18.dp).background(MaterialTheme.colorScheme.onPrimary))
            }
        } else {
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.play),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}