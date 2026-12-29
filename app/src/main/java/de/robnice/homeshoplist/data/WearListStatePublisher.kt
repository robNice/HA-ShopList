package de.robnice.homeshoplist.data

import android.content.Context
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import de.robnice.homeshoplist.model.ShoppingItem
import de.robnice.homeshoplist.util.Debug
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Sends the current list to a paired watch. The watch stores it even if its app is closed, so it is
 * up to date when the phone stays at home. If the watch is not connected right now, it gets the
 * latest list as soon as it is connected again.
 */
class WearListStatePublisher(context: Context) {

    private val appContext = context.applicationContext

    /**
     * [loadedAt]: when [items] were received from Home Assistant (epoch millis). The watch ignores
     * the list if it has a newer one. An unchanged list is sent without hurry, which saves battery,
     * unless the watch is waiting for it ([urgent]).
     */
    suspend fun publish(
        baseUrl: String,
        todoEntity: String,
        items: List<ShoppingItem>,
        loadedAt: Long,
        urgent: Boolean = false
    ) = withContext(Dispatchers.IO) {
        if (!WearAvailability.isAvailable(appContext)) return@withContext
        val encoded = encodeItems(items)
        val content = "$baseUrl|$todoEntity|$encoded".hashCode()
        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val changed = !prefs.contains(KEY_CONTENT) || prefs.getInt(KEY_CONTENT, 0) != content

        val request = PutDataMapRequest.create(PATH).apply {
            dataMap.putString("ha_url", baseUrl)
            dataMap.putString("todo_entity", todoEntity)
            dataMap.putInt("open_count", items.count { !it.complete })
            dataMap.putInt("total_count", items.size)
            dataMap.putLong("loaded_at", loadedAt)
            // Without the items, the watch loads the list itself
            if (encoded.toByteArray().size <= MAX_ITEMS_BYTES) dataMap.putString("items", encoded)
        }.asPutDataRequest()
        if (changed || urgent) request.setUrgent()

        runCatching {
            // Wait for it: Android may end the app as soon as a background job is done
            Tasks.await(
                Wearable.getDataClient(appContext).putDataItem(request),
                PUT_TIMEOUT_SECONDS,
                TimeUnit.SECONDS
            )
            prefs.edit().putInt(KEY_CONTENT, content).apply()
            Debug.log("WEAR: list published items=${items.size} changed=$changed")
        }.onFailure { Debug.log("WEAR: publishing list failed: ${it.message}") }
        Unit
    }

    companion object {
        const val PATH = "/list_state"
        private const val PREFS = "wear_list_state"
        private const val KEY_CONTENT = "content"
        private const val PUT_TIMEOUT_SECONDS = 10L

        /** A data item may have 100 KB at most. */
        private const val MAX_ITEMS_BYTES = 80_000

        /** Must match the format of WearListSync on the watch. */
        internal fun encodeItems(items: List<ShoppingItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("name", item.name)
                        .put("complete", item.complete)
                        .put("area", item.area?.key ?: JSONObject.NULL)
                )
            }
            return array.toString()
        }
    }
}
