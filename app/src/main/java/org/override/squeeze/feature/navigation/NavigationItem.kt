package org.override.squeeze.feature.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import org.override.squeeze.R
import org.override.squeeze.core.navigation.AppNavigator
import org.override.squeeze.core.ui.components.ShapeBadge

@Composable
internal fun ShortNavigationDestination(
    destination: TopLevelDestination,
    state: NavigationState,
    navigator: AppNavigator,
) {
    val label = stringResource(destination.labelRes)
    val selected = state.topLevelRoute == destination.route
    ShortNavigationBarItem(
        selected = selected,
        onClick = { navigator.navigateTopLevel(destination.route) },
        icon = {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.icon,
                contentDescription = null,
            )
        },
        label = { Text(label) },
    )
}

@Composable
internal fun RailNavigationDestination(
    destination: TopLevelDestination,
    state: NavigationState,
    navigator: AppNavigator,
    railExpanded: Boolean,
) {
    val label = stringResource(destination.labelRes)
    val selected = state.topLevelRoute == destination.route
    WideNavigationRailItem(
        selected = selected,
        onClick = { navigator.navigateTopLevel(destination.route) },
        icon = {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.icon,
                contentDescription = null,
            )
        },
        label = { Text(label) },
        railExpanded = railExpanded,
    )
}

@Composable
internal fun DrawerNavigationDestination(
    destination: TopLevelDestination,
    state: NavigationState,
    navigator: AppNavigator,
) {
    val label = stringResource(destination.labelRes)
    val selected = state.topLevelRoute == destination.route
    NavigationDrawerItem(
        label = {
            Text(label, style = MaterialTheme.typography.titleMediumEmphasized)
        },
        selected = selected,
        onClick = { navigator.navigateTopLevel(destination.route) },
        icon = {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.icon,
                contentDescription = null,
            )
        },
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )
}

@Composable
internal fun RailHeader(
    state: WideNavigationRailState,
    onToggle: () -> Unit,
) {
    val expanded = state.targetValue == WideNavigationRailValue.Expanded
    val description = stringResource(if (expanded) R.string.nav_collapse else R.string.nav_expand)
    val stateText = stringResource(if (expanded) R.string.nav_expanded else R.string.nav_collapsed)
    FilledTonalIconButton(
        onClick = onToggle,
        modifier = Modifier
            .padding(start = if (expanded) 18.dp else 10.dp)
            .semantics { stateDescription = stateText },
    ) {
        Icon(
            imageVector = if (expanded) Icons.AutoMirrored.Filled.MenuOpen else Icons.Filled.Menu,
            contentDescription = description,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AppNavigationDrawerContent(
    state: NavigationState,
    navigator: AppNavigator,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapeBadge(
                icon = Icons.Default.AutoAwesome,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialShapes.Cookie9Sided.toShape(),
                badgeSize = 50.dp,
                iconSize = 25.dp,
            )
        }
        Spacer(Modifier.height(4.dp))
        topLevelDestinations.forEach { destination ->
            DrawerNavigationDestination(destination, state, navigator)
        }
        Spacer(Modifier.weight(1f))
        Surface(
            shape = MaterialTheme.shapes.extraLargeIncreased,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = stringResource(R.string.drawer_footer_title),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                    Text(
                        text = stringResource(R.string.drawer_footer_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun AppNavigator.navigateTopLevel(route: NavKey) {
    when (route) {
        Home -> showHome()
        Optimize -> showOptimize()
        Result -> showResult()
        Settings -> showSettings()
    }
}
