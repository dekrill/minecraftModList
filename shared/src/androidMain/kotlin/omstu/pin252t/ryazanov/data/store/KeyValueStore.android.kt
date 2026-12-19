package omstu.pin252t.ryazanov.data.store

import android.content.Context

object AndroidStoreContext {
    var context: Context? = null
}

actual fun createKeyValueStore(): KeyValueStore {
    val context = AndroidStoreContext.context
        ?: return InMemoryKeyValueStore()

    val preferences = context.getSharedPreferences("minecraftmodlist", Context.MODE_PRIVATE)

    return object : KeyValueStore {
        override fun getString(key: String): String? = preferences.getString(key, null)

        override fun putString(key: String, value: String) {
            preferences.edit().putString(key, value).apply()
        }

        override fun remove(key: String) {
            preferences.edit().remove(key).apply()
        }
    }
}
