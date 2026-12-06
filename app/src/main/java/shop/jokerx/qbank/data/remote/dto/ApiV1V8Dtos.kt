package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ResultsPageDto(
    val items: List<ExamResultSummaryDto> = emptyList(),
    val pagination: PaginationDto? = null
)

@Serializable
data class ExamResultSummaryDto(
    val id: String = "",
    @SerialName("exam_name") val examName: String = "",
    val score: Double = 0.0,
    val passed: Boolean = false,
    @SerialName("submitted_at") val submittedAt: String = ""
)

@Serializable
data class ProfilePatchRequestDto(
    val name: String? = null,
    val bio: String? = null,
    val country: String? = null,
    @SerialName("licence_id") val licenceId: Int? = null,
    @SerialName("certificate_show_institution") val certificateShowInstitution: Boolean? = null
)
