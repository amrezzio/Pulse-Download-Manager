package com.pulse.downloadmanager.ui.browse.manhwa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.pulse.downloadmanager.ui.browse.SearchRow
import com.pulse.downloadmanager.ui.navigation.BrowseRoute

@Composable
fun ManhwaScreen(
    onBack: () -> Unit,
    onNavigate: (BrowseRoute) -> Unit,
    viewModel: ManhwaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadInitialFeed()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PaneHeader(
            title = stringResource(R.string.manhwa_title),
            onBack = onBack
        )

        SearchRow(
            value = state.query,
            onValueChange = viewModel::onQueryChanged,
            hint = stringResource(R.string.manga_search_hint),
            onSearch = viewModel::search
        )

        if (state.loading) {
            Text(stringResource(R.string.loading))
        }

        if (!state.error.isNullOrBlank()) {
            Text(
                text = state.error.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = state.items,
                key = { item -> item.slug }
            ) { item ->
                PulseGlassCard(
                    onClick = {
                        onNavigate(
                            BrowseRoute.MangaDetails(
                                slug = item.slug,
                                sourceId = item.sourceId,
                                title = item.title,
                                coverUrl = item.coverUrl
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!item.coverUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(item.coverUrl)
                                    .addHeader(
                                        "Referer",
                                        "https://asurascans.com/"
                                    )
                                    .addHeader(
                                        "User-Agent",
                                        "Mozilla/5.0 (Android) Pulse Download Manager"
                                    )
                                    .crossfade(true)
                                    .build(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp)
                            )

                            Spacer(Modifier.width(12.dp))
                        }

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            val meta = listOfNotNull(
                                item.year?.toString(),
                                item.status,
                                item.tags.firstOrNull()
                            ).joinToString(" · ")

                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}