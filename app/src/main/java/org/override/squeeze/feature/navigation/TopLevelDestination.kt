package org.override.squeeze.feature.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import org.override.squeeze.R

internal data class TopLevelDestination(
    val route: NavKey,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

internal val topLevelDestinations = listOf(
    TopLevelDestination(Home, R.string.nav_home, Icons.Outlined.Home, Icons.Filled.Home),
    TopLevelDestination(Optimize, R.string.nav_optimize, Icons.Outlined.Tune, Icons.Filled.Tune),
    TopLevelDestination(Result, R.string.nav_result, Icons.Outlined.Assessment, Icons.Filled.Assessment),
    TopLevelDestination(Settings, R.string.nav_settings, Icons.Outlined.Settings, Icons.Filled.Settings),
)
