package com.pulse.downloadmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

@Composable
fun PulseNavigation(
    state: PulseTopLevelBackStack,
    navigator: PulseNavigator,
    entryProvider: (NavKey) -> NavEntry<NavKey>
) {
    val decoratedEntries = state.backStacks.mapValues { [_, backStack] ->
        val decorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
            rememberViewModelStoreNavEntryDecorator<NavKey>()
        )

        rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators = decorators,
            entryProvider = entryProvider
        )
    }

    val entries = decoratedEntries[state.currentTopLevelRoute]
        ?: emptyList()

    key(state.currentTopLevelRoute) {
        NavDisplay(
            entries = entries,
            onBack = navigator::goBack
        )
    }
}