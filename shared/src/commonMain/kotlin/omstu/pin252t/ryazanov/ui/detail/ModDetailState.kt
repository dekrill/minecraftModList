package omstu.pin252t.ryazanov.ui.detail

import androidx.compose.runtime.Immutable
import omstu.pin252t.ryazanov.domain.ModError
import omstu.pin252t.ryazanov.model.Mod

@Immutable
sealed interface ModDetailState {
    data object Loading : ModDetailState

    data class Content(val mod: Mod) : ModDetailState

    data class Error(val error: ModError) : ModDetailState
}
