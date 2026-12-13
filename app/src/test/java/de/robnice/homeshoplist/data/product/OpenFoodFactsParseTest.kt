package de.robnice.homeshoplist.data.product

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenFoodFactsParseTest {

    @Test
    fun parsesFoundProduct() {
        val body = """
            {"code":"4066600204404","errors":[],"product":{"brands":"Paulaner, Paulaner Brauerei",
            "categories_tags":["en:beverages","en:soft-drinks"],
            "image_front_small_url":"https://images.openfoodfacts.org/images/products/406/660/020/4404/front_de.20.200.jpg",
            "product_name":"Spezi Zero international","product_name_de":"Spezi Zero","quantity":"0,5 l"},
            "result":{"id":"product_found"},"status":"success","warnings":[]}
        """.trimIndent()

        val result = OpenFoodFactsClient.parse(body, "de") as OffLookup.Found

        assertEquals("Spezi Zero", result.product.name)
        assertEquals("Paulaner", result.product.brand)
        assertEquals("0,5 l", result.product.quantity)
        assertEquals(listOf("en:beverages", "en:soft-drinks"), result.product.categoryTags)
        assertTrue(result.product.imageUrl!!.startsWith("https://images.openfoodfacts.org/"))
    }

    @Test
    fun fallsBackToGenericNameWithoutLocalizedOne() {
        val body = """{"product":{"product_name":"Milk"},"result":{"id":"product_found"},"status":"success"}"""

        val result = OpenFoodFactsClient.parse(body, "fr") as OffLookup.Found

        assertEquals("Milk", result.product.name)
    }

    @Test
    fun recognizesUnknownProduct() {
        val body = """{"code":"00000017","errors":[],"result":{"id":"product_not_found"},"status":"failure"}"""

        assertEquals(OffLookup.NotFound, OpenFoodFactsClient.parse(body, "de"))
    }

    @Test
    fun productWithoutAnythingToShowCountsAsUnknown() {
        val body = """{"product":{"product_name":"  ","categories_tags":[]},"result":{"id":"product_found"},"status":"success"}"""

        assertEquals(OffLookup.NotFound, OpenFoodFactsClient.parse(body, "de"))
    }

    @Test
    fun ignoresForeignImageUrls() {
        val body = """{"product":{"product_name":"X","image_front_small_url":"https://evil.example/x.jpg"},"status":"success"}"""

        val result = OpenFoodFactsClient.parse(body, "de") as OffLookup.Found

        assertNull(result.product.imageUrl)
    }

    @Test
    fun unreadableAnswerIsNull() {
        assertNull(OpenFoodFactsClient.parse("<html>busy</html>", "de"))
    }

    @Test
    fun normalizesBarcodes() {
        assertEquals("4066600204404", ScannedProductRepository.normalizeBarcode(" 4066600204404 "))
        assertEquals("12345670", ScannedProductRepository.normalizeBarcode("12345670"))
        assertNull(ScannedProductRepository.normalizeBarcode("12345"))
        assertNull(ScannedProductRepository.normalizeBarcode("40666002044a4"))
        assertNull(ScannedProductRepository.normalizeBarcode("../../etc"))
    }

    @Test
    fun titleSuggestionsAddBrandOnlyWhenMissing() {
        assertEquals(
            listOf("Fettarme H-Milch", "ja! Fettarme H-Milch"),
            ScanLookupResult.titleSuggestions("Fettarme H-Milch", "ja!")
        )
        assertEquals(listOf("Paulaner Spezi"), ScanLookupResult.titleSuggestions("Paulaner Spezi", "Paulaner"))
        assertEquals(listOf("ja!"), ScanLookupResult.titleSuggestions(null, "ja!"))
    }

    @Test
    fun freshnessFollowsExpiry() {
        val now = 1_000_000_000_000L
        val product = ScannedProductEntity(
            barcode = "4066600204404", offName = "Spezi", offBrand = null, offQuantity = null,
            categoryTags = null, imageUrl = null, imagePath = null, fetchedAt = now,
            notFound = false, userAreaKey = null, lastScannedAt = now
        )
        assertTrue(ScannedProductRepository.isFresh(product, now + ScannedProductRepository.OFF_DATA_MAX_AGE_MS))
        assertFalse(ScannedProductRepository.isFresh(product, now + ScannedProductRepository.OFF_DATA_MAX_AGE_MS + 1))
        val unknown = product.copy(notFound = true, offName = null)
        assertFalse(ScannedProductRepository.isFresh(unknown, now + ScannedProductRepository.NOT_FOUND_MAX_AGE_MS + 1))
        assertFalse(ScannedProductRepository.isFresh(product.copy(fetchedAt = 0L), now))
    }
}
