package de.robnice.homeshoplist.model

data class ShoppingItem(
    val id: String,
    val name: String,
    val complete: Boolean,
    val description: String? = null,
    val area: ShoppingArea? = null,
    /** Barcode of the product (Open Food Facts), stored in the name like the area; see encodeManagedItemName. */
    val barcode: String? = null,
    /** Front image of the product from the name, see [ProductImageRefs]; only read, never written from here. */
    val productImage: String? = null
)
