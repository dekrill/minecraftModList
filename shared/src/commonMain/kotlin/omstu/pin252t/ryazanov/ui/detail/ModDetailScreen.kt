package omstu.pin252t.ryazanov.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import minecraftmodlist.shared.generated.resources.Res
import minecraftmodlist.shared.generated.resources.about
import minecraftmodlist.shared.generated.resources.dependencies
import minecraftmodlist.shared.generated.resources.downloads_label
import minecraftmodlist.shared.generated.resources.favorite_add
import minecraftmodlist.shared.generated.resources.favorite_remove
import minecraftmodlist.shared.generated.resources.followers_label
import minecraftmodlist.shared.generated.resources.game_versions
import minecraftmodlist.shared.generated.resources.offline_banner
import minecraftmodlist.shared.generated.resources.supported_loaders
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.ui.common.ErrorMessage
import omstu.pin252t.ryazanov.ui.common.LoadingBox
import omstu.pin252t.ryazanov.ui.common.MarkdownText
import omstu.pin252t.ryazanov.ui.common.ModIcon
import omstu.pin252t.ryazanov.ui.common.ModTag
import omstu.pin252t.ryazanov.ui.common.formatCount
import omstu.pin252t.ryazanov.ui.common.messageResource
import org.jetbrains.compose.resources.stringResource

private val HEADER_WIDTH = 340.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModDetailScreen(
    state: ModDetailState,
    onBack: () -> Unit,
    onOpenDependency: (String) -> Unit,
    onRetry: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: (Mod) -> Unit,
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    val content = state as? ModDetailState.Content
    val favoriteLabel = stringResource(
        if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = content?.mod?.title ?: stringResource(Res.string.about),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text(
                            text = "←",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    if (content != null) {
                        IconButton(
                            onClick = { onToggleFavorite(content.mod) },
                            modifier = Modifier.semantics { contentDescription = favoriteLabel }
                        ) {
                            Text(
                                text = if (isFavorite) "★" else "☆",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isFavorite) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        when (val current = state) {
            ModDetailState.Loading -> LoadingBox(
                modifier = Modifier.padding(innerPadding)
            )

            is ModDetailState.Error -> ErrorMessage(
                message = current.error.messageResource(),
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding)
            )

            is ModDetailState.Content -> ModContent(
                mod = current.mod,
                isWide = isWide,
                onOpenDependency = onOpenDependency,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ModContent(
    mod: Mod,
    isWide: Boolean,
    onOpenDependency: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (mod.fromCache) {
            Text(
                text = stringResource(Res.string.offline_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(Modifier.height(8.dp))
        }

        if (isWide) {
            Row {
                Column(modifier = Modifier.width(HEADER_WIDTH)) {
                    ModHeader(mod = mod, onOpenDependency = onOpenDependency)
                }

                Spacer(Modifier.width(24.dp))

                Column(modifier = Modifier.weight(1f)) {
                    ModAbout(mod = mod)
                }
            }
        } else {
            ModHeader(mod = mod, onOpenDependency = onOpenDependency)

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))

            ModAbout(mod = mod)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModHeader(
    mod: Mod,
    onOpenDependency: (String) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ModIcon(mod = mod, size = 64.dp)

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    text = mod.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = mod.author,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatBlock(
                    label = stringResource(Res.string.downloads_label),
                    value = formatCount(mod.downloads)
                )

                StatBlock(
                    label = stringResource(Res.string.followers_label),
                    value = formatCount(mod.follows)
                )
            }
        }

        if (mod.loaders.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.supported_loaders),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mod.loaders.forEach { loader ->
                    ModTag(text = loader)
                }
            }
        }

        if (mod.gameVersions.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.game_versions),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mod.gameVersions.forEach { version ->
                    ModTag(text = version)
                }
            }
        }

        if (mod.dependencies.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.dependencies),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mod.dependencies.forEach { dependency ->
                    AssistChip(
                        onClick = { onOpenDependency(dependency.id) },
                        label = { Text(dependency.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModAbout(mod: Mod) {
    Column {
        Text(
            text = stringResource(Res.string.about),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        MarkdownText(
            markdown = mod.body,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StatBlock(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
