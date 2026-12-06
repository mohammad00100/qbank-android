package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- V11: Learning Progress & Module Exams ---
@Serializable
data class LearningProgressItemDto(
    @SerialName("module_id") val moduleId: String = "",
    val slug: String = "",
    @SerialName("module_name") val moduleName: String = "",
    @SerialName("chapter_id") val chapterId: Int = 0,
    val chapter: String = "",
    val materials: Int = 0,
    val completed: Int = 0
)

@Serializable
data class LearningProgressListDto(
    val items: List<LearningProgressItemDto> = emptyList()
)

@Serializable
data class ModuleExamsListDto(
    val items: List<ExamSummaryDto> = emptyList()
)

// --- V11: Secure Email Verification ---
@Serializable
data class EmailVerifyQueueDto(
    val queued: Boolean = false
)

@Serializable
data class EmailVerifyConfirmRequestDto(
    val token: String
)

@Serializable
data class EmailVerifyConfirmDto(
    val verified: Boolean = false
)

// --- V11: Promotions Claim & Close ---
@Serializable
data class PromotionClaimRequestDto(
    val context: String = "mobile_home"
)

@Serializable
data class PromotionDto(
    val show: Boolean = false,
    val reason: String? = null,
    @SerialName("claim_token") val claimToken: String? = null,
    @SerialName("cooldown_hours") val cooldownHours: Int? = null,
    @SerialName("next_eligible_at") val nextEligibleAt: String? = null
)

@Serializable
data class PromotionCloseRequestDto(
    @SerialName("claim_token") val claimToken: String
)

@Serializable
data class PromotionCloseDto(
    val closed: Boolean = false
)

// --- V11: Certificate Detail & Verification ---
@Serializable
data class CertificateFactsDto(
    @SerialName("holder_name") val holderName: String? = null,
    @SerialName("exam_name") val examName: String? = null,
    val score: Double? = null,
    @SerialName("institution_name") val institutionName: String? = null
)

@Serializable
data class CertificateDetailDto(
    val id: String = "",
    @SerialName("verification_code") val verificationCode: String = "",
    @SerialName("verification_url") val verificationUrl: String = "",
    @SerialName("image_png_url") val imagePngUrl: String? = null,
    @SerialName("image_webp_url") val imageWebpUrl: String? = null,
    @SerialName("issued_at") val issuedAt: String = "",
    val revoked: Boolean = false,
    val facts: CertificateFactsDto? = null
)

// --- V11: Single Notification Read & UI Localization ---
@Serializable
data class NotificationReadResultDto(
    val read: Boolean = false
)

@Serializable
data class UiLocalizationRequestDto(
    @SerialName("target_locale") val targetLocale: String,
    val texts: List<String>
)

@Serializable
data class UiLocalizationResponseDto(
    val language: String = "",
    val direction: String = "ltr",
    val texts: List<String> = emptyList()
)
