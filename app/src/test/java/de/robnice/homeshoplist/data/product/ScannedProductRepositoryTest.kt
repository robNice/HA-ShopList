package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ShoppingArea
import kotlinx.coroutines.async
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class ScannedProductRepositoryTest {

    private val dao = FakeScannedProductDao()
    private val imageDir = Files.createTempDirectory("images").toFile()
    private val repository = ScannedProductRepository(
        dao = dao,
        imageDir = imageDir,
        offClient = OpenFoodFactsClient()
    )

    private fun product(barcode: String, name: String? = "Fettarme H-Milch", brand: String? = "ja!") =
        ScannedProductEntity(
            barcode = barcode, offName = name, offBrand = brand, offQuantity = "1 l",
            categoryTags = "en:milks", imageUrl = null, imagePath = null, fetchedAt = 1L,
            notFound = false, userAreaKey = null, lastScannedAt = 1L
        )

    @Test
    fun imageOfAnItemOfSomeoneElseIsOnlyDownloaded() = runTest {
        val requests = mutableListOf<String>()
        val client = OpenFoodFactsClient(
            limiter = testLimiter(10),
            client = fakeOffClient { requests += it.url.toString(); 500 to "" },
            imageClient = fakeOffClient { requests += it.url.toString(); 200 to "jpeg" }
        )
        val repository = ScannedProductRepository(dao = dao, imageDir = imageDir, offClient = client)

        repository.fetchImages(mapOf("4003086360002" to "front_de.4.200.jpg"), spacingMillis = 0L)
        repository.fetchImages(mapOf("4003086360002" to "front_de.4.200.jpg"), spacingMillis = 0L)

        assertEquals(
            listOf("https://images.openfoodfacts.org/images/products/400/308/636/0002/front_de.4.200.jpg"),
            requests
        )
        val stored = dao.getProduct("4003086360002")!!
        assertTrue(java.io.File(stored.imagePath!!).exists())
        // No product data: it is only asked for when the user wants it
        assertEquals(0L, stored.fetchedAt)
        assertNull(stored.offName)
    }

    @Test
    fun aliasIsStoredAsTypedAndCreatesUnknownProduct() = runTest {
        repository.rememberAlias("4006040000001", "  12 x   Milch ", now = 10L)

        val details = repository.details("4006040000001")!!
        assertEquals(listOf("12 x Milch"), details.aliases.map { it.text })
        assertEquals(0L, details.product.fetchedAt)
    }

    @Test
    fun usingAnAliasAgainCountsAndMovesItFirst() = runTest {
        dao.upsertProduct(product("4006040000001"))
        repository.rememberAlias("4006040000001", "Milch", now = 10L)
        repository.rememberAlias("4006040000001", "H-Milch", now = 20L)
        repository.rememberAlias("4006040000001", "milch", now = 30L)

        val aliases = repository.details("4006040000001")!!.aliases
        assertEquals(listOf("milch", "H-Milch"), aliases.map { it.text })
        assertEquals(2, aliases.first().useCount)
    }

    @Test
    fun keepsAtMostTenAliases() = runTest {
        dao.upsertProduct(product("4006040000001"))
        (1..12).forEach { repository.rememberAlias("4006040000001", "Milch $it", now = it.toLong()) }

        val aliases = repository.details("4006040000001")!!.aliases
        assertEquals(ScannedProductRepository.MAX_ALIASES, aliases.size)
        assertEquals("Milch 12", aliases.first().text)
        assertTrue(aliases.none { it.text == "Milch 1" || it.text == "Milch 2" })
    }

    @Test
    fun findsProductByAliasIgnoringCaseAndSpaces() = runTest {
        dao.upsertProduct(product("4006040000001"))
        dao.upsertProduct(product("4006040000002", name = "Vollmilch", brand = "Weihenstephan"))
        repository.rememberAlias("4006040000001", "Milch", now = 10L)
        repository.rememberAlias("4006040000002", "Milch", now = 20L)

        assertEquals("4006040000002", repository.findByTitle("  MILCH ")?.barcode)
        assertNull(repository.findByTitle("Butter"))
    }

    @Test
    fun deletedAliasCanBeRestored() = runTest {
        dao.upsertProduct(product("4006040000001"))
        repository.rememberAlias("4006040000001", "Milch", now = 10L)
        val alias = repository.details("4006040000001")!!.aliases.single()

        repository.deleteAlias(alias)
        assertNull(repository.findByTitle("Milch"))
        repository.restoreAlias(alias)
        assertNotNull(repository.findByTitle("Milch"))
    }

    @Test
    fun userAreaIsKeptForTheProduct() = runTest {
        dao.upsertProduct(product("4006040000001"))
        repository.setUserArea("4006040000001", ShoppingArea.DAIRY_EGGS)

        assertEquals("dairy_eggs", repository.details("4006040000001")!!.product.userAreaKey)
    }

    @Test
    fun titlesFromOpenFoodFactsAndAliasesCountAsKnown() = runTest {
        dao.upsertProduct(product("4006040000001"))
        repository.rememberAlias("4006040000001", "Fettarme H-Milch", now = 10L)
        repository.rememberAlias("4006040000001", "12 x Milch", now = 20L)

        val details = repository.details("4006040000001")!!
        // The plain name is already an alias, so only the name with the brand is suggested
        assertEquals(listOf("ja! Fettarme H-Milch"), details.offTitleSuggestions)
        assertEquals(
            setOf("fettarme h-milch", "ja! fettarme h-milch", "12 x milch"),
            details.knownTitles
        )
    }

    @Test
    fun titleImagesUseTheMostRecentAliasAndOnlyExistingFiles() = runTest {
        val dir = Files.createTempDirectory("img").toFile()
        val milkImage = java.io.File(dir, "1.jpg").apply { writeText("x") }
        val otherImage = java.io.File(dir, "2.jpg").apply { writeText("x") }
        dao.upsertProduct(product("4006040000001").copy(imagePath = milkImage.absolutePath))
        dao.upsertProduct(product("4006040000002").copy(imagePath = otherImage.absolutePath))
        dao.upsertProduct(product("4006040000003").copy(imagePath = java.io.File(dir, "gone.jpg").absolutePath))
        repository.rememberAlias("4006040000001", "Milch", now = 10L)
        repository.rememberAlias("4006040000002", "Milch", now = 20L)
        repository.rememberAlias("4006040000003", "Butter", now = 30L)

        val images = repository.observeTitleImages().first()

        assertEquals(mapOf("milch" to otherImage.absolutePath), images)
    }

    @Test
    fun barcodeForTitleUsesTheAliases() = runTest {
        repository.rememberAlias("4006040000001", "12 x Milch", now = 10L)

        assertEquals("4006040000001", repository.barcodeForTitle(" 12 x  milch "))
        assertEquals(null, repository.barcodeForTitle("Butter"))
    }

    @Test
    fun clearAllDeletesProductsAliasesAndPictures() = runTest {
        val image = java.io.File(imageDir, "4006040000001.jpg").apply { parentFile?.mkdirs(); writeText("x") }
        java.io.File(imageDir, "large").mkdirs()
        java.io.File(imageDir, "large/4006040000001.jpg").writeText("xx")
        dao.upsertProduct(product("4006040000001").copy(imagePath = image.absolutePath, fetchedAt = 5L))
        repository.rememberAlias("4006040000001", "Milch", now = 1L)
        assertEquals(3L, repository.imagesSize())

        repository.clearAll()

        assertEquals(0L, repository.imagesSize())
        assertNull(dao.getProduct("4006040000001"))
        assertNull(repository.findByTitle("Milch"))
    }

    @Test
    fun otherIsStoredAsNoChoice() = runTest {
        dao.upsertProduct(product("4006040000001"))
        repository.setUserArea("4006040000001", ShoppingArea.CLEANING)
        assertEquals(ShoppingArea.CLEANING.key, dao.getProduct("4006040000001")?.userAreaKey)

        repository.setUserArea("4006040000001", ShoppingArea.OTHER)

        assertNull(dao.getProduct("4006040000001")?.userAreaKey)
    }

    @Test
    fun forgetAliasOnlyDropsTheTitleOfThatProduct() = runTest {
        repository.rememberAlias("4006040000001", "Milch", now = 1L)
        repository.rememberAlias("4006040000001", "H-Milch", now = 2L)

        repository.forgetAlias("4006040000001", " milch ")

        assertEquals(listOf("H-Milch"), repository.details("4006040000001")?.aliases?.map { it.text })
    }

    @Test
    fun purgeKeepsProductsWithAliasesButDropsTheRest() = runTest {
        val old = 1L
        val now = old + ScannedProductRepository.OFF_DATA_MAX_AGE_MS + 1
        dao.upsertProduct(product("4006040000001").copy(fetchedAt = old))
        dao.upsertProduct(product("4006040000002").copy(fetchedAt = old))
        repository.rememberAlias("4006040000001", "Milch", now = old)

        repository.purgeExpired(now)

        val kept = dao.getProduct("4006040000001")!!
        assertEquals(0L, kept.fetchedAt)
        assertNull(kept.offName)
        assertNull(dao.getProduct("4006040000002"))
        assertNotNull(repository.findByTitle("Milch"))
    }

    @Test
    fun backupMergeTakesNewerDataAndAddsPictures() = runTest {
        dao.upsertProduct(product("4006040000001", name = "Alt").copy(fetchedAt = 10L, userAreaKey = "frozen", lastScannedAt = 50L))
        repository.rememberAlias("4006040000001", "Milch", now = 100L)

        repository.mergeBackup(
            entries = listOf(
                ProductBackupEntry(
                    product = product("4006040000001", name = "Neu").copy(
                        fetchedAt = 20L, userAreaKey = "dairy_eggs", lastScannedAt = 40L,
                        imagePath = "/other/device/x.jpg"
                    ),
                    image = byteArrayOf(1, 2, 3),
                    photo = byteArrayOf(4, 5)
                ),
                ProductBackupEntry(product("123"))
            ),
            aliases = listOf(
                ProductAliasEntity("4006040000001", "milch", "MILCH", 5, 50L),
                ProductAliasEntity("4006040000001", "h-milch", "H-Milch", 1, 200L),
                ProductAliasEntity("4006040000003", "brot", "Brot", 1, 10L)
            )
        )

        val merged = repository.details("4006040000001")!!
        // Open Food Facts data fetched later wins; the category of the later scan (local) stays
        assertEquals("Neu", merged.product.offName)
        assertEquals("frozen", merged.product.userAreaKey)
        assertEquals(50L, merged.product.lastScannedAt)
        // The picture is written here, not taken from the path of the other device
        assertEquals(java.io.File(imageDir, "4006040000001.jpg").absolutePath, merged.product.imagePath)
        assertTrue(java.io.File(imageDir, "4006040000001.jpg").readBytes().contentEquals(byteArrayOf(1, 2, 3)))
        assertTrue(repository.photoFile("4006040000001").exists())
        // The alias used later here stays as typed here; the new one is added
        assertEquals(listOf("H-Milch", "Milch"), merged.aliases.map { it.text })
        // Invalid barcode skipped; alias of an unknown product creates it
        assertNull(dao.getProduct("123"))
        assertEquals(listOf("Brot"), repository.details("4006040000003")!!.aliases.map { it.text })
    }

    @Test
    fun backupSnapshotContainsPicturesOnlyOnRequest() = runTest {
        val image = java.io.File(imageDir, "4006040000001.jpg").apply { writeBytes(byteArrayOf(7, 8)) }
        dao.upsertProduct(product("4006040000001").copy(imagePath = image.absolutePath))

        val (without, _) = repository.backupSnapshot(includeImages = false)
        val (with, _) = repository.backupSnapshot(includeImages = true)

        assertNull(without.single().image)
        assertNull(without.single().product.imagePath)
        assertTrue(with.single().image!!.contentEquals(byteArrayOf(7, 8)))
        assertEquals(2L, repository.backupImagesSize())
    }

    @Test
    fun lookupsOfTheSameBarcodeAtTheSameTimeAskOnlyOnce() = kotlinx.coroutines.runBlocking {
        val calls = java.util.concurrent.atomic.AtomicInteger()
        val client = OpenFoodFactsClient(limiter = testLimiter(10), client = fakeOffClient {
            calls.incrementAndGet()
            Thread.sleep(300)
            200 to """{"status": "success", "product": {"product_name": "Milch", "brands": "ja!"}}"""
        })
        val shared = ScannedProductRepository(dao = dao, imageDir = imageDir, offClient = client)

        val scope: kotlinx.coroutines.CoroutineScope = this
        val results = (1..3).map {
            scope.async(kotlinx.coroutines.Dispatchers.Default) { shared.lookup("4006040000001", "de") }
        }.map { it.await() }

        assertEquals(1, calls.get())
        assertTrue(results.all { it?.product?.offName == "Milch" })
        // Later the stored data is used, without asking again
        shared.lookup("4006040000001", "de")
        assertEquals(1, calls.get())
    }

    @Test
    fun productOfAnotherDatabaseKeepsItsType() = kotlinx.coroutines.runBlocking {
        var requested: okhttp3.HttpUrl? = null
        // The interceptor answers for the host the redirect led to
        val client = OpenFoodFactsClient(limiter = testLimiter(10), client = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                requested = chain.request().url
                val request = chain.request().newBuilder()
                    .url(chain.request().url.newBuilder().host("world.openbeautyfacts.org").build())
                    .build()
                okhttp3.Response.Builder()
                    .request(request)
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(200)
                    .message("ok")
                    .body(
                        """{"status": "success", "product": {"product_name": "Shampoo"}}"""
                            .toResponseBody()
                    )
                    .build()
            }
            .build())
        val shared = ScannedProductRepository(dao = dao, imageDir = imageDir, offClient = client)

        val result = shared.lookup("8710447445990", "de")

        assertEquals("all", requested?.queryParameter("product_type"))
        assertEquals("beauty", result?.product?.productType)
        assertEquals("Shampoo", result?.product?.offName)
    }
}

private class FakeScannedProductDao : ScannedProductDao {
    private val products = linkedMapOf<String, ScannedProductEntity>()
    private val aliases = linkedMapOf<Pair<String, String>, ProductAliasEntity>()
    private val links = linkedMapOf<String, ItemProductLinkEntity>()

    override suspend fun getProduct(barcode: String) = products[barcode]
    override suspend fun upsertProduct(entity: ScannedProductEntity) { products[entity.barcode] = entity }
    override suspend fun getAllProducts() = products.values.toList()
    override suspend fun getAllAliases() = aliases.values.toList()
    override suspend fun markScanned(barcode: String, timestamp: Long) {
        products[barcode]?.let { products[barcode] = it.copy(lastScannedAt = timestamp) }
    }
    override suspend fun updateUserArea(barcode: String, areaKey: String?) {
        products[barcode]?.let { products[barcode] = it.copy(userAreaKey = areaKey) }
    }
    override suspend fun getAliases(barcode: String) = aliases.values
        .filter { it.barcode == barcode }
        .sortedWith(compareByDescending<ProductAliasEntity> { it.lastUsedAt }.thenByDescending { it.useCount })
    override suspend fun getAlias(barcode: String, normalized: String) = aliases[barcode to normalized]
    override suspend fun upsertAlias(entity: ProductAliasEntity) { aliases[entity.barcode to entity.normalized] = entity }
    override suspend fun deleteAlias(barcode: String, normalized: String) { aliases.remove(barcode to normalized) }
    override suspend fun findAliases(normalized: String) = aliases.values
        .filter { it.normalized == normalized }
        .sortedByDescending { it.lastUsedAt }
    override fun observeTitleImages() = kotlinx.coroutines.flow.flowOf(
        aliases.values.sortedBy { it.lastUsedAt }.mapNotNull { alias ->
            products[alias.barcode]?.imagePath?.let { TitleImage(alias.normalized, it) }
        }
    )
    override fun observeBarcodeImages() = kotlinx.coroutines.flow.flowOf(
        products.values.mapNotNull { p -> p.imagePath?.let { BarcodeImage(p.barcode, it) } }
    )
    override fun observeTitleBarcodes() = kotlinx.coroutines.flow.flowOf(
        aliases.values.sortedBy { it.lastUsedAt }.map { TitleBarcode(it.normalized, it.barcode) }
    )
    override suspend fun countAliases(barcode: String) = aliases.values.count { it.barcode == barcode }
    override suspend fun getLink(itemUid: String) = links[itemUid]
    override suspend fun upsertLink(entity: ItemProductLinkEntity) { links[entity.itemUid] = entity }
    override suspend fun deleteLink(itemUid: String) { links.remove(itemUid) }
    override suspend fun countLinks(barcode: String) = links.values.count { it.barcode == barcode }
    override suspend fun deleteProductRow(barcode: String) { products.remove(barcode) }
    override suspend fun deleteAliasesOf(barcode: String) { aliases.keys.removeAll { it.first == barcode } }
    override suspend fun deleteLinksOf(barcode: String) { links.values.removeAll { it.barcode == barcode } }
    override suspend fun deleteAllProducts() { products.clear() }
    override suspend fun deleteAllAliases() { aliases.clear() }
    override suspend fun deleteAllLinks() { links.clear() }
}
