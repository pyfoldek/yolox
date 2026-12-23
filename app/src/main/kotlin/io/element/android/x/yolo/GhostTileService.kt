/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.x.yolo

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import io.element.android.libraries.yolo.YoloConfig

/** Quick Settings tile which turns the ghost mode on and off without opening the app. */
class GhostTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        YoloConfig.ghostMode.value = !YoloConfig.ghostMode.flow.value
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = if (YoloConfig.ghostMode.flow.value) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
