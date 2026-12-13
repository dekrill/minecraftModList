package omstu.pin252t.ryazanov.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ModSearchResponseDto(
    val hits: List<ModSearchHitDto> = emptyList(),
    val offset: Int = 0,
    val limit: Int = 0,
    @SerialName("total_hits") val totalHits: Int = 0
)

@Serializable
internal data class ModSearchHitDto(
    @SerialName("project_id") val projectId: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val author: String = "",
    @SerialName("icon_url") val iconUrl: String? = null,
    val downloads: Long = 0,
    val follows: Long = 0,
    val categories: List<String> = emptyList(),
    val versions: List<String> = emptyList()
)

@Serializable
internal data class ModProjectDto(
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val body: String = "",
    @SerialName("icon_url") val iconUrl: String? = null,
    val downloads: Long = 0,
    val followers: Long = 0,
    val categories: List<String> = emptyList(),
    @SerialName("game_versions") val gameVersions: List<String> = emptyList(),
    val loaders: List<String> = emptyList(),
    val team: String = ""
)

@Serializable
internal data class ModVersionDto(
    val id: String = "",
    val dependencies: List<ModVersionDependencyDto> = emptyList()
)

@Serializable
internal data class ModVersionDependencyDto(
    @SerialName("project_id") val projectId: String? = null,
    @SerialName("dependency_type") val dependencyType: String = ""
)

@Serializable
internal data class TeamMemberDto(
    val role: String = "",
    val user: TeamMemberUserDto? = null
)

@Serializable
internal data class TeamMemberUserDto(
    val username: String = ""
)
