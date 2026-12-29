package de.robnice.homeshoplist.data

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import de.robnice.homeshoplist.data.dto.TodoGetItemsRequest
import de.robnice.homeshoplist.model.ShoppingItem
import de.robnice.homeshoplist.util.Debug
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

/**
 * Loads the list and sends it to the watch while the phone app is closed: regularly, and when the
 * watch asks for it because it cannot reach Home Assistant itself. In battery saver, Android does
 * not start the regular job; a request of the watch still works then.
 */
class WearListSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val requested = inputData.getBoolean(KEY_REQUESTED, false)
        if (!requested && hasWatchApp(applicationContext) != true) return Result.success()

        val config = ListConfig.observe(SettingsDataStore(applicationContext)).first()
        if (config.offlineMode || config.haUrl.isBlank() || config.haToken.isBlank() || config.todoEntity.isBlank()) {
            return Result.success()
        }

        // Taken before loading: changes made meanwhile may be missing in the answer
        var loadedAt = System.currentTimeMillis()
        var items = load(config)
        // Android may allow the network only shortly after the start of the job
        for (delayMillis in RETRY_DELAYS_MILLIS) {
            if (items != null) break
            delay(delayMillis)
            loadedAt = System.currentTimeMillis()
            items = load(config)
        }
        Debug.log("WEAR: list worker requested=$requested loaded=${items != null}")
        if (items != null) {
            WearListStatePublisher(applicationContext)
                .publish(config.haUrl, config.todoEntity, items, loadedAt, urgent = requested)
        }
        // Also if it failed: the next regular run comes soon enough. A retry would wait longer and longer
        return Result.success()
    }

    private suspend fun load(config: ListConfig): List<ShoppingItem>? = try {
        withTimeoutOrNull(LOAD_TIMEOUT_MILLIS) {
            val payload = HaServiceFactory.create(config.haUrl).getTodoItemsRaw(
                token = "Bearer ${config.haToken.trim()}",
                body = TodoGetItemsRequest(entity_id = config.todoEntity)
            )
            withContext(Dispatchers.IO) {
                parseTodoItemsFromServiceResponsePayload(payload.string(), config.todoEntity)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Debug.log("WEAR: loading list failed: ${e.message}")
        null
    }

    companion object {
        private const val WORK_NAME = "wear-list-sync"
        private const val REQUEST_WORK_NAME = "wear-list-request"
        private const val KEY_REQUESTED = "requested"
        private const val LOAD_TIMEOUT_MILLIS = 20_000L
        private val RETRY_DELAYS_MILLIS = longArrayOf(3_000, 5_000, 10_000)

        /** Declared by the watch app in res/values/wear.xml. */
        private const val WATCH_CAPABILITY = "homeshoplist_watch_list"

        private val networkConstraint =
            Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        /** Whether a paired watch has the watch app, also if it is not connected; null if unknown. */
        private suspend fun hasWatchApp(context: Context): Boolean? = withContext(Dispatchers.IO) {
            if (!WearAvailability.isAvailable(context)) return@withContext false
            runCatching {
                Tasks.await(
                    Wearable.getCapabilityClient(context)
                        .getCapability(WATCH_CAPABILITY, CapabilityClient.FILTER_ALL),
                    10, TimeUnit.SECONDS
                ).nodes.isNotEmpty()
            }.getOrNull()
        }

        /** Turns the regular updates on if there is a watch with the app, otherwise off. */
        suspend fun schedule(context: Context) {
            val appContext = context.applicationContext
            val workManager = WorkManager.getInstance(appContext)
            when (hasWatchApp(appContext)) {
                true -> workManager.enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    // 15 minutes is the shortest interval WorkManager allows for periodic work
                    PeriodicWorkRequestBuilder<WearListSyncWorker>(15, TimeUnit.MINUTES)
                        .setConstraints(networkConstraint)
                        .build()
                )
                false -> workManager.cancelUniqueWork(WORK_NAME)
                null -> Unit
            }
        }

        /** The watch waits for the list: load and send it right away. */
        fun request(context: Context) {
            val builder = OneTimeWorkRequestBuilder<WearListSyncWorker>()
                .setConstraints(networkConstraint)
                .setInputData(workDataOf(KEY_REQUESTED to true))
            // Before Android 12 this would need a notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            }
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(REQUEST_WORK_NAME, ExistingWorkPolicy.KEEP, builder.build())
        }
    }
}
