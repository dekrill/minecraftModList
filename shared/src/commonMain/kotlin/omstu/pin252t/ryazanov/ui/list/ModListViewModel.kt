package omstu.pin252t.ryazanov.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import omstu.pin252t.ryazanov.domain.ModRepository

class ModListViewModel(
    private val repository: ModRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ModListState(isLoading = true))
    val state: StateFlow<ModListState> = _state.asStateFlow()

    init {
        loadMods()
    }

    fun onIntent(intent: ModListIntent) {
        when (intent) {
            is ModListIntent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = intent.query) }
            }
            is ModListIntent.Refresh -> {
                loadMods()
            }
        }
    }

    private fun loadMods() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val mods = repository.getMods()
            _state.update { it.copy(mods = mods, isLoading = false) }
        }
    }
}
