package omstu.pin252t.ryazanov.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import minecraftmodlist.shared.generated.resources.Res
import minecraftmodlist.shared.generated.resources.export_favorites
import minecraftmodlist.shared.generated.resources.theme_toggle
import omstu.pin252t.ryazanov.data.store.AppPreferences
import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.ui.detail.ModDetailIntent
import omstu.pin252t.ryazanov.ui.detail.ModDetailScreen
import omstu.pin252t.ryazanov.ui.detail.ModDetailViewModel
import omstu.pin252t.ryazanov.ui.list.ModListIntent
import omstu.pin252t.ryazanov.ui.list.ModListScreen
import omstu.pin252t.ryazanov.ui.list.ModListViewModel
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppNavigation(
    repository: ModRepository,
    preferences: AppPreferences,
    isWide: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = remember { mutableStateListOf<Screen>(Screen.ModList) }
    val settings by preferences.state.collectAsStateWithLifecycle()

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        transitionSpec = {
            (slideInHorizontally(initialOffsetX = { it }) + fadeIn()) togetherWith
                    (slideOutHorizontally(targetOffsetX = { -it }) + fadeOut())
        },
        popTransitionSpec = {
            (slideInHorizontally(initialOffsetX = { -it }) + fadeIn()) togetherWith
                    (slideOutHorizontally(targetOffsetX = { it }) + fadeOut())
        },
        entryProvider = { screen ->
            val contentKey = when (screen) {
                is Screen.ModList -> "mod_list"
                is Screen.ModDetail -> "mod_detail_${screen.modId}"
            }
            NavEntry(
                key = screen,
                contentKey = contentKey
            ) {
                when (screen) {
                    is Screen.ModList -> {
                        val viewModel = viewModel {
                            ModListViewModel(
                                repository = repository,
                                preferences = preferences
                            )
                        }
                        val state by viewModel.state.collectAsStateWithLifecycle()
                        val exportLabel = stringResource(Res.string.export_favorites)
                        val themeLabel = stringResource(Res.string.theme_toggle)

                        ModListScreen(
                            state = state,
                            onIntent = viewModel::onIntent,
                            onModClick = { modId ->
                                backStack.add(Screen.ModDetail(modId))
                            },
                            topBarActions = {
                                TextButton(onClick = onToggleLanguage) {
                                    Text(
                                        text = settings.language.uppercase(),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.onIntent(ModListIntent.ExportFavorites) },
                                    modifier = Modifier.semantics { contentDescription = exportLabel }
                                ) {
                                    Text(text = "⭳")
                                }
                                IconButton(
                                    onClick = onToggleTheme,
                                    modifier = Modifier.semantics { contentDescription = themeLabel }
                                ) {
                                    Text(text = "◐")
                                }
                            }
                        )
                    }
                    is Screen.ModDetail -> {
                        val viewModel = viewModel(key = "mod_detail_${screen.modId}") {
                            ModDetailViewModel(
                                repository = repository,
                                modId = screen.modId
                            )
                        }
                        val state by viewModel.state.collectAsStateWithLifecycle()

                        ModDetailScreen(
                            state = state,
                            onBack = {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                            onOpenDependency = { depId ->
                                backStack.add(Screen.ModDetail(depId))
                            },
                            onRetry = { viewModel.onIntent(ModDetailIntent.Retry) },
                            isFavorite = settings.favorites.any { it.id == screen.modId },
                            onToggleFavorite = preferences::toggleFavorite,
                            isWide = isWide
                        )
                    }
                }
            }
        }
    )
}
