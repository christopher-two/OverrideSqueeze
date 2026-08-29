package org.override.squeeze.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.override.squeeze.core.domain.SqueezeRepository

class SettingsViewModel(
    private val repository: SqueezeRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = repository.observeSettings()
        .map { settings ->
            SettingsUiState(
                autoOptimize = settings.autoOptimize,
                includeDownloads = settings.includeDownloads,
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
                viewModelScope.launch {
                    repository.setAutoOptimize(intent.enabled)
                }
            }

            is SettingsIntent.IncludeDownloadsChanged -> {
                viewModelScope.launch {
                    repository.setIncludeDownloads(intent.enabled)
                }
            }
        }
    }
}
