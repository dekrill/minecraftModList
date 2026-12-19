package omstu.pin252t.ryazanov

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import omstu.pin252t.ryazanov.data.NetworkModRepository
import omstu.pin252t.ryazanov.data.cache.ModCache
import omstu.pin252t.ryazanov.data.store.AppPreferences
import omstu.pin252t.ryazanov.data.store.createKeyValueStore
import omstu.pin252t.ryazanov.navigation.AppNavigation

private val WIDE_BREAKPOINT = 840.dp
private const val RU = "ru"
private const val EN = "en"

@Composable
fun App() {
    val store = remember { createKeyValueStore() }
    val scope = rememberCoroutineScope()
    val preferences = remember(store, scope) { AppPreferences(store, scope) }
    val settings by preferences.state.collectAsStateWithLifecycle()

    val repository = remember(store) { NetworkModRepository(cache = ModCache(store)) }

    DisposableEffect(repository) {
        onDispose { repository.close() }
    }

    LaunchedEffect(settings.language) {
        setAppLocale(settings.language)
    }

    MaterialTheme(
        colorScheme = if (settings.darkTheme) darkColorScheme() else lightColorScheme()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= WIDE_BREAKPOINT

                key(settings.language) {
                    AppNavigation(
                        repository = repository,
                        preferences = preferences,
                        isWide = isWide,
                        onToggleTheme = { preferences.setDarkTheme(!settings.darkTheme) },
                        onToggleLanguage = {
                            preferences.setLanguage(if (settings.language == RU) EN else RU)
                        }
                    )
                }
            }
        }
    }
}
