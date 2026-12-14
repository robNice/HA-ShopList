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

    @Test
    fun photoUrlComesFromTheSelectedFrontImage() {
        val images = org.json.JSONObject(
            """{"selected":{"front":{"de":{"imgid":"122"},"en":{"imgid":180}}},"uploaded":{}}"""
        )
        val front = "https://images.openfoodfacts.org/images/products/301/762/042/2003/front_en.879.200.jpg"

        val photo = OpenFoodFactsClient.photoUrlFrom(images, front)

        assertEquals("https://images.openfoodfacts.org/images/products/301/762/042/2003/180.400.jpg", photo)
        assertEquals(
            "https://images.openfoodfacts.org/images/products/301/762/042/2003/180.jpg",
            OpenFoodFactsClient.fullSizeUrl(photo!!)
        )
    }

    @Test
    fun photoUrlIsNullWithoutTheLanguageOfTheFrontImage() {
        val images = org.json.JSONObject("""{"selected":{"front":{"de":{"imgid":"122"}}}}""")
        val front = "https://images.openfoodfacts.org/images/products/301/762/042/2003/front_en.879.200.jpg"

        assertEquals(null, OpenFoodFactsClient.photoUrlFrom(images, front))
        assertEquals(null, OpenFoodFactsClient.photoUrlFrom(images, "https://example.com/front_de.1.200.jpg"))
    }

    @Test
    fun searchPageKeepsProductsWithBarcodeAndName() {
        val body = """
            {"count": 45, "page": "2", "page_size": 20, "skip": 20, "products": [
              {"code": "4006040000001", "product_name": "Milk", "product_name_de": "Milch", "brands": "ja!, Rewe", "quantity": "1 l",
               "image_front_small_url": "https://images.openfoodfacts.org/images/products/400/604/000/0001/front_de.3.200.jpg"},
              {"code": "4006040000001", "product_name": "Doppelt"},
              {"code": "123", "product_name": "Kein Barcode"},
              {"code": "4006040000002", "product_name": " ", "brands": ""},
              {"code": "40060400", "brands": "Nur Marke", "image_front_small_url": "https://example.com/x.jpg"}
            ]}
        """.trimIndent()

        val page = OpenFoodFactsClient.parseSearch(body, "de", requestedPage = 2, pageSize = 20)!!

        assertEquals(listOf("4006040000001", "40060400"), page.hits.map { it.barcode })
        assertEquals(
            OffSearchHit(
                "4006040000001", "Milch", "ja!", "1 l",
                "https://images.openfoodfacts.org/images/products/400/604/000/0001/front_de.3.200.jpg"
            ),
            page.hits.first()
        )
        // Only pictures from Open Food Facts
        assertNull(page.hits.last().imageUrl)
        assertEquals(2, page.page)
        assertEquals(3, page.pageCount)
        assertEquals(45, page.count)
    }

    @Test
    fun searchAcceptsHitsOfTheNewerServiceAndRejectsOtherAnswers() {
        val page = OpenFoodFactsClient.parseSearch(
            """{"hits": [{"code": "4006040000001", "product_name": "Milch"}], "count": 1, "page": 1, "page_size": 20, "page_count": 1}""",
            "de", 1, 20
        )!!
        assertEquals(1, page.hits.size)
        assertEquals(1, page.pageCount)
        assertNull(OpenFoodFactsClient.parseSearch("<html>busy</html>", "de", 1, 20))
        assertNull(OpenFoodFactsClient.parseSearch("""{"status": 0}""", "de", 1, 20))
    }

    @Test
    fun pageCountOfSearchPlIsNotTheNumberOfPages() {
        // search.pl: "page_count" is the number of products on this page (seen with "Multisaft")
        val page = OpenFoodFactsClient.parseSearch(
            """{"count": 8, "page": 1, "page_count": 8, "page_size": 20, "products": [{"code": "4003240993008", "product_name": "Multisaft"}]}""",
            "de", 1, 20
        )!!
        assertEquals(1, page.pageCount)
    }

    @Test
    fun emptySearchResultHasNoPages() {
        val page = OpenFoodFactsClient.parseSearch("""{"count": 0, "page": 1, "page_size": 20, "products": []}""", "de", 1, 20)!!
        assertTrue(page.hits.isEmpty())
        assertEquals(0, page.pageCount)
    }

    @Test
    fun imagesOfTheOtherDatabasesOfTheAssociationAreAllowed() {
        assertTrue(OpenFoodFactsClient.isOffImageUrl("https://images.openbeautyfacts.org/images/products/871/044/744/5990/front_en.3.200.jpg"))
        assertTrue(OpenFoodFactsClient.isOffImageUrl("https://images.openproductsfacts.org/images/products/376/004/418/3738/front_fr.4.200.jpg"))
        assertTrue(!OpenFoodFactsClient.isOffImageUrl("https://images.openbeautyfacts.org.example.com/x.jpg"))
        assertTrue(!OpenFoodFactsClient.isOffImageUrl("https://example.com/images.openfoodfacts.org/x.jpg"))
    }

    @Test
    fun projectIsFoundByHostAndStoredType() {
        assertEquals(OffProject.BEAUTY, OffProject.ofHost("world.openbeautyfacts.org"))
        assertEquals(OffProject.FOOD, OffProject.ofHost("world.openfoodfacts.org"))
        assertEquals(null, OffProject.ofHost("openfoodfacts.org.example.com"))
        assertEquals(OffProject.FOOD, OffProject.of(null))
        assertEquals(OffProject.PRODUCTS, OffProject.of("product"))
        assertEquals("https://world.openpetfoodfacts.org/product/123", OffProject.PET_FOOD.productPage("123"))
    }
}
