package omstu.pin252t.ryazanov.ui.detail

sealed interface ModDetailIntent {
    data class LoadMod(val modId: String) : ModDetailIntent
}
