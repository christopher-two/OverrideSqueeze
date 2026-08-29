package org.override.squeeze.feature.home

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
import org.override.squeeze.core.domain.model.OptimizationResult
import org.override.squeeze.core.domain.model.OptimizationSummary

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun mapsSummaryToUiState() = runTest {
        val repository = FakeSqueezeRepository(
            initialSummary = OptimizationSummary(
                totalRuns = 3,
                lastResult = OptimizationResult(
                    filesOptimized = 12,
                    spaceRecoveredMb = 34,
                    durationSeconds = 5,
                ),
            ),
        )
        val viewModel = HomeViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }

        advanceUntilIdle()

        assertEquals(
            HomeUiState(
                totalRuns = 3,
                filesOptimized = 12,
                spaceRecoveredMb = 34,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun navigationIntentEmitsEffect() = runTest {
        val viewModel = HomeViewModel(FakeSqueezeRepository())
        val effect = async { viewModel.effects.first() }

        viewModel.onIntent(HomeIntent.SettingsClicked)

        assertEquals(HomeEffect.NavigateToSettings, effect.await())
    }
}
