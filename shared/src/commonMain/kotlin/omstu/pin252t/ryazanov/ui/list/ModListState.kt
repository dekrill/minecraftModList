package omstu.pin252t.ryazanov.ui.list

import androidx.compose.runtime.Immutable
import omstu.pin252t.ryazanov.domain.ModError
import omstu.pin252t.ryazanov.model.Mod

@Immutable
data class ModListState(
    val searchQuery: String = "",
    val phase: ModListPhase = ModListPhase.Loading
)

@Immutable
sealed interface ModListPhase {
    data object Loading : ModListPhase

    data class Content(
        val mods: List<Mod>,
        val totalHits: Int,
        val endReached: Boolean,
        val pagination: PaginationPhase = PaginationPhase.Idle
    ) : ModListPhase

    data class Error(val error: ModError) : ModListPhase
}

@Immutable
sealed interface PaginationPhase {
    data object Idle : PaginationPhase
    data object Loading : PaginationPhase
    data object Failed : PaginationPhase
}
