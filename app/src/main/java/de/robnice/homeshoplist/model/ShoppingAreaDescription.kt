package de.robnice.homeshoplist.model

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

private const val META_ITEM_PREFIX = ".__ha_shoplist_meta__:"
private const val META_TYPE = "ha-shoplist-meta"
private const val META_VERSION = 1
private const val AREA_DESCRIPTION_PREFIX = ".__ha_shoplist_area__:"
private const val AREA_TYPE = "ha-shoplist-area"
private const val AREA_NAME_SEPARATOR = "\u0000 | "
/**
 * Barcode of a scanned product, between the name and the area suffix:
 * "Name\u0000 ~ off-<barcode>\u0000 | <area>". Before the area, so that older app versions and
 * the watch (name up to the first NUL, area after the last area separator) still read both.
 * After the barcode the product's front image may follow ("~ off-<barcode> front_de.4.200.jpg",
 * see [ProductImageRefs]): other devices then only download the picture.
 */
private const val PRODUCT_NAME_SEPARATOR = "\u0000 ~ "
private const val PRODUCT_PREFIX = "off-"
private val PRODUCT_CODE = Regex("""~\s*off-(\d{8,14})(?: (${ProductImageRefs.PATTERN.pattern}))?""")

private val metaAdapter = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()
    .adapter(MetaItemPayload::class.java)

private val areaAdapter = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()
    .adapter(AreaDescriptionPayload::class.java)

data class ShoppingListMeta(
    val itemAreas: Map<String, ShoppingArea>
)

data class ManagedItemName(
    val visibleName: String,
    val area: ShoppingArea?,
    val barcode: String? = null,
    /** Front image of the product, see [ProductImageRefs]. */
    val productImage: String? = null
)

fun parseMetaItemName(name: String?): ShoppingListMeta? {
    val payload = parseMetaItemPayload(name) ?: return null
    return ShoppingListMeta(
        itemAreas = payload.areas
            .mapNotNull { (itemId, areaKey) ->
                ShoppingArea.fromKey(areaKey)?.let { area -> itemId to area }
            }
            .toMap()
    )
}

fun encodeMetaItemName(itemAreas: Map<String, ShoppingArea>): String {
    val sortedAreas = linkedMapOf<String, String>()
    itemAreas.toSortedMap().forEach { (itemId, area) ->
        sortedAreas[itemId] = area.key
    }

    return META_ITEM_PREFIX + metaAdapter.toJson(
        MetaItemPayload(
            type = META_TYPE,
            version = META_VERSION,
            areas = sortedAreas
        )
    )
}

fun isMetaItemName(name: String?): Boolean {
    return parseMetaItemPayload(name) != null
}

fun parseAreaDescription(description: String?): ShoppingArea? {
    val payload = parseAreaDescriptionPayload(description) ?: return null
    return ShoppingArea.fromKey(payload.area)
}

fun parseManagedItemName(name: String?): ManagedItemName {
    if (name.isNullOrEmpty()) {
        return ManagedItemName(
            visibleName = name.orEmpty(),
            area = null
        )
    }

    // A NUL byte never belongs to a user-visible name; it only ever starts our area suffix.
    // Some backends (e.g. Mealie) return the suffix mangled ("Name\u0000 |",
    // "Name\u0000\u0000 | key", "Name\u0000 |\u0000 | key"), so everything from the first NUL
    // on is treated as suffix and the area is taken from the last intact separator, if any.
    if (name.indexOf('\u0000') < 0) {
        return ManagedItemName(
            visibleName = name,
            area = null
        )
    }

    val separatorIndex = name.lastIndexOf(AREA_NAME_SEPARATOR)
    val area = if (separatorIndex >= 0) {
        ShoppingArea.fromKey(name.substring(separatorIndex + AREA_NAME_SEPARATOR.length))
    } else {
        null
    }

    // Only after the first NUL, so a "~ off-…" typed by the user is never taken for a barcode
    val product = PRODUCT_CODE.find(name.substring(name.indexOf('\u0000')))
    val barcode = product?.groupValues?.get(1)
    val productImage = product?.groupValues?.get(2)?.takeIf { ProductImageRefs.isValid(it) }
    if (barcode != null) ProductImageRefs.remember(barcode, productImage)

    return ManagedItemName(
        visibleName = sanitizeVisibleItemName(name),
        area = area,
        barcode = barcode,
        productImage = productImage
    )
}

/** Strips anything from the first NUL byte on (a possibly mangled area suffix). */
fun sanitizeVisibleItemName(name: String): String {
    val beforeNul = name.substringBefore('\u0000').trim()
    return beforeNul.ifEmpty { name.replace("\u0000", "").trim() }
}

/** [productImage]: the front image of the product; by default the one known for [barcode] on this device. */
fun encodeManagedItemName(
    name: String,
    area: ShoppingArea?,
    barcode: String? = null,
    productImage: String? = ProductImageRefs[barcode]
): String {
    val cleanName = sanitizeVisibleItemName(name)
    val image = productImage?.takeIf { ProductImageRefs.isValid(it) }?.let { " $it" }.orEmpty()
    val product = barcode?.takeIf { code -> code.length in 8..14 && code.all { it.isDigit() } }
        ?.let { PRODUCT_NAME_SEPARATOR + PRODUCT_PREFIX + it + image }
        .orEmpty()
    area ?: return cleanName + product
    return cleanName + product + AREA_NAME_SEPARATOR + area.key
}

fun encodeAreaDescription(area: ShoppingArea?): String? {
    area ?: return null
    return encodeAreaPayload(area)
}

private fun parseMetaItemPayload(name: String?): MetaItemPayload? {
    if (name.isNullOrBlank() || !name.startsWith(META_ITEM_PREFIX)) {
        return null
    }

    val payload = name.removePrefix(META_ITEM_PREFIX)
    return runCatching { metaAdapter.fromJson(payload) }
        .getOrNull()
        ?.takeIf { it.type == META_TYPE }
}

private fun parseAreaDescriptionPayload(description: String?): AreaDescriptionPayload? {
    return parseAreaPayload(
        rawValue = description,
        prefix = AREA_DESCRIPTION_PREFIX,
        expectedType = AREA_TYPE
    )
}

private fun encodeAreaPayload(area: ShoppingArea): String {
    return AREA_DESCRIPTION_PREFIX + areaAdapter.toJson(
        AreaDescriptionPayload(
            type = AREA_TYPE,
            version = META_VERSION,
            area = area.key
        )
    )
}

private fun parseAreaPayload(
    rawValue: String?,
    prefix: String,
    expectedType: String
): AreaDescriptionPayload? {
    if (rawValue.isNullOrBlank() || !rawValue.startsWith(prefix)) {
        return null
    }

    val payload = rawValue.removePrefix(prefix)
    return runCatching { areaAdapter.fromJson(payload) }
        .getOrNull()
        ?.takeIf { it.type == expectedType }
}

@JsonClass(generateAdapter = true)
private data class MetaItemPayload(
    val type: String,
    val version: Int = META_VERSION,
    val areas: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
private data class AreaDescriptionPayload(
    val type: String,
    val version: Int = META_VERSION,
    val area: String
)
