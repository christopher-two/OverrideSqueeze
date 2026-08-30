package org.override.squeeze.feature.optimize.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.override.squeeze.core.navigation.AppNavigator

@Composable
fun OptimizeRoot(navigator: AppNavigator) {
    val viewModel = koinViewModel<OptimizeViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OptimizeEffect.NavigateToResult -> navigator.showResult()
            }
        }
    }

    OptimizeScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
    )
}
