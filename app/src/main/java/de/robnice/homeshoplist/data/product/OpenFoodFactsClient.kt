package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Product data as Open Food Facts returns it, reduced to what the app uses. */
data class OffProduct(
    val name: String?,
    val brand: String?,
    val quantity: String?,
    val categoryTags: List<String>,
    val imageUrl: String?
)

sealed interface OffLookup {
    data class Found(val product: OffProduct) : OffLookup
    data object NotFound : OffLookup
    /** No answer: no network, timeout, rate limit or server error. */
    data class Failed(val reason: String) : OffLookup
}

/**
 * Reads products from the Open Food Facts API (read only, no account).
 * Only the barcode goes to the server; see the privacy notes in the plan.
 */
class OpenFoodFactsClient(
    private val client: OkHttpClient = defaultClient()
) {

    suspend fun lookup(barcode: String, language: String): OffLookup = withContext(Dispatchers.IO) {
        val lang = language.lowercase().filter { it in 'a'..'z' }.take(3).ifBlank { "en" }
        val fields = listOf(
            "product_name",
            "product_name_$lang",
            "brands",
            "quantity",
            "categories_tags",
            "image_front_small_url"
        ).joinToString(",")
        val request = Request.Builder()
            .url("$BASE_URL/api/v3.6/product/$barcode.json?fields=$fields")
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                when (response.code) {
                    200, 404 -> parse(body, lang) ?: OffLookup.Failed("HTTP ${response.code}: unreadable answer")
                    else -> OffLookup.Failed("HTTP ${response.code}")
                }
            }
        } catch (e: IOException) {
            OffLookup.Failed(e.javaClass.simpleName)
        }
    }

    /** Saves the product image to [target]; false if that did not work. Only images of Open Food Facts. */
    suspend fun downloadImage(url: String, target: File): Boolean = withContext(Dispatchers.IO) {
        if (!isOffImageUrl(url)) return@withContext false
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val body = response.body
                val length = body.contentLength()
                if (length > MAX_IMAGE_BYTES) return@withContext false
                target.parentFile?.mkdirs()
                val temp = File(target.parentFile, target.name + ".tmp")
                var written = 0L
                body.byteStream().use { input ->
                    temp.outputStream().use { output ->
                        val buffer = ByteArray(8 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            written += read
                            if (written > MAX_IMAGE_BYTES) {
                                output.close()
                                temp.delete()
                                return@withContext false
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }
                if (written == 0L) {
                    temp.delete()
                    return@withContext false
                }
                target.delete()
                if (!temp.renameTo(target)) {
                    temp.delete()
                    return@withContext false
                }
                true
            }
        } catch (e: IOException) {
            false
        }
    }

    companion object {
        private const val BASE_URL = "https://world.openfoodfacts.org"
        const val USER_AGENT = "HomeShopList/" + BuildConfig.VERSION_NAME + " (hashoplist@robnice.de)"
        private const val MAX_IMAGE_BYTES = 1_000_000L

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .build()

        internal fun isOffImageUrl(url: String): Boolean =
            url.startsWith("https://images.openfoodfacts.org/") ||
                url.startsWith("https://static.openfoodfacts.org/")

        /** Reads an answer of the v3 product API; null if it is not one. */
        internal fun parse(body: String, language: String): OffLookup? {
            val root = try {
                JSONObject(body)
            } catch (e: JSONException) {
                return null
            }
            val resultId = root.optJSONObject("result")?.optString("id").orEmpty()
            val status = root.optString("status")
            val product = root.optJSONObject("product")
            if (resultId == "product_not_found" || (status == "failure" && product == null)) {
                return OffLookup.NotFound
            }
            if (product == null) return null

            val localizedName = product.optCleanString("product_name_$language")
            val name = localizedName ?: product.optCleanString("product_name")
            val brand = product.optCleanString("brands")
                ?.split(',')
                ?.map { it.trim() }
                ?.firstOrNull { it.isNotEmpty() }
            val tags = product.optJSONArray("categories_tags")?.let { array ->
                (0 until array.length()).mapNotNull { index ->
                    array.optString(index).trim().takeIf { it.isNotEmpty() && !it.contains(',') }
                }
            }.orEmpty()
            val imageUrl = product.optCleanString("image_front_small_url")?.takeIf { isOffImageUrl(it) }

            if (name == null && brand == null && imageUrl == null) {
                // A product without anything to show is as good as unknown
                return OffLookup.NotFound
            }
            return OffLookup.Found(
                OffProduct(
                    name = name,
                    brand = brand,
                    quantity = product.optCleanString("quantity"),
                    categoryTags = tags,
                    imageUrl = imageUrl
                )
            )
        }

        private fun JSONObject.optCleanString(key: String): String? {
            if (!has(key) || isNull(key)) return null
            return optString(key).replace(Regex("\\s+"), " ").trim().takeIf { it.isNotEmpty() }
        }
    }
}
