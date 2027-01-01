package org.override.squeeze.feature.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.allVerticalHingeBounds
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.launch
import org.override.squeeze.core.navigation.IncomingImages
import org.override.squeeze.core.navigation.InitialDestination
import org.override.squeeze.feature.home.presentation.HomeRoot
import org.override.squeeze.feature.optimize.presentation.OptimizeRoot
import org.override.squeeze.feature.result.presentation.ResultRoot
import org.override.squeeze.feature.settings.presentation.SettingsRoot

@Composable
fun SqueezeApp(
    onExit: () -> Unit,
    incomingImages: IncomingImages? = null,
    onIncomingImagesConsumed: () -> Unit = {},
    initialDestination: InitialDestination? = null,
    onInitialDestinationConsumed: () -> Unit = {},
    onImagesDropped: (List<String>) -> Unit = {},
) {
    val navigationState = rememberNavigationState(
        startRoute = Home,
        topLevelRoutes = topLevelDestinations.map { it.route },
    )
    val navigator = remember(navigationState) { AppNavigatorImpl(navigationState) }

    LaunchedEffect(incomingImages?.requestId) {
        if (incomingImages != null) navigator.showOptimize()
    }
    LaunchedEffect(initialDestination) {
        when (initialDestination) {
            InitialDestination.Optimize -> navigator.showOptimize()
            InitialDestination.Result -> navigator.showResult()
            InitialDestination.Settings -> navigator.showSettings()
            null -> Unit
        }
        if (initialDestination != null) onInitialDestinationConsumed()
    }

    val entryProvider = entryProvider {
        entry<Home> {
            HomeRoot(navigator)
        }
        entry<Optimize> {
            OptimizeRoot(
                navigator = navigator,
                incomingImages = incomingImages,
                onIncomingImagesConsumed = onIncomingImagesConsumed,
            )
        }
        entry<Result> {
            ResultRoot(navigator)
        }
        entry<Settings> {
            SettingsRoot()
        }
    }

    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val windowSizeClass = adaptiveInfo.windowSizeClass
    val hasVerticalHinge = adaptiveInfo.windowPosture.allVerticalHingeBounds.isNotEmpty()
    val dropTarget = remember(onImagesDropped) {
        object : DragAndDropTarget {
            override fun onDrop(event: DragAndDropEvent): Boolean {
                val clipData = event.toAndroidDragEvent().clipData ?: return false
                val uris = buildList {
                    for (index in 0 until clipData.itemCount) {
                        clipData.getItemAt(index).uri?.toString()?.let(::add)
                    }
                }
                if (uris.isEmpty()) return false
                onImagesDropped(uris)
                return true
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .dragAndDropTarget(
                shouldStartDragAndDrop = { event ->
                    event.mimeTypes().any { it.startsWith("image/") }
                },
                target = dropTarget,
            ),
    ) {
        when {
            hasVerticalHinge ||
                windowSizeClass.isWidthAtLeastBreakpoint(
                    WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
                ) -> ExpandedNavigationLayout(navigationState, navigator, entryProvider, onExit)

            windowSizeClass.isWidthAtLeastBreakpoint(
                WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
            ) -> MediumNavigationLayout(navigationState, navigator, entryProvider, onExit)

            else -> CompactNavigationLayout(navigationState, navigator, entryProvider, onExit)
        }
    }
}

@Composable
private fun CompactNavigationLayout(
    navigationState: NavigationState,
    navigator: AppNavigatorImpl,
    entryProvider: (NavKey) -> androidx.navigation3.runtime.NavEntry<NavKey>,
    onExit: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            ShortNavigationBar(arrangement = ShortNavigationBarArrangement.EqualWeight) {
                topLevelDestinations.forEach { destination ->
                    ShortNavigationDestination(destination, navigationState, navigator)
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
        ),
    ) { innerPadding ->
        NavigationContent(
            navigationState = navigationState,
            navigator = navigator,
            entryProvider = entryProvider,
            onExit = onExit,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

@Composable
private fun MediumNavigationLayout(
    navigationState: NavigationState,
    navigator: AppNavigatorImpl,
    entryProvider: (NavKey) -> androidx.navigation3.runtime.NavEntry<NavKey>,
    onExit: () -> Unit,
) {
    val railState = rememberWideNavigationRailState(
        initialValue = WideNavigationRailValue.Expanded,
    )
    val scope = rememberCoroutineScope()
    Row(modifier = Modifier.fillMaxSize()) {
        WideNavigationRail(
            state = railState,
            header = {
                RailHeader(railState, onToggle = { scope.launch { railState.toggle() } })
            },
        ) {
            val expanded = railState.targetValue == WideNavigationRailValue.Expanded
            topLevelDestinations.forEach { destination ->
                RailNavigationDestination(destination, navigationState, navigator, railExpanded = expanded)
            }
        }
        NavigationContent(
            navigationState = navigationState,
            navigator = navigator,
            entryProvider = entryProvider,
            onExit = onExit,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
                    ),
                ),
        )
    }
}

@Composable
private fun ExpandedNavigationLayout(
    navigationState: NavigationState,
    navigator: AppNavigatorImpl,
    entryProvider: (NavKey) -> androidx.navigation3.runtime.NavEntry<NavKey>,
    onExit: () -> Unit,
) {
    PermanentNavigationDrawer(
        drawerContent = {
            PermanentDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                AppNavigationDrawerContent(navigationState, navigator)
            }
        },
    ) {
        NavigationContent(
            navigationState = navigationState,
            navigator = navigator,
            entryProvider = entryProvider,
            onExit = onExit,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.End + WindowInsetsSides.Bottom,
                    ),
                ),
        )
    }
}

@Composable
private fun NavigationContent(
    navigationState: NavigationState,
    navigator: AppNavigatorImpl,
    entryProvider: (NavKey) -> androidx.navigation3.runtime.NavEntry<NavKey>,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        NavDisplay(
            entries = navigationState.decoratedEntries(entryProvider),
            onBack = {
                if (!navigator.goBack()) onExit()
            },
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize(),
        )
    }
}
