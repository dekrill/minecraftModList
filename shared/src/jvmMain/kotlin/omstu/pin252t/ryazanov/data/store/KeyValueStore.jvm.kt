package omstu.pin252t.ryazanov.data.store

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

actual fun createKeyValueStore(): KeyValueStore = JvmKeyValueStore

private object JvmKeyValueStore : KeyValueStore {

    private val directory: Path =
        Path.of(System.getProperty("user.home"), ".minecraftmodlist", "store")

    private fun file(key: String): Path {
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
        return directory.resolve(digest.joinToString("") { "%02x".format(it) } + ".kv")
    }

    @Synchronized
    override fun getString(key: String): String? {
        val path = file(key)
        return if (Files.isRegularFile(path)) Files.readString(path) else null
    }

    @Synchronized
    override fun putString(key: String, value: String) {
        Files.createDirectories(directory)
        val temporary = Files.createTempFile(directory, "write-", ".tmp")
        try {
            Files.writeString(temporary, value)
            Files.move(
                temporary,
                file(key),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
        } finally {
            Files.deleteIfExists(temporary)
        }
    }

    @Synchronized
    override fun remove(key: String) {
        Files.deleteIfExists(file(key))
    }
}
