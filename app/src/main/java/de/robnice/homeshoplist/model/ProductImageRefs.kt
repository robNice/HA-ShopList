package de.robnice.homeshoplist.model

import java.util.concurrent.ConcurrentHashMap

/**
 * The image references (see data.product.ProductImageRef) known on this device, by barcode: from
 * the products looked up here and from the names of list items. When an item with a barcode is
 * written, its reference goes into the name as well, also if the item is only renamed.
 */
object ProductImageRefs {
    /** Characters of a reference: an optional product type, digit folders and a .jpg file. */
    internal val PATTERN = Regex("""(?:[a-z]+:)?(?:\d+/)*[A-Za-z0-9_-]+(?:\.[A-Za-z0-9_-]+)*\.jpg""")

    /**
     * First version of the phone app that keeps barcode and image in an item when changing it;
     * older ones drop them. Named in the consent dialog of Open Food Facts.
     */
    const val MIN_APP_VERSION = "1.19.0"

    private val refs = ConcurrentHashMap<String, String>()

    fun isValid(ref: String): Boolean = ref.length <= MAX_LENGTH && PATTERN.matches(ref)

    fun remember(barcode: String, ref: String?) {
        if (ref != null && isValid(ref)) refs[barcode] = ref
    }

    operator fun get(barcode: String?): String? = barcode?.let { refs[it] }

    internal fun clear() = refs.clear()

    private const val MAX_LENGTH = 80
}
