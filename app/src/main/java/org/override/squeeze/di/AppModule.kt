package org.override.squeeze.di

import android.content.Context
import android.os.Environment
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toPath
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.override.squeeze.feature.optimize.data.FileOptimizationEngine
import org.override.squeeze.feature.optimize.data.RoomOptimizationRepository
import org.override.squeeze.feature.optimize.data.database.OptimizationRunDao
import org.override.squeeze.feature.optimize.data.database.OverrideSqueezeDatabase
import org.override.squeeze.feature.optimize.data.database.buildDatabase
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.usecase.ObserveOptimizationSummary
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization
import org.override.squeeze.feature.settings.data.AppPreferences
import org.override.squeeze.feature.settings.data.SettingsRepositoryImpl
import org.override.squeeze.feature.settings.domain.SettingsRepository
import org.override.squeeze.feature.settings.domain.usecase.ObserveSettings
import org.override.squeeze.feature.settings.domain.usecase.UpdateSettings
import org.override.squeeze.feature.home.presentation.HomeViewModel
import org.override.squeeze.feature.optimize.presentation.OptimizeViewModel
import org.override.squeeze.feature.result.presentation.ResultViewModel
import org.override.squeeze.feature.settings.presentation.SettingsViewModel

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

    single {
        val context = get<Context>()
        FileOptimizationEngine(
            cacheDir = context.cacheDir,
            downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            ioDispatcher = get(),
        )
    }

    single { AppPreferences(get()) }
    single<RoomOptimizationRepository> {
        RoomOptimizationRepository(
            optimizationRunDao = get(),
            optimizationEngine = get(),
        )
    }
    single<OptimizationRepository> { get<RoomOptimizationRepository>() }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single { ObserveOptimizationSummary(get()) }
    single { RunOptimization(get(), get()) }
    single { ObserveSettings(get()) }
    single { UpdateSettings(get()) }
    single<CoroutineDispatcher> { Dispatchers.IO }

    viewModel { HomeViewModel(get()) }
    viewModel { OptimizeViewModel(get(), get()) }
    viewModel { ResultViewModel(get()) }
    viewModel { SettingsViewModel(get(), get(), get()) }
}
