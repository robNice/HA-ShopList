package de.robnice.homeshoplist.data.product

import de.robnice.homeshoplist.model.ProductImageRefs

/**
 * The front image of a product as it is stored in the name of a list item, so that other devices
 * only download the picture and do not have to ask Open Food Facts for the product:
 * "[<product type>:][<folder>/]<file>", for example "front_de.4.200.jpg" or
 * "beauty:front_fr.3.200.jpg".
 *
 * The product type is left out for Open Food Facts, the folder when it follows from the barcode
 * ([folderOf]); it is only written for barcodes stored differently.
 */
object ProductImageRef {
    private val IMAGE_URL = Regex(
        """^https://images\.(open(?:food|beauty|petfood|products)facts\.org)/images/products/(\d+(?:/\d+)*)/([A-Za-z0-9_-]+(?:\.[A-Za-z0-9_-]+)*\.jpg)$"""
    )

    /** Folder of the images of [barcode] at Open Food Facts: 13 digits are split 3/3/3/4. */
    fun folderOf(barcode: String): String =
        if (barcode.length == 13) {
            "${barcode.substring(0, 3)}/${barcode.substring(3, 6)}/${barcode.substring(6, 9)}/${barcode.substring(9)}"
        } else {
            barcode
        }

    /** The reference for the image at [url]; null if it is no image of a product of the association. */
    fun fromUrl(barcode: String, url: String?): String? {
        val match = IMAGE_URL.find(url ?: return null) ?: return null
        val (domain, folder, file) = match.destructured
        val project = OffProject.entries.firstOrNull { it.domain == domain } ?: return null
        val type = if (project == OffProject.FOOD) "" else project.productType + ":"
        val path = if (folder == folderOf(barcode)) file else "$folder/$file"
        return (type + path).takeIf { ProductImageRefs.isValid(it) }
    }

    /** Address of the image of [ref] for [barcode]; null if [ref] is not valid. */
    fun toUrl(barcode: String, ref: String): String? {
        if (!ProductImageRefs.isValid(ref)) return null
        val type = ref.substringBefore(':', "")
        val project = if (type.isEmpty()) OffProject.FOOD else OffProject.entries.firstOrNull { it.productType == type }
        project ?: return null
        val path = ref.substringAfter(':')
        val folderAndFile = if ('/' in path) path else "${folderOf(barcode)}/$path"
        return "https://images.${project.domain}/images/products/$folderAndFile"
    }

    /** The product type of [ref], as stored for products ("food" is stored as null). */
    fun productTypeOf(ref: String): String? =
        ref.substringBefore(':', "").takeIf { it.isNotEmpty() && it != OffProject.FOOD.productType }
}
