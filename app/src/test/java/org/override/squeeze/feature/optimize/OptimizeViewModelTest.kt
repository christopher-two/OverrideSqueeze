@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.override.squeeze.feature.optimize.presentation

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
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
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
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
