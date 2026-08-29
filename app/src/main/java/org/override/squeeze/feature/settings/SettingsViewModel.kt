package org.override.squeeze.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.override.squeeze.core.domain.SqueezeRepository

data class SettingsUiState(
    val autoOptimize: Boolean = true,
    val includeDownloads: Boolean = false,
)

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

    fun setAutoOptimize(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoOptimize(enabled) }
    }

    fun setIncludeDownloads(enabled: Boolean) {
        viewModelScope.launch { repository.setIncludeDownloads(enabled) }
    }
}
