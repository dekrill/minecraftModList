package omstu.pin252t.ryazanov.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import omstu.pin252t.ryazanov.data.remote.ModrinthApi
import omstu.pin252t.ryazanov.data.remote.authorName
import omstu.pin252t.ryazanov.data.remote.toMod
import omstu.pin252t.ryazanov.domain.ModError
import omstu.pin252t.ryazanov.domain.ModPage
import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.domain.ModRequestException
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.model.ModDependency

internal class NetworkModRepository(
    private val api: ModrinthApi = ModrinthApi()
) : ModRepository {

    override suspend fun getMods(query: String, offset: Int, limit: Int): Result<ModPage> = safeRequest {
        withContext(Dispatchers.Default) {
            val response = api.searchMods(query = query, offset = offset, limit = limit)

            ModPage(
                mods = response.hits.map { it.toMod() },
                hasMore = response.offset + response.hits.size < response.totalHits,
                totalHits = response.totalHits
            )
        }
    }

    override suspend fun getModById(id: String): Result<Mod> = safeRequest {
        withContext(Dispatchers.Default) {
            coroutineScope {
                val projectRequest = async { api.getProject(id) }
                val versionsRequest = async { api.getProjectVersions(id) }

                val project = projectRequest.await()
                val dependencyIds = versionsRequest.await()
                    .firstOrNull()
                    ?.dependencies
                    .orEmpty()
                    .filter { it.dependencyType != INCOMPATIBLE_DEPENDENCY }
                    .mapNotNull { it.projectId }
                    .filter { it != id }
                    .distinct()

                val authorRequest = async { loadAuthor(project.team) }
                val dependenciesRequest = async { loadDependencies(dependencyIds) }

                project.toMod(
                    author = authorRequest.await(),
                    dependencies = dependenciesRequest.await()
                )
            }
        }
    }

    fun close() {
        api.close()
    }

    private suspend fun loadAuthor(teamId: String): String {
        if (teamId.isBlank()) return ""
        return safeRequest { api.getTeamMembers(teamId).authorName() }.getOrDefault("")
    }

    private suspend fun loadDependencies(projectIds: List<String>): List<ModDependency> {
        if (projectIds.isEmpty()) return emptyList()

        return safeRequest {
            api.getProjects(projectIds).map { project ->
                ModDependency(id = project.id, name = project.title.ifBlank { project.slug })
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val INCOMPATIBLE_DEPENDENCY = "incompatible"
    }
}

private suspend fun <T> safeRequest(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.asRequestException())
    }

private fun Throwable.asRequestException(): ModRequestException = when (this) {
    is ModRequestException -> this
    is ClientRequestException -> ModRequestException(
        error = if (response.status == HttpStatusCode.NotFound) {
            ModError.NotFound
        } else {
            ModError.Server(response.status.value)
        },
        cause = this
    )
    is ServerResponseException -> ModRequestException(ModError.Server(response.status.value), this)
    is HttpRequestTimeoutException -> ModRequestException(ModError.Network, this)
    is ContentConvertException -> ModRequestException(ModError.Unexpected, this)
    else -> ModRequestException(ModError.Network, this)
}
