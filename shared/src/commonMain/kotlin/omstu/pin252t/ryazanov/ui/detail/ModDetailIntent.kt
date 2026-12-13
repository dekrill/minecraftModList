package omstu.pin252t.ryazanov.ui.detail

sealed interface ModDetailIntent {
    data object Retry : ModDetailIntent
}
