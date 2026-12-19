package omstu.pin252t.ryazanov.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import omstu.pin252t.ryazanov.data.cache.ModCache
import omstu.pin252t.ryazanov.data.cache.toMods
import omstu.pin252t.ryazanov.data.store.AppPreferences
import omstu.pin252t.ryazanov.data.store.KeyValueStore
import omstu.pin252t.ryazanov.model.Mod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeStore(initial: Map<String, String> = emptyMap()) : KeyValueStore {
    val values = initial.toMutableMap()

    override fun getString(key: String): String? = values[key]

    override fun putString(key: String, value: String) {
        values[key] = value
    }

    override fun remove(key: String) {
        values.remove(key)
    }
}

private fun mod(id: String, title: String) = Mod(
    id = id,
    slug = id,
    title = title,
    description = "description",
    body = "",
    author = "author",
    iconUrl = "",
    downloads = 10,
    follows = 2,
    loaders = listOf("fabric"),
    gameVersions = listOf("1.21.1")
)

class PreferencesTest {

    @Test
    fun corruptedPreferencesFallBackToDefaults() {
        val store = FakeStore(mapOf("preferences:v1" to "{not a json"))
        val preferences = AppPreferences(store, CoroutineScope(Dispatchers.Unconfined))

        assertEquals(false, preferences.state.value.darkTheme)
        assertEquals("ru", preferences.state.value.language)
        assertTrue(preferences.state.value.favorites.isEmpty())
    }

    @Test
    fun favoritesAreWrittenToStore() = runBlocking {
        val store = FakeStore()
        val preferences = AppPreferences(store, CoroutineScope(Dispatchers.Unconfined))

        preferences.toggleFavorite(mod("AANobbMI", "Sodium"))
        delay(100)

        val raw = assertNotNull(store.values["preferences:v1"])
        assertTrue(raw.contains("AANobbMI"))
        assertTrue(preferences.isFavorite("AANobbMI"))
    }

    @Test
    fun favoriteRemovesOnSecondToggle() = runBlocking {
        val store = FakeStore()
        val preferences = AppPreferences(store, CoroutineScope(Dispatchers.Unconfined))

        preferences.toggleFavorite(mod("AANobbMI", "Sodium"))
        preferences.toggleFavorite(mod("AANobbMI", "Sodium"))
        delay(100)

        assertTrue(preferences.state.value.favorites.isEmpty())
    }
}

class ModCacheTest {

    @Test
    fun pageIsReadAfterWrite() {
        val cache = ModCache(FakeStore())

        cache.writePage(
            query = "sodium",
            offset = 0,
            mods = listOf(mod("AANobbMI", "Sodium")),
            hasMore = true,
            totalHits = 100
        )

        val page = assertNotNull(cache.readPage("SODIUM", 0))
        assertEquals(1, page.toMods().size)
        assertEquals("Sodium", page.toMods().first().title)
        assertTrue(page.hasMore)
    }

    @Test
    fun brokenEntryIsTreatedAsMissing() {
        val store = FakeStore(mapOf("cache:mod:AANobbMI" to "broken"))
        val cache = ModCache(store)

        assertNull(cache.readMod("AANobbMI"))
    }

    @Test
    fun modIsStoredWithBodyAndDependencies() {
        val cache = ModCache(FakeStore())
        val source = mod("iris", "Iris").copy(
            body = "# Iris",
            dependencies = listOf(omstu.pin252t.ryazanov.model.ModDependency("AANobbMI", "Sodium"))
        )

        cache.writeMod(source)
        val restored = assertNotNull(cache.readMod("iris"))

        assertEquals("# Iris", restored.body)
        assertEquals("Sodium", restored.dependencies.first().name)
    }
}
