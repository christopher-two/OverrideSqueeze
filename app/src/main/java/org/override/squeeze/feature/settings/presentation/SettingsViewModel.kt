package org.override.squeeze.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.override.squeeze.feature.settings.domain.usecase.ObserveSettings
import org.override.squeeze.feature.settings.domain.usecase.UpdateSettings

class SettingsViewModel(
    observeSettings: ObserveSettings,
    private val updateSettings: UpdateSettings,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val saveError = MutableStateFlow<Throwable?>(null)
    private val persistMutex = Mutex()

    val uiState: StateFlow<SettingsUiState> = combine(
        observeSettings(),
        saveError,
    ) { settings, error ->
        SettingsUiState(
            autoOptimize = settings.autoOptimize,
            includeDownloads = settings.includeDownloads,
            errorMessage = error?.message,
            hasError = error != null,
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(),
        )

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.AutoOptimizeChanged -> {
                persist { updateSettings.setAutoOptimize(intent.enabled) }
            }

            is SettingsIntent.IncludeDownloadsChanged -> {
                persist { updateSettings.setIncludeDownloads(intent.enabled) }
            }
        }
    }

    private fun persist(update: suspend () -> Unit) {
        saveError.value = null
        viewModelScope.launch {
            try {
                withContext(ioDispatcher) {
                    persistMutex.withLock { update() }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                saveError.value = error
            }
        }
    }
}
