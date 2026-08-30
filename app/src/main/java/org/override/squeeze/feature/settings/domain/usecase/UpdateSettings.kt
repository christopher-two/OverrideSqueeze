package org.override.squeeze.feature.settings.domain.usecase

import org.override.squeeze.feature.settings.domain.SettingsRepository

class UpdateSettings(
    private val repository: SettingsRepository,
) {
    suspend fun setAutoOptimize(enabled: Boolean) {
        repository.setAutoOptimize(enabled)
    }

    suspend fun setIncludeDownloads(enabled: Boolean) {
        repository.setIncludeDownloads(enabled)
    }
}
