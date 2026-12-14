package de.robnice.homeshoplist.data.product

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** An OkHttp client that never goes to the network: [answer] gives code and body for each request. */
internal fun fakeOffClient(answer: (Request) -> Pair<Int, String>): OkHttpClient =
    OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            val (code, body) = answer(request)
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("fake")
                .body(body.toResponseBody("application/json".toMediaType()))
                .build()
        }
        .build()

/** A limiter with the clock of the JVM (SystemClock does not exist in unit tests). */
internal fun testLimiter(maxRequests: Int): RequestLimiter =
    RequestLimiter(maxRequests, 60_000L, clock = { System.nanoTime() / 1_000_000 })
