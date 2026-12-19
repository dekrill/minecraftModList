package omstu.pin252t.ryazanov.data.export

import java.nio.file.Files
import java.nio.file.Path

actual fun saveFavoritesExport(fileName: String, content: String): String? = try {
    val directory = Path.of(System.getProperty("user.home"), "minecraftmodlist", "exports")
    Files.createDirectories(directory)
    val file = directory.resolve(fileName)
    Files.writeString(file, content)
    file.toString()
} catch (_: Throwable) {
    null
}
