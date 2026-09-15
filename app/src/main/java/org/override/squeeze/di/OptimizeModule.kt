package org.override.squeeze.di

import android.os.Environment
import java.io.File
import org.koin.dsl.module
import org.override.squeeze.feature.optimize.data.FileOptimizationEngine
import org.override.squeeze.feature.optimize.data.RoomOptimizationRepository
import org.override.squeeze.feature.optimize.data.database.OptimizationRunDao
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.usecase.ObserveOptimizationSummary
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization

val optimizeModule = module {
    single {
        val context = get<android.content.Context>()
        FileOptimizationEngine(
            cacheDir = context.cacheDir,
            downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            ioDispatcher = get(),
        )
    }
    single<RoomOptimizationRepository> {
        RoomOptimizationRepository(
            optimizationRunDao = get<OptimizationRunDao>(),
            optimizationEngine = get(),
        )
    }
    single<OptimizationRepository> { get<RoomOptimizationRepository>() }
    single { ObserveOptimizationSummary(get()) }
    single { RunOptimization(get(), get()) }
}
