package org.override.squeeze.feature.navigation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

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

    internal fun stacksInUse(): List<NavBackStack<NavKey>> =
        if (topLevelRoute == startRoute) {
            listOfNotNull(backStacks[startRoute])
        } else {
            listOfNotNull(backStacks[startRoute], backStacks[topLevelRoute])
        }
}
