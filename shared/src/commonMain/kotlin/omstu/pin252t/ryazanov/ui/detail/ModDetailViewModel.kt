package omstu.pin252t.ryazanov.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.domain.toModError

class ModDetailViewModel(
    private val repository: ModRepository,
    private val modId: String
) : ViewModel() {

    private val _state = MutableStateFlow<ModDetailState>(ModDetailState.Loading)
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
            _state.value = ModDetailState.Loading

            repository.getModById(modId).fold(
                onSuccess = { mod ->
                    _state.value = ModDetailState.Content(mod)
                },
                onFailure = { throwable ->
                    _state.value = ModDetailState.Error(throwable.toModError())
                }
            )
        }
    }
}
