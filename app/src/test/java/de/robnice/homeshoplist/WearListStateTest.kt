package de.robnice.homeshoplist

import de.robnice.homeshoplist.data.WearListStatePublisher
import de.robnice.homeshoplist.data.parseTodoItemsFromServiceResponsePayload
import de.robnice.homeshoplist.model.ShoppingArea
import de.robnice.homeshoplist.model.ShoppingItem
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WearListStateTest {

    @Test
    fun `items are encoded in the format of the watch`() {
        val encoded = JSONArray(
            WearListStatePublisher.encodeItems(
                listOf(
                    ShoppingItem("1", "Milk", complete = false, area = ShoppingArea.DAIRY_EGGS),
                    ShoppingItem("2", "Bread", complete = true)
                )
            )
        )

        val milk = encoded.getJSONObject(0)
        assertEquals("1", milk.getString("id"))
        assertEquals("Milk", milk.getString("name"))
        assertEquals(false, milk.getBoolean("complete"))
        assertEquals(ShoppingArea.DAIRY_EGGS.key, milk.getString("area"))
        assertTrue(encoded.getJSONObject(1).getBoolean("complete"))
        assertTrue(encoded.getJSONObject(1).isNull("area"))
    }

    @Test
    fun `an answer without the list is not an empty list`() {
        assertNull(parseTodoItemsFromServiceResponsePayload("{}", "todo.a"))
        assertNull(parseTodoItemsFromServiceResponsePayload("""{"service_response":{}}""", "todo.a"))
        assertEquals(
            emptyList<ShoppingItem>(),
            parseTodoItemsFromServiceResponsePayload("""{"service_response":{"todo.a":{"items":[]}}}""", "todo.a")
        )
    }
}
