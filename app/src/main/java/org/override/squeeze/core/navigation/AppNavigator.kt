package org.override.squeeze.core.navigation

interface AppNavigator {
    fun showHome()
    fun showOptimize()
    fun showResult()
    fun showSettings()
    fun goBack(): Boolean
}
