package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublicUserProfileDto(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val verified: Boolean = false,
    val membership: String = "free",
    val institution: String? = null,
    val following: Boolean = false,
    @SerialName("followers_count") val followersCount: Int = 0,
    @SerialName("following_count") val followingCount: Int = 0
)

@Serializable
data class FollowStateDto(
    val following: Boolean = false,
    @SerialName("followers_count") val followersCount: Int = 0
)

@Serializable
data class ReportPostRequestDto(
    val reason: String,
    val details: String? = null
)

@Serializable
data class QuestionFeedbackRequestDto(
    val position: Int,
    val message: String
)

@Serializable
data class StudyMaterialsPageDto(
    val items: List<StudyMaterialDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class StudyMaterialDto(
    val id: String = "",
    val title: String = "",
    val summary: String? = null,
    val content: String? = null,
    val completed: Boolean = false
)

@Serializable
data class CertificatesPageDto(
    val items: List<CertificateItemDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class CertificateItemDto(
    val id: String = "",
    val title: String = "",
    @SerialName("short_code") val shortCode: String = "",
    @SerialName("issued_at") val issuedAt: String = "",
    val status: String = "valid",
    @SerialName("public_url") val publicUrl: String? = null
)

@Serializable
data class GroupExamsDataDto(
    val items: List<GroupExamItemDto> = emptyList()
)

@Serializable
data class GroupExamItemDto(
    val id: String = "",
    @SerialName("exam_id") val examId: String = "",
    val name: String = "",
    @SerialName("cohort_name") val cohortName: String? = null,
    @SerialName("question_count") val questionCount: Int = 0,
    val status: String = "available"
)

@Serializable
data class AuthSessionsDataDto(
    val items: List<AuthSessionItemDto> = emptyList()
)

@Serializable
data class AuthSessionItemDto(
    val id: String = "",
    @SerialName("device_name") val deviceName: String = "Device",
    @SerialName("last_used_at") val lastUsedAt: String = "",
    val current: Boolean = false
)

@Serializable
data class ChangePasswordRequestDto(
    @SerialName("current_password") val currentPassword: String,
    @SerialName("new_password") val newPassword: String
)
