package omstu.pin252t.ryazanov.ui.list

import omstu.pin252t.ryazanov.model.Mod

sealed interface ModListIntent {
    data class SearchQueryChanged(val query: String) : ModListIntent
    data class ToggleFavorite(val mod: Mod) : ModListIntent
    data object ToggleFavoritesFilter : ModListIntent
    data object ExportFavorites : ModListIntent
    data object LoadNextPage : ModListIntent
    data object RetryLoadMore : ModListIntent
    data object Retry : ModListIntent
}
