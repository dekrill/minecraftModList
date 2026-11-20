package omstu.pin252t.ryazanov.domain

import omstu.pin252t.ryazanov.model.Mod

interface ModRepository {
    suspend fun getMods(): List<Mod>
    suspend fun getModById(id: String): Mod?
}
