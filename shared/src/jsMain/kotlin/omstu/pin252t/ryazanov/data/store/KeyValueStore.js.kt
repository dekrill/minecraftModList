package omstu.pin252t.ryazanov.data.store

actual fun createKeyValueStore(): KeyValueStore = BrowserKeyValueStore

private object BrowserKeyValueStore : KeyValueStore {

    override fun getString(key: String): String? = try {
        js("localStorage.getItem(key)") as String?
    } catch (_: Throwable) {
        null
    }

    override fun putString(key: String, value: String) {
        try {
            js("localStorage.setItem(key, value)")
        } catch (_: Throwable) {
        }
    }

    override fun remove(key: String) {
        try {
            js("localStorage.removeItem(key)")
        } catch (_: Throwable) {
        }
    }
}
