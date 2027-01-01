package org.override.squeeze.di

import android.content.Context
import android.os.Environment
import org.koin.dsl.module
import org.override.squeeze.feature.optimize.data.FileOptimizationEngine
import org.override.squeeze.feature.optimize.data.ImageOptimizationEngine
import org.override.squeeze.feature.optimize.data.ImageOptimizationRepositoryImpl
import org.override.squeeze.feature.optimize.data.RoomOptimizationRepository
import org.override.squeeze.feature.optimize.data.database.OptimizationRunDao
import org.override.squeeze.feature.optimize.domain.ImageOptimizationRepository
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.usecase.ObserveLatestImageBatch
import org.override.squeeze.feature.optimize.domain.usecase.ObserveOptimizationSummary
import org.override.squeeze.feature.optimize.domain.usecase.OptimizeImages
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization

val optimizeModule = module {
    single {
        val context = get<Context>()
        FileOptimizationEngine(
            cacheDir = context.cacheDir,
            downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            ioDispatcher = get(),
        )
    }
    single {
        val context = get<Context>()
        ImageOptimizationEngine(
            contentResolver = context.contentResolver,
            cacheDir = context.cacheDir,
            resources = context.resources,
            ioDispatcher = get(),
        )
    }
    single<ImageOptimizationRepository> { ImageOptimizationRepositoryImpl(get(), get()) }
    single { OptimizeImages(get(), get()) }
    single { ObserveLatestImageBatch(get()) }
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
