package omstu.pin252t.ryazanov.ui.list

import androidx.compose.runtime.Immutable
import omstu.pin252t.ryazanov.domain.ModError
import omstu.pin252t.ryazanov.model.Mod

@Immutable
data class ModListState(
    val mods: List<Mod> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: ModError? = null,
    val loadMoreFailed: Boolean = false,
    val endReached: Boolean = false,
    val totalHits: Int = 0
)
