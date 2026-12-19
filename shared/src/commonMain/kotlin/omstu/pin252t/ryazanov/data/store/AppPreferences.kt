package omstu.pin252t.ryazanov.data.store

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.model.ModDependency

private const val PREFERENCES_KEY = "preferences:v1"
private const val RU = "ru"
private const val EN = "en"

@Serializable
data class FavoriteMod(
    val id: String,
    val title: String,
    val description: String = "",
    val author: String = "",
    val iconUrl: String = "",
    val downloads: Long = 0,
    val follows: Long = 0,
    val loaders: List<String> = emptyList()
)

@Serializable
data class UserPreferences(
    val darkTheme: Boolean = false,
    val language: String = RU,
    val lastQuery: String = "",
    val favorites: List<FavoriteMod> = emptyList()
)

class AppPreferences(
    private val store: KeyValueStore,
    private val scope: CoroutineScope
) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val exportJson = Json { prettyPrint = true }
    private val mutex = Mutex()

    private val _state = MutableStateFlow(read())
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun setDarkTheme(darkTheme: Boolean) = update { it.copy(darkTheme = darkTheme) }

    fun setLanguage(language: String) {
        if (language != RU && language != EN) return
        update { it.copy(language = language) }
    }

    fun setLastQuery(query: String) = update { it.copy(lastQuery = query) }

    fun toggleFavorite(mod: Mod) {
        update { preferences ->
            val favorites = if (mod.id in preferences.favorites.map { it.id }) {
                preferences.favorites.filterNot { it.id == mod.id }
            } else {
                preferences.favorites + mod.toFavorite()
            }
            preferences.copy(favorites = favorites)
        }
    }

    fun isFavorite(id: String): Boolean = _state.value.favorites.any { it.id == id }

    fun favoritesJson(): String = exportJson.encodeToString(_state.value.favorites)

    private fun update(transform: (UserPreferences) -> UserPreferences) {
        val next = transform(_state.value)
        _state.value = next

        scope.launch(Dispatchers.Default) {
            mutex.withLock {
                _saveFailed.value = try {
                    store.putString(PREFERENCES_KEY, json.encodeToString(next))
                    false
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Throwable) {
                    true
                }
            }
        }
    }

    private fun read(): UserPreferences = try {
        val raw = store.getString(PREFERENCES_KEY)
        if (raw.isNullOrBlank()) UserPreferences() else json.decodeFromString(raw)
    } catch (error: CancellationException) {
        throw error
    } catch (_: Throwable) {
        UserPreferences()
    }
}

internal fun Mod.toFavorite(): FavoriteMod = FavoriteMod(
    id = id,
    title = title,
    description = description,
    author = author,
    iconUrl = iconUrl,
    downloads = downloads,
    follows = follows,
    loaders = loaders
)

internal fun FavoriteMod.toMod(): Mod = Mod(
    id = id,
    slug = id,
    title = title,
    description = description,
    body = "",
    author = author,
    iconUrl = iconUrl,
    downloads = downloads,
    follows = follows,
    loaders = loaders,
    gameVersions = emptyList(),
    dependencies = emptyList<ModDependency>()
)
