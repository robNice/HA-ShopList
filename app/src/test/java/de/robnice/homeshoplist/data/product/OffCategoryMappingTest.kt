package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ShoppingArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OffCategoryMappingTest {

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
    fun nonFoodProductsOfTheOtherDatabases() {
        // Open Beauty Facts: shower gel, shampoo, toothpaste (tags with their parents, as stored)
        assertEquals(ShoppingArea.BODY_CARE, OffCategoryMapping.mappedArea(listOf("en:hygiene", "en:showers-and-baths", "en:shower-gels")))
        assertEquals(ShoppingArea.HAIR_CARE, OffCategoryMapping.mappedArea(listOf("en:hair", "en:shampoos")))
        assertEquals(ShoppingArea.ORAL_CARE, OffCategoryMapping.mappedArea(listOf("en:hygiene", "en:toothpastes")))
        // Open Products Facts: dishwasher tablets, toilet paper, laundry detergent
        assertEquals(ShoppingArea.CLEANING, OffCategoryMapping.mappedArea(listOf("en:household-chemicals", "en:dishwasher-tablets")))
        assertEquals(
            ShoppingArea.PAPER_GOODS,
            OffCategoryMapping.mappedArea(listOf("en:home-garden", "en:household-supplies", "en:household-paper-products", "en:toilet-papers"))
        )
        assertEquals(ShoppingArea.LAUNDRY, OffCategoryMapping.mappedArea(listOf("en:household-supplies", "en:laundry-supplies", "en:laundry-detergent")))
        // Open Pet Food Facts
        assertEquals(ShoppingArea.PET, OffCategoryMapping.mappedArea(listOf("en:dog-and-cat-food", "en:cat-food", "en:wet-cat-food")))
    }

    @Test
    fun gardenProductsOfOpenProductsFacts() {
        assertEquals(ShoppingArea.SEEDS_BULBS, OffCategoryMapping.mappedArea(listOf("en:home-garden", "en:plants", "en:seeds")))
        assertEquals(
            ShoppingArea.SOIL_SUBSTRATES,
            OffCategoryMapping.mappedArea(listOf("en:lawn-garden", "en:gardening", "en:sands-soils", "en:soil"))
        )
        assertEquals(
            ShoppingArea.GARDEN_MACHINERY,
            OffCategoryMapping.mappedArea(listOf("en:lawn-garden", "en:outdoor-power-equipment", "en:lawn-mowers", "en:robotic-mowers"))
        )
        assertEquals(ShoppingArea.WATERING_IRRIGATION, OffCategoryMapping.mappedArea(listOf("en:watering-irrigation", "en:garden-hoses")))
    }

    @Test
    fun electronicsAndToys() {
        assertEquals(ShoppingArea.ELECTRONICS, OffCategoryMapping.mappedArea(listOf("en:electronics", "en:audio", "en:headphones")))
        assertEquals(ShoppingArea.TOYS, OffCategoryMapping.mappedArea(listOf("en:toys-games", "en:toys", "en:puzzles")))
        assertEquals(ShoppingArea.PHOTO, OffCategoryMapping.mappedArea(listOf("en:cameras-optics", "en:cameras")))
        // Batteries belong to electronics as well, but go to the household goods
        assertEquals(
            ShoppingArea.HOUSEHOLD,
            OffCategoryMapping.mappedArea(listOf("en:electronics", "en:electronics-accessories", "en:power", "en:batteries"))
        )
        assertEquals(ShoppingArea.BABY, OffCategoryMapping.mappedArea(listOf("en:baby-toddler", "en:baby-toys-activity-equipment")))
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

        assertEquals(ShoppingArea.SOFT_DRINKS, result(product).suggestedArea(null))
        assertEquals(ShoppingArea.DRINKS, result(product).suggestedArea(ShoppingArea.DRINKS))
        assertEquals(
            ShoppingArea.IMPULSE_BUY,
            result(product.copy(userAreaKey = ShoppingArea.IMPULSE_BUY.key)).suggestedArea(ShoppingArea.DRINKS)
        )
        assertNull(result(product.copy(categoryTags = null)).suggestedArea(null))
        // "Other" is no category: neither from the user nor from the history it hides the mapping
        assertEquals(
            ShoppingArea.SOFT_DRINKS,
            result(product.copy(userAreaKey = ShoppingArea.OTHER.key)).suggestedArea(ShoppingArea.OTHER)
        )
        // Soft drinks are off in a new store, but still suggested: turning off only shortens the choice
        assertTrue(ShoppingArea.SOFT_DRINKS in ShoppingArea.disabledByDefault)
    }

    @Test
    fun parsesStoredTags() {
        assertEquals(listOf("en:a", "en:b"), OffCategoryMapping.parseStoredTags(" en:a, ,en:b "))
        assertEquals(emptyList<String>(), OffCategoryMapping.parseStoredTags(null))
    }
}
