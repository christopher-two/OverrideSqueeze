package org.override.squeeze.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okio.Path.Companion.toPath
import org.koin.dsl.module
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.override.squeeze.feature.optimize.data.database.OptimizationRunDao
import org.override.squeeze.feature.optimize.data.database.OverrideSqueezeDatabase

val coreDataModule = module {
    single<DataStore<Preferences>> {
        val context = get<Context>()
        androidx.datastore.preferences.core.PreferenceDataStoreFactory.createWithPath {
            File(context.filesDir, "override_squeeze.preferences_pb").absolutePath.toPath()
        }
    }
    single<OverrideSqueezeDatabase> {
        val context = get<Context>().applicationContext
        Room.databaseBuilder<OverrideSqueezeDatabase>(
            context = context,
            name = context.getDatabasePath("override_squeeze.db").absolutePath,
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single<OptimizationRunDao> { get<OverrideSqueezeDatabase>().optimizationRunDao() }
    single<CoroutineDispatcher> { Dispatchers.IO }
}
