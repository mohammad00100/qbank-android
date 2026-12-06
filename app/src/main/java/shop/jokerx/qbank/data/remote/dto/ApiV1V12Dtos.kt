package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- V12: Active Ads Manifest (respects retired/enabled=false flag cleanly) ---
@Serializable
data class AdCreativeDto(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    @SerialName("cta_label") val ctaLabel: String? = null,
    @SerialName("target_url") val targetUrl: String? = null,
    @SerialName("image_url") val imageUrl: String? = null
)

@Serializable
data class AdsManifestDto(
    val version: String = "",
    @SerialName("refresh_after_seconds") val refreshAfterSeconds: Int = 3600,
    val enabled: Boolean = false,
    val ads: List<AdCreativeDto> = emptyList()
)

// --- V12: Attempt History & Resume Active Attempts ---
@Serializable
data class AttemptHistoryItemDto(
    val id: String = "",
    @SerialName("exam_id") val examId: String = "",
    @SerialName("exam_name") val examName: String = "",
    val status: String = "",
    val mode: String = "",
    @SerialName("question_count") val questionCount: Int = 0,
    @SerialName("started_at") val startedAt: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
    val expired: Boolean = false
)

@Serializable
data class AttemptsPageDto(
    val items: List<AttemptHistoryItemDto> = emptyList(),
    val pagination: PaginationDto? = null
)

// --- V12: Official Post Share Payload ---
@Serializable
data class PostSharePayloadDto(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val url: String = ""
)
