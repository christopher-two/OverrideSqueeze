package org.override.squeeze.feature.settings.data

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.settings.domain.SettingsRepository
import org.override.squeeze.feature.settings.domain.model.AppSettings

class SettingsRepositoryImpl(
    private val appPreferences: AppPreferences,
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> = appPreferences.settings

    override suspend fun setAutoOptimize(enabled: Boolean) {
        appPreferences.setAutoOptimize(enabled)
    }

    override suspend fun setIncludeDownloads(enabled: Boolean) {
        appPreferences.setIncludeDownloads(enabled)
    }
}
