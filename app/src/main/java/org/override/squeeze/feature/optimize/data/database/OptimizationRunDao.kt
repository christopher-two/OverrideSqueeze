package org.override.squeeze.feature.optimize.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OptimizationRunDao {
    @Query("SELECT COUNT(*) FROM optimization_runs")
    fun observeTotalRuns(): Flow<Int>

    @Query("SELECT * FROM optimization_runs ORDER BY id DESC LIMIT 1")
    fun observeLatest(): Flow<OptimizationRunEntity?>

    @Insert
    suspend fun insert(run: OptimizationRunEntity)
}
