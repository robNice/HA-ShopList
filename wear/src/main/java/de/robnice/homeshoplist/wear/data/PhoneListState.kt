package de.robnice.homeshoplist.wear.data

import android.content.Context
import androidx.wear.tiles.TileService
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.Wearable
import de.robnice.homeshoplist.wear.WearSettingsStore
import de.robnice.homeshoplist.wear.tile.ShoppingTileService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/** Takes over the list that the phone app sends (path /list_state), and asks for it. */
object PhoneListState {

    /** Must match WearSettingsSyncService on the phone. */
    private const val REQUEST_LIST_PATH = "/request_list"

    /**
     * Asks the phone to load and send the list, for when Home Assistant is not reachable from the
     * watch but maybe from the phone (e.g. with a VPN). Also wakes up the closed phone app, even in
     * battery saver. Does nothing if the phone is not connected.
     */
    suspend fun request(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            Tasks.await(Wearable.getNodeClient(context).connectedNodes, TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .forEach { node ->
                    Tasks.await(
                        Wearable.getMessageClient(context).sendMessage(node.id, REQUEST_LIST_PATH, null),
                        TIMEOUT_SECONDS,
                        TimeUnit.SECONDS
                    )
                }
        }
        Unit
    }

    private const val TIMEOUT_SECONDS = 10L

    /**
     * Stores the list and updates the tile. Returns false if the watch should load the list itself:
     * the phone app is an older version, or the list is too long to be sent.
     */
    fun apply(context: Context, dataMap: DataMap): Boolean {
        val store = WearSettingsStore(context)
        val settings = store.getSettings() ?: return true
        val entity = dataMap.getString("todo_entity") ?: return true
        // Another list: the switch on one of the two devices has not arrived on the other one yet.
        // It is stored as well, but only the current list counts for the tile
        val isCurrent = entity == settings.entity

        val items = dataMap.getString("items")
        if (items == null) {
            if (isCurrent && dataMap.containsKey("open_count")) {
                val total = if (dataMap.containsKey("total_count")) dataMap.getInt("total_count") else -1
                saveCount(context, store, dataMap.getInt("open_count"), total)
            }
            return !isCurrent
        }
        if (dataMap.getString("ha_url") != settings.url) return true

        val stored = WearListSync(context, settings.copy(entity = entity))
            .applyFromPhone(items, dataMap.getLong("loaded_at", 0L))
        if (isCurrent && stored != null) saveCount(context, store, stored.count { !it.complete }, stored.size)
        return true
    }

    private fun saveCount(context: Context, store: WearSettingsStore, open: Int, total: Int) {
        if (!store.saveOpenCount(open, total)) return
        runCatching {
            TileService.getUpdater(context.applicationContext).requestUpdate(ShoppingTileService::class.java)
        }
    }
}
