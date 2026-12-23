package com.pulse.downloadmanager.ui.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import com.pulse.downloadmanager.ui.navigation.BrowseRoute

@Composable
fun BrowseScreen(
    onNavigate: (BrowseRoute) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PulseScreenHeader(
                    title = stringResource(R.string.nav_browse),
                    subtitle = stringResource(R.string.browse_subtitle)
                )

                Spacer(Modifier.height(2.dp))

                BrowseCard(
                    title = stringResource(R.string.manhwa_title),
                    icon = Icons.AutoMirrored.Filled.List,
                    accent = MaterialTheme.colorScheme.primary
                ) {
                    onNavigate(BrowseRoute.Manhwa)
                }

                BrowseCard(
                    title = stringResource(R.string.podcasts_title),
                    icon = Icons.Filled.PlayArrow,
                    accent = MaterialTheme.colorScheme.secondary
                ) {
                    onNavigate(BrowseRoute.Podcasts)
                }

                BrowseCard(
                    title = stringResource(R.string.nyaa_title),
                    icon = Icons.Filled.Search,
                    accent = MaterialTheme.colorScheme.tertiary
                ) {
                    onNavigate(BrowseRoute.Nyaa)
                }
            }
        }
    }
}
