package de.robnice.homeshoplist.data.product

/**
 * The databases of the Open Food Facts association. A product request with "product_type=all"
 * to Open Food Facts is redirected to the one that has the product (cosmetics, pet food, others).
 */
enum class OffProject(
    /** Value of "product_type" at Open Food Facts. */
    val productType: String,
    val displayName: String,
    /** Domain without subdomain, for example "openbeautyfacts.org". */
    val domain: String
) {
    FOOD("food", "Open Food Facts", "openfoodfacts.org"),
    BEAUTY("beauty", "Open Beauty Facts", "openbeautyfacts.org"),
    PET_FOOD("petfood", "Open Pet Food Facts", "openpetfoodfacts.org"),
    PRODUCTS("product", "Open Products Facts", "openproductsfacts.org");

    /** Page of a product on the website of this project. */
    fun productPage(barcode: String): String = "https://world.$domain/product/$barcode"

    companion object {
        /** The project of a stored "product_type"; Open Food Facts if unknown (older entries). */
        fun of(productType: String?): OffProject =
            entries.firstOrNull { it.productType == productType } ?: FOOD

        /** The project a server of the association belongs to, by its host; null for other hosts. */
        fun ofHost(host: String): OffProject? =
            entries.firstOrNull { host == it.domain || host.endsWith("." + it.domain) }
    }
}
