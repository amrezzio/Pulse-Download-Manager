package com.pulse.downloadmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

@Composable
fun rememberPulseNavigationState(): PulseTopLevelBackStack {
    val navigationViewModel: PulseNavigationViewModel = viewModel()
    return navigationViewModel.navigationState
}

class PulseTopLevelBackStack(
    val startRoute: PulseRoute,
    currentTopLevelRoute: MutableState<PulseRoute>,
    val backStacks: Map<PulseRoute, NavBackStack<NavKey>>
) {

    var currentTopLevelRoute: PulseRoute by currentTopLevelRoute
}