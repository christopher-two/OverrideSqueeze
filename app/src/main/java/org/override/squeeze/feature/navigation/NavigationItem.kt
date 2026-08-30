package org.override.squeeze.feature.navigation

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import org.override.squeeze.core.navigation.AppNavigator

@Composable
internal fun NavigationItem(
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
                containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier.semantics { this.selected = selected },
        ) {
            Icon(destination.icon, contentDescription = label)
            Text(label)
        }
    }
}
