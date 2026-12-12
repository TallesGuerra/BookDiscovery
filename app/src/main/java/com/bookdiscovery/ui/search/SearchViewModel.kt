package com.bookdiscovery.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.AppResult
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.toMessageRes
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @param initialQuery texto digitado na Home (vazio quando a Busca é aberta pela bottom bar).
 * O Koin lê da navegação (ver AppModules), para o ViewModel poder ser testado sem Android.
 */
@OptIn(FlowPreview::class)
class SearchViewModel(
    initialQuery: String,
    private val repository: BookRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState(query = initialQuery))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    // Começa com o texto da Home: a busca roda sozinha, sem a pessoa digitar de novo.
    private val queryFlow = MutableStateFlow(initialQuery)

    /** Busca ou página em andamento. Uma busca nova cancela a anterior e a página dela. */
    private var searchJob: Job? = null

    /** Texto e última página carregada com sucesso da busca atual. */
    private var currentQuery = ""
    private var currentPage = 0

    init {
        queryFlow
            .debounce(DEBOUNCE_MS)
            .distinctUntilChanged()
            .onEach(::search)
            .launchIn(viewModelScope)
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                queryFlow.value = action.query
            }
            SearchAction.Retry -> search(_state.value.query)
            // Depois de uma falha, só carrega de novo quando a pessoa tocar em "Tentar novamente".
            SearchAction.LoadMore -> if (!_state.value.loadMoreFailed) loadNextPage()
            SearchAction.RetryLoadMore -> loadNextPage()
        }
    }

    private fun search(query: String) {
        searchJob?.cancel()
        currentQuery = query
        currentPage = 0
        if (query.isBlank()) {
            _state.update { it.copy(books = emptyList(), isLoading = false, errorRes = null).resetPaging() }
            return
        }
        searchJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorRes = null).resetPaging() }
            when (val result = repository.searchBooks(query, page = 1)) {
                is AppResult.Success -> {
                    currentPage = 1
                    _state.update {
                        it.copy(
                            books = result.data,
                            isLoading = false,
                            canLoadMore = result.data.isFullPage(),
                        )
                    }
                }
                is AppResult.Error -> _state.update {
                    it.copy(isLoading = false, errorRes = result.error.toMessageRes())
                }
            }
        }
    }

    private fun loadNextPage() {
        val current = _state.value
        if (current.isLoading || current.isLoadingMore || !current.canLoadMore) return

        searchJob = viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true, loadMoreFailed = false) }
            when (val result = repository.searchBooks(currentQuery, page = currentPage + 1)) {
                is AppResult.Success -> {
                    currentPage++
                    _state.update { state ->
                        // A API às vezes repete um livro entre páginas; a lista não pode ter id repetido.
                        val known = state.books.mapTo(HashSet()) { it.id }
                        val newBooks = result.data.filter { it.id !in known }
                        state.copy(
                            books = state.books + newBooks,
                            isLoadingMore = false,
                            canLoadMore = result.data.isFullPage() && newBooks.isNotEmpty(),
                        )
                    }
                }
                is AppResult.Error -> _state.update {
                    it.copy(isLoadingMore = false, loadMoreFailed = true)
                }
            }
        }
    }

    private fun SearchUiState.resetPaging() =
        copy(isLoadingMore = false, canLoadMore = false, loadMoreFailed = false)

    /** Página incompleta = era a última. */
    private fun List<Book>.isFullPage() = size >= OpenLibraryApi.PAGE_SIZE

    private companion object {
        const val DEBOUNCE_MS = 500L
    }
}
