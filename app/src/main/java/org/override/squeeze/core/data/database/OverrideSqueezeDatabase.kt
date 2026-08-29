package org.override.squeeze.core.data.database

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [OptimizationRunEntity::class],
    version = 1,
)
abstract class OverrideSqueezeDatabase : RoomDatabase() {
    abstract fun optimizationRunDao(): OptimizationRunDao
}
