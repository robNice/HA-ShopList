package de.robnice.homeshoplist.data.product

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestLimiterTest {

    @Test
    fun allowsAtMostTheLimitPerWindow() {
        var now = 0L
        val limiter = RequestLimiter(maxRequests = 10, windowMillis = 60_000L, clock = { now })
        val allowed = (1..15).count { limiter.tryAcquire() }
        assertEquals(10, allowed)

        now = 59_999L
        assertFalse(limiter.tryAcquire())
        now = 60_000L
        assertTrue(limiter.tryAcquire())
    }

    @Test
    fun rollingWindowNeverExceedsLimit() {
        var now = 0L
        val limiter = RequestLimiter(maxRequests = 10, windowMillis = 60_000L, clock = { now })
        val granted = mutableListOf<Long>()
        // A request attempt every 2 seconds for 5 minutes
        while (now <= 300_000L) {
            if (limiter.tryAcquire()) granted += now
            now += 2_000L
        }
        granted.forEach { start ->
            assertTrue(granted.count { it >= start && it < start + 60_000L } <= 10)
        }
    }

    @Test
    fun pauseBlocksAllRequests() {
        var now = 0L
        val limiter = RequestLimiter(maxRequests = 10, windowMillis = 60_000L, clock = { now })
        limiter.pause(OpenFoodFactsClient.SERVER_BUSY_PAUSE_MS)
        assertFalse(limiter.tryAcquire())
        now = OpenFoodFactsClient.SERVER_BUSY_PAUSE_MS - 1
        assertFalse(limiter.tryAcquire())
        now = OpenFoodFactsClient.SERVER_BUSY_PAUSE_MS
        assertTrue(limiter.tryAcquire())
    }

    @Test
    fun waitMillisTellsWhenTheNextRequestIsAllowed() {
        var now = 0L
        val limiter = RequestLimiter(maxRequests = 2, windowMillis = 60_000L, clock = { now })
        assertEquals(0L, limiter.waitMillis())
        limiter.tryAcquire()
        now = 10_000L
        limiter.tryAcquire()
        assertEquals(50_000L, limiter.waitMillis())
        now = 60_000L
        assertEquals(0L, limiter.waitMillis())
        assertEquals(0L, limiter.pausedMillis())

        limiter.pause(30_000L)
        assertEquals(30_000L, limiter.pausedMillis())
        assertEquals(30_000L, limiter.waitMillis())
        now = 90_000L
        assertEquals(0L, limiter.pausedMillis())
    }
}
