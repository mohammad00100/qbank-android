package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlatformConfigDto(
    @SerialName("min_android_version") val minAndroidVersion: String? = null,
    @SerialName("maintenance_message") val maintenanceMessage: String? = null,
    @SerialName("app_version") val appVersion: String? = null
)

@Serializable
data class CheckoutCreateRequestDto(
    @SerialName("price_public_id") val pricePublicId: String
)

@Serializable
data class CheckoutSessionDto(
    val id: String = "",
    val status: String = "pending",
    val url: String? = null
)
