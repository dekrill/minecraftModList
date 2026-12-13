package omstu.pin252t.ryazanov

import omstu.pin252t.ryazanov.ui.common.MarkdownBlock
import omstu.pin252t.ryazanov.ui.common.parseMarkdown
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MarkdownParseTest {

    @Test
    fun parsesFabricApiBody() {
        val body = """
            # Fabric API

            Essential hooks for modding with Fabric.

            Fabric API is the library for essential hooks and interoperability mechanisms for Fabric mods.
            Examples include:

            - Exposing functionality that is useful but difficult to access for many mods such as particles, biomes and dimensions
            - Adding events, hooks and APIs to improve interoperability between mods.
            - Essential features such as registry synchronization and adding information to crash reports.

            Also check out Fabric Loader.

            ## Using Fabric API to play with mods
        """.trimIndent()

        val blocks = parseMarkdown(body)

        assertEquals(MarkdownBlock.Heading(1, "Fabric API"), blocks[0])
        assertEquals(
            MarkdownBlock.Paragraph("Essential hooks for modding with Fabric."),
            blocks[1]
        )
        assertTrue(blocks[2] is MarkdownBlock.Paragraph)
        assertEquals(3, blocks.count { it is MarkdownBlock.Bullet })
        assertEquals(3, blocks.filterIsInstance<MarkdownBlock.Bullet>().size)
        assertTrue(blocks.last() is MarkdownBlock.Heading)
        assertEquals(2, (blocks.last() as MarkdownBlock.Heading).level)
    }

    @Test
    fun parsesOrderedListsQuotesCodeAndDividers() {
        val body = """
            1. First item
            2. Second item

            > quoted text

            ---

            ```
            val x = 1
            ```
        """.trimIndent()

        val blocks = parseMarkdown(body)

        assertEquals(MarkdownBlock.Ordered("1", "First item"), blocks[0])
        assertEquals(MarkdownBlock.Ordered("2", "Second item"), blocks[1])
        assertEquals(MarkdownBlock.Quote("quoted text"), blocks[2])
        assertEquals(MarkdownBlock.Divider, blocks[3])
        assertEquals(MarkdownBlock.Code("val x = 1"), blocks[4])
    }

    @Test
    fun joinsWrappedParagraphLines() {
        val blocks = parseMarkdown("first line\nsecond line\n\nnext paragraph")

        assertEquals(
            MarkdownBlock.Paragraph("first line second line"),
            blocks[0]
        )
        assertEquals(MarkdownBlock.Paragraph("next paragraph"), blocks[1])
    }
}
