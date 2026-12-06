package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- V10: Crypto Checkout (CoinGate) & Customer Portal & Subscription Actions ---
@Serializable
data class CryptoCheckoutCreateRequestDto(
    @SerialName("price_public_id") val pricePublicId: String
)

@Serializable
data class CryptoCheckoutDto(
    @SerialName("public_id") val publicId: String = "",
    val status: String = "",
    val environment: String = "",
    val provider: String = "",
    @SerialName("checkout_url") val checkoutUrl: String? = null,
    @SerialName("amount_minor") val amountMinor: Int = 0,
    val currency: String = "USD",
    @SerialName("expires_at") val expiresAt: String = "",
    val message: String = ""
)

@Serializable
data class CustomerPortalSessionDto(
    val url: String = ""
)

@Serializable
data class BillingActionsDto(
    val cancel: Boolean = false,
    val resume: Boolean = false,
    val portal: Boolean = false
)

@Serializable
data class BillingStateResponseDto(
    val state: String = "",
    @SerialName("can_purchase") val canPurchase: Boolean = false,
    val actions: BillingActionsDto = BillingActionsDto(),
    @SerialName("purchase_block_reason") val purchaseBlockReason: String = ""
)

// --- V10: Comment Like & Hide ---
@Serializable
data class CommentLikeStateDto(
    val liked: Boolean = false,
    @SerialName("likes_count") val likesCount: Int = 0
)

@Serializable
data class CommentHideResultDto(
    val hidden: Boolean = false
)

// --- V10: Followers & Following Lists ---
@Serializable
data class FollowConnectionsPageDto(
    val items: List<PublicUserProfileDto> = emptyList(),
    val pagination: PaginationDto? = null
)

// --- V10: Detailed Question-by-Question Exam Result Review ---
@Serializable
data class ReviewQuestionItemDto(
    val position: Int = 0,
    @SerialName("question_id") val questionId: Int? = null,
    val body: String = "",
    @SerialName("selected_answer") val selectedAnswer: Int? = null,
    @SerialName("correct_answer") val correctAnswer: Int? = null,
    val explanation: String = "",
    val marked: Boolean = false,
    val outcome: String = "",
    val options: List<String> = emptyList(),
    @SerialName("answer_text") val answerText: String? = null,
    @SerialName("max_points") val maxPoints: String? = null,
    @SerialName("awarded_points") val awardedPoints: String? = null,
    @SerialName("grading_note") val gradingNote: String? = null
)

@Serializable
data class AttemptResultReviewDto(
    val id: String = "",
    @SerialName("exam_id") val examId: String = "",
    @SerialName("exam_name") val examName: String = "",
    val status: String = "",
    val mode: String = "",
    @SerialName("question_type") val questionType: String = "",
    @SerialName("question_count") val questionCount: Int = 0,
    @SerialName("pass_mark") val passMark: Int = 75,
    val score: Double? = null,
    val passed: Boolean? = null,
    @SerialName("review_mode") val reviewMode: String = "",
    @SerialName("public_url") val publicUrl: String = "",
    @SerialName("correct_count") val correctCount: Int = 0,
    val questions: List<ReviewQuestionItemDto> = emptyList()
)
