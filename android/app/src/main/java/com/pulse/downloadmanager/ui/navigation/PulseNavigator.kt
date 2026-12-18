package com.pulse.downloadmanager.ui.navigation

class PulseNavigator(
    private val state: PulseTopLevelBackStack
) {

    fun navigate(route: PulseRoute) {
        when (route) {
            is BrowseRoute -> {
                val browseStack = state.backStacks[PulseRoute.Browse]
                    ?: error("Browse back stack not found")

                browseStack.add(route)
                state.currentTopLevelRoute = PulseRoute.Browse
            }

            PulseRoute.AboutProject -> {
                val settingsStack = state.backStacks[PulseRoute.Settings]
                    ?: error("Settings back stack not found")

                settingsStack.add(route)
                state.currentTopLevelRoute = PulseRoute.Settings
            }

            in state.backStacks -> {
                state.currentTopLevelRoute = route
            }

            else -> error("Unsupported route: $route")
        }
    }

    fun goBack() {
        val currentStack = state.backStacks[state.currentTopLevelRoute]
            ?: error("Back stack for ${state.currentTopLevelRoute} not found")

        if (currentStack.size > 1) {
            currentStack.removeLastOrNull()
        } else {
            state.currentTopLevelRoute = state.startRoute
        }
    }
}