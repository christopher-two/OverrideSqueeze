package org.override.squeeze.feature.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.override.squeeze.R
import org.override.squeeze.feature.home.presentation.HomeRoot
import org.override.squeeze.feature.optimize.presentation.OptimizeRoot
import org.override.squeeze.feature.result.presentation.ResultRoot
import org.override.squeeze.feature.settings.presentation.SettingsRoot
import org.override.squeeze.core.navigation.AppNavigator

private data class TopLevelDestination(
    val route: NavKey,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Home, R.string.nav_home, Icons.Default.Home),
    TopLevelDestination(Optimize, R.string.nav_optimize, Icons.Default.Tune),
    TopLevelDestination(Result, R.string.nav_result, Icons.Default.Assessment),
    TopLevelDestination(Settings, R.string.nav_settings, Icons.Default.Settings),
)

@Composable
fun SqueezeApp(onExit: () -> Unit) {
    val navigationState = rememberNavigationState(
        startRoute = Home,
        topLevelRoutes = topLevelDestinations.map { it.route },
    )
    val navigator = remember(navigationState) { AppNavigatorImpl(navigationState) }
    val entryProvider = entryProvider {
        entry<Home> {
            HomeRoot(navigator)
        }
        entry<Optimize> {
            OptimizeRoot(navigator)
        }
        entry<Result> {
            ResultRoot(navigator)
        }
        entry<Settings> {
            SettingsRoot()
        }
    }

    BoxWithConstraints {
        val wide = maxWidth >= 600.dp
        Scaffold(
            bottomBar = {
                if (!wide) {
                    NavigationBar {
                        topLevelDestinations.forEach { destination ->
                            NavigationItem(destination, navigationState, navigator, rail = false)
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.padding(innerPadding)) {
                if (wide) {
                    NavigationRail {
                        topLevelDestinations.forEach { destination ->
                            NavigationItem(destination, navigationState, navigator, rail = true)
                        }
                    }
                }
                NavDisplay(
                    entries = navigationState.toDecoratedEntries(entryProvider),
                    onBack = {
                        if (!navigator.goBack()) onExit()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 960.dp),
                )
            }
        }
    }
}

@Composable
private fun NavigationItem(
    destination: TopLevelDestination,
    state: NavigationState,
    navigator: AppNavigator,
    rail: Boolean,
) {
    val label = stringResource(destination.labelRes)
    val selected = state.topLevelRoute == destination.route
    val onClick = {
        when (destination.route) {
            Home -> navigator.showHome()
            Optimize -> navigator.showOptimize()
            Result -> navigator.showResult()
            Settings -> navigator.showSettings()
        }
    }
    if (rail) {
        NavigationRailItem(
            selected = selected,
            onClick = onClick,
            icon = { Icon(destination.icon, contentDescription = label) },
            label = { Text(label) },
        )
    } else {
        TextButton(
            onClick = onClick,
            colors = ButtonDefaults.textButtonColors(
                containerColor = if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
            ),
            modifier = Modifier.semantics {
                this.selected = selected
            },
        ) {
            Icon(destination.icon, contentDescription = label)
            Text(label)
        }
    }
}
