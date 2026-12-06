package shop.jokerx.qbank.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudyModuleDto(
    val id: String = "",
    val slug: String = "",
    val name: String = "",
    val description: String = "",
    @SerialName("exam_count") val examCount: Int = 0,
    @SerialName("material_count") val materialCount: Int = 0
)

@Serializable
data class ModulesListDto(
    val items: List<StudyModuleDto> = emptyList()
)
