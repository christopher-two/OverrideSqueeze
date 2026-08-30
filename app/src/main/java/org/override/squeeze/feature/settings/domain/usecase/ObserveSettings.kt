package org.override.squeeze.feature.settings.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.settings.domain.SettingsRepository
import org.override.squeeze.feature.settings.domain.model.AppSettings

class ObserveSettings(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = repository.observeSettings()
}
