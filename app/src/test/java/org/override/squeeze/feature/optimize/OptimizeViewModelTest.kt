@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.override.squeeze.feature.optimize.presentation

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.override.squeeze.FakeSqueezeRepository
import org.override.squeeze.MainDispatcherRule
import org.override.squeeze.feature.optimize.domain.ImageOptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.OptimizedImage
import org.override.squeeze.feature.optimize.domain.usecase.ObserveLatestImageBatch
import org.override.squeeze.feature.optimize.domain.usecase.OptimizeImages
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization

class OptimizeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun successfulOptimizationUpdatesState() = runTest {
        val result = OptimizationResult(
            filesOptimized = 20,
            spaceRecoveredMb = 80,
            durationSeconds = 9,
        )
        val repository = FakeSqueezeRepository().apply {
            optimizationResult = result
        }
        val viewModel = OptimizeViewModel(
            runOptimization = RunOptimization(repository, repository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()

        assertEquals(
            OptimizeUiState(
                isOptimizing = false,
                result = result,
            ),
            viewModel.uiState.value,
        )
        assertEquals(1, repository.optimizationCalls)
    }

    @Test
    fun secondStartIntentIsIgnoredWhileOptimizing() = runTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeSqueezeRepository().apply {
            optimizationGate = gate
        }
        val viewModel = OptimizeViewModel(
            runOptimization = RunOptimization(repository, repository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()
        viewModel.onIntent(OptimizeIntent.StartClicked)

        assertTrue(viewModel.uiState.value.isOptimizing)
        assertEquals(1, repository.optimizationCalls)

        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isOptimizing)
    }

    @Test
    fun failedOptimizationExposesErrorInState() = runTest {
        val repository = FakeSqueezeRepository().apply {
            optimizationError = IllegalStateException("Unable to optimize")
        }
        val viewModel = OptimizeViewModel(
            runOptimization = RunOptimization(repository, repository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isOptimizing)
        assertEquals("Unable to optimize", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun viewResultIntentEmitsEffectWhenResultExists() = runTest {
        val viewModel = OptimizeViewModel(
            runOptimization = RunOptimization(FakeSqueezeRepository(), FakeSqueezeRepository()),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )
        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()
        val effect = async { viewModel.effects.first() }

        viewModel.onIntent(OptimizeIntent.ViewResultClicked)

        assertEquals(OptimizeEffect.NavigateToResult, effect.await())
    }

    @Test
    fun selectedImagesAreOptimizedAndExposedInState() = runTest {
        val batch = ImageOptimizationBatch(
            completedAt = 1L,
            images = listOf(
                OptimizedImage(
                    originalName = "photo.jpg",
                    originalUri = "content://input/1",
                    optimizedUri = "file:///output/1.webp",
                    originalBytes = 2_097_152L,
                    optimizedBytes = 1_048_576L,
                    originalWidth = 1920,
                    originalHeight = 1080,
                    optimizedWidth = 1920,
                    optimizedHeight = 1080,
                    removedMetadata = listOf("EXIF"),
                ),
            ),
        )
        var receivedUris: List<String> = emptyList()
        val imageRepository = object : ImageOptimizationRepository {
            override suspend fun optimize(uris: List<String>): ImageOptimizationBatch {
                receivedUris = uris
                return batch
            }

            override fun observeLatestBatch(): Flow<ImageOptimizationBatch?> = MutableStateFlow(null)
        }
        val viewModel = OptimizeViewModel(
            runOptimization = RunOptimization(FakeSqueezeRepository(), FakeSqueezeRepository()),
            optimizeImages = OptimizeImages(imageRepository),
            observeLatestImageBatch = ObserveLatestImageBatch(imageRepository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        viewModel.onIntent(OptimizeIntent.ImagesSelected(listOf("content://input/1")))
        advanceUntilIdle()

        assertEquals(listOf("content://input/1"), receivedUris)
        assertFalse(viewModel.uiState.value.isOptimizing)
        assertTrue(viewModel.uiState.value.showResultSheet)
        assertEquals(batch, viewModel.uiState.value.latestBatch)
        assertEquals(1, viewModel.uiState.value.result?.filesOptimized)
        assertEquals(1, viewModel.uiState.value.result?.spaceRecoveredMb)
    }

    @Test
    fun cancellationIsNotExposedAsAnOptimizationFailure() = runTest {
        val repository = FakeSqueezeRepository().apply {
            optimizationError = CancellationException("cancelled")
        }
        val viewModel = OptimizeViewModel(
            runOptimization = RunOptimization(repository, repository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )

        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isOptimizing)
        assertFalse(viewModel.uiState.value.hasError)
        assertEquals(null, viewModel.uiState.value.errorMessage)
    }
}
