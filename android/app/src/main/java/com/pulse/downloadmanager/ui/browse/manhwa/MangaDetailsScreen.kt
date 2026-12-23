package com.pulse.downloadmanager.ui.browse.manhwa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import coil.request.ImageRequest
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseGlassCard
import com.pulse.downloadmanager.ui.browse.PaneHeader
import com.pulse.downloadmanager.ui.navigation.BrowseRoute

@Composable
fun MangaDetailsScreen(
    slug: String,
    sourceId: String?,
    title: String,
    coverUrl: String?,
    onBack: () -> Unit,
    onNavigate: (BrowseRoute) -> Unit,
    viewModel: MangaDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(slug, sourceId) {
        viewModel.loadDetails(
            slug = slug,
            sourceId = sourceId
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PaneHeader(
            title = title,
            onBack = onBack
        )

        if (state.loading) {
            CircularProgressIndicator()
        }

        if (!state.error.isNullOrBlank()) {
            Text(
                text = state.error.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        }

        val details = state.details

        if (details != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                val cover = details.item.coverUrl ?: coverUrl

                if (!cover.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(cover)
                            .addHeader(
                                "Referer",
                                "https://asurascans.com/"
                            )
                            .addHeader(
                                "User-Agent",
                                "Pulse-Download-Manager/1.0"
                            )
                            .crossfade(true)
                            .build(),
                        contentDescription = details.item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(
                            width = 92.dp,
                            height = 124.dp
                        )
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (details.authors.isNotEmpty()) {
                        Text(
                            text = details.authors.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val meta = listOfNotNull(
                        details.item.year?.toString(),
                        details.item.status,
                        details.item.tags.firstOrNull()
                    ).joinToString(" · ")

                    if (meta.isNotBlank()) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (details.item.description.isNotBlank()) {
                        Text(
                            text = details.item.description,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.chapters),
                style = MaterialTheme.typography.titleSmall
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = details.chapters,
                    key = { chapter -> chapter.key + chapter.name }
                ) { chapter ->
                    PulseGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = chapter.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            TextButton(
                                onClick = {
                                    onNavigate(
                                        BrowseRoute.MangaReader(
                                            slug = slug,
                                            sourceId = sourceId,
                                            initialChapterKey = chapter.key
                                        )
                                    )
                                }
                            ) {
                                Text(stringResource(R.string.read_chapter))
                            }

                            TextButton(
                                enabled = state.enqueuingChapterKey == null,
                                onClick = {
                                    viewModel.enqueueChapter(chapter)
                                }
                            ) {
                                Text(stringResource(R.string.download_chapter))
                            }
                        }
                    }
                }
            }
        }
    }
}