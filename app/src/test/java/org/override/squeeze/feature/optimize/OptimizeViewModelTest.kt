package org.override.squeeze.feature.optimize

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.override.squeeze.FakeSqueezeRepository
import org.override.squeeze.MainDispatcherRule
import org.override.squeeze.core.domain.model.OptimizationResult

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
        val viewModel = OptimizeViewModel(repository)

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
        val viewModel = OptimizeViewModel(repository)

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
        val viewModel = OptimizeViewModel(repository)

        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isOptimizing)
        assertEquals("Unable to optimize", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun viewResultIntentEmitsEffectWhenResultExists() = runTest {
        val viewModel = OptimizeViewModel(FakeSqueezeRepository())
        viewModel.onIntent(OptimizeIntent.StartClicked)
        advanceUntilIdle()
        val effect = async { viewModel.effects.first() }

        viewModel.onIntent(OptimizeIntent.ViewResultClicked)

        assertEquals(OptimizeEffect.NavigateToResult, effect.await())
    }
}
