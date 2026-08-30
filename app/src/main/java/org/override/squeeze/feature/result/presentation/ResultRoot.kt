package org.override.squeeze.feature.result.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.override.squeeze.core.navigation.AppNavigator

@Composable
fun ResultRoot(navigator: AppNavigator) {
    val viewModel = koinViewModel<ResultViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ResultEffect.NavigateToOptimize -> navigator.showOptimize()
            }
        }
    }

    ResultScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
    )
}
