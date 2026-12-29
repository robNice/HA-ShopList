package de.robnice.homeshoplist.wear

import androidx.wear.tiles.TileService
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import de.robnice.homeshoplist.wear.data.PhoneListState
import de.robnice.homeshoplist.wear.tile.ShoppingTileService
import de.robnice.homeshoplist.wear.tile.TileRefreshWorker

class WearSettingsListenerService : WearableListenerService() {

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        if (WearSettingsStore(applicationContext).isScreenshotMode()) return
        dataEvents.forEach { event ->
            if (event.dataItem.uri.path == LIST_STATE_PATH) {
                if (event.type != DataEvent.TYPE_CHANGED) return@forEach
                val listState = DataMapItem.fromDataItem(event.dataItem).dataMap
                if (!PhoneListState.apply(applicationContext, listState)) {
                    runCatching { TileRefreshWorker.scheduleSync(applicationContext) }
                }
                return@forEach
            }
            if (event.dataItem.uri.path?.startsWith("/ha_settings") != true) return@forEach
            val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
            if (!WearSettingsStore(applicationContext).applyFromPhone(dataMap)) return@forEach
            runCatching {
                TileService.getUpdater(applicationContext)
                    .requestUpdate(ShoppingTileService::class.java)
            }
        }
    }

    companion object {
        const val LIST_STATE_PATH = "/list_state"
    }
}
