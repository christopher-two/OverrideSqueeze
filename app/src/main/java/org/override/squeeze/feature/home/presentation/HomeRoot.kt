package org.override.squeeze.feature.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.override.squeeze.core.navigation.AppNavigator

@Composable
fun HomeRoot(navigator: AppNavigator) {
    val viewModel = koinViewModel<HomeViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToOptimize -> navigator.showOptimize()
                HomeEffect.NavigateToResult -> navigator.showResult()
                HomeEffect.NavigateToSettings -> navigator.showSettings()
            }
        }
    }

    HomeScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
    )
}
