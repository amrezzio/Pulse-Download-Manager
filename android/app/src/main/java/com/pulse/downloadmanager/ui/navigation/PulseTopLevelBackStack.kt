package com.pulse.downloadmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

@Composable
fun rememberPulseTopLevelBackStack(
    startRoute: PulseRoute = PulseRoute.Downloads,
    topLevelRoutes: Set<PulseRoute> = setOf(
        PulseRoute.Downloads,
        PulseRoute.Settings,
        PulseRoute.Video,
        PulseRoute.Torrents,
        PulseRoute.Ftp,
        PulseRoute.Browse,
        PulseRoute.Share
    )
): PulseTopLevelBackStack {

    val currentTopLevelRoute = remember {
        mutableStateOf(startRoute)
    }

    val backStacks = topLevelRoutes.associateWith { route ->
        rememberNavBackStack(route)
    }

    return remember(startRoute, topLevelRoutes) {
        PulseTopLevelBackStack(
            startRoute = startRoute,
            currentTopLevelRoute = currentTopLevelRoute,
            backStacks = backStacks
        )
    }
}

class PulseTopLevelBackStack(
    val startRoute: PulseRoute,
    currentTopLevelRoute: MutableState<PulseRoute>,
    val backStacks: Map<PulseRoute, NavBackStack<NavKey>>
) {

    var currentTopLevelRoute: PulseRoute by currentTopLevelRoute
}