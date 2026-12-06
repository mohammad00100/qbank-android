package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiEnvelope<T>(
    val ok: Boolean = false,
    val data: T? = null,
    @SerialName("request_id") val requestId: String? = null,
    val error: ApiErrorDto? = null
)

@Serializable
data class ApiErrorDto(
    val code: String? = null,
    val message: String? = null
)

// --- Auth ---
@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    val otp: String? = null,
    @SerialName("device_name") val deviceName: String = "Android Qbank App"
)

@Serializable
data class RefreshRequestDto(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class TokenPairDto(
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Int = 900,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("refresh_expires_in") val refreshExpiresIn: Int = 2592000,
    @SerialName("session_id") val sessionId: String? = null,
    val user: PrivateProfileDto? = null
)

@Serializable
data class PrivateProfileDto(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val membership: String = "free",
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val verified: Boolean = false,
    @SerialName("public_url") val publicUrl: String? = null,
    val email: String = "",
    @SerialName("unread_notifications") val unreadNotifications: Int = 0,
    @SerialName("can_post") val canPost: Boolean = true
)

// --- Feed & Community ---
@Serializable
data class PaginationDto(
    val page: Int? = null,
    @SerialName("per_page") val perPage: Int? = null,
    @SerialName("has_next") val hasNext: Boolean? = null,
    @SerialName("next_cursor") val nextCursor: String? = null
)

@Serializable
data class FeedPageDto(
    val items: List<PostDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class PostDto(
    val id: String,
    val type: String = "discussion",
    val title: String = "",
    val body: String? = null,
    @SerialName("body_preview") val bodyPreview: String = "",
    @SerialName("body_truncated") val bodyTruncated: Boolean = false,
    @SerialName("content_language") val contentLanguage: String? = null,
    val status: String = "published",
    val version: Int = 1,
    val slug: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("public_url") val publicUrl: String = "",
    val permissions: PostPermissionsDto = PostPermissionsDto(),
    val author: AuthorDto = AuthorDto(),
    @SerialName("likes_count") val likesCount: Int = 0,
    @SerialName("comments_count") val commentsCount: Int = 0,
    val liked: Boolean = false,
    val saved: Boolean = false,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class PostPermissionsDto(
    @SerialName("can_like") val canLike: Boolean = false,
    @SerialName("can_comment") val canComment: Boolean = false,
    @SerialName("can_edit") val canEdit: Boolean = false,
    @SerialName("can_delete") val canDelete: Boolean = false,
    @SerialName("can_save") val canSave: Boolean = false
)

@Serializable
data class AuthorDto(
    val id: String = "",
    val name: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val verified: Boolean = false,
    val membership: String = "free",
    val institution: String? = null,
    @SerialName("public_url") val publicUrl: String? = null
)

@Serializable
data class DiscussionCreateRequestDto(
    val title: String? = null,
    val body: String,
    @SerialName("request_key") val requestKey: String
)

@Serializable
data class LikeToggleDataDto(
    val liked: Boolean = false,
    @SerialName("likes_count") val likesCount: Int = 0
)

@Serializable
data class SaveToggleDataDto(
    val saved: Boolean = false
)

@Serializable
data class CommentsPageDto(
    val items: List<CommentDto> = emptyList(),
    val pagination: PaginationDto? = null,
    val total: Int = 0,
    @SerialName("can_comment") val canComment: Boolean = false
)

@Serializable
data class CommentDto(
    val id: String,
    val body: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("likes_count") val likesCount: Int = 0,
    val liked: Boolean = false,
    val author: AuthorDto = AuthorDto(),
    @SerialName("can_hide") val canHide: Boolean = false
)

@Serializable
data class CommentCreateRequestDto(
    val body: String,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("request_key") val requestKey: String
)

@Serializable
data class SearchDataDto(
    val posts: FeedPageDto = FeedPageDto(),
    val modules: List<ModuleSummaryDto> = emptyList()
)

@Serializable
data class ModuleSummaryDto(
    val id: String = "",
    val slug: String = "",
    val name: String = "",
    val code: String? = null,
    val description: String? = null
)

// --- Notifications ---
@Serializable
data class NotificationsPageDto(
    val items: List<NotificationDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class NotificationDto(
    val id: Long = 0L,
    val title: String = "",
    val body: String = "",
    @SerialName("public_url") val publicUrl: String? = null,
    @SerialName("read_at") val readAt: String? = null,
    @SerialName("created_at") val createdAt: String = ""
) {
    val idString: String get() = id.toString()
    val isRead: Boolean get() = !readAt.isNullOrBlank()
    val url: String? get() = publicUrl
}

// --- Exams, Attempts, Mistakes, Dashboard (Standard User Qbank) ---
@Serializable
data class ExamDirectoryDto(
    val licence: LicenceInfoDto? = null,
    val modules: List<DirectoryModuleDto> = emptyList(),
    val allowance: AttemptAllowanceDto? = null
)

@Serializable
data class LicenceInfoDto(
    val code: String = "",
    val name: String = ""
)

@Serializable
data class AttemptAllowanceDto(
    val used: Int = 0,
    val limit: Int? = null,
    val remaining: Int? = null,
    val unlimited: Boolean = false
)

@Serializable
data class DirectoryModuleDto(
    val module: ModuleSummaryDto = ModuleSummaryDto(),
    val locked: Boolean = false,
    val used: Int = 0,
    val limit: Int? = null,
    val remaining: Int? = null,
    val exams: List<ExamItemDto> = emptyList()
)

@Serializable
data class ExamItemDto(
    val id: String = "",
    val name: String = "",
    @SerialName("question_count") val questionCount: Int = 0,
    @SerialName("duration_minutes") val durationMinutes: Int? = null,
    @SerialName("pass_mark") val passMark: Int? = null,
    val locked: Boolean = false
)

@Serializable
data class AttemptStartRequestDto(
    @SerialName("request_key") val requestKey: String,
    val mode: String? = null,
    @SerialName("question_count") val questionCount: Int? = null
)

@Serializable
data class AttemptDto(
    val id: String = "",
    @SerialName("exam_id") val examId: String = "",
    @SerialName("exam_name") val examName: String = "",
    val status: String = "active",
    @SerialName("question_count") val questionCount: Int = 0,
    @SerialName("pass_mark") val passMark: Double? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    val score: Double? = null,
    val passed: Boolean? = null,
    val questions: List<AttemptQuestionDto> = emptyList()
)

@Serializable
data class AnnexDto(
    val url: String = "",
    val caption: String = ""
)

@Serializable
data class AttemptQuestionDto(
    val position: Int = 0,
    @SerialName("body") val body: String = "",
    val options: List<String> = emptyList(),
    @SerialName("selected_answer") val selectedAnswer: Int? = null,
    val marked: Boolean = false,
    val revision: Int = 1,
    val annexes: List<AnnexDto> = emptyList()
) {
    val prompt: String get() = body
    val selected: Int? get() = selectedAnswer
    val imageUrl: String? get() = annexes.firstOrNull()?.url
}

@Serializable
data class AnswerItemRequestDto(
    val position: Int,
    val revision: Int,
    val selected: Int? = null,
    val marked: Boolean = false
)

@Serializable
data class AnswersBatchRequestDto(
    val answers: List<AnswerItemRequestDto>
)

@Serializable
data class MistakesProjectionDto(
    val items: List<MistakeItemDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class MistakeItemDto(
    @SerialName("question_id") val questionId: Int = 0,
    @SerialName("body") val body: String = "",
    val options: List<String> = emptyList(),
    @SerialName("selected_answer") val selectedAnswer: Int? = null,
    @SerialName("correct_answer") val correctAnswerIndex: Int? = null,
    val explanation: String? = null,
    @SerialName("attempt_id") val attemptId: String = "",
    @SerialName("module_name") val moduleName: String? = null,
    val resolved: Boolean = false
) {
    val id: String get() = questionId.toString()
    val prompt: String get() = body
    val yourAnswer: String? get() = selectedAnswer?.let { options.getOrNull(it) ?: "Option ${it + 1}" }
    val correctAnswer: String? get() = correctAnswerIndex?.let { options.getOrNull(it) ?: "Option ${it + 1}" }
}

@Serializable
data class DashboardProjectionDto(
    @SerialName("total_attempts") val totalAttempts: Int = 0,
    @SerialName("completed_attempts") val completedAttempts: Int = 0,
    @SerialName("passed_attempts") val passedAttempts: Int = 0,
    @SerialName("average_score") val averageScore: Double = 0.0,
    @SerialName("pass_rate") val passRate: Double = 0.0,
    val modules: List<DashboardModuleStatDto> = emptyList()
)

@Serializable
data class DashboardModuleStatDto(
    val name: String = "",
    @SerialName("average_score") val averageScore: Double = 0.0,
    val attempts: Int = 0
)

@Serializable
data class SyncVersionDto(
    val version: String? = null
)
