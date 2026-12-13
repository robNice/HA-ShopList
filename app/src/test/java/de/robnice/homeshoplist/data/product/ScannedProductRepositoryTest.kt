package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ShoppingArea
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class ScannedProductRepositoryTest {

    private val dao = FakeScannedProductDao()
    private val repository = ScannedProductRepository(
        dao = dao,
        imageDir = Files.createTempDirectory("images").toFile(),
        offClient = OpenFoodFactsClient()
    )

    private fun product(barcode: String, name: String? = "Fettarme H-Milch", brand: String? = "ja!") =
        ScannedProductEntity(
            barcode = barcode, offName = name, offBrand = brand, offQuantity = "1 l",
            categoryTags = "en:milks", imageUrl = null, imagePath = null, fetchedAt = 1L,
            notFound = false, userAreaKey = null, lastScannedAt = 1L
        )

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
}

private class FakeScannedProductDao : ScannedProductDao {
    private val products = linkedMapOf<String, ScannedProductEntity>()
    private val aliases = linkedMapOf<Pair<String, String>, ProductAliasEntity>()
    private val links = linkedMapOf<String, ItemProductLinkEntity>()

    override suspend fun getProduct(barcode: String) = products[barcode]
    override suspend fun upsertProduct(entity: ScannedProductEntity) { products[entity.barcode] = entity }
    override suspend fun getAllProducts() = products.values.toList()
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
    override suspend fun countAliases(barcode: String) = aliases.values.count { it.barcode == barcode }
    override suspend fun getLink(itemUid: String) = links[itemUid]
    override suspend fun upsertLink(entity: ItemProductLinkEntity) { links[entity.itemUid] = entity }
    override suspend fun deleteLink(itemUid: String) { links.remove(itemUid) }
    override suspend fun countLinks(barcode: String) = links.values.count { it.barcode == barcode }
    override suspend fun deleteProductRow(barcode: String) { products.remove(barcode) }
    override suspend fun deleteAliasesOf(barcode: String) { aliases.keys.removeAll { it.first == barcode } }
    override suspend fun deleteLinksOf(barcode: String) { links.values.removeAll { it.barcode == barcode } }
}
