package org.override.squeeze.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.override.squeeze.feature.home.HomeScreen
import org.override.squeeze.feature.home.HomeViewModel
import org.override.squeeze.feature.optimize.OptimizeScreen
import org.override.squeeze.feature.optimize.OptimizeViewModel
import org.override.squeeze.feature.result.ResultScreen
import org.override.squeeze.feature.result.ResultViewModel
import org.override.squeeze.feature.settings.SettingsScreen
import org.override.squeeze.feature.settings.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

private data class TopLevelDestination(
    val route: NavKey,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Home, "Home", Icons.Default.Home),
    TopLevelDestination(Optimize, "Optimize", Icons.Default.Tune),
    TopLevelDestination(Result, "Result", Icons.Default.Assessment),
    TopLevelDestination(Settings, "Settings", Icons.Default.Settings),
)

@Composable
fun SqueezeApp() {
    val homeViewModel = koinViewModel<HomeViewModel>()
    val optimizeViewModel = koinViewModel<OptimizeViewModel>()
    val resultViewModel = koinViewModel<ResultViewModel>()
    val settingsViewModel = koinViewModel<SettingsViewModel>()

    val navigationState = rememberNavigationState(
        startRoute = Home,
        topLevelRoutes = topLevelDestinations.map { it.route }.toSet(),
    )
    val navigator = remember { AppNavigator(navigationState) }
    val entryProvider = entryProvider {
        entry<Home> {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigate = navigator::navigate,
            )
        }
        entry<Optimize> {
            OptimizeScreen(
                viewModel = optimizeViewModel,
                onNavigate = navigator::navigate,
            )
        }
        entry<Result> {
            ResultScreen(
                viewModel = resultViewModel,
                onNavigate = navigator::navigate,
            )
        }
        entry<Settings> {
            SettingsScreen(viewModel = settingsViewModel)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = navigationState.topLevelRoute == destination.route,
                        onClick = { navigator.navigate(destination.route) },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label,
                            )
                        },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            entries = navigationState.toDecoratedEntries(entryProvider),
            onBack = navigator::goBack,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
