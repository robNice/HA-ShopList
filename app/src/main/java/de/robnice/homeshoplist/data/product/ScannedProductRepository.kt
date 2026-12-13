package de.robnice.homeshoplist.data.product

import android.content.Context
import de.robnice.homeshoplist.data.history.ProductHistoryDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/** Answer to a scan: what is known about the barcode. */
data class ScanLookupResult(
    val barcode: String,
    val status: Status,
    /** Stored product, also when Open Food Facts does not know it (aliases, category). */
    val product: ScannedProductEntity?,
    /** Titles of the user for this product, last used first. */
    val aliases: List<ProductAliasEntity>,
    /** Answered from the cache, without asking Open Food Facts. */
    val fromCache: Boolean
) {
    enum class Status {
        /** Open Food Facts data available (possibly older than 6 months, if the server could not be reached). */
        FOUND,
        /** Open Food Facts does not know the barcode. */
        NOT_FOUND,
        /** Open Food Facts could not be asked and nothing is stored. */
        UNAVAILABLE
    }

    /** Title to put into the field: the last alias, otherwise the name of Open Food Facts. */
    val preferredTitle: String?
        get() = aliases.firstOrNull()?.text ?: product?.takeIf { it.hasOffData }?.offName

    /** Titles from Open Food Facts to choose from: the name, and the name with the brand. */
    val offTitleSuggestions: List<String>
        get() = product?.takeIf { it.hasOffData }?.let { titleSuggestions(it.offName, it.offBrand) }.orEmpty()

    companion object {
        fun titleSuggestions(name: String?, brand: String?): List<String> {
            val cleanName = name?.trim().orEmpty()
            val cleanBrand = brand?.trim().orEmpty()
            return buildList {
                if (cleanName.isNotEmpty()) add(cleanName)
                if (cleanName.isNotEmpty() && cleanBrand.isNotEmpty() &&
                    !cleanName.contains(cleanBrand, ignoreCase = true)
                ) {
                    add("$cleanBrand $cleanName")
                }
                if (cleanName.isEmpty() && cleanBrand.isNotEmpty()) add(cleanBrand)
            }.distinctBy { it.lowercase() }
        }
    }
}

/**
 * Barcode products on this device. Asks Open Food Facts only when nothing current is stored:
 * product data is kept for [OFF_DATA_MAX_AGE_MS], an unknown barcode for [NOT_FOUND_MAX_AGE_MS].
 * Aliases, the category of the user and links never expire.
 */
class ScannedProductRepository private constructor(
    private val dao: ScannedProductDao,
    private val imageDir: File,
    private val offClient: OpenFoodFactsClient
) {

    suspend fun lookup(rawBarcode: String, language: String, now: Long = System.currentTimeMillis()): ScanLookupResult? {
        val barcode = normalizeBarcode(rawBarcode) ?: return null
        val stored = dao.getProduct(barcode)

        if (stored != null && isFresh(stored, now)) {
            dao.markScanned(barcode, now)
            return result(barcode, stored.copy(lastScannedAt = now), fromCache = true)
        }

        return when (val answer = offClient.lookup(barcode, language)) {
            is OffLookup.Found -> {
                val product = answer.product
                val imagePath = product.imageUrl?.let { url ->
                    val file = imageFile(barcode)
                    if (offClient.downloadImage(url, file)) file.absolutePath else null
                } ?: stored?.imagePath?.takeIf { stored.imageUrl == product.imageUrl && File(it).exists() }
                val entity = ScannedProductEntity(
                    barcode = barcode,
                    offName = product.name,
                    offBrand = product.brand,
                    offQuantity = product.quantity,
                    categoryTags = product.categoryTags.joinToString(",").ifEmpty { null },
                    imageUrl = product.imageUrl,
                    imagePath = imagePath,
                    fetchedAt = now,
                    notFound = false,
                    userAreaKey = stored?.userAreaKey,
                    lastScannedAt = now
                )
                dao.upsertProduct(entity)
                result(barcode, entity, fromCache = false)
            }

            OffLookup.NotFound -> {
                stored?.imagePath?.let { File(it).delete() }
                val entity = ScannedProductEntity(
                    barcode = barcode,
                    offName = null,
                    offBrand = null,
                    offQuantity = null,
                    categoryTags = null,
                    imageUrl = null,
                    imagePath = null,
                    fetchedAt = now,
                    notFound = true,
                    userAreaKey = stored?.userAreaKey,
                    lastScannedAt = now
                )
                dao.upsertProduct(entity)
                result(barcode, entity, fromCache = false)
            }

            is OffLookup.Failed -> {
                // Old data is better than none; the next scan asks again
                if (stored != null) {
                    dao.markScanned(barcode, now)
                    result(barcode, stored.copy(lastScannedAt = now), fromCache = true, failed = true)
                } else {
                    ScanLookupResult(barcode, ScanLookupResult.Status.UNAVAILABLE, null, emptyList(), fromCache = false)
                }
            }
        }
    }

    /**
     * Drops Open Food Facts data that has expired. A product the user has done nothing with is removed,
     * otherwise only its cached fields and image go.
     */
    suspend fun purgeExpired(now: Long = System.currentTimeMillis()) = withContext(Dispatchers.IO) {
        dao.getAllProducts().forEach { product ->
            val expired = when {
                product.fetchedAt == 0L -> false
                product.notFound -> now - product.fetchedAt > NOT_FOUND_MAX_AGE_MS
                else -> now - product.fetchedAt > OFF_DATA_MAX_AGE_MS
            }
            if (!expired) return@forEach
            product.imagePath?.let { File(it).delete() }
            val keep = product.userAreaKey != null ||
                dao.countAliases(product.barcode) > 0 ||
                dao.countLinks(product.barcode) > 0
            if (keep) {
                dao.upsertProduct(
                    product.copy(
                        offName = null,
                        offBrand = null,
                        offQuantity = null,
                        categoryTags = null,
                        imageUrl = null,
                        imagePath = null,
                        fetchedAt = 0L,
                        notFound = false
                    )
                )
            } else {
                dao.deleteProduct(product.barcode)
            }
        }
    }

    private suspend fun result(
        barcode: String,
        product: ScannedProductEntity,
        fromCache: Boolean,
        failed: Boolean = false
    ): ScanLookupResult {
        val status = when {
            product.hasOffData -> ScanLookupResult.Status.FOUND
            product.notFound -> ScanLookupResult.Status.NOT_FOUND
            failed -> ScanLookupResult.Status.UNAVAILABLE
            else -> ScanLookupResult.Status.NOT_FOUND
        }
        return ScanLookupResult(barcode, status, product, dao.getAliases(barcode), fromCache)
    }

    private fun imageFile(barcode: String) = File(imageDir, "$barcode.jpg")

    companion object {
        val OFF_DATA_MAX_AGE_MS: Long = TimeUnit.DAYS.toMillis(183)
        val NOT_FOUND_MAX_AGE_MS: Long = TimeUnit.DAYS.toMillis(7)

        @Volatile
        private var instance: ScannedProductRepository? = null

        fun getInstance(context: Context): ScannedProductRepository =
            instance ?: synchronized(this) {
                instance ?: ScannedProductRepository(
                    dao = ProductHistoryDatabase.getInstance(context).scannedProductDao(),
                    imageDir = File(context.applicationContext.filesDir, "product_images"),
                    offClient = OpenFoodFactsClient()
                ).also { instance = it }
            }

        internal fun isFresh(product: ScannedProductEntity, now: Long): Boolean = when {
            product.fetchedAt == 0L -> false
            product.notFound -> now - product.fetchedAt <= NOT_FOUND_MAX_AGE_MS
            else -> now - product.fetchedAt <= OFF_DATA_MAX_AGE_MS
        }

        /** Digits of an EAN-8, UPC-A, EAN-13 or GTIN-14; null for anything else. */
        fun normalizeBarcode(raw: String): String? {
            val digits = raw.trim()
            if (digits.isEmpty() || !digits.all { it in '0'..'9' }) return null
            return digits.takeIf { it.length in setOf(8, 12, 13, 14) }
        }
    }
}
