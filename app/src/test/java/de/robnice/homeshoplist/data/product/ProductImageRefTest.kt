package de.robnice.homeshoplist.data.product

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductImageRefTest {

    @Test
    fun foodImageIsOnlyItsFileName() {
        val url = "https://images.openfoodfacts.org/images/products/400/308/636/0002/front_de.4.200.jpg"

        assertEquals("front_de.4.200.jpg", ProductImageRef.fromUrl("4003086360002", url))
        assertEquals(url, ProductImageRef.toUrl("4003086360002", "front_de.4.200.jpg"))
    }

    @Test
    fun otherDatabasesKeepTheirType() {
        val url = "https://images.openbeautyfacts.org/images/products/622/300/065/9243/front_fr.3.200.jpg"

        val ref = ProductImageRef.fromUrl("6223000659243", url)
        assertEquals("beauty:front_fr.3.200.jpg", ref)
        assertEquals(url, ProductImageRef.toUrl("6223000659243", ref!!))
        assertEquals("beauty", ProductImageRef.productTypeOf(ref))
        assertNull(ProductImageRef.productTypeOf("front_de.4.200.jpg"))
    }

    @Test
    fun folderIsOnlyWrittenWhenItDoesNotFollowFromTheBarcode() {
        val unsplit = "https://images.openfoodfacts.org/images/products/87157277/front_nl.10.200.jpg"
        val padded = "https://images.openfoodfacts.org/images/products/000/008/715/7277/front_nl.10.200.jpg"

        assertEquals("front_nl.10.200.jpg", ProductImageRef.fromUrl("87157277", unsplit))
        val ref = ProductImageRef.fromUrl("87157277", padded)
        assertEquals("000/008/715/7277/front_nl.10.200.jpg", ref)
        assertEquals(padded, ProductImageRef.toUrl("87157277", ref!!))
    }

    @Test
    fun onlyImagesOfTheAssociation() {
        assertNull(ProductImageRef.fromUrl("4003086360002", "https://example.org/images/products/400/308/636/0002/front_de.4.200.jpg"))
        assertNull(ProductImageRef.fromUrl("4003086360002", null))
        assertNull(ProductImageRef.toUrl("4003086360002", "../front_de.4.200.jpg"))
        assertNull(ProductImageRef.toUrl("4003086360002", "front_de.4.200.png"))
        assertNull(ProductImageRef.toUrl("4003086360002", "cars:front_de.4.200.jpg"))
    }
}
