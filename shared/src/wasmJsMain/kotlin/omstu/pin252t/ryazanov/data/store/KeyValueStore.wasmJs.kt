package omstu.pin252t.ryazanov.data.store

private fun storageGet(key: String): String? = js("localStorage.getItem(key)")

private fun storageSet(key: String, value: String): Unit = js("localStorage.setItem(key, value)")

private fun storageRemove(key: String): Unit = js("localStorage.removeItem(key)")

actual fun createKeyValueStore(): KeyValueStore = BrowserKeyValueStore

private object BrowserKeyValueStore : KeyValueStore {

    override fun getString(key: String): String? = try {
        storageGet(key)
    } catch (_: Throwable) {
        null
    }

    override fun putString(key: String, value: String) {
        try {
            storageSet(key, value)
        } catch (_: Throwable) {
        }
    }

    override fun remove(key: String) {
        try {
            storageRemove(key)
        } catch (_: Throwable) {
        }
    }
}
