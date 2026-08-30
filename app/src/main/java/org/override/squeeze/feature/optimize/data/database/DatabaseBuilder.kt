package org.override.squeeze.feature.optimize.data.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

fun buildDatabase(context: Context): OverrideSqueezeDatabase {
    val appContext = context.applicationContext
    return Room.databaseBuilder<OverrideSqueezeDatabase>(
        context = appContext,
        name = appContext.getDatabasePath("override_squeeze.db").absolutePath,
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
