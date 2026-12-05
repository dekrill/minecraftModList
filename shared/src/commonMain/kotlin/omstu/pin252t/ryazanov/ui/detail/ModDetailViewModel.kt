package omstu.pin252t.ryazanov.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.domain.toModError

class ModDetailViewModel(
    private val repository: ModRepository,
    private val modId: String
) : ViewModel() {

    private val _state = MutableStateFlow(ModDetailState(isLoading = true))
    val state: StateFlow<ModDetailState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onIntent(intent: ModDetailIntent) {
        when (intent) {
            ModDetailIntent.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            repository.getModById(modId).fold(
                onSuccess = { mod ->
                    _state.update { it.copy(mod = mod, isLoading = false) }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(mod = null, isLoading = false, error = throwable.toModError())
                    }
                }
            )
        }
    }
}
