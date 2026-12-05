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

    private val _state = MutableStateFlow(ModListState(isLoading = true))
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
                _state.update { it.copy(loadMoreFailed = false) }
                loadNextPage()
            }
            ModListIntent.Retry -> reload.update { it + 1 }
        }
    }

    private suspend fun loadFirstPage(searchQuery: String) {
        loadMoreJob?.cancel()
        loadMoreJob = null
        nextOffset = 0

        _state.update {
            it.copy(
                isLoading = true,
                isLoadingMore = false,
                loadMoreFailed = false,
                endReached = false,
                error = null
            )
        }

        repository.getMods(query = searchQuery, offset = 0, limit = MODS_PAGE_SIZE)
            .fold(
                onSuccess = { page ->
                    nextOffset = page.mods.size
                    _state.update {
                        it.copy(
                            mods = page.mods,
                            isLoading = false,
                            endReached = !page.hasMore,
                            totalHits = page.totalHits
                        )
                    }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(
                            mods = emptyList(),
                            isLoading = false,
                            totalHits = 0,
                            error = throwable.toModError()
                        )
                    }
                }
            )
    }

    private fun loadNextPage() {
        val snapshot = _state.value
        if (snapshot.isLoading || snapshot.isLoadingMore || snapshot.endReached) return
        if (snapshot.loadMoreFailed || snapshot.mods.isEmpty()) return

        loadMoreJob = viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }

            repository.getMods(query = snapshot.searchQuery, offset = nextOffset, limit = MODS_PAGE_SIZE)
                .fold(
                    onSuccess = { page ->
                        nextOffset += page.mods.size
                        val current = _state.value
                        val merged = withContext(Dispatchers.Default) { current.mods.appendPage(page.mods) }

                        _state.update {
                            it.copy(
                                mods = merged,
                                isLoadingMore = false,
                                endReached = !page.hasMore
                            )
                        }
                    },
                    onFailure = {
                        _state.update { it.copy(isLoadingMore = false, loadMoreFailed = true) }
                    }
                )
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}

private fun List<Mod>.appendPage(page: List<Mod>): List<Mod> {
    val knownIds = mapTo(HashSet(size + page.size)) { it.id }
    return this + page.filterNot { it.id in knownIds }
}
