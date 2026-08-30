package org.override.squeeze.feature.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigatorTest {

    @Test
    fun goBackPopsNestedRoutesThenReturnsToStartAndEventuallyReportsNotConsumed() {
        val state = NavigationState(
            startRoute = Home,
            topLevelRoute = mutableStateOf(Home),
            backStacks = topLevelRoutes.map { route ->
                route to NavBackStack<NavKey>(route)
            }.toMap(),
        )
        val navigator = AppNavigatorImpl(
            state,
        )

        navigator.showOptimize()
        state.push(Details)

        assertTrue(navigator.goBack())
        assertTrue(navigator.goBack())
        assertEquals(Home, state.topLevelRoute)
        assertFalse(navigator.goBack())
    }

    private companion object {
        val topLevelRoutes = listOf(Home, Optimize, Result, Settings)
    }

    private data object Details : NavKey
}
