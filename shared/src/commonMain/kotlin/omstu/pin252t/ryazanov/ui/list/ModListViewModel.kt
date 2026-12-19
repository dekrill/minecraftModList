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
import omstu.pin252t.ryazanov.data.export.saveFavoritesExport
import omstu.pin252t.ryazanov.data.store.AppPreferences
import omstu.pin252t.ryazanov.data.store.toMod
import omstu.pin252t.ryazanov.domain.MODS_PAGE_SIZE
import omstu.pin252t.ryazanov.domain.ModRepository
import omstu.pin252t.ryazanov.domain.toModError
import omstu.pin252t.ryazanov.model.Mod

private const val FAVORITES_FILE = "favorites.json"

class ModListViewModel(
    private val repository: ModRepository,
    private val preferences: AppPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(
        ModListState(
            searchQuery = preferences.state.value.lastQuery,
            favorites = preferences.state.value.favorites.map { it.toMod() }
        )
    )
    val state: StateFlow<ModListState> = _state.asStateFlow()

    private val query = MutableStateFlow(preferences.state.value.lastQuery)
    private val reload = MutableStateFlow(0)
    private var nextOffset = 0
    private var loadMoreJob: Job? = null

    init {
        viewModelScope.launch {
            preferences.state.collect { current ->
                _state.update { it.copy(favorites = current.favorites.map { favorite -> favorite.toMod() }) }
                if (_state.value.favoritesOnly) {
                    showFavorites()
                }
            }
        }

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
            is ModListIntent.ToggleFavorite -> preferences.toggleFavorite(intent.mod)
            ModListIntent.ToggleFavoritesFilter -> toggleFavoritesFilter()
            ModListIntent.ExportFavorites -> exportFavorites()
            ModListIntent.LoadNextPage -> loadNextPage()
            ModListIntent.RetryLoadMore -> {
                _state.update { it.withPagination(PaginationPhase.Idle) }
                loadNextPage()
            }
            ModListIntent.Retry -> reload.update { it + 1 }
        }
    }

    private fun toggleFavoritesFilter() {
        val favoritesOnly = !_state.value.favoritesOnly
        _state.update { it.copy(favoritesOnly = favoritesOnly) }

        if (favoritesOnly) {
            showFavorites()
        } else {
            reload.update { it + 1 }
        }
    }

    private fun showFavorites() {
        val favorites = _state.value.favorites
        _state.update {
            it.copy(
                phase = ModListPhase.Content(
                    mods = favorites,
                    totalHits = favorites.size,
                    endReached = true
                )
            )
        }
    }

    private fun exportFavorites() {
        val location = saveFavoritesExport(FAVORITES_FILE, preferences.favoritesJson())
        _state.update { it.copy(exportLocation = location, exportFailed = location == null) }
    }

    private suspend fun loadFirstPage(searchQuery: String) {
        if (_state.value.favoritesOnly) return

        loadMoreJob?.cancel()
        loadMoreJob = null
        nextOffset = 0

        _state.update { it.copy(phase = ModListPhase.Loading) }
        preferences.setLastQuery(searchQuery)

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
                                pagination = PaginationPhase.Idle,
                                fromCache = page.fromCache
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
        if (_state.value.favoritesOnly) return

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
                                pagination = PaginationPhase.Idle,
                                fromCache = page.fromCache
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
