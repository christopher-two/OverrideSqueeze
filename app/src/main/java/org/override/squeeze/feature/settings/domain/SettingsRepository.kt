package org.override.squeeze.feature.settings.domain

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.settings.domain.model.AppSettings

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>

    suspend fun setAutoOptimize(enabled: Boolean)

    suspend fun setIncludeDownloads(enabled: Boolean)
}
