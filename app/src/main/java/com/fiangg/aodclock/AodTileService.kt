package com.fiangg.aodclock

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class AodTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refresh()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        if (!AodController.canWrite(this)) {
            // No permission yet: open the app, it shows the one-time setup.
            val intent = Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pending = PendingIntent.getActivity(
                    this, 0, intent, PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pending)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
            return
        }
        AodController.setOn(this, !AodController.isOn(this))
        refresh()
    }

    private fun refresh() {
        val tile = qsTile ?: return
        val allowed = AodController.canWrite(this)
        val on = AodController.isOn(this)
        tile.label = "AOD"
        tile.state = if (allowed && on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                !allowed -> "Setup needed"
                on -> "On"
                else -> "Off"
            }
        }
        tile.updateTile()
    }
}
