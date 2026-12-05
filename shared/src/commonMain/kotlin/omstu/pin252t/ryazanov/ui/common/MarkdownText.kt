package omstu.pin252t.ryazanov.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val MAX_INLINE_DEPTH = 3
private const val INLINE_MARKER = "`"
private const val BOLD_MARKER = "**"
private const val ITALIC_MARKER = "*"

private val ORDERED_LINE = Regex("^(\\d{1,3})[.)]\\s+(.*)$")
private val BULLET_LINE = Regex("^[-*+]\\s+(.*)$")

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> Text(
                    text = inlineMarkdownText(block.text),
                    style = block.level.typography(),
                    color = MaterialTheme.colorScheme.onSurface
                )

                is MarkdownBlock.Paragraph -> Text(
                    text = inlineMarkdownText(block.text),
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                is MarkdownBlock.Bullet -> MarkdownListItem(
                    marker = "•",
                    text = block.text
                )

                is MarkdownBlock.Ordered -> MarkdownListItem(
                    marker = "${block.number}.",
                    text = block.text
                )

                is MarkdownBlock.Quote -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = inlineMarkdownText(block.text),
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MarkdownBlock.Code -> Text(
                    text = block.text,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                MarkdownBlock.Divider -> HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

@Composable
private fun Int.typography() = when (this) {
    1 -> MaterialTheme.typography.headlineSmall
    2 -> MaterialTheme.typography.titleLarge
    3 -> MaterialTheme.typography.titleMedium
    else -> MaterialTheme.typography.titleSmall
}

@Composable
private fun MarkdownListItem(
    marker: String,
    text: String
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = marker,
            modifier = Modifier.width(20.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = inlineMarkdownText(text),
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun inlineMarkdownText(text: String): AnnotatedString {
    val colors = MaterialTheme.colorScheme

    return remember(text, colors) {
        buildAnnotatedString {
            appendInline(
                text = text,
                codeBackground = colors.surfaceVariant,
                codeColor = colors.onSurface,
                mono = FontFamily.Monospace
            )
        }
    }
}

private fun AnnotatedString.Builder.appendInline(
    text: String,
    codeBackground: Color,
    codeColor: Color,
    mono: FontFamily,
    depth: Int = 0
) {
    val plain = StringBuilder()
    var index = 0

    fun flush() {
        if (plain.isNotEmpty()) {
            append(plain.toString())
            plain.clear()
        }
    }

    while (index < text.length) {
        val rest = text.substring(index)
        val marker = when {
            rest.startsWith(INLINE_MARKER) -> INLINE_MARKER
            rest.startsWith(BOLD_MARKER) -> BOLD_MARKER
            rest.startsWith(ITALIC_MARKER) -> ITALIC_MARKER
            else -> null
        }

        val closeIndex = marker?.let { text.indexOf(it, index + it.length) } ?: -1

        if (marker == null || closeIndex <= index + marker.length || depth >= MAX_INLINE_DEPTH) {
            plain.append(text[index])
            index++
            continue
        }

        val content = text.substring(index + marker.length, closeIndex)

        if (content.isBlank()) {
            plain.append(text[index])
            index++
            continue
        }

        flush()

        when (marker) {
            INLINE_MARKER -> withStyle(
                SpanStyle(
                    fontFamily = mono,
                    background = codeBackground,
                    color = codeColor
                )
            ) {
                append(content)
            }

            BOLD_MARKER -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = codeColor)) {
                appendInline(content, codeBackground, codeColor, mono, depth + 1)
            }

            else -> withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = codeColor)) {
                appendInline(content, codeBackground, codeColor, mono, depth + 1)
            }
        }

        index = closeIndex + marker.length
    }

    flush()
}

internal sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class Bullet(val text: String) : MarkdownBlock
    data class Ordered(val number: String, val text: String) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data class Code(val text: String) : MarkdownBlock
    data object Divider : MarkdownBlock
}

internal fun parseMarkdown(source: String): List<MarkdownBlock> {
    val lines = source.lines()
    val blocks = mutableListOf<MarkdownBlock>()
    var index = 0

    while (index < lines.size) {
        val line = lines[index].trim()

        when {
            line.isEmpty() -> index++

            line.startsWith("```") -> {
                val code = mutableListOf<String>()
                index++
                while (index < lines.size && !lines[index].trim().startsWith("```")) {
                    code += lines[index]
                    index++
                }
                if (index < lines.size) index++
                blocks += MarkdownBlock.Code(code.joinToString("\n"))
            }

            line.startsWith("#") -> {
                val level = line.takeWhile { it == '#' }.length

                if (level <= 6 && (line.length == level || line[level] == ' ')) {
                    blocks += MarkdownBlock.Heading(level, line.drop(level).trim())
                } else {
                    blocks += MarkdownBlock.Paragraph(line)
                }
                index++
            }

            line == "---" || line == "***" || line == "___" -> {
                blocks += MarkdownBlock.Divider
                index++
            }

            line.startsWith(">") -> {
                val quote = mutableListOf<String>()
                while (index < lines.size && lines[index].trim().startsWith(">")) {
                    quote += lines[index].trim().removePrefix(">").trim()
                    index++
                }
                blocks += MarkdownBlock.Quote(quote.joinToString(" "))
            }

            BULLET_LINE.matches(line) -> {
                blocks += MarkdownBlock.Bullet(BULLET_LINE.find(line)!!.groupValues[1])
                index++
            }

            ORDERED_LINE.matches(line) -> {
                val match = ORDERED_LINE.find(line)!!
                blocks += MarkdownBlock.Ordered(match.groupValues[1], match.groupValues[2])
                index++
            }

            else -> {
                val paragraph = mutableListOf<String>()
                while (index < lines.size) {
                    val current = lines[index].trim()
                    if (current.isEmpty() || isBlockStart(current)) break
                    paragraph += current
                    index++
                }
                blocks += MarkdownBlock.Paragraph(paragraph.joinToString(" "))
            }
        }
    }

    return blocks
}

private fun isBlockStart(line: String): Boolean =
    line.startsWith("#") ||
        line.startsWith("```") ||
        line.startsWith(">") ||
        line == "---" ||
        line == "***" ||
        line == "___" ||
        BULLET_LINE.matches(line) ||
        ORDERED_LINE.matches(line)
