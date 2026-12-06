package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudyTrackDto(
    val id: Int = 0,
    val name: String = "",
    val slug: String = ""
)

@Serializable
data class LicenceOptionDto(
    val id: Int = 0,
    val code: String = "",
    val name: String = ""
)

@Serializable
data class PathsListDataDto(val items: List<StudyTrackDto> = emptyList())

@Serializable
data class LicencesListDataDto(val items: List<LicenceOptionDto> = emptyList())

@Serializable
data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    @SerialName("licence_id") val licenceId: Int,
    @SerialName("track_id") val trackId: Int? = null,
    val terms: Boolean = true,
    @SerialName("device_name") val deviceName: String = "Android Qbank App"
)

@Serializable
data class ForgotPasswordRequestDto(val email: String)

@Serializable
data class ResetPasswordRequestDto(
    val token: String,
    val email: String,
    val password: String
)

@Serializable
data class DiscussionUpdateRequestDto(
    val title: String? = null,
    val body: String,
    val version: Int
)

@Serializable
data class MfaSetupRequestDto(val password: String)

@Serializable
data class MfaSetupResponseDto(
    val secret: String = "",
    @SerialName("otpauth_uri") val otpauthUri: String? = null
)

@Serializable
data class MfaEnableRequestDto(val code: String)

@Serializable
data class MfaEnableResponseDto(
    @SerialName("recovery_codes") val recoveryCodes: List<String> = emptyList()
)

@Serializable
data class MfaDisableRequestDto(val password: String, val code: String)

@Serializable
data class DataRequestCreateDto(val type: String) // "export" or "delete"

@Serializable
data class DataRequestsListDto(val items: List<DataRequestItemDto> = emptyList())

@Serializable
data class DataRequestItemDto(
    val id: String = "",
    val type: String = "",
    val status: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ModerationDecisionsListDto(val items: List<ModerationDecisionDto> = emptyList())

@Serializable
data class ModerationDecisionDto(
    val id: String = "",
    val action: String = "",
    val reason: String = "",
    val status: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("can_appeal") val canAppeal: Boolean = false
)

@Serializable
data class ModerationAppealRequestDto(val message: String)

@Serializable
data class BillingPlansListDto(val items: List<BillingPlanDto> = emptyList())

@Serializable
data class PlanPriceDto(
    @SerialName("public_id") val publicId: String = "",
    @SerialName("amount_minor") val amountMinor: Int = 0,
    val currency: String = "USD",
    @SerialName("billing_interval") val billingInterval: String = "month",
    @SerialName("discount_percent") val discountPercent: Int = 0
)

@Serializable
data class BillingPlanDto(
    @SerialName("public_id") val publicId: String = "",
    val code: String = "",
    val name: String = "",
    val description: String? = null,
    val badge: String = "",
    val recommended: Int = 0,
    val prices: List<PlanPriceDto> = emptyList()
) {
    val id: String get() = prices.firstOrNull()?.publicId?.takeIf { it.isNotBlank() } ?: publicId
    val priceDisplay: String?
        get() = prices.firstOrNull()?.let { p ->
            val major = p.amountMinor / 100.0
            String.format(java.util.Locale.US, "%s %.2f / %s", p.currency, major, p.billingInterval)
        }
}

@Serializable
data class BillingAllowanceEnvelopeDto(
    val allowance: AttemptAllowanceDto = AttemptAllowanceDto()
)

@Serializable
data class SubscriptionInfoDto(
    val plan: String = "free",
    val status: String = "active",
    @SerialName("renews_at") val renewsAt: String? = null
)

@Serializable
data class DeepLinkResolveDto(
    val type: String = "",
    val id: String = "",
    val slug: String? = null
)
