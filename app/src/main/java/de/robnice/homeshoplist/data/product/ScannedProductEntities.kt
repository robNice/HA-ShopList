package de.robnice.homeshoplist.data.product

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A product found by its barcode. The Open Food Facts fields are a cache and expire
 * (see [ScannedProductRepository]); the choices of the user ([userAreaKey], aliases, links) do not.
 */
@Entity(tableName = "scanned_product")
data class ScannedProductEntity(
    @PrimaryKey
    val barcode: String,
    /** Product name from Open Food Facts, in the language of the app if available. */
    val offName: String?,
    /** First brand from Open Food Facts. */
    val offBrand: String?,
    /** Package size as Open Food Facts gives it, for example "0,5 l". */
    val offQuantity: String?,
    /** Category tags of Open Food Facts, separated by commas, most general first. */
    val categoryTags: String?,
    val imageUrl: String?,
    /** Local copy of the product image, absolute path. */
    val imagePath: String?,
    /** When Open Food Facts was last asked successfully; 0 when the data has expired. */
    val fetchedAt: Long,
    /** Open Food Facts does not know the barcode (as of [fetchedAt]). */
    val notFound: Boolean,
    /** Category chosen by the user for this product; wins over the automatic mapping. */
    val userAreaKey: String?,
    /**
     * Uncropped photo behind the front image (Open Food Facts, 400 px); the full size is the same
     * address without ".400". Its local copy is [ScannedProductRepository.photoFile].
     */
    val photoUrl: String? = null,
    val lastScannedAt: Long,
    /**
     * The database of the association that has the product ("food", "beauty", "petfood",
     * "product", see [OffProject]); null for Open Food Facts and entries stored before.
     */
    val productType: String? = null
) {
    val hasOffData: Boolean
        get() = !notFound && fetchedAt > 0L && !offName.isNullOrBlank()
}

/** A title the user has given a product, exactly as typed, for example "12 x Milch". */
@Entity(tableName = "product_alias", primaryKeys = ["barcode", "normalized"])
data class ProductAliasEntity(
    val barcode: String,
    val normalized: String,
    val text: String,
    val useCount: Int,
    val lastUsedAt: Long
)

/** Which product an item of a list belongs to. Only kept on this device. */
@Entity(tableName = "item_product_link")
data class ItemProductLinkEntity(
    @PrimaryKey
    val itemUid: String,
    val listEntityId: String,
    val barcode: String,
    val createdAt: Long
)

/** Image of the product an alias belongs to; result of [ScannedProductDao.observeTitleImages]. */
data class TitleImage(
    val title: String,
    val imagePath: String
)

/** Image of a product; result of [ScannedProductDao.observeBarcodeImages]. */
data class BarcodeImage(
    val barcode: String,
    val imagePath: String
)

/** Product of an alias; result of [ScannedProductDao.observeTitleBarcodes]. */
data class TitleBarcode(
    val title: String,
    val barcode: String
)
