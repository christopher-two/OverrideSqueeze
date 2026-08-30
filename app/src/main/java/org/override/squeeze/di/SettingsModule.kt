package org.override.squeeze.di

import org.koin.dsl.module
import org.override.squeeze.feature.settings.data.AppPreferences
import org.override.squeeze.feature.settings.data.SettingsRepositoryImpl
import org.override.squeeze.feature.settings.domain.SettingsRepository
import org.override.squeeze.feature.settings.domain.usecase.ObserveSettings
import org.override.squeeze.feature.settings.domain.usecase.UpdateSettings

val settingsModule = module {
    single { AppPreferences(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single { ObserveSettings(get()) }
    single { UpdateSettings(get()) }
}
