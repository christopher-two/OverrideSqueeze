package org.override.squeeze.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File
import okio.Path.Companion.toPath
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.override.squeeze.core.data.RoomSqueezeRepository
import org.override.squeeze.core.data.database.OptimizationRunDao
import org.override.squeeze.core.data.database.OverrideSqueezeDatabase
import org.override.squeeze.core.data.database.buildDatabase
import org.override.squeeze.core.data.preferences.AppPreferences
import org.override.squeeze.core.domain.SqueezeRepository
import org.override.squeeze.feature.home.HomeViewModel
import org.override.squeeze.feature.optimize.OptimizeViewModel
import org.override.squeeze.feature.result.ResultViewModel
import org.override.squeeze.feature.settings.SettingsViewModel

val appModule = module {
    single<DataStore<Preferences>> {
        val context = get<Context>()
        PreferenceDataStoreFactory.createWithPath {
            File(context.filesDir, "override_squeeze.preferences_pb")
                .absolutePath
                .toPath()
        }
    }

    single<OverrideSqueezeDatabase> {
        buildDatabase(get<Context>())
    }

    single<OptimizationRunDao> {
        get<OverrideSqueezeDatabase>().optimizationRunDao()
    }

    single { AppPreferences(get()) }
    single<SqueezeRepository> {
        RoomSqueezeRepository(
            optimizationRunDao = get(),
            appPreferences = get(),
        )
    }

    viewModel { HomeViewModel(get()) }
    viewModel { OptimizeViewModel(get()) }
    viewModel { ResultViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}
