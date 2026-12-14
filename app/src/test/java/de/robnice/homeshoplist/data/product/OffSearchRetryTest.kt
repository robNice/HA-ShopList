package de.robnice.homeshoplist.data.product

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OffSearchRetryTest {

    private val page = """{"count": 1, "page": 1, "page_size": 20, "products": [{"code": "4006040000001", "product_name": "Milch"}]}"""

    @Test
    fun searchTriesOnceMoreAfterUnavailable() = runBlocking {
        var calls = 0
        val client = OpenFoodFactsClient(searchLimiter = testLimiter(9), searchClient = fakeOffClient {
            calls++
            if (calls == 1) 503 to "" else 200 to page
        })

        val result = client.search("Milch", "de", 1)

        assertEquals(2, calls)
        assertTrue(result is OffSearch.Page)
        assertNull(client.searchBlocked())
    }

    @Test
    fun searchPausesBrieflyWhenUnavailableTwice() = runBlocking {
        var calls = 0
        val client = OpenFoodFactsClient(searchLimiter = testLimiter(9), searchClient = fakeOffClient { calls++; 503 to "" })

        val result = client.search("Milch", "de", 1)

        assertEquals(2, calls)
        assertEquals(OffSearch.ServerBusy(OpenFoodFactsClient.SEARCH_UNAVAILABLE_PAUSE_MS), result)
        assertTrue(client.searchBlocked() is OffSearch.ServerBusy)
    }

    @Test
    fun tooManyRequestsIsNotTriedAgain() = runBlocking {
        var calls = 0
        val client = OpenFoodFactsClient(searchLimiter = testLimiter(9), searchClient = fakeOffClient { calls++; 429 to "" })

        val result = client.search("Milch", "de", 1)

        assertEquals(1, calls)
        assertEquals(OffSearch.ServerBusy(OpenFoodFactsClient.SERVER_BUSY_PAUSE_MS), result)
    }
}
