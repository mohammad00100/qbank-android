package shop.jokerx.qbank.core.network

import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import shop.jokerx.qbank.BuildConfig
import shop.jokerx.qbank.data.remote.dto.ApiEnvelope
import shop.jokerx.qbank.data.remote.dto.RefreshRequestDto
import shop.jokerx.qbank.data.remote.dto.TokenPairDto
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attaches Authorization: Bearer ACCESS_TOKEN to every /api/v1 request.
 */
@Singleton
class BearerAuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getAccessToken()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
        if (!token.isNullOrBlank() && original.header("Authorization") == null) {
            builder.header("Authorization", "Bearer $token")
        }
        return chain.proceed(builder.build())
    }
}

/**
 * Serialized single-use Refresh Token rotator per Qbank OpenAPI 3.1 contract:
 * "Access tokens expire after 15 minutes. Refresh tokens rotate after one use and last 30 days.
 * Serialize refresh requests and store tokens in the operating system's secure storage."
 */
@Singleton
class RotatingTokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager,
    private val json: Json
) : Authenticator {

    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Avoid infinite retry loops
        if (responseCount(response) >= 2) return null
        if (response.request.url.encodedPath.contains("/auth/refresh")) return null

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

        synchronized(refreshLock) {
            val currentAccess = sessionManager.getAccessToken()
            // Another thread already rotated the token while we waited for the lock
            if (!currentAccess.isNullOrBlank() && currentAccess != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccess")
                    .build()
            }

            val refreshToken = sessionManager.getRefreshToken() ?: return null
            val payload = json.encodeToString(RefreshRequestDto.serializer(), RefreshRequestDto(refreshToken))
            val refreshReq = Request.Builder()
                .url(BuildConfig.API_BASE_URL + "auth/refresh")
                .header("Accept", "application/json")
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            return runCatching {
                refreshClient.newCall(refreshReq).execute().use { res ->
                    val raw = res.body?.string().orEmpty()
                    if (!res.isSuccessful) {
                        if (res.code == 401 || res.code == 403) {
                            sessionManager.clearSession()
                        }
                        return null
                    }
                    val envelope = json.decodeFromString(
                        ApiEnvelope.serializer(TokenPairDto.serializer()),
                        raw
                    )
                    val pair = envelope.data ?: return null
                    sessionManager.saveTokens(pair.accessToken, pair.refreshToken, pair.sessionId)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${pair.accessToken}")
                        .build()
                }
            }.getOrNull()
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
