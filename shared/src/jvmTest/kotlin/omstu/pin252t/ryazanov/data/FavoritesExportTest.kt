package omstu.pin252t.ryazanov.data

import omstu.pin252t.ryazanov.data.export.saveFavoritesExport
import java.io.File
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FavoritesExportTest {

    @Test
    fun exportWritesFileAndReturnsPath() {
        val path = saveFavoritesExport("test-favorites.json", """[{"id":"AANobbMI"}]""")
        val file = assertNotNull(path).let(::File)

        try {
            assertTrue(file.exists())
            assertTrue(file.readText().contains("AANobbMI"))
        } finally {
            file.delete()
        }
    }
}
