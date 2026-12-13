package omstu.pin252t.ryazanov.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.encodeToString
import omstu.pin252t.ryazanov.data.remote.dto.ModProjectDto
import omstu.pin252t.ryazanov.data.remote.dto.ModSearchResponseDto
import omstu.pin252t.ryazanov.data.remote.dto.ModVersionDto
import omstu.pin252t.ryazanov.data.remote.dto.TeamMemberDto

internal class ModrinthApi(
    private val client: HttpClient = createHttpClient()
) {

    private val baseUrl = ApiConfig.BASE_URL

    suspend fun searchMods(query: String, offset: Int, limit: Int): ModSearchResponseDto =
        client.get("${baseUrl}search") {
            if (query.isNotBlank()) parameter("query", query)
            parameter("offset", offset)
            parameter("limit", limit)
            parameter("index", "relevance")
        }.body()

    suspend fun getProject(projectId: String): ModProjectDto =
        client.get("${baseUrl}project/$projectId").body()

    suspend fun getProjectVersions(projectId: String): List<ModVersionDto> =
        client.get("${baseUrl}project/$projectId/version").body()

    suspend fun getProjects(projectIds: List<String>): List<ModProjectDto> =
        client.get("${baseUrl}projects") {
            parameter("ids", networkJson.encodeToString(projectIds))
        }.body()

    suspend fun getTeamMembers(teamId: String): List<TeamMemberDto> =
        client.get("${baseUrl}team/$teamId/members").body()

    fun close() {
        client.close()
    }
}
