package de.robnice.homeshoplist

import de.robnice.homeshoplist.model.ShoppingArea
import de.robnice.homeshoplist.model.encodeAreaDescription
import de.robnice.homeshoplist.model.encodeManagedItemName
import de.robnice.homeshoplist.model.encodeMetaItemName
import de.robnice.homeshoplist.model.isMetaItemName
import de.robnice.homeshoplist.model.parseAreaDescription
import de.robnice.homeshoplist.model.parseManagedItemName
import de.robnice.homeshoplist.model.parseMetaItemName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingAreaDescriptionTest {

    @Test
    fun `parse managed area description`() {
        val description = """.__ha_shoplist_area__:{"type":"ha-shoplist-area","version":1,"area":"dairy_eggs"}"""

        assertEquals(ShoppingArea.DAIRY_EGGS, parseAreaDescription(description))
    }

    @Test
    fun `ignore broken managed area description`() {
        assertNull(parseAreaDescription(".__ha_shoplist_area__:{broken"))
    }

    @Test
    fun `encode managed area description`() {
        assertEquals(
            """.__ha_shoplist_area__:{"type":"ha-shoplist-area","version":1,"area":"drinks"}""",
            encodeAreaDescription(ShoppingArea.DRINKS)
        )
    }

    @Test
    fun `parse meta item name with known areas`() {
        val name = """.__ha_shoplist_meta__:{"type":"ha-shoplist-meta","version":1,"areas":{"uid-1":"dairy_eggs","uid-2":"drinks"}}"""

        val meta = parseMetaItemName(name)

        assertEquals(ShoppingArea.DAIRY_EGGS, meta?.itemAreas?.get("uid-1"))
        assertEquals(ShoppingArea.DRINKS, meta?.itemAreas?.get("uid-2"))
        assertTrue(isMetaItemName(name))
    }

    @Test
    fun `ignore broken meta item names`() {
        assertNull(parseMetaItemName(".__ha_shoplist_meta__:{broken"))
        assertFalse(isMetaItemName(".__ha_shoplist_meta__:{broken"))
    }

    @Test
    fun `ignore unknown areas in meta item names`() {
        val name = """.__ha_shoplist_meta__:{"type":"ha-shoplist-meta","version":1,"areas":{"uid-1":"unknown"}}"""

        val meta = parseMetaItemName(name)

        assertTrue(isMetaItemName(name))
        assertTrue(meta?.itemAreas?.isEmpty() == true)
    }

    @Test
    fun `encode meta item names deterministically`() {
        val name = encodeMetaItemName(
            mapOf(
                "uid-2" to ShoppingArea.DRINKS,
                "uid-1" to ShoppingArea.DAIRY_EGGS
            )
        )

        assertEquals(
            """.__ha_shoplist_meta__:{"type":"ha-shoplist-meta","version":1,"areas":{"uid-1":"dairy_eggs","uid-2":"drinks"}}""",
            name
        )
    }

    @Test
    fun `managed item name uses nullbyte separator`() {
        val encoded = encodeManagedItemName("Tomaten", ShoppingArea.PRODUCE)
        val managed = parseManagedItemName(encoded)

        assertEquals("Tomaten\u0000 | produce", encoded)
        assertEquals("Tomaten", managed.visibleName)
        assertEquals(ShoppingArea.PRODUCE, managed.area)
    }

    @Test
    fun `mangled suffixes from mealie are stripped from visible name`() {
        val cases = mapOf(
            "Tortellini\u0000 |" to null,
            "Tortellini\u0000\u0000 | groceries" to ShoppingArea.GROCERIES,
            "Tortellini\u0000 |\u0000 | groceries" to ShoppingArea.GROCERIES,
            "Tortellini\u0000 | unknown" to null
        )
        cases.forEach { (raw, expectedArea) ->
            val managed = parseManagedItemName(raw)
            assertEquals(raw, "Tortellini", managed.visibleName)
            assertEquals(raw, expectedArea, managed.area)
        }
    }

    @Test
    fun `encoding a mangled name does not stack suffixes`() {
        assertEquals(
            "Tortellini\u0000 | groceries",
            encodeManagedItemName("Tortellini\u0000 |", ShoppingArea.GROCERIES)
        )
    }

    @Test
    fun `legacy visible pipe suffix is no longer parsed as area`() {
        val managed = parseManagedItemName("Tomaten | other | produce")

        assertEquals("Tomaten | other | produce", managed.visibleName)
        assertNull(managed.area)
    }

    @Test
    fun barcodeIsStoredBetweenNameAndArea() {
        val encoded = encodeManagedItemName("Milch", ShoppingArea.DAIRY_EGGS, "4006040000001")

        assertEquals("Milch\u0000 ~ off-4006040000001\u0000 | dairy_eggs", encoded)
        val managed = parseManagedItemName(encoded)
        assertEquals("Milch", managed.visibleName)
        assertEquals(ShoppingArea.DAIRY_EGGS, managed.area)
        assertEquals("4006040000001", managed.barcode)
    }

    @Test
    fun barcodeWithoutArea() {
        val managed = parseManagedItemName(encodeManagedItemName("12 x Milch", null, "4006040000001"))

        assertEquals("12 x Milch", managed.visibleName)
        assertEquals(null, managed.area)
        assertEquals("4006040000001", managed.barcode)
    }

    @Test
    fun olderVersionsStillReadNameAndArea() {
        // What versions without barcodes do: name up to the first NUL, area after the last separator
        val encoded = encodeManagedItemName("Milch", ShoppingArea.DAIRY_EGGS, "4006040000001")
        val separator = "\u0000 | "

        assertEquals("Milch", encoded.substringBefore('\u0000').trim())
        assertEquals("dairy_eggs", encoded.substring(encoded.lastIndexOf(separator) + separator.length))
    }

    @Test
    fun typedTextIsNeverTakenForABarcode() {
        val managed = parseManagedItemName("Milch ~ off-4006040000001")

        assertEquals("Milch ~ off-4006040000001", managed.visibleName)
        assertEquals(null, managed.barcode)
    }

    @Test
    fun invalidBarcodesAreNotWritten() {
        assertEquals("Milch", encodeManagedItemName("Milch", null, "abc"))
        assertEquals("Milch", encodeManagedItemName("Milch", null, "123"))
    }

    @Test
    fun imageFollowsTheBarcode() {
        val encoded = encodeManagedItemName("Milch", ShoppingArea.DAIRY_EGGS, "4006040000017", "front_de.4.200.jpg")

        assertEquals("Milch\u0000 ~ off-4006040000017 front_de.4.200.jpg\u0000 | dairy_eggs", encoded)
        val managed = parseManagedItemName(encoded)
        assertEquals("Milch", managed.visibleName)
        assertEquals(ShoppingArea.DAIRY_EGGS, managed.area)
        assertEquals("4006040000017", managed.barcode)
        assertEquals("front_de.4.200.jpg", managed.productImage)
        // Versions without images still find the barcode
        assertEquals("4006040000017", Regex("""~\s*off-(\d{8,14})""").find(encoded)?.groupValues?.get(1))
    }

    @Test
    fun imageOfAnotherDatabaseAndOwnFolder() {
        val managed = parseManagedItemName(
            encodeManagedItemName("Seife", null, "87157278", "beauty:000/008/715/7278/front_fr.3.200.jpg")
        )

        assertEquals("87157278", managed.barcode)
        assertEquals("beauty:000/008/715/7278/front_fr.3.200.jpg", managed.productImage)
    }

    @Test
    fun renamingKeepsTheImageKnownForTheBarcode() {
        // Read from the list: the image is remembered and written again with the new name
        parseManagedItemName("Milch\u0000 ~ off-4006040000024 front_de.7.200.jpg\u0000 | dairy_eggs")

        assertEquals(
            "12 x Milch\u0000 ~ off-4006040000024 front_de.7.200.jpg\u0000 | dairy_eggs",
            encodeManagedItemName("12 x Milch", ShoppingArea.DAIRY_EGGS, "4006040000024")
        )
    }

    @Test
    fun invalidImagesAreNotWritten() {
        assertEquals("Milch\u0000 ~ off-4006040000031", encodeManagedItemName("Milch", null, "4006040000031", "../a.jpg"))
        assertEquals("Milch\u0000 ~ off-4006040000031", encodeManagedItemName("Milch", null, "4006040000031", "a b.jpg"))
        assertEquals("Milch\u0000 ~ off-4006040000031", encodeManagedItemName("Milch", null, "4006040000031", "front.png"))
    }
}
