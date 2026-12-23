package com.pulse.downloadmanager.ui.browse.manhwa

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.pulse.downloadmanager.data.cache.ManhwaImageCache
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.browse.PaneHeader
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MangaReaderScreen(
    slug: String,
    sourceId: String?,
    initialChapterKey: String,
    onBack: () -> Unit,
    viewModel: MangaReaderViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val details = state.details
    val chapters = details?.chapters.orEmpty()
    val chapter = chapters.getOrNull(state.chapterIndex)
    val chapterKey = chapter?.key

    val scrollState = remember(chapterKey) {
        ScrollState(initial = 0)
    }

    var scrollRestored by remember(chapterKey) {
        mutableStateOf(state.scrollOffset == 0)
    }

    LaunchedEffect(slug, sourceId, initialChapterKey) {
        viewModel.loadReader(
            slug = slug,
            sourceId = sourceId,
            initialChapterKey = initialChapterKey
        )
    }

    DisposableEffect(chapterKey, scrollState) {
        onDispose {
            if (chapterKey != null) {
                viewModel.onScrollChanged(scrollState.value)
            }
        }
    }

    LaunchedEffect(chapterKey, scrollState) {
        if (chapterKey == null) {
            return@LaunchedEffect
        }

        snapshotFlow {
            scrollState.value
        }
            .distinctUntilChanged()
            .collect { offset ->
                viewModel.onScrollChanged(offset)
            }
    }

    LaunchedEffect(chapterKey, state.pages) {
        scrollRestored = false

        val targetOffset = state.scrollOffset

        if (chapterKey == null || targetOffset <= 0) {
            scrollRestored = true
            return@LaunchedEffect
        }

        withTimeoutOrNull(1500.milliseconds) {
            snapshotFlow {
                scrollState.maxValue
            }.first { maxValue ->
                maxValue >= targetOffset
            }
        }

        scrollState.scrollTo(
            targetOffset.coerceAtMost(scrollState.maxValue)
        )

        scrollRestored = true
    }

    val approxPage = remember(
        scrollState.value,
        state.pages.size
    ) {
        if (
            state.pages.isEmpty() ||
            scrollState.maxValue <= 0
        ) {
            1
        } else {
            (
                    (
                            scrollState.value.toFloat() /
                                    scrollState.maxValue.toFloat()
                            ) * (state.pages.size - 1)
                    ).toInt() + 1
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        if (state.barsVisible) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
            ) {
                PaneHeader(
                    title = chapter?.name.orEmpty(),
                    onBack = onBack
                )

                if (state.pages.isNotEmpty()) {
                    Text(
                        text = "$approxPage / ${state.pages.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (state.loadingDetails) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        if (state.loadingPages && details != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        if (!state.error.isNullOrBlank()) {
            Text(
                text = state.error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .alpha(if (scrollRestored) 1f else 0f)
                .clickable {
                    viewModel.toggleBars()
                }
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            state.pages.forEachIndexed { index, url ->
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(url)
                        .memoryCacheKey(ManhwaImageCache.cacheKey(url))
                        .addHeader(
                            "Referer",
                            "https://asurascans.com/"
                        )
                        .addHeader(
                            "User-Agent",
                            "Pulse-Download-Manager/1.0"
                        )
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .size(1080, 2400)
                        .crossfade(true)
                        .build(),
                    contentDescription = "${index + 1}/${state.pages.size}",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth(),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.nothing_found),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }

            if (
                state.pages.isNotEmpty() &&
                state.chapterIndex < chapters.lastIndex
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            viewModel.nextChapter(slug)
                        }
                    ) {
                        Text(stringResource(R.string.reader_next))
                    }
                }
            }
        }

        if (
            state.barsVisible &&
            chapters.size > 1
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = state.chapterIndex > 0 &&
                            !state.loadingPages,
                    onClick = {
                        viewModel.previousChapter(slug)
                    }
                ) {
                    Text(stringResource(R.string.reader_prev))
                }

                Text(
                    text = "${state.chapterIndex + 1} / ${chapters.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TextButton(
                    enabled = state.chapterIndex < chapters.lastIndex &&
                            !state.loadingPages,
                    onClick = {
                        viewModel.nextChapter(slug)
                    }
                ) {
                    Text(stringResource(R.string.reader_next))
                }
            }
        }
    }
}