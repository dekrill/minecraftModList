package omstu.pin252t.ryazanov.data.remote

import omstu.pin252t.ryazanov.data.remote.dto.ModProjectDto
import omstu.pin252t.ryazanov.data.remote.dto.ModSearchHitDto
import omstu.pin252t.ryazanov.data.remote.dto.TeamMemberDto
import omstu.pin252t.ryazanov.model.Mod
import omstu.pin252t.ryazanov.model.ModDependency

private const val GAME_VERSION_TAGS = 8

private val KNOWN_LOADERS = setOf("fabric", "quilt", "forge", "neoforge", "liteloader", "rift", "modloader")

private val IMAGE_MARKDOWN = Regex("!\\[[^]]*]\\([^)]*\\)")
private val LINK_MARKDOWN = Regex("\\[([^]]*)]\\([^)]*\\)")
private val HTML_TAG = Regex("<[^>]+>")
private val BLANK_LINES = Regex("\n{3,}")

private fun List<String>.asGameVersionTags(): List<String> =
    takeLast(GAME_VERSION_TAGS).asReversed()

internal fun ModSearchHitDto.toMod(): Mod = Mod(
    id = projectId,
    slug = slug,
    title = title,
    description = description,
    body = "",
    author = author,
    iconUrl = iconUrl.orEmpty(),
    downloads = downloads,
    follows = follows,
    loaders = categories.filter { it in KNOWN_LOADERS },
    gameVersions = versions.asGameVersionTags(),
    dependencies = emptyList()
)

internal fun ModProjectDto.toMod(
    author: String,
    dependencies: List<ModDependency>
): Mod = Mod(
    id = id,
    slug = slug,
    title = title,
    description = description,
    body = body.toPlainText(),
    author = author,
    iconUrl = iconUrl.orEmpty(),
    downloads = downloads,
    follows = followers,
    loaders = loaders.ifEmpty { categories.filter { it in KNOWN_LOADERS } },
    gameVersions = gameVersions.asGameVersionTags(),
    dependencies = dependencies
)

internal fun List<TeamMemberDto>.authorName(): String =
    (firstOrNull { it.role == "Project Lead" } ?: firstOrNull())
        ?.user
        ?.username
        .orEmpty()

internal fun String.toPlainText(): String = replace(IMAGE_MARKDOWN, "")
    .replace(LINK_MARKDOWN) { match -> match.groupValues[1] }
    .replace(HTML_TAG, "")
    .replace(BLANK_LINES, "\n\n")
    .trim()
