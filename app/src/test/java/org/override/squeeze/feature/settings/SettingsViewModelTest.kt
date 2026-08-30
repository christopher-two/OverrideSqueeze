@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.override.squeeze.feature.settings.presentation

import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.override.squeeze.FakeSqueezeRepository
import org.override.squeeze.MainDispatcherRule
import org.override.squeeze.feature.settings.domain.model.AppSettings
import org.override.squeeze.feature.settings.domain.usecase.ObserveSettings
import org.override.squeeze.feature.settings.domain.usecase.UpdateSettings

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun mapsSettingsToUiState() = runTest {
        val repository = FakeSqueezeRepository(
            initialSettings = AppSettings(
                autoOptimize = false,
                includeDownloads = true,
            ),
        )
        val viewModel = SettingsViewModel(
            observeSettings = ObserveSettings(repository),
            updateSettings = UpdateSettings(repository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }

        advanceUntilIdle()

        assertEquals(
            SettingsUiState(autoOptimize = false, includeDownloads = true),
            viewModel.uiState.value,
        )
    }

    @Test
    fun settingIntentsArePersisted(): Unit = runTest {
        val repository = FakeSqueezeRepository()
        val viewModel = SettingsViewModel(
            observeSettings = ObserveSettings(repository),
            updateSettings = UpdateSettings(repository),
            ioDispatcher = UnconfinedTestDispatcher(testScheduler),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }

        viewModel.onIntent(SettingsIntent.AutoOptimizeChanged(false))
        viewModel.onIntent(SettingsIntent.IncludeDownloadsChanged(true))
        advanceUntilIdle()

        assertEquals(listOf(false), repository.autoOptimizeUpdates)
        assertEquals(listOf(true), repository.includeDownloadsUpdates)
        assertEquals(
            SettingsUiState(autoOptimize = false, includeDownloads = true),
            viewModel.uiState.value,
        )
    }
}
