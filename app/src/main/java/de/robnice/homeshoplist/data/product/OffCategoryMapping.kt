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
 * The category found is used even if it is turned off in the active market: turning a category
 * off only keeps the category choice short, items of it are still shown with it.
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

        // Baby food and supplements (pet food comes from Open Pet Food Facts, see below)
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
        "en:meals" to GROCERIES,

        // Non-food products come from the other databases of the association (OffProject), each
        // with its own categories; tags as in their taxonomies, specific before general.
        // Open Beauty Facts
        "en:tampons" to FEMININE_HYGIENE,
        "en:intimate-hygiene" to FEMININE_HYGIENE,
        "en:toothpastes" to ORAL_CARE,
        "en:mouthwash" to ORAL_CARE,
        "en:baby-wipes" to BABY,
        "en:razors" to SHAVING,
        "en:shaving" to SHAVING,
        "en:shampoos" to HAIR_CARE,
        "en:hair-conditioners" to HAIR_CARE,
        "en:hair-dyes" to HAIR_CARE,
        "en:hair-styling-products" to HAIR_CARE,
        "en:hair-care" to HAIR_CARE,
        "en:hair" to HAIR_CARE,
        "en:perfumes" to FRAGRANCES,
        "en:makeup" to COSMETICS,
        "en:nail-products" to COSMETICS,
        "en:suncare" to SKIN_CARE,
        "en:face" to SKIN_CARE,
        "en:deodorants" to BODY_CARE,
        "en:shower-gels" to BODY_CARE,
        "en:showers-and-baths" to BODY_CARE,
        "en:soaps" to BODY_CARE,
        "en:body" to BODY_CARE,
        "en:hygiene" to BODY_CARE,

        // Open Products Facts
        "en:toothbrushes" to ORAL_CARE,
        "en:oral-care" to ORAL_CARE,
        "en:shaving-grooming" to SHAVING,
        "en:feminine-sanitary-supplies" to FEMININE_HYGIENE,
        "en:deodorant-anti-perspirant" to BODY_CARE,
        "en:personal-care" to PERSONAL_CARE,
        "en:cosmetics" to COSMETICS,
        "en:personal-care-products" to PERSONAL_CARE,
        "en:diapers" to BABY,
        "en:diapering" to BABY,
        "en:baby-toddler" to BABY,
        "en:laundry-detergents" to LAUNDRY,
        "en:laundry-detergent" to LAUNDRY,
        "en:fabric-softeners-dryer-sheets" to LAUNDRY,
        "en:laundry-supplies" to LAUNDRY,
        "en:dishwasher-tablets" to CLEANING,
        "en:dish-detergent-soap" to CLEANING,
        "en:bleach" to CLEANING,
        "en:household-cleaning-products" to CLEANING,
        "en:household-cleaning-supplies" to CLEANING,
        "en:detergents" to CLEANING,
        "en:household-chemicals" to CLEANING,
        "en:household-paper-products" to PAPER_GOODS,
        "en:garbage-bags" to HOUSEHOLD,
        "en:food-wraps" to HOUSEHOLD,
        "en:batteries" to HOUSEHOLD,
        "en:household-supplies" to HOUSEHOLD,
        "en:light-bulbs" to LIGHTING,
        "en:lighting" to LIGHTING,
        "en:first-aid" to HEALTH,
        "en:medicine-drugs" to HEALTH,
        "en:health-care" to HEALTH,
        "en:pet-supplies" to PET,
        "en:animals-pet-supplies" to PET,
        "en:party-supplies" to PARTY_SUPPLIES,
        "en:halloween-supplies" to PARTY_SUPPLIES,
        "en:party-celebration" to PARTY_SUPPLIES,
        "en:power-electrical-supplies" to ELECTRICAL,
        "en:plumbing" to PLUMBING,
        "en:building-materials" to BUILDING_MATERIALS,
        "en:tools" to TOOLS,
        "en:hardware" to HARDWARE,
        "en:vehicle-parts-accessories" to CAR_ACCESSORIES,
        // Garden
        "en:seeds" to SEEDS_BULBS,
        "en:plant-herb-growing-kits" to HARVEST_GROWING,
        "en:flowers" to FLOWERS,
        "en:aquatic-plants" to PONDS_WATER_FEATURES,
        "en:fountains-ponds" to PONDS_WATER_FEATURES,
        "en:indoor-outdoor-plants" to OUTDOOR_PLANTS,
        "en:trees" to OUTDOOR_PLANTS,
        "en:plants" to OUTDOOR_PLANTS,
        "en:fertilizers" to FERTILIZERS,
        "en:herbicides" to PLANT_PROTECTION,
        "en:disease-control" to PLANT_PROTECTION,
        "en:pesticides" to PLANT_PROTECTION,
        "en:soil" to SOIL_SUBSTRATES,
        "en:sands-soils" to SOIL_SUBSTRATES,
        "en:mulch" to SOIL_SUBSTRATES,
        "en:composting" to SOIL_SUBSTRATES,
        "en:pots-planters" to PLANTERS_POTS,
        "en:pot-planter-liners" to PLANTERS_POTS,
        "en:garden-pot-saucers-trays" to PLANTERS_POTS,
        "en:plant-stands" to PLANTERS_POTS,
        "en:watering-irrigation" to WATERING_IRRIGATION,
        "en:rain-barrels" to WATERING_IRRIGATION,
        "en:lawn-mowers" to GARDEN_MACHINERY,
        "en:outdoor-power-equipment" to GARDEN_MACHINERY,
        "en:outdoor-power-equipment-accessories" to GARDEN_MACHINERY,
        "en:gardening-tools" to GARDEN_TOOLS,
        "en:gardening-tool-accessories" to GARDEN_TOOLS,
        "en:greenhouses" to GARDEN_BUILDINGS,
        "en:outdoor-structures" to GARDEN_BUILDINGS,
        "en:outdoor-furniture" to GARDEN_FURNITURE,
        "en:outdoor-living" to GARDEN_FURNITURE,
        "en:lawn-ornaments-garden-sculptures" to GARDEN_DECOR,
        "en:outdoor-grills" to GRILLS_BBQ,
        "en:outdoor-grill-accessories" to GRILLS_BBQ,
        // Electronics and toys. Batteries (above) are electronics too, but stay with the household goods
        "en:baby-toys-activity-equipment" to BABY,
        "en:cameras" to PHOTO,
        "en:photography" to PHOTO,
        "en:electronics" to ELECTRONICS,
        "en:toys-games" to TOYS,

        // Open Pet Food Facts: all of it is pet food
        "en:dog-and-cat-food" to PET,
        "en:dry-pet-food" to PET,
        "en:wet-pet-food" to PET,
        "en:bird-food" to PET,
        "en:bird-and-fowl-food" to PET,
        "en:fish-food" to PET,
        "en:rabbit-food" to PET,
        "en:rodent-food" to PET,
        "en:horse-food" to PET,
        "en:reptile-food" to PET,
        "en:livestock-feed" to PET,
        "en:miscellaneous-pet-food" to PET
    )

    private val ruleIndex: Map<String, Int> = rules
        .mapIndexed { index, rule -> rule.first to index }
        .toMap()

    /** Category for the tags of a product; null if no rule matches. */
    fun mappedArea(categoryTags: Collection<String>): ShoppingArea? =
        categoryTags
            .mapNotNull { ruleIndex[it.trim().lowercase()] }
            .minOrNull()
            ?.let { rules[it].second }

    /** Splits the tags as stored in [ScannedProductEntity.categoryTags]. */
    fun parseStoredTags(stored: String?): List<String> =
        stored.orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
}
