package shop.jokerx.qbank.core.network

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Protects jokerx.shop LiteSpeed hosting from accidental client-side request floods:
 * - Honors 429 Retry-After cooldown windows
 * - Coalesces rapid duplicate GET taps
 */
@Singleton
class RateLimitInterceptor @Inject constructor() : Interceptor {
    private val lastGetAt = ConcurrentHashMap<String, Long>()
    @Volatile
    private var blockedUntilMs: Long = 0L

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val now = System.currentTimeMillis()
        if (now < blockedUntilMs) {
            val sec = ((blockedUntilMs - now) / 1000L).coerceAtLeast(1L)
            throw IOException("Rate limit active. Please retry in ${sec}s.")
        }
        if (request.method == "GET") {
            val key = request.url.toString()
            val prev = lastGetAt[key] ?: 0L
            val delta = now - prev
            if (delta in 1..250L) {
                Thread.sleep(250L - delta)
            }
            lastGetAt[key] = System.currentTimeMillis()
        }
        val response = chain.proceed(request)
        if (response.code == 429) {
            val retryAfter = response.header("Retry-After")?.toLongOrNull() ?: 15L
            blockedUntilMs = System.currentTimeMillis() + (retryAfter * 1000L)
        }
        return response
    }
}

class OfflineCacheInterceptor(
    private val isOnlineProvider: () -> Boolean
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var req = chain.request()
        if (req.method == "GET") {
            req = if (isOnlineProvider()) {
                req.newBuilder()
                    .cacheControl(CacheControl.Builder().maxAge(45, TimeUnit.SECONDS).build())
                    .build()
            } else {
                req.newBuilder()
                    .cacheControl(CacheControl.Builder().onlyIfCached().maxStale(7, TimeUnit.DAYS).build())
                    .build()
            }
        }
        return chain.proceed(req)
    }
}
