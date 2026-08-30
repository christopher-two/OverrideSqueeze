package org.override.squeeze.feature.optimize.data.database

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "optimization_runs")
data class OptimizationRunEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "files_optimized")
    val filesOptimized: Int,
    @ColumnInfo(name = "space_recovered_mb")
    val spaceRecoveredMb: Int,
    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Int,
)
