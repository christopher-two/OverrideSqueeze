package org.override.squeeze.feature.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey

@Serializable
data object Optimize : NavKey

@Serializable
data object Result : NavKey

@Serializable
data object Settings : NavKey
