package omstu.pin252t.ryazanov.domain

import omstu.pin252t.ryazanov.model.Mod

const val MODS_PAGE_SIZE = 20

data class ModPage(
    val mods: List<Mod>,
    val hasMore: Boolean,
    val totalHits: Int,
    val fromCache: Boolean = false
)

interface ModRepository {
    suspend fun getMods(
        query: String = "",
        offset: Int = 0,
        limit: Int = MODS_PAGE_SIZE
    ): Result<ModPage>

    suspend fun getModById(id: String): Result<Mod>
}
