package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ShoppingArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OffCategoryMappingTest {

    private val defaultAreas = ShoppingArea.enabledByDefault

    @Test
    fun rulesHaveNoDuplicateTags() {
        val tags = OffCategoryMapping.rules.map { it.first }
        assertEquals(tags.toSet().size, tags.size)
        assertTrue(tags.all { it.startsWith("en:") && it == it.lowercase() && !it.contains(' ') })
    }

    @Test
    fun specificTagWinsOverGeneralOneWhateverTheOrder() {
        val tags = listOf("en:soft-drinks", "en:beverages", "en:energy-drinks")
        assertEquals(ShoppingArea.ENERGY_DRINKS, OffCategoryMapping.mappedArea(tags))
        assertEquals(ShoppingArea.ENERGY_DRINKS, OffCategoryMapping.mappedArea(tags.reversed()))
    }

    @Test
    fun frozenAndCannedBeatFreshProduce() {
        assertEquals(
            ShoppingArea.FROZEN,
            OffCategoryMapping.mappedArea(listOf("en:plant-based-foods", "en:vegetables", "en:frozen-foods"))
        )
        assertEquals(
            ShoppingArea.CANNED_JARS,
            OffCategoryMapping.mappedArea(listOf("en:fishes", "en:canned-fishes"))
        )
    }

    @Test
    fun cheeseAndMilkBeatGeneralDairy() {
        assertEquals(ShoppingArea.CHEESE_DELI, OffCategoryMapping.mappedArea(listOf("en:dairies", "en:cheeses")))
        assertEquals(ShoppingArea.MILK, OffCategoryMapping.mappedArea(listOf("en:dairies", "en:milks")))
        assertEquals(ShoppingArea.DAIRY_EGGS, OffCategoryMapping.mappedArea(listOf("en:dairies", "en:yogurts")))
    }

    @Test
    fun realProductsFromScans() {
        // Tags as Open Food Facts returned them for products scanned on 2026-12-13
        val semiSkimmedMilk = "en:dairies,en:milks-liquid-and-powder,en:milks,en:homogenized-milks," +
            "en:pasteurised-products,en:semi-skimmed-milks,en:uht-milks"
        val peanutButter = "en:plant-based-foods-and-beverages,en:plant-based-foods,en:legumes-and-their-products," +
            "en:spreads,en:plant-based-spreads,en:nuts-and-their-products,en:oilseed-purees,en:legume-butters," +
            "en:nut-butters,en:peanut-butters,en:crunchy-peanut-butters"
        val ketchup = "en:plant-based-foods-and-beverages,en:plant-based-foods,en:fruits-and-vegetables-based-foods," +
            "en:vegetable-based-foods-and-beverages,en:condiments,en:vegetables-based-foods," +
            "en:tomatoes-and-their-products,en:sauces,en:tomato-sauces,en:ketchup,en:tomato-ketchup"
        fun area(tags: String) = OffCategoryMapping.mappedArea(OffCategoryMapping.parseStoredTags(tags))

        assertEquals(ShoppingArea.MILK, area(semiSkimmedMilk))
        assertEquals(ShoppingArea.BREAKFAST, area(peanutButter))
        assertEquals(ShoppingArea.SAUCES_SPICES, area(ketchup))
    }

    @Test
    fun unknownTagsGiveNoCategory() {
        assertNull(OffCategoryMapping.mappedArea(listOf("en:something-new")))
        assertNull(OffCategoryMapping.mappedArea(emptyList()))
    }

    @Test
    fun disabledCategoryFallsBackToClosestEnabledOne() {
        // Drinks store categories are off by default: an energy drink lands in "Drinks"
        assertEquals(
            ShoppingArea.DRINKS,
            OffCategoryMapping.areaFor(listOf("en:energy-drinks"), defaultAreas)
        )
        assertEquals(
            ShoppingArea.ENERGY_DRINKS,
            OffCategoryMapping.areaFor(listOf("en:energy-drinks"), ShoppingArea.entries)
        )
        // Sparkling wine goes to wine before alcohol
        assertEquals(
            ShoppingArea.WINE,
            OffCategoryMapping.enabledAreaFor(ShoppingArea.SPARKLING_WINE, listOf(ShoppingArea.WINE, ShoppingArea.ALCOHOL))
        )
    }

    @Test
    fun nothingEnabledInTheChainGivesNoCategory() {
        assertNull(OffCategoryMapping.enabledAreaFor(ShoppingArea.MILK, listOf(ShoppingArea.PRODUCE)))
    }

    @Test
    fun everyFallbackChainEndsInDefaultCategories() {
        // A supermarket with the default categories always finds a place for a mapped product
        OffCategoryMapping.rules.map { it.second }.distinct().forEach { area ->
            assertTrue(
                "no default category for $area",
                OffCategoryMapping.enabledAreaFor(area, defaultAreas) != null
            )
        }
    }

    @Test
    fun suggestedAreaPrefersUserThenHistoryThenMapping() {
        val product = ScannedProductEntity(
            barcode = "4066600204404", offName = "Spezi Zero", offBrand = "Paulaner", offQuantity = null,
            categoryTags = "en:beverages,en:soft-drinks", imageUrl = null, imagePath = null,
            fetchedAt = 1L, notFound = false, userAreaKey = null, lastScannedAt = 1L
        )
        fun result(p: ScannedProductEntity) =
            ScanLookupResult(p.barcode, ScanLookupResult.Status.FOUND, p, emptyList(), fromCache = true)
        val all = ShoppingArea.entries

        assertEquals(ShoppingArea.SOFT_DRINKS, result(product).suggestedArea(null, all))
        assertEquals(ShoppingArea.DRINKS, result(product).suggestedArea(ShoppingArea.DRINKS, all))
        assertEquals(
            ShoppingArea.IMPULSE_BUY,
            result(product.copy(userAreaKey = ShoppingArea.IMPULSE_BUY.key)).suggestedArea(ShoppingArea.DRINKS, all)
        )
        assertNull(result(product.copy(categoryTags = null)).suggestedArea(null, all))
    }

    @Test
    fun parsesStoredTags() {
        assertEquals(listOf("en:a", "en:b"), OffCategoryMapping.parseStoredTags(" en:a, ,en:b "))
        assertEquals(emptyList<String>(), OffCategoryMapping.parseStoredTags(null))
    }
}
