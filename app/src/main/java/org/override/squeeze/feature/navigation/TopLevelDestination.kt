package org.override.squeeze.feature.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import org.override.squeeze.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune

internal data class TopLevelDestination(
    val route: NavKey,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

internal val topLevelDestinations = listOf(
    TopLevelDestination(Home, R.string.nav_home, Icons.Default.Home),
    TopLevelDestination(Optimize, R.string.nav_optimize, Icons.Default.Tune),
    TopLevelDestination(Result, R.string.nav_result, Icons.Default.Assessment),
    TopLevelDestination(Settings, R.string.nav_settings, Icons.Default.Settings),
)
