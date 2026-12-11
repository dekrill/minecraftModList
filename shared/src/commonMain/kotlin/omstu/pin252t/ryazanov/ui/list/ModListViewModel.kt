package omstu.pin252t.ryazanov.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import omstu.pin252t.ryazanov.domain.MODS_PAGE_SIZE
import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.domain.toModError
import omstu.pin252t.ryazanov.model.Mod

class ModListViewModel(
    private val repository: ModRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ModListState(phase = ModListPhase.Loading))
    val state: StateFlow<ModListState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val reload = MutableStateFlow(0)
    private var nextOffset = 0
    private var loadMoreJob: Job? = null

    init {
        viewModelScope.launch {
            combine(query, reload) { currentQuery, _ -> currentQuery }
                .collectLatest { currentQuery ->
                    delay(SEARCH_DEBOUNCE_MS)
                    loadFirstPage(currentQuery)
                }
        }
    }

    fun onIntent(intent: ModListIntent) {
        when (intent) {
            is ModListIntent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = intent.query) }
                query.value = intent.query
            }
            ModListIntent.LoadNextPage -> loadNextPage()
            ModListIntent.RetryLoadMore -> {
                _state.update { it.withPagination(PaginationPhase.Idle) }
                loadNextPage()
            }
            ModListIntent.Retry -> reload.update { it + 1 }
        }
    }

    private suspend fun loadFirstPage(searchQuery: String) {
        loadMoreJob?.cancel()
        loadMoreJob = null
        nextOffset = 0

        _state.update { it.copy(phase = ModListPhase.Loading) }

        repository.getMods(query = searchQuery, offset = 0, limit = MODS_PAGE_SIZE)
            .fold(
                onSuccess = { page ->
                    nextOffset = page.mods.size
                    _state.update {
                        it.copy(
                            phase = ModListPhase.Content(
                                mods = page.mods,
                                totalHits = page.totalHits,
                                endReached = !page.hasMore,
                                pagination = PaginationPhase.Idle
                            )
                        )
                    }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(phase = ModListPhase.Error(throwable.toModError()))
                    }
                }
            )
    }

    private fun loadNextPage() {
        val content = _state.value.phase as? ModListPhase.Content ?: return
        if (content.mods.isEmpty() || content.endReached) return
        if (content.pagination != PaginationPhase.Idle) return

        loadMoreJob = viewModelScope.launch {
            _state.update { it.withPagination(PaginationPhase.Loading) }

            repository.getMods(
                query = _state.value.searchQuery,
                offset = nextOffset,
                limit = MODS_PAGE_SIZE
            ).fold(
                onSuccess = { page ->
                    nextOffset += page.mods.size
                    val current = _state.value.phase as? ModListPhase.Content ?: return@fold
                    val merged = withContext(Dispatchers.Default) { current.mods.appendPage(page.mods) }

                    _state.update {
                        it.copy(
                            phase = current.copy(
                                mods = merged,
                                endReached = !page.hasMore,
                                pagination = PaginationPhase.Idle
                            )
                        )
                    }
                },
                onFailure = {
                    _state.update { it.withPagination(PaginationPhase.Failed) }
                }
            )
        }
    }

    private fun ModListState.withPagination(pagination: PaginationPhase): ModListState {
        val content = phase as? ModListPhase.Content ?: return this
        return copy(phase = content.copy(pagination = pagination))
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}

private fun List<Mod>.appendPage(page: List<Mod>): List<Mod> {
    val knownIds = mapTo(HashSet(size + page.size)) { it.id }
    return this + page.filterNot { it.id in knownIds }
}
