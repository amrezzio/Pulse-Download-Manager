package com.pulse.downloadmanager.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.liquidGlass
import com.pulse.downloadmanager.ui.components.glassSheen

@Composable
fun PulseNavigationChrome(
    selectedRoute: PulseRoute,
    onSelect: (PulseRoute) -> Unit
) {
    PulseBottomBar(
        selectedRoute = selectedRoute,
        onSelect = onSelect
    )
}

/** Exchange-arrows icon for Pulse Share (not in material-icons-core). */
private val ShareSwapIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PulseShareSwap",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.99f, 11f)
            lineTo(3f, 15f)
            lineTo(6.99f, 19f)
            verticalLineToRelative(-3f)
            horizontalLineTo(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(6.99f)
            close()
            moveTo(21f, 9f)
            lineTo(17.01f, 5f)
            verticalLineToRelative(3f)
            horizontalLineTo(10f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(7.01f)
            verticalLineToRelative(3f)
            close()
        }
    }.build()
}

private data class PulseNavItem(
    val route: PulseRoute,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun PulseBottomBar(
    selectedRoute: PulseRoute,
    onSelect: (PulseRoute) -> Unit
) {
    val items = listOf(
        PulseNavItem(
            PulseRoute.Downloads,
            stringResource(R.string.nav_downloads),
            Icons.AutoMirrored.Filled.List
        ),
        PulseNavItem(
            PulseRoute.Video,
            stringResource(R.string.nav_video),
            Icons.Filled.PlayArrow
        ),
        PulseNavItem(
            PulseRoute.Torrents,
            stringResource(R.string.nav_torrents),
            Icons.Filled.Share
        ),
        PulseNavItem(
            PulseRoute.Ftp,
            stringResource(R.string.nav_ftp),
            Icons.AutoMirrored.Filled.Send
        ),
        PulseNavItem(
            PulseRoute.Browse,
            stringResource(R.string.nav_browse),
            Icons.Filled.Search
        ),
        PulseNavItem(
            PulseRoute.Share,
            stringResource(R.string.nav_share),
            ShareSwapIcon
        )
    )

    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape, elevation = 22.dp)
                .glassSheen(shape)
                .padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = selectedRoute == item.route

                val pill by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    } else {
                        Color.Transparent
                    },
                    label = "nav-pill"
                )

                val tint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "nav-tint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(21.dp))
                        .background(pill)
                        .clickable { onSelect(item.route) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        modifier = Modifier.size(21.dp),
                        tint = tint
                    )

                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = tint,
                        fontWeight = if (selected) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}