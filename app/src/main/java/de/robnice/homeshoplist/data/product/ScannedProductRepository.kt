package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ProductImageRefs

import android.content.Context
import de.robnice.homeshoplist.data.history.ProductHistoryDatabase
import de.robnice.homeshoplist.data.history.ProductHistoryRepository
import de.robnice.homeshoplist.model.ShoppingArea
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/** A stored product with the titles the user gave it. */
data class ProductDetails(
    val product: ScannedProductEntity,
    /** Last used first. */
    val aliases: List<ProductAliasEntity>
) {
    val barcode: String get() = product.barcode

    /** Titles from Open Food Facts to choose from, without those that are already aliases. */
    val offTitleSuggestions: List<String>
        get() {
            val aliasSet = aliases.map { it.normalized }.toSet()
            return product.takeIf { it.hasOffData }
                ?.let { ScanLookupResult.titleSuggestions(it.offName, it.offBrand) }
                .orEmpty()
                .filter { ScannedProductRepository.normalizeTitle(it) !in aliasSet }
        }

    /** All titles that stand for this product on a list: aliases and the names from Open Food Facts. */
    val knownTitles: Set<String>
        get() = buildSet {
            aliases.forEach { add(it.normalized) }
            product.takeIf { it.hasOffData }
                ?.let { ScanLookupResult.titleSuggestions(it.offName, it.offBrand) }
                .orEmpty()
                .forEach { add(ScannedProductRepository.normalizeTitle(it)) }
        }
}

/**
 * A product in a backup. [image] (front image) and [photo] (uncropped, 400 px) are JPEG bytes,
 * only when pictures are backed up. The path in [product] is never used on import.
 */
class ProductBackupEntry(
    val product: ScannedProductEntity,
    val image: ByteArray? = null,
    val photo: ByteArray? = null
)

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

    /**
     * Category for a new item of this product: the choice of the user for the product, else the
     * category stored in the history for the title ([historyArea]), else the one mapped from the
     * Open Food Facts tags. Also a category turned off in the active market: that only hides it
     * in the category choice.
     */
    fun suggestedArea(historyArea: ShoppingArea?): ShoppingArea? =
        // "Other" means no category, not a choice: it must not hide a category found later
        ShoppingArea.fromKey(product?.userAreaKey)?.takeIf { it != ShoppingArea.OTHER }
            ?: historyArea?.takeIf { it != ShoppingArea.OTHER }
            ?: OffCategoryMapping.mappedArea(OffCategoryMapping.parseStoredTags(product?.categoryTags))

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
class ScannedProductRepository internal constructor(
    private val dao: ScannedProductDao,
    private val imageDir: File,
    private val offClient: OpenFoodFactsClient,
    /** Full size photos, kept like the others. */
    private val largeImageDir: File = File(imageDir, "large"),
    /** Pictures of search results: a cache, Android may delete it at any time. */
    private val searchImageDir: File = File(imageDir, "search")
) {
    /**
     * Lookups at Open Food Facts that are running, by barcode. A second caller for the same
     * barcode waits for the running one instead of asking again; and a lookup goes on when its
     * caller is cancelled (the screen is built anew after the scanner), so it is not asked twice.
     */
    private val runningLookups = mutableMapOf<String, Deferred<ScanLookupResult>>()
    private val lookupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Front images downloaded again in this run of the app (once each). */
    private val imageRetried = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** Barcodes [fetchImages] has dealt with in this run of the app. */
    private val missingFetched = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** Barcodes whose photo could not be found in this run of the app; not asked again until restart. */
    private val photoUnavailable = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** [force]: ask Open Food Facts even if current data is stored (the user wants it refreshed). */
    suspend fun lookup(
        rawBarcode: String,
        language: String,
        now: Long = System.currentTimeMillis(),
        force: Boolean = false
    ): ScanLookupResult? {
        val barcode = normalizeBarcode(rawBarcode) ?: return null
        val stored = dao.getProduct(barcode)

        if (!force && stored != null && isFresh(stored, now)) {
            dao.markScanned(barcode, now)
            return result(barcode, stored.copy(lastScannedAt = now), fromCache = true)
        }

        val running = synchronized(runningLookups) {
            runningLookups.getOrPut(barcode) {
                lookupScope.async { fetch(barcode, language, now) }.also { job ->
                    job.invokeOnCompletion { synchronized(runningLookups) { runningLookups.remove(barcode, job) } }
                }
            }
        }
        return running.await()
    }

    /** Asks Open Food Facts for [barcode] and stores the answer; only through [lookup]. */
    private suspend fun fetch(barcode: String, language: String, now: Long): ScanLookupResult {
        val stored = dao.getProduct(barcode)
        return when (val answer = offClient.lookup(barcode, language)) {
            is OffLookup.Found -> {
                val product = answer.product
                val imagePath = product.imageUrl?.let { url ->
                    val file = imageFile(barcode)
                    if (offClient.downloadImage(url, file)) file.absolutePath else null
                } ?: stored?.imagePath?.takeIf { stored.imageUrl == product.imageUrl && File(it).exists() }
                deletePhotos(barcode)
                product.photoUrl?.let { offClient.downloadImage(it, photoFile(barcode)) }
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
                    lastScannedAt = now,
                    photoUrl = product.photoUrl,
                    productType = product.productType.takeIf { it != OffProject.FOOD.productType }
                )
                dao.upsertProduct(entity)
                result(barcode, entity, fromCache = false)
            }

            OffLookup.NotFound -> {
                stored?.imagePath?.let { File(it).delete() }
                deletePhotos(barcode)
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
     * Product image for each item title (normalized, see [normalizeTitle]); the most recently
     * used alias wins. Only images that exist on this device.
     */
    fun observeTitleImages(): Flow<Map<String, String>> =
        dao.observeTitleImages()
            .map { rows ->
                val existing = rows.map { it.imagePath }.distinct().filter { File(it).exists() }.toSet()
                rows.filter { it.imagePath in existing }.associate { it.title to it.imagePath }
            }
            .flowOn(Dispatchers.IO)

    /** Barcode of the product each item title (normalized) belongs to; the most recently used alias wins. */
    fun observeTitleBarcodes(): Flow<Map<String, String>> =
        dao.observeTitleBarcodes().map { rows -> rows.associate { it.title to it.barcode } }

    /** Barcode for an item title, through the aliases; null if the title belongs to no product. */
    suspend fun barcodeForTitle(title: String): String? {
        val normalized = normalizeTitle(title)
        if (normalized.isEmpty()) return null
        return dao.findAliases(normalized).firstOrNull()?.barcode
    }

    /** Bytes of all product pictures on this device. */
    suspend fun imagesSize(): Long = withContext(Dispatchers.IO) {
        imageDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    /**
     * Searches Open Food Facts by name (product dialog, "Search at Open Food Facts"). Nothing is
     * stored; the chosen product is then looked up by its barcode like a scan.
     */
    suspend fun search(query: String, language: String, page: Int): OffSearch =
        offClient.search(query, language, page)

    /** Why a search cannot be sent right now, with the time to wait; null if it can. */
    fun searchBlocked(): OffSearch? = offClient.searchBlocked()

    /**
     * Picture of a search result, from the cache or the image server of Open Food Facts (no API
     * request, so outside the search limit); null if there is none.
     */
    suspend fun searchImage(hit: OffSearchHit): File? = withContext(Dispatchers.IO) {
        val url = hit.imageUrl ?: return@withContext null
        val file = File(searchImageDir, "${hit.barcode}.jpg")
        when {
            file.exists() -> file
            offClient.downloadImage(url, file) -> file
            else -> null
        }
    }

    /** Bytes of the pictures a backup with pictures would contain (front image and photo, no full size). */
    suspend fun backupImagesSize(): Long = withContext(Dispatchers.IO) {
        dao.getAllProducts().sumOf { product ->
            (product.imagePath?.let { File(it) }?.takeIf { it.exists() }?.length() ?: 0L) +
                (photoFile(product.barcode).takeIf { it.exists() }?.length() ?: 0L)
        }
    }

    /** All products and aliases for a backup; pictures only if [includeImages]. */
    suspend fun backupSnapshot(includeImages: Boolean): Pair<List<ProductBackupEntry>, List<ProductAliasEntity>> =
        withContext(Dispatchers.IO) {
            val products = dao.getAllProducts().map { product ->
                if (!includeImages) return@map ProductBackupEntry(product.copy(imagePath = null))
                ProductBackupEntry(
                    product = product.copy(imagePath = null),
                    image = product.imagePath?.let { File(it) }?.takeIf { it.exists() }?.readBytes(),
                    photo = photoFile(product.barcode).takeIf { it.exists() }?.readBytes()
                )
            }
            products to dao.getAllAliases()
        }

    /**
     * Merges products and aliases from a backup, like the product history: the newer data wins.
     * Open Food Facts data comes from the side that fetched it last, the category choice from the
     * side that scanned last; an alias from the side that used it last. Pictures from the backup
     * fill in what is missing here or belongs to the newer data.
     */
    suspend fun mergeBackup(entries: List<ProductBackupEntry>, aliases: List<ProductAliasEntity>) =
        withContext(Dispatchers.IO) {
            imageDir.mkdirs()
            entries.forEach { entry ->
                val imported = entry.product
                val barcode = normalizeBarcode(imported.barcode) ?: return@forEach
                val local = dao.getProduct(barcode)
                val importedArea = imported.userAreaKey?.takeIf { ShoppingArea.fromKey(it) != null }
                val offFromBackup = local == null || imported.fetchedAt > local.fetchedAt
                val base = if (offFromBackup) imported.copy(barcode = barcode) else local!!
                val areaKey = when {
                    local == null -> importedArea
                    imported.lastScannedAt > local.lastScannedAt -> importedArea ?: local.userAreaKey
                    else -> local.userAreaKey ?: importedArea
                }
                val localImage = local?.imagePath?.let { File(it) }?.takeIf { it.exists() }
                val image = entry.image?.takeIf { it.isNotEmpty() && it.size <= MAX_BACKUP_IMAGE_BYTES }
                val imagePath = if (image != null && (localImage == null || offFromBackup)) {
                    imageFile(barcode).also { it.writeBytes(image) }.absolutePath
                } else {
                    localImage?.absolutePath
                }
                entry.photo?.takeIf { it.isNotEmpty() && it.size <= MAX_BACKUP_IMAGE_BYTES }?.let { photo ->
                    val file = photoFile(barcode)
                    if (!file.exists() || offFromBackup) {
                        file.writeBytes(photo)
                        photoUnavailable.remove(barcode)
                    }
                }
                if (offFromBackup && local != null && imported.photoUrl != local.photoUrl && entry.photo == null) {
                    // Another photo than the one stored here: load it again when needed
                    deletePhotos(barcode)
                }
                dao.upsertProduct(
                    base.copy(
                        imagePath = imagePath?.takeIf { base.hasOffData },
                        userAreaKey = areaKey,
                        lastScannedAt = maxOf(local?.lastScannedAt ?: 0L, imported.lastScannedAt)
                    )
                )
            }
            val touched = mutableSetOf<String>()
            aliases.forEach { alias ->
                val barcode = normalizeBarcode(alias.barcode) ?: return@forEach
                val text = alias.text.trim().replace(Regex("\\s+"), " ").take(MAX_ALIAS_LENGTH)
                val normalized = normalizeTitle(text)
                if (normalized.isEmpty()) return@forEach
                val existing = dao.getAlias(barcode, normalized)
                if (existing != null && existing.lastUsedAt >= alias.lastUsedAt) return@forEach
                if (dao.getProduct(barcode) == null) dao.upsertProduct(emptyProduct(barcode, alias.lastUsedAt))
                dao.upsertAlias(
                    ProductAliasEntity(
                        barcode = barcode,
                        normalized = normalized,
                        text = text,
                        useCount = maxOf(existing?.useCount ?: 0, alias.useCount.coerceAtLeast(1)),
                        lastUsedAt = alias.lastUsedAt.coerceAtLeast(0L)
                    )
                )
                touched.add(barcode)
            }
            touched.forEach { barcode ->
                dao.getAliases(barcode).drop(MAX_ALIASES).forEach { dao.deleteAlias(barcode, it.normalized) }
            }
        }

    /** Product image for each barcode; only images that exist on this device. */
    fun observeBarcodeImages(): Flow<Map<String, String>> =
        dao.observeBarcodeImages()
            .map { rows -> rows.filter { File(it.imagePath).exists() }.associate { it.barcode to it.imagePath } }
            .flowOn(Dispatchers.IO)

    /**
     * Downloads the pictures of products that are on the list (added by someone else: barcode and
     * front image are in the item's name, see [ProductImageRef]) but have none here. Only the image
     * server, no request to the product API: the other data is only asked for when the user opens
     * the product. Each barcode at most once per run of the app.
     */
    suspend fun fetchImages(images: Map<String, String>, spacingMillis: Long = 1_000L) = withContext(Dispatchers.IO) {
        for ((code, ref) in images) {
            val barcode = normalizeBarcode(code) ?: continue
            if (!missingFetched.add(barcode)) continue
            val stored = dao.getProduct(barcode)
            if (stored?.imagePath?.let { File(it).exists() } == true) continue
            val url = ProductImageRef.toUrl(barcode, ref) ?: continue
            val file = imageFile(barcode)
            if (offClient.downloadImage(url, file)) {
                // Without product data (fetchedAt 0): opening the product asks Open Food Facts for it
                dao.upsertProduct(
                    stored?.copy(imagePath = file.absolutePath, imageUrl = stored.imageUrl ?: url)
                        ?: ScannedProductEntity(
                            barcode = barcode,
                            offName = null,
                            offBrand = null,
                            offQuantity = null,
                            categoryTags = null,
                            imageUrl = url,
                            imagePath = file.absolutePath,
                            fetchedAt = 0L,
                            notFound = false,
                            userAreaKey = null,
                            lastScannedAt = 0L,
                            productType = ProductImageRef.productTypeOf(ref)
                        )
                )
                ProductImageRefs.remember(barcode, ref)
            }
            delay(spacingMillis)
        }
    }

    /** What is stored for [barcode], without asking Open Food Facts. */
    suspend fun details(barcode: String): ProductDetails? {
        val product = dao.getProduct(barcode) ?: return null
        return ProductDetails(product, dao.getAliases(barcode))
    }

    /**
     * The product an item title belongs to: the product that has the title as an alias.
     * If several have it, the one whose alias was used last.
     */
    suspend fun findByTitle(title: String): ProductDetails? {
        val normalized = normalizeTitle(title)
        if (normalized.isEmpty()) return null
        val barcode = dao.findAliases(normalized).firstOrNull()?.barcode ?: return null
        return details(barcode)
    }

    /**
     * Saves [text] as an alias of the product, or marks it as used again. Creates the product
     * if nothing is stored for the barcode yet (for example when Open Food Facts was not reachable).
     * Keeps at most [MAX_ALIASES] aliases, the oldest go.
     */
    suspend fun rememberAlias(barcode: String, text: String, now: Long = System.currentTimeMillis()) {
        val clean = text.trim().replace(Regex("\\s+"), " ")
        val normalized = normalizeTitle(clean)
        if (normalized.isEmpty() || normalizeBarcode(barcode) == null) return
        if (dao.getProduct(barcode) == null) {
            dao.upsertProduct(emptyProduct(barcode, now))
        }
        val existing = dao.getAlias(barcode, normalized)
        dao.upsertAlias(
            ProductAliasEntity(
                barcode = barcode,
                normalized = normalized,
                text = clean,
                useCount = (existing?.useCount ?: 0) + 1,
                lastUsedAt = now
            )
        )
        dao.getAliases(barcode).drop(MAX_ALIASES).forEach { dao.deleteAlias(barcode, it.normalized) }
    }

    /** The [title] no longer stands for the product [barcode] (the item got another product). */
    suspend fun forgetAlias(barcode: String, title: String) {
        dao.deleteAlias(barcode, normalizeTitle(title))
    }

    /**
     * Deletes all scanned products with aliases, links and pictures (part of clearing the
     * product history). Items keep their barcodes; their products are looked up again.
     */
    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.deleteEverything()
        imageDir.deleteRecursively()
        largeImageDir.deleteRecursively()
        searchImageDir.deleteRecursively()
        photoUnavailable.clear()
        missingFetched.clear()
        imageRetried.clear()
    }

    suspend fun deleteAlias(alias: ProductAliasEntity) {
        dao.deleteAlias(alias.barcode, alias.normalized)
    }

    /** Puts back an alias deleted by mistake. */
    suspend fun restoreAlias(alias: ProductAliasEntity) {
        dao.upsertAlias(alias)
    }

    /** The category the user chose for the product; used for every later scan. */
    /** [area] "other" (no category) is stored as no choice, so a category found later can be used. */
    suspend fun setUserArea(barcode: String, area: ShoppingArea?) {
        if (dao.getProduct(barcode) == null) return
        dao.updateUserArea(barcode, area?.takeIf { it != ShoppingArea.OTHER }?.key)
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
            deletePhotos(product.barcode)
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
                        notFound = false,
                        photoUrl = null,
                        productType = null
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
        // Items of this product written from now on carry its image, for the other devices
        ProductImageRefs.remember(barcode, ProductImageRef.fromUrl(barcode, product.imageUrl))
        return ScanLookupResult(barcode, status, product, dao.getAliases(barcode), fromCache)
    }

    private fun imageFile(barcode: String) = File(imageDir, "$barcode.jpg")

    /** Local copy of the uncropped photo (400 px). */
    internal fun photoFile(barcode: String) = File(imageDir, "${barcode}_photo.jpg")

    private fun largePhotoFile(barcode: String) = File(largeImageDir, "$barcode.jpg")

    private fun deletePhotos(barcode: String) {
        photoFile(barcode).delete()
        largePhotoFile(barcode).delete()
        photoUnavailable.remove(barcode)
    }

    /**
     * Uncropped photo of the product (400 px), for the product dialog. Products stored before
     * photos were kept ask Open Food Facts once for its address.
     */
    suspend fun uncroppedPhoto(barcode: String): File? = withContext(Dispatchers.IO) {
        ensureImage(barcode)
        photoFile(barcode).takeIf { it.exists() }?.let { return@withContext it }
        if (barcode in photoUnavailable) return@withContext null
        val product = dao.getProduct(barcode)
        val frontImage = product?.imageUrl
        if (product == null || !product.hasOffData || frontImage == null) return@withContext null
        val url = product.photoUrl
            ?: offClient.frontPhotoUrl(barcode, frontImage)?.also { dao.upsertProduct(product.copy(photoUrl = it)) }
        val file = photoFile(barcode)
        if (url != null && offClient.downloadImage(url, file)) {
            file
        } else {
            photoUnavailable.add(barcode)
            null
        }
    }

    /**
     * Downloads the front image again if Open Food Facts has one but its download failed (slow
     * image server). No API request, only the image server.
     */
    suspend fun ensureImage(barcode: String): File? = withContext(Dispatchers.IO) {
        val product = dao.getProduct(barcode) ?: return@withContext null
        product.imagePath?.let { File(it) }?.takeIf { it.exists() }?.let { return@withContext it }
        val url = product.imageUrl?.takeIf { product.hasOffData } ?: return@withContext null
        if (!imageRetried.add(barcode)) return@withContext null
        val file = imageFile(barcode)
        if (offClient.downloadImage(url, file)) {
            dao.upsertProduct(product.copy(imagePath = file.absolutePath))
            file
        } else {
            null
        }
    }

    /** The uncropped photo in full size; only loaded when the user taps the picture. */
    suspend fun largePhoto(barcode: String): File? = withContext(Dispatchers.IO) {
        largePhotoFile(barcode).takeIf { it.exists() }?.let { return@withContext it }
        uncroppedPhoto(barcode) ?: return@withContext null
        val url = dao.getProduct(barcode)?.photoUrl ?: return@withContext null
        val file = largePhotoFile(barcode)
        if (offClient.downloadImage(OpenFoodFactsClient.fullSizeUrl(url), file, OpenFoodFactsClient.MAX_LARGE_IMAGE_BYTES)) {
            file
        } else {
            null
        }
    }

    private fun emptyProduct(barcode: String, now: Long) = ScannedProductEntity(
        barcode = barcode,
        offName = null,
        offBrand = null,
        offQuantity = null,
        categoryTags = null,
        imageUrl = null,
        imagePath = null,
        fetchedAt = 0L,
        notFound = false,
        userAreaKey = null,
        lastScannedAt = now
    )

    companion object {
        const val MAX_ALIASES = 10
        private const val MAX_ALIAS_LENGTH = 500
        private const val MAX_BACKUP_IMAGE_BYTES = 2_000_000
        val OFF_DATA_MAX_AGE_MS: Long = TimeUnit.DAYS.toMillis(183)
        val NOT_FOUND_MAX_AGE_MS: Long = TimeUnit.DAYS.toMillis(7)

        @Volatile
        private var instance: ScannedProductRepository? = null

        fun getInstance(context: Context): ScannedProductRepository =
            instance ?: synchronized(this) {
                instance ?: ScannedProductRepository(
                    dao = ProductHistoryDatabase.getInstance(context).scannedProductDao(),
                    imageDir = File(context.applicationContext.filesDir, "product_images"),
                    offClient = OpenFoodFactsClient(),
                    searchImageDir = File(context.applicationContext.cacheDir, "off_search_images")
                ).also { instance = it }
            }

        internal fun isFresh(product: ScannedProductEntity, now: Long): Boolean = when {
            product.fetchedAt == 0L -> false
            product.notFound -> now - product.fetchedAt <= NOT_FOUND_MAX_AGE_MS
            else -> now - product.fetchedAt <= OFF_DATA_MAX_AGE_MS
        }

        /** Same normalization as the product history, so titles match however they are typed. */
        fun normalizeTitle(title: String): String = ProductHistoryRepository.normalizeName(title).trim()

        /** Digits of an EAN-8, UPC-A, EAN-13 or GTIN-14; null for anything else. */
        fun normalizeBarcode(raw: String): String? {
            val digits = raw.trim()
            if (digits.isEmpty() || !digits.all { it in '0'..'9' }) return null
            return digits.takeIf { it.length in setOf(8, 12, 13, 14) }
        }
    }
}
