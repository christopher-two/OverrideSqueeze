package org.override.squeeze.feature.navigation

import org.override.squeeze.core.navigation.AppNavigator

internal class AppNavigatorImpl(private val state: NavigationState) : AppNavigator {
    override fun showHome() = state.showTopLevel(Home)
    override fun showOptimize() = state.showTopLevel(Optimize)
    override fun showResult() = state.showTopLevel(Result)
    override fun showSettings() = state.showTopLevel(Settings)
    override fun goBack(): Boolean = state.goBack()
}
