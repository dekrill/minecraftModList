package omstu.pin252t.ryazanov.data.cache

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import omstu.pin252t.ryazanov.data.store.KeyValueStore
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.model.ModDependency

private const val PAGE_PREFIX = "cache:page:"
private const val MOD_PREFIX = "cache:mod:"

@Serializable
internal data class CachedMod(
    val id: String,
    val slug: String = "",
    val title: String = "",
    val description: String = "",
    val body: String = "",
    val author: String = "",
    val iconUrl: String = "",
    val downloads: Long = 0,
    val follows: Long = 0,
    val loaders: List<String> = emptyList(),
    val gameVersions: List<String> = emptyList(),
    val dependencies: List<CachedDependency> = emptyList()
)

@Serializable
internal data class CachedDependency(
    val id: String,
    val name: String
)

@Serializable
internal data class CachedPage(
    val mods: List<CachedMod>,
    val hasMore: Boolean,
    val totalHits: Int
)

internal class ModCache(
    private val store: KeyValueStore
) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun readPage(query: String, offset: Int): CachedPage? =
        read(PAGE_PREFIX + pageKey(query, offset), CachedPage.serializer())

    fun writePage(query: String, offset: Int, mods: List<Mod>, hasMore: Boolean, totalHits: Int) {
        val page = CachedPage(
            mods = mods.map { it.toCached() },
            hasMore = hasMore,
            totalHits = totalHits
        )
        write(PAGE_PREFIX + pageKey(query, offset), json.encodeToString(page))
    }

    fun readMod(id: String): Mod? = read(MOD_PREFIX + id, CachedMod.serializer())?.toMod()

    fun writeMod(mod: Mod) {
        write(MOD_PREFIX + mod.id, json.encodeToString(mod.toCached()))
    }

    private fun pageKey(query: String, offset: Int): String = "${query.trim().lowercase()}:$offset"

    private fun <T> read(key: String, serializer: kotlinx.serialization.KSerializer<T>): T? = try {
        store.getString(key)?.let { json.decodeFromString(serializer, it) }
    } catch (_: Throwable) {
        null
    }

    private fun write(key: String, value: String) {
        try {
            store.putString(key, value)
        } catch (_: Throwable) {
        }
    }
}

internal fun CachedPage.toMods(): List<Mod> = mods.map { it.toMod() }

internal fun CachedMod.toMod(): Mod = Mod(
    id = id,
    slug = slug,
    title = title,
    description = description,
    body = body,
    author = author,
    iconUrl = iconUrl,
    downloads = downloads,
    follows = follows,
    loaders = loaders,
    gameVersions = gameVersions,
    dependencies = dependencies.map { ModDependency(id = it.id, name = it.name) }
)

internal fun Mod.toCached(): CachedMod = CachedMod(
    id = id,
    slug = slug,
    title = title,
    description = description,
    body = body,
    author = author,
    iconUrl = iconUrl,
    downloads = downloads,
    follows = follows,
    loaders = loaders,
    gameVersions = gameVersions,
    dependencies = dependencies.map { CachedDependency(id = it.id, name = it.name) }
)
