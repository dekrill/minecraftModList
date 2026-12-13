package omstu.pin252t.ryazanov.ui.list

sealed interface ModListIntent {
    data class SearchQueryChanged(val query: String) : ModListIntent
    data object LoadNextPage : ModListIntent
    data object RetryLoadMore : ModListIntent
    data object Retry : ModListIntent
}
