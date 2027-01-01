package org.override.squeeze.feature.optimize.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import org.koin.compose.viewmodel.koinViewModel
import org.override.squeeze.core.navigation.AppNavigator
import org.override.squeeze.core.navigation.IncomingImages

@Composable
fun OptimizeRoot(
    navigator: AppNavigator,
    incomingImages: IncomingImages? = null,
    onIncomingImagesConsumed: () -> Unit = {},
) {
    val viewModel = koinViewModel<OptimizeViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.onIntent(OptimizeIntent.ImagesSelected(uris.map { it.toString() }))
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OptimizeEffect.NavigateToResult -> navigator.showResult()
            }
        }
    }

    LaunchedEffect(incomingImages?.requestId) {
        val request = incomingImages ?: return@LaunchedEffect
        viewModel.onIntent(OptimizeIntent.ImagesSelected(request.uris))
        onIncomingImagesConsumed()
    }

    OptimizeScreen(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onPickImages = {
            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onDismissSheet = viewModel::dismissResultSheet,
    )
}
