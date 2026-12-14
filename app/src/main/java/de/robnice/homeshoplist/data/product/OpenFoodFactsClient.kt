package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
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
    val imageUrl: String?,
    /** Uncropped photo behind the front image, see [OpenFoodFactsClient.photoUrlFrom]. */
    val photoUrl: String? = null,
    /** The database that has the product ("food", "beauty", "petfood", "product"). */
    val productType: String = OffProject.FOOD.productType
)

sealed interface OffLookup {
    data class Found(val product: OffProduct) : OffLookup
    data object NotFound : OffLookup
    /** No answer: no network, timeout, rate limit or server error. */
    data class Failed(val reason: String) : OffLookup
}

/** One product in a search result; enough to choose it, the details come with the product request. */
data class OffSearchHit(
    val barcode: String,
    val name: String?,
    val brand: String?,
    val quantity: String?,
    /** Small front image (image server of Open Food Facts); loaded only for the rows on screen. */
    val imageUrl: String? = null
)

sealed interface OffSearch {
    /** Page [page] (from 1) of [pageCount]; [count] products match in total. */
    data class Page(val hits: List<OffSearchHit>, val page: Int, val pageCount: Int, val count: Int) : OffSearch
    /** The app's own limit: the user searched a lot just now; the next search is possible in [waitMillis]. */
    data class Throttled(val waitMillis: Long) : OffSearch
    /** Open Food Facts answered 429 or 503 (too many requests, or overloaded); paused for [waitMillis]. */
    data class ServerBusy(val waitMillis: Long) : OffSearch
    /** No answer: no network, timeout or server error. */
    data class Failed(val reason: String) : OffSearch
}

/**
 * Reads products from the Open Food Facts API (read only, no account).
 * Only the barcode goes to the server; see the privacy notes in the plan.
 */
class OpenFoodFactsClient(
    private val client: OkHttpClient = defaultClient(),
    /** Pictures may be large and the image server slow: more time than for the API. */
    private val imageClient: OkHttpClient = imageDownloadClient(),
    private val limiter: RequestLimiter = RequestLimiter(MAX_PRODUCT_REQUESTS_PER_MINUTE, 60_000L),
    /** The full-text search is slow; it gets more time than a product request. */
    private val searchClient: OkHttpClient = searchClient(),
    /** Searches have their own, lower limit at Open Food Facts. */
    private val searchLimiter: RequestLimiter = RequestLimiter(MAX_SEARCH_REQUESTS_PER_MINUTE, 60_000L)
) {

    /**
     * Full-text search by product name, one page of [pageSize] products. Only on request of the
     * user (a "Search" button), never while typing: Open Food Facts blocks search-as-you-type.
     * Only the search words go to the server.
     */
    suspend fun search(
        query: String,
        language: String,
        page: Int,
        pageSize: Int = SEARCH_PAGE_SIZE
    ): OffSearch = withContext(Dispatchers.IO) {
        val terms = query.trim().replace(Regex("\\s+"), " ").take(MAX_SEARCH_LENGTH)
        if (terms.isEmpty()) return@withContext OffSearch.Page(emptyList(), 1, 0, 0)
        searchBlocked()?.let { return@withContext it }
        if (!searchLimiter.tryAcquire()) return@withContext searchBlocked() ?: OffSearch.Throttled(1_000L)
        val lang = language.lowercase().filter { it in 'a'..'z' }.take(3).ifBlank { "en" }
        val url = "$BASE_URL/cgi/search.pl".toHttpUrl().newBuilder()
            .addQueryParameter("search_terms", terms)
            .addQueryParameter("search_simple", "1")
            .addQueryParameter("action", "process")
            .addQueryParameter("json", "1")
            .addQueryParameter("page", page.coerceAtLeast(1).toString())
            .addQueryParameter("page_size", pageSize.toString())
            .addQueryParameter("fields", "code,product_name,product_name_$lang,brands,quantity,image_front_small_url")
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()
        sendSearch(request, lang, page, pageSize)?.let { return@withContext it }
        // 503: the search refuses for a moment, mostly not because of us; one more try shortly after
        delay(SEARCH_RETRY_DELAY_MS)
        if (!searchLimiter.tryAcquire()) return@withContext searchBlocked() ?: OffSearch.Throttled(1_000L)
        sendSearch(request, lang, page, pageSize)?.let { return@withContext it }
        searchLimiter.pause(SEARCH_UNAVAILABLE_PAUSE_MS)
        OffSearch.ServerBusy(SEARCH_UNAVAILABLE_PAUSE_MS)
    }

    /** One search request; null if the server answered 503 (unavailable). */
    private fun sendSearch(request: Request, lang: String, page: Int, pageSize: Int): OffSearch? = try {
        searchClient.newCall(request).execute().use { response ->
            when (response.code) {
                200 -> parseSearch(response.body.string(), lang, page, pageSize)
                    ?: OffSearch.Failed("HTTP 200: unreadable answer")
                429 -> {
                    // Too many requests from this address: a long pause
                    searchLimiter.pause(SERVER_BUSY_PAUSE_MS)
                    OffSearch.ServerBusy(SERVER_BUSY_PAUSE_MS)
                }
                503 -> null
                else -> OffSearch.Failed("HTTP ${response.code}")
            }
        }
    } catch (e: IOException) {
        OffSearch.Failed(e.javaClass.simpleName)
    }


    suspend fun lookup(barcode: String, language: String): OffLookup = withContext(Dispatchers.IO) {
        // Open Food Facts bans IP addresses that exceed its limits; never ask more often than allowed
        if (!limiter.tryAcquire()) {
            return@withContext OffLookup.Failed("local rate limit")
        }
        val lang = language.lowercase().filter { it in 'a'..'z' }.take(3).ifBlank { "en" }
        val fields = listOf(
            "product_name",
            "product_name_$lang",
            "brands",
            "quantity",
            "categories_tags",
            "image_front_small_url",
            // Only to find the uncropped photo behind the front image
            "images"
        ).joinToString(",")
        val request = Request.Builder()
            // "all": products of the other databases of the association are redirected there
            .url("$BASE_URL/api/v3.6/product/$barcode.json?product_type=all&fields=$fields")
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                when (response.code) {
                    200, 404 -> when (val answer = parse(body, lang)) {
                        // After a redirect the answer comes from the database that has the product
                        is OffLookup.Found -> OffProject.ofHost(response.request.url.host)
                            ?.let { answer.copy(product = answer.product.copy(productType = it.productType)) }
                            ?: answer
                        null -> OffLookup.Failed("HTTP ${response.code}: unreadable answer")
                        else -> answer
                    }
                    429, 503 -> {
                        // The server is at its limit (or ours): no further requests for a while
                        limiter.pause(SERVER_BUSY_PAUSE_MS)
                        OffLookup.Failed("HTTP ${response.code}")
                    }
                    else -> OffLookup.Failed("HTTP ${response.code}")
                }
            }
        } catch (e: IOException) {
            OffLookup.Failed(e.javaClass.simpleName)
        }
    }

    /**
     * Why a search cannot be sent right now, with the time to wait; null if it can. For the
     * search dialog, so that it shows the waiting time before the user taps "Search".
     */
    fun searchBlocked(): OffSearch? {
        val paused = searchLimiter.pausedMillis()
        if (paused > 0L) return OffSearch.ServerBusy(paused)
        val wait = searchLimiter.waitMillis()
        return if (wait > 0L) OffSearch.Throttled(wait) else null
    }

    /**
     * Address of the uncropped photo behind [frontImageUrl], for products stored before it was
     * asked for. One product request; subject to the same limit as [lookup].
     */
    suspend fun frontPhotoUrl(barcode: String, frontImageUrl: String): String? = withContext(Dispatchers.IO) {
        if (!limiter.tryAcquire()) return@withContext null
        val request = Request.Builder()
            .url("$BASE_URL/api/v3.6/product/$barcode.json?product_type=all&fields=images")
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()
        try {
            client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val product = runCatching { JSONObject(response.body.string()).optJSONObject("product") }
                            .getOrNull()
                        photoUrlFrom(product?.optJSONObject("images"), frontImageUrl)
                    }
                    429, 503 -> {
                        limiter.pause(SERVER_BUSY_PAUSE_MS)
                        null
                    }
                    else -> null
                }
            }
        } catch (e: IOException) {
            null
        }
    }

    /** Saves the product image to [target]; false if that did not work. Only images of Open Food Facts. */
    suspend fun downloadImage(
        url: String,
        target: File,
        maxBytes: Long = MAX_IMAGE_BYTES
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isOffImageUrl(url)) return@withContext false
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .get()
            .build()
        try {
            imageClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val body = response.body
                val length = body.contentLength()
                if (length > maxBytes) return@withContext false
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
                            if (written > maxBytes) {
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
        /** Full size photo, only loaded when the user taps the picture. */
        const val MAX_LARGE_IMAGE_BYTES = 8_000_000L

        private val FRONT_IMAGE = Regex(
            """^(https://images\.open(?:food|beauty|petfood|products)facts\.org/images/products/[0-9/]+)/front_([a-z]{2,3})\.\d+\.\d+\.jpg$"""
        )

        /**
         * Uncropped 400 px photo the front image [frontImageUrl] was cut from, using the "images"
         * field of the product; null if it cannot be found.
         */
        internal fun photoUrlFrom(images: JSONObject?, frontImageUrl: String?): String? {
            if (images == null || frontImageUrl == null) return null
            val match = FRONT_IMAGE.find(frontImageUrl) ?: return null
            val (base, lang) = match.destructured
            val selected = images.optJSONObject("selected")?.optJSONObject("front")?.optJSONObject(lang)
                ?: images.optJSONObject("front_$lang")
            val imageId = selected?.opt("imgid")?.toString()?.takeIf { id -> id.isNotEmpty() && id.all { it.isDigit() } }
                ?: return null
            return "$base/$imageId.400.jpg"
        }

        /** Full size of a photo address from [photoUrlFrom]. */
        fun fullSizeUrl(photoUrl: String): String = photoUrl.removeSuffix(".400.jpg") + ".jpg"

        /**
         * Open Food Facts allows 15 product requests per minute and IP address (as of 2026-12).
         * The app stays well below, also when several scans follow each other quickly.
         */
        const val MAX_PRODUCT_REQUESTS_PER_MINUTE = 10

        /**
         * Open Food Facts allows 10 search requests per minute and IP address (as of 2026-12),
         * counted apart from product requests; the app keeps one in reserve.
         */
        const val MAX_SEARCH_REQUESTS_PER_MINUTE = 9
        const val SEARCH_PAGE_SIZE = 20
        private const val MAX_SEARCH_LENGTH = 100

        /** Pause after the server answered "too many requests" (product requests also after "unavailable"). */
        const val SERVER_BUSY_PAUSE_MS = 5 * 60_000L

        /** Wait before the search is tried once more after "unavailable" (503). */
        const val SEARCH_RETRY_DELAY_MS = 3_000L

        /**
         * Pause of the search when it was "unavailable" (503) twice: the search of Open Food Facts
         * refuses for moments (answer within ~50 ms), mostly not because of us.
         */
        const val SEARCH_UNAVAILABLE_PAUSE_MS = 15_000L

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .addNetworkInterceptor(LogRequests)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .build()

        fun searchClient(): OkHttpClient = OkHttpClient.Builder()
            .addNetworkInterceptor(LogRequests)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()

        fun imageDownloadClient(): OkHttpClient = OkHttpClient.Builder()
            .addNetworkInterceptor(LogRequests)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .build()

        /**
         * Debug builds only: every request that really goes over the network (also redirects and
         * retries of OkHttp), with answer and time, under the log tag "OffHttp".
         */
        private object LogRequests : okhttp3.Interceptor {
            override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
                val request = chain.request()
                if (!BuildConfig.DEBUG) return chain.proceed(request)
                val started = System.nanoTime()
                val target = request.url.host + request.url.encodedPath
                return try {
                    chain.proceed(request).also { response ->
                        android.util.Log.d(
                            "OffHttp",
                            "${response.code} ${(System.nanoTime() - started) / 1_000_000} ms $target " +
                                (request.url.queryParameter("search_terms")?.let { "q=$it page=${request.url.queryParameter("page")}" } ?: "")
                        )
                        if (!response.isSuccessful) {
                            android.util.Log.d(
                                "OffHttp",
                                "headers: " + response.headers.joinToString { "${it.first}=${it.second}" } +
                                    "\nbody: " + response.peekBody(2_000).string()
                            )
                        }
                    }
                } catch (e: java.io.IOException) {
                    android.util.Log.d("OffHttp", "failed ${e.javaClass.simpleName} $target")
                    throw e
                }
            }
        }

        /** Pictures only from the image servers of the association's databases. */
        internal fun isOffImageUrl(url: String): Boolean =
            OffProject.entries.any { project ->
                url.startsWith("https://images.${project.domain}/") || url.startsWith("https://static.${project.domain}/")
            }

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
                    imageUrl = imageUrl,
                    photoUrl = photoUrlFrom(product.optJSONObject("images"), imageUrl)
                )
            )
        }

        /**
         * Reads an answer of the search; null if it is not one. Products without a usable barcode
         * are left out. Accepts "products" (search.pl) and "hits" (newer search service).
         */
        internal fun parseSearch(body: String, language: String, requestedPage: Int, pageSize: Int): OffSearch.Page? {
            val root = try {
                JSONObject(body)
            } catch (e: JSONException) {
                return null
            }
            val products = root.optJSONArray("products") ?: root.optJSONArray("hits") ?: return null
            val hits = (0 until products.length()).mapNotNull { index ->
                val product = products.optJSONObject(index) ?: return@mapNotNull null
                val barcode = product.optCleanString("code")?.let { ScannedProductRepository.normalizeBarcode(it) }
                    ?: return@mapNotNull null
                val name = product.optCleanString("product_name_$language") ?: product.optCleanString("product_name")
                val brand = product.optCleanString("brands")
                    ?.split(',')
                    ?.map { it.trim() }
                    ?.firstOrNull { it.isNotEmpty() }
                if (name == null && brand == null) return@mapNotNull null
                OffSearchHit(
                    barcode = barcode,
                    name = name,
                    brand = brand,
                    quantity = product.optCleanString("quantity"),
                    imageUrl = product.optCleanString("image_front_small_url")?.takeIf { isOffImageUrl(it) }
                )
            }.distinctBy { it.barcode }
            // The numbers come as numbers or as text, depending on the service. "page_count" is not
            // used: search.pl puts the number of products on this page there, not the number of pages
            val count = root.optInt("count", hits.size).coerceAtLeast(0)
            val size = root.optInt("page_size", pageSize).takeIf { it > 0 } ?: pageSize
            val page = root.optInt("page", requestedPage).coerceAtLeast(1)
            val pageCount = (count + size - 1) / size
            return OffSearch.Page(hits, page, pageCount.coerceAtLeast(if (hits.isNotEmpty()) page else 0), count)
        }

        private fun JSONObject.optCleanString(key: String): String? {
            if (!has(key) || isNull(key)) return null
            return optString(key).replace(Regex("\\s+"), " ").trim().takeIf { it.isNotEmpty() }
        }
    }
}

/** Allows at most [maxRequests] within any [windowMillis]; thread safe. */
class RequestLimiter(
    private val maxRequests: Int,
    private val windowMillis: Long,
    private val clock: () -> Long = { android.os.SystemClock.elapsedRealtime() }
) {
    private val times = ArrayDeque<Long>()
    private var pausedUntil = Long.MIN_VALUE

    @Synchronized
    fun tryAcquire(): Boolean {
        val now = clock()
        if (now < pausedUntil) return false
        while (times.isNotEmpty() && now - times.first() >= windowMillis) {
            times.removeFirst()
        }
        if (times.size >= maxRequests) return false
        times.addLast(now)
        return true
    }

    /** Time until the next request is allowed; 0 if it is allowed now. */
    @Synchronized
    fun waitMillis(): Long {
        val now = clock()
        if (now < pausedUntil) return pausedUntil - now
        while (times.isNotEmpty() && now - times.first() >= windowMillis) {
            times.removeFirst()
        }
        if (times.size < maxRequests) return 0L
        return (times.first() + windowMillis - now).coerceAtLeast(1L)
    }

    /** Remaining time of a [pause]; 0 if there is none. */
    @Synchronized
    fun pausedMillis(): Long {
        val now = clock()
        return if (now < pausedUntil) pausedUntil - now else 0L
    }

    /** No requests for [millis] from now. */
    @Synchronized
    fun pause(millis: Long) {
        pausedUntil = maxOf(pausedUntil, clock() + millis)
    }
}
