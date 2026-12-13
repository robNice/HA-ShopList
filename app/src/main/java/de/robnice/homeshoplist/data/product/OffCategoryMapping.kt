package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ShoppingArea
import de.robnice.homeshoplist.model.ShoppingArea.*

/**
 * Maps the category tags of Open Food Facts to the categories of the app.
 *
 * The rules are ordered from specific to general: the first rule whose tag the product has wins.
 * That is why frozen and canned food come before fruit, vegetables, meat and fish, and milk and
 * cheese before the general dairy tag.
 *
 * If the category found is turned off in the active market, [fallbacks] gives the next ones to try.
 */
object OffCategoryMapping {

    internal val rules: List<Pair<String, ShoppingArea>> = listOf(
        // Frozen and canned first: frozen peas are frozen food, not fresh vegetables
        "en:ice-cubes" to ICE_CUBES,
        "en:ice-creams" to FROZEN,
        "en:frozen-desserts" to FROZEN,
        "en:frozen-foods" to FROZEN,
        "en:canned-fishes" to CANNED_JARS,
        "en:canned-vegetables" to CANNED_JARS,
        "en:canned-fruits" to CANNED_JARS,
        "en:canned-legumes" to CANNED_JARS,
        "en:canned-meals" to CANNED_JARS,
        "en:pickles" to CANNED_JARS,
        "en:canned-foods" to CANNED_JARS,

        // Baby food and supplements (pet food is not in Open Food Facts)
        "en:baby-milks" to BABY,
        "en:baby-foods" to BABY,
        "en:dietary-supplements" to SUPPLEMENTS,

        // Drinks, specific before general
        "en:energy-drinks" to ENERGY_DRINKS,
        "en:sports-drinks" to SPORTS_DRINKS,
        "en:non-alcoholic-beers" to NON_ALCOHOLIC,
        "en:non-alcoholic-wines" to NON_ALCOHOLIC,
        "en:sparkling-wines" to SPARKLING_WINE,
        "en:champagnes" to SPARKLING_WINE,
        "en:wines" to WINE,
        "en:beers" to BEER,
        "en:liqueurs" to SPIRITS,
        "en:whisky" to SPIRITS,
        "en:vodka" to SPIRITS,
        "en:rums" to SPIRITS,
        "en:gins" to SPIRITS,
        "en:eaux-de-vie" to SPIRITS,
        "en:distilled-beverages" to SPIRITS,
        "en:alcoholic-beverages" to ALCOHOL,
        "en:tonic-water" to MIXERS,
        "en:syrups" to SYRUPS,
        "en:mineral-waters" to WATER,
        "en:spring-waters" to WATER,
        "en:waters" to WATER,
        "en:fruit-juices" to JUICES,
        "en:vegetable-juices" to JUICES,
        "en:fruit-nectars" to JUICES,
        "en:smoothies" to JUICES,
        "en:juices-and-nectars" to JUICES,
        "en:coffees" to COFFEE_TEA,
        "en:teas" to COFFEE_TEA,
        "en:herbal-teas" to COFFEE_TEA,
        "en:cocoa-and-chocolate-powders" to COFFEE_TEA,
        "en:plant-based-milk-alternatives" to MILK,
        "en:milks" to MILK,
        "en:iced-teas" to SOFT_DRINKS,
        "en:colas" to SOFT_DRINKS,
        "en:sodas" to SOFT_DRINKS,
        "en:carbonated-drinks" to SOFT_DRINKS,
        "en:soft-drinks" to SOFT_DRINKS,
        "en:beverages" to DRINKS,

        // Chilled food
        "en:eggs" to EGGS,
        "en:cheeses" to CHEESE_DELI,
        "en:hams" to COLD_CUTS,
        "en:salami" to COLD_CUTS,
        "en:sausages" to COLD_CUTS,
        "en:prepared-meats" to COLD_CUTS,
        "en:meat-analogues" to REFRIGERATED_CASES,
        "en:fresh-pasta" to REFRIGERATED_CASES,
        "en:yogurts" to DAIRY_EGGS,
        "en:creams" to DAIRY_EGGS,
        "en:butters" to DAIRY_EGGS,
        "en:dairy-desserts" to DAIRY_EGGS,
        "en:fermented-milk-products" to DAIRY_EGGS,
        "en:dairies" to DAIRY_EGGS,
        "en:fishes" to FISH_SEAFOOD,
        "en:seafood" to FISH_SEAFOOD,
        "en:poultries" to MEAT,
        "en:meats" to MEAT,

        // Breakfast, bread, sweets
        "en:breakfast-cereals" to BREAKFAST,
        "en:mueslis" to BREAKFAST,
        "en:hazelnut-spreads" to BREAKFAST,
        "en:jams" to BREAKFAST,
        "en:honeys" to BREAKFAST,
        "en:sweet-spreads" to BREAKFAST,
        "en:nut-butters" to BREAKFAST,
        "en:spreads" to BREAKFAST,
        "en:breads" to BAKERY,
        "en:viennoiseries" to BAKERY,
        "en:chocolates" to SNACKS_SWEETS,
        "en:candies" to SNACKS_SWEETS,
        "en:confectioneries" to SNACKS_SWEETS,
        "en:biscuits-and-cakes" to SNACKS_SWEETS,
        "en:chips-and-fries" to SNACKS_SWEETS,
        "en:salty-snacks" to SNACKS_SWEETS,
        "en:sweet-snacks" to SNACKS_SWEETS,
        "en:snacks" to SNACKS_SWEETS,

        // Pantry
        "en:mustards" to SAUCES_SPICES,
        "en:ketchup" to SAUCES_SPICES,
        "en:mayonnaises" to SAUCES_SPICES,
        "en:vinegars" to SAUCES_SPICES,
        "en:vegetable-oils" to SAUCES_SPICES,
        "en:salts" to SAUCES_SPICES,
        "en:spices" to SAUCES_SPICES,
        "en:sauces" to SAUCES_SPICES,
        "en:condiments" to SAUCES_SPICES,
        "en:pastas" to DRY_GOODS,
        "en:rices" to DRY_GOODS,
        "en:flours" to DRY_GOODS,
        "en:sugars" to DRY_GOODS,
        "en:dried-fruits" to DRY_GOODS,
        "en:nuts" to DRY_GOODS,
        "en:legumes" to DRY_GOODS,
        "en:cereals-and-their-products" to DRY_GOODS,

        // Fresh produce last: many processed foods also carry fruit or vegetable tags
        "en:fresh-vegetables" to PRODUCE,
        "en:fresh-fruits" to PRODUCE,
        "en:potatoes" to PRODUCE,
        "en:vegetables" to PRODUCE,
        "en:fruits" to PRODUCE,

        "en:soups" to GROCERIES,
        "en:meals" to GROCERIES
    )

    private val ruleIndex: Map<String, Int> = rules
        .mapIndexed { index, rule -> rule.first to index }
        .toMap()

    /** Next categories to try when a category is turned off, closest first. */
    internal val fallbacks: Map<ShoppingArea, List<ShoppingArea>> = mapOf(
        PRODUCE to listOf(GROCERIES),
        BAKERY to listOf(GROCERIES),
        MEAT to listOf(REFRIGERATED_CASES, GROCERIES),
        FISH_SEAFOOD to listOf(REFRIGERATED_CASES, GROCERIES),
        DAIRY_EGGS to listOf(REFRIGERATED_CASES, GROCERIES),
        CHEESE_DELI to listOf(DAIRY_EGGS, REFRIGERATED_CASES, GROCERIES),
        MILK to listOf(DAIRY_EGGS, REFRIGERATED_CASES, GROCERIES),
        EGGS to listOf(DAIRY_EGGS, GROCERIES),
        COLD_CUTS to listOf(REFRIGERATED_CASES, MEAT, GROCERIES),
        REFRIGERATED_CASES to listOf(GROCERIES),
        FROZEN to listOf(GROCERIES),
        ICE_CUBES to listOf(FROZEN, GROCERIES),
        DRY_GOODS to listOf(GROCERIES),
        CANNED_JARS to listOf(DRY_GOODS, GROCERIES),
        SAUCES_SPICES to listOf(DRY_GOODS, GROCERIES),
        BREAKFAST to listOf(GROCERIES),
        SNACKS_SWEETS to listOf(GROCERIES),
        COFFEE_TEA to listOf(GROCERIES),
        DRINKS to listOf(GROCERIES),
        ALCOHOL to listOf(DRINKS, GROCERIES),
        WATER to listOf(DRINKS, GROCERIES),
        SOFT_DRINKS to listOf(DRINKS, GROCERIES),
        JUICES to listOf(DRINKS, GROCERIES),
        ENERGY_DRINKS to listOf(SOFT_DRINKS, DRINKS, GROCERIES),
        SPORTS_DRINKS to listOf(SOFT_DRINKS, DRINKS, GROCERIES),
        MIXERS to listOf(SOFT_DRINKS, DRINKS, GROCERIES),
        SYRUPS to listOf(DRINKS, GROCERIES),
        NON_ALCOHOLIC to listOf(DRINKS, GROCERIES),
        BEER to listOf(ALCOHOL, DRINKS, GROCERIES),
        WINE to listOf(ALCOHOL, DRINKS, GROCERIES),
        SPIRITS to listOf(ALCOHOL, DRINKS, GROCERIES),
        SPARKLING_WINE to listOf(WINE, ALCOHOL, DRINKS, GROCERIES),
        SUPPLEMENTS to listOf(HEALTH),
        BABY to listOf(GROCERIES),
        PET to listOf(GROCERIES)
    )

    /** Category for the tags of a product, without regard to which categories are turned on. */
    fun mappedArea(categoryTags: Collection<String>): ShoppingArea? =
        categoryTags
            .mapNotNull { ruleIndex[it.trim().lowercase()] }
            .minOrNull()
            ?.let { rules[it].second }

    /** [area] itself if it is turned on, otherwise the closest fallback that is; null if none is. */
    fun enabledAreaFor(area: ShoppingArea, enabledAreas: Collection<ShoppingArea>): ShoppingArea? =
        (listOf(area) + fallbacks[area].orEmpty()).firstOrNull { it in enabledAreas }

    /** Category for a product in the active market: mapped from the tags, then narrowed to [enabledAreas]. */
    fun areaFor(categoryTags: Collection<String>, enabledAreas: Collection<ShoppingArea>): ShoppingArea? =
        mappedArea(categoryTags)?.let { enabledAreaFor(it, enabledAreas) }

    /** Splits the tags as stored in [ScannedProductEntity.categoryTags]. */
    fun parseStoredTags(stored: String?): List<String> =
        stored.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
}
