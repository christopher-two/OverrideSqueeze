@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.override.squeeze.feature.result.presentation

import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.override.squeeze.FakeSqueezeRepository
import org.override.squeeze.MainDispatcherRule
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.OptimizationSummary
import org.override.squeeze.feature.optimize.domain.usecase.ObserveOptimizationSummary

class ResultViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun mapsSummaryToUiState() = runTest {
        val result = OptimizationResult(
            filesOptimized = 7,
            spaceRecoveredMb = 11,
            durationSeconds = 4,
        )
        val viewModel = ResultViewModel(
            ObserveOptimizationSummary(
                FakeSqueezeRepository(
                    initialSummary = OptimizationSummary(
                        totalRuns = 2,
                        lastResult = result,
                    ),
                ),
            ),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }

        advanceUntilIdle()

        assertEquals(ResultUiState(totalRuns = 2, lastResult = result), viewModel.uiState.value)
    }

    @Test
    fun navigationIntentEmitsEffect() = runTest {
        val viewModel = ResultViewModel(ObserveOptimizationSummary(FakeSqueezeRepository()))
        val effect = async { viewModel.effects.first() }

        viewModel.onIntent(ResultIntent.GoToOptimizeClicked)

        assertEquals(ResultEffect.NavigateToOptimize, effect.await())
    }
}
