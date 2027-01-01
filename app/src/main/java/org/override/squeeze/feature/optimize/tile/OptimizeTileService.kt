package org.override.squeeze.feature.optimize.tile

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import org.override.squeeze.R
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization

class OptimizeTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.let { tile ->
            tile.label = getString(R.string.tile_optimize_label)
            if (tile.state == Tile.STATE_UNAVAILABLE) {
                tile.state = Tile.STATE_INACTIVE
            }
            if (tile.state != Tile.STATE_ACTIVE) {
                tile.subtitle = getString(R.string.tile_optimize_ready)
            }
            tile.updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val tile = qsTile ?: return
        if (tile.state == Tile.STATE_ACTIVE) return
        tile.state = Tile.STATE_ACTIVE
        tile.subtitle = getString(R.string.tile_optimize_running)
        tile.updateTile()

        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    GlobalContext.get().get<RunOptimization>()()
                }
            }.getOrNull()
            val message = if (result != null) {
                getString(R.string.tile_optimize_result, result.filesOptimized, result.spaceRecoveredMb)
            } else {
                getString(R.string.tile_optimize_failed)
            }
            qsTile?.let { current ->
                current.state = Tile.STATE_INACTIVE
                current.subtitle = message
                current.updateTile()
            }
            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
