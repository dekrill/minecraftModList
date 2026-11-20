package omstu.pin252t.ryazanov.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import omstu.pin252t.ryazanov.domain.ModRepository

class ModDetailViewModel(
    private val repository: ModRepository,
    initialModId: String? = null
) : ViewModel() {

    private val _state = MutableStateFlow(ModDetailState(isLoading = initialModId != null))
    val state: StateFlow<ModDetailState> = _state.asStateFlow()

    init {
        if (initialModId != null) {
            loadMod(initialModId)
        }
    }

    fun onIntent(intent: ModDetailIntent) {
        when (intent) {
            is ModDetailIntent.LoadMod -> {
                loadMod(intent.modId)
            }
        }
    }

    private fun loadMod(modId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val mod = repository.getModById(modId)
            _state.update { it.copy(mod = mod, isLoading = false) }
        }
    }
}
