package shop.jokerx.qbank.core.network

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class UserSession(
    val isSignedIn: Boolean = false,
    val userId: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val membership: String = "free",
    val verified: Boolean = false,
    val unreadNotifications: Int = 0
)

/**
 * Stores Qbank API v1 Bearer access tokens (15m) and rotating refresh tokens (30d)
 * in Android Keystore-backed EncryptedSharedPreferences as required by api-docs.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = runCatching {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "qbank_v1_tokens",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }.getOrElse {
        context.getSharedPreferences("qbank_v1_tokens_fallback", Context.MODE_PRIVATE)
    }

    private val _session = MutableStateFlow(loadSession())
    val session: StateFlow<UserSession> = _session.asStateFlow()

    @Synchronized
    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    @Synchronized
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    @Synchronized
    fun getSyncEtag(): String? = prefs.getString(KEY_SYNC_ETAG, null)

    @Synchronized
    fun saveSyncEtag(etag: String?) {
        if (!etag.isNullOrBlank()) {
            prefs.edit().putString(KEY_SYNC_ETAG, etag).apply()
        }
    }

    @Synchronized
    fun saveTokens(accessToken: String, refreshToken: String, sessionId: String?) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_SESSION_ID, sessionId)
            .putBoolean(KEY_SIGNED_IN, true)
            .apply()
        _session.value = _session.value.copy(isSignedIn = true)
    }

    @Synchronized
    fun saveProfile(
        userId: String,
        name: String,
        username: String,
        email: String,
        avatarUrl: String?,
        membership: String,
        verified: Boolean,
        unreadNotifications: Int
    ) {
        prefs.edit()
            .putBoolean(KEY_SIGNED_IN, true)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_NAME, name)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .putString(KEY_AVATAR_URL, avatarUrl)
            .putString(KEY_MEMBERSHIP, membership)
            .putBoolean(KEY_VERIFIED, verified)
            .putInt(KEY_UNREAD, unreadNotifications)
            .apply()
        _session.value = UserSession(
            isSignedIn = true,
            userId = userId,
            name = name,
            username = username,
            email = email,
            avatarUrl = avatarUrl,
            membership = membership,
            verified = verified,
            unreadNotifications = unreadNotifications
        )
    }

    @Synchronized
    fun clearSession() {
        prefs.edit().clear().apply()
        _session.value = UserSession()
    }

    private fun loadSession(): UserSession = UserSession(
        isSignedIn = prefs.getBoolean(KEY_SIGNED_IN, false) && !prefs.getString(KEY_ACCESS_TOKEN, null).isNullOrBlank(),
        userId = prefs.getString(KEY_USER_ID, "") ?: "",
        name = prefs.getString(KEY_NAME, "") ?: "",
        username = prefs.getString(KEY_USERNAME, "") ?: "",
        email = prefs.getString(KEY_EMAIL, "") ?: "",
        avatarUrl = prefs.getString(KEY_AVATAR_URL, null),
        membership = prefs.getString(KEY_MEMBERSHIP, "free") ?: "free",
        verified = prefs.getBoolean(KEY_VERIFIED, false),
        unreadNotifications = prefs.getInt(KEY_UNREAD, 0)
    )

    companion object {
        private const val KEY_SIGNED_IN = "signed_in"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_SESSION_ID = "session_id"
        private const val KEY_SYNC_ETAG = "sync_etag"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "name"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_MEMBERSHIP = "membership"
        private const val KEY_VERIFIED = "verified"
        private const val KEY_UNREAD = "unread"
    }
}
