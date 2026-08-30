package org.override.squeeze.feature.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.override.squeeze.R
import org.override.squeeze.feature.home.presentation.HomeRoot
import org.override.squeeze.feature.optimize.presentation.OptimizeRoot
import org.override.squeeze.feature.result.presentation.ResultRoot
import org.override.squeeze.feature.settings.presentation.SettingsRoot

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
                    entries = navigationState.decoratedEntries(entryProvider),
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
