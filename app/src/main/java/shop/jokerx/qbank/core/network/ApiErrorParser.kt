package shop.jokerx.qbank.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException

@Serializable
private data class RawErrorBody(
    val ok: Boolean = false,
    val error: RawErrorDetail? = null,
    val message: String? = null
)

@Serializable
private data class RawErrorDetail(
    val code: String = "",
    val message: String = ""
)

object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun extractMessage(throwable: Throwable, fallback: String = "Something went wrong. Please try again."): String {
        if (throwable is HttpException) {
            val raw = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            if (!raw.isNullOrBlank()) {
                val parsed = runCatching { json.decodeFromString(RawErrorBody.serializer(), raw) }.getOrNull()
                val msg = parsed?.error?.message?.takeIf { it.isNotBlank() }
                    ?: parsed?.message?.takeIf { it.isNotBlank() }
                if (msg != null) return msg
            }
            return when (throwable.code()) {
                401 -> "Please sign in to continue."
                403 -> "This feature requires an active plan or permission."
                404 -> "The requested item could not be found."
                409 -> "An active session already exists."
                422 -> "Unable to process this request. Check your active attempt or exam settings."
                429 -> "Too many requests. Please wait a moment and try again."
                else -> "Server error (${throwable.code()}). Please try again."
            }
        }
        return throwable.message?.takeIf { it.isNotBlank() && !it.startsWith("HTTP ") } ?: fallback
    }
}
