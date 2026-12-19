package omstu.pin252t.ryazanov.data.export

import omstu.pin252t.ryazanov.data.store.AndroidStoreContext
import java.io.File

actual fun saveFavoritesExport(fileName: String, content: String): String? = try {
    val directory = File(requireNotNull(AndroidStoreContext.context).filesDir, "exports")
    directory.mkdirs()
    val file = File(directory, fileName)
    file.writeText(content)
    file.absolutePath
} catch (_: Throwable) {
    null
}
