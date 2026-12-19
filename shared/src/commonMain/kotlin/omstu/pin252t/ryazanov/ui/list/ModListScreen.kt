package omstu.pin252t.ryazanov.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import minecraftmodlist.shared.generated.resources.Res
import minecraftmodlist.shared.generated.resources.app_name
import minecraftmodlist.shared.generated.resources.downloads_short
import minecraftmodlist.shared.generated.resources.error_load_more
import minecraftmodlist.shared.generated.resources.error_retry
import minecraftmodlist.shared.generated.resources.favorite_add
import minecraftmodlist.shared.generated.resources.favorite_remove
import minecraftmodlist.shared.generated.resources.export_failed
import minecraftmodlist.shared.generated.resources.export_saved
import minecraftmodlist.shared.generated.resources.favorites_empty
import minecraftmodlist.shared.generated.resources.favorites_only
import minecraftmodlist.shared.generated.resources.no_mods_found
import minecraftmodlist.shared.generated.resources.offline_banner
import minecraftmodlist.shared.generated.resources.search_placeholder
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.ui.common.ErrorMessage
import omstu.pin252t.ryazanov.ui.common.LoadingBox
import omstu.pin252t.ryazanov.ui.common.ModIcon
import omstu.pin252t.ryazanov.ui.common.ModTag
import omstu.pin252t.ryazanov.ui.common.formatCount
import omstu.pin252t.ryazanov.ui.common.messageResource
import org.jetbrains.compose.resources.stringResource

private const val LOAD_MORE_THRESHOLD = 3
private const val MAX_LOADER_TAGS = 3
private val CARD_MIN_WIDTH = 320.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModListScreen(
    state: ModListState,
    onIntent: (ModListIntent) -> Unit,
    onModClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    topBarActions: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.app_name),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = { topBarActions() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SearchField(
                query = state.searchQuery,
                onQueryChange = { onIntent(ModListIntent.SearchQueryChanged(it)) }
            )

            FiltersRow(
                favoritesOnly = state.favoritesOnly,
                onToggleFavorites = { onIntent(ModListIntent.ToggleFavoritesFilter) }
            )

            ExportStatus(
                location = state.exportLocation,
                failed = state.exportFailed
            )

            when (val phase = state.phase) {
                ModListPhase.Loading -> LoadingBox()

                is ModListPhase.Error -> ErrorMessage(
                    message = phase.error.messageResource(),
                    onRetry = { onIntent(ModListIntent.Retry) }
                )

                is ModListPhase.Content -> ContentBody(
                    content = phase,
                    favoritesOnly = state.favoritesOnly,
                    favorites = state.favorites,
                    onIntent = onIntent,
                    onModClick = onModClick
                )
            }
        }
    }
}

@Composable
private fun ContentBody(
    content: ModListPhase.Content,
    favoritesOnly: Boolean,
    favorites: List<Mod>,
    onIntent: (ModListIntent) -> Unit,
    onModClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (content.fromCache) {
            OfflineBanner()
        }

        if (content.mods.isEmpty()) {
            EmptyState(
                text = if (favoritesOnly) {
                    stringResource(Res.string.favorites_empty)
                } else {
                    stringResource(Res.string.no_mods_found)
                }
            )
        } else {
            ModsGrid(
                content = content,
                favorites = favorites.map { it.id }.toSet(),
                onIntent = onIntent,
                onModClick = onModClick
            )
        }
    }
}

@Composable
private fun OfflineBanner() {
    Text(
        text = stringResource(Res.string.offline_banner),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onTertiaryContainer
    )
}

@Composable
private fun ExportStatus(
    location: String?,
    failed: Boolean
) {
    if (!failed && location == null) return

    Text(
        text = if (failed) {
            stringResource(Res.string.export_failed)
        } else {
            stringResource(Res.string.export_saved, location.orEmpty())
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        style = MaterialTheme.typography.bodySmall,
        color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = {
            Text(
                text = stringResource(Res.string.search_placeholder),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        leadingIcon = {
            Text(
                text = "🔍",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Text(
                        text = "✕",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltersRow(
    favoritesOnly: Boolean,
    onToggleFavorites: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = favoritesOnly,
            onClick = onToggleFavorites,
            label = { Text(text = stringResource(Res.string.favorites_only)) },
            leadingIcon = { Text(text = if (favoritesOnly) "★" else "☆") }
        )
    }
}

@Composable
private fun EmptyState(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Composable
private fun ModsGrid(
    content: ModListPhase.Content,
    favorites: Set<String>,
    onIntent: (ModListIntent) -> Unit,
    onModClick: (String) -> Unit
) {
    val gridState = rememberLazyGridState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleIndex >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }

    LaunchedEffect(shouldLoadMore, content.mods.size, content.endReached) {
        if (shouldLoadMore) {
            onIntent(ModListIntent.LoadNextPage)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = CARD_MIN_WIDTH),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = content.mods,
            key = { it.id }
        ) { mod ->
            ModCard(
                mod = mod,
                isFavorite = mod.id in favorites,
                onToggleFavorite = { onIntent(ModListIntent.ToggleFavorite(mod)) },
                onClick = { onModClick(mod.id) }
            )
        }

        if (!content.endReached) {
            item(
                key = "footer",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                if (content.pagination == PaginationPhase.Failed) {
                    LoadMoreError(onRetry = { onIntent(ModListIntent.RetryLoadMore) })
                } else {
                    LoadingFooter()
                }
            }
        }
    }
}

@Composable
private fun LoadingFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun LoadMoreError(onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.error_load_more),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.width(8.dp))

        TextButton(onClick = onRetry) {
            Text(
                text = stringResource(Res.string.error_retry),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModCard(
    mod: Mod,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteLabel = stringResource(
        if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            ModIcon(mod = mod, size = 48.dp)

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mod.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(32.dp)
                            .semantics { contentDescription = favoriteLabel }
                    ) {
                        Text(
                            text = if (isFavorite) "★" else "☆",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        )
                    }
                }

                Text(
                    text = stringResource(
                        Res.string.downloads_short,
                        formatCount(mod.downloads)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = mod.author,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = mod.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (mod.loaders.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        mod.loaders.take(MAX_LOADER_TAGS).forEach { loader ->
                            ModTag(text = loader)
                        }
                    }
                }
            }
        }
    }
}
