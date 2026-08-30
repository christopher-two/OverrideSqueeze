package org.override.squeeze.feature.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import org.override.squeeze.feature.navigation.Home
import org.override.squeeze.feature.navigation.Optimize
import org.override.squeeze.feature.navigation.Result
import org.override.squeeze.feature.navigation.Settings

@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    topLevelRoutes: List<NavKey>,
): NavigationState {
    val topLevelRoute = rememberSerializable(
        startRoute,
        topLevelRoutes,
        serializer = MutableStateSerializer(NavKeySerializer()),
    ) {
        mutableStateOf(startRoute)
    }

    val backStacks = topLevelRoutes.associateWith { route -> rememberNavBackStack(route) }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks,
        )
    }
}

class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    backStacks: Map<NavKey, NavBackStack<NavKey>>,
) {
    private val backStacks: Map<NavKey, NavBackStack<NavKey>> = backStacks.toMap()

    var topLevelRoute: NavKey by topLevelRoute
        private set

    internal fun showTopLevel(route: NavKey) {
        if (route in backStacks.keys) topLevelRoute = route
    }

    internal fun push(route: NavKey) {
        if (route !in backStacks.keys) backStacks[topLevelRoute]?.add(route)
    }

    internal fun goBack(): Boolean {
        val currentStack = backStacks[topLevelRoute] ?: return false
        return when {
            currentStack.size > 1 -> {
                currentStack.removeLastOrNull()
                true
            }

            topLevelRoute != startRoute -> {
                topLevelRoute = startRoute
                true
            }

            else -> false
        }
    }

    @Composable
    fun toDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>,
    ): List<NavEntry<NavKey>> {
        val decoratedEntries = backStacks.mapValues { (_, stack) ->
            val decorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                rememberViewModelStoreNavEntryDecorator(),
            )
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }

        return routesInUse()
            .flatMap { route -> decoratedEntries[route].orEmpty() }
    }

    private fun routesInUse(): List<NavKey> =
        if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }
}
