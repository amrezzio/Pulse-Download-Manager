package com.pulse.downloadmanager.ui.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class PulseNavigationViewModel : ViewModel() {

    val startRoute: PulseRoute = PulseRoute.Downloads

    private val topLevelRoutes: List<PulseRoute> = listOf(
        PulseRoute.Downloads,
        PulseRoute.Settings,
        PulseRoute.Video,
        PulseRoute.Torrents,
        PulseRoute.Ftp,
        PulseRoute.Browse,
        PulseRoute.Share
    )

    val navigationState = PulseTopLevelBackStack(
        startRoute = startRoute,
        currentTopLevelRoute = mutableStateOf(startRoute),
        backStacks = topLevelRoutes.associateWith { route ->
            NavBackStack<NavKey>(route)
        }
    )
}