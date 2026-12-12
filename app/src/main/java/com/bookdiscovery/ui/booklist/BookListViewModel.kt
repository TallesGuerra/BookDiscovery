package com.bookdiscovery.ui.booklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.AppResult
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.toMessageRes
import com.bookdiscovery.ui.navigation.BookListRoute
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** @param route título e tema da lista. O Koin lê da navegação (ver AppModules). */
class BookListViewModel(
    private val route: BookListRoute,
    private val repository: BookRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BookListUiState(title = route.title))
    val state: StateFlow<BookListUiState> = _state.asStateFlow()

    /** Última página carregada com sucesso. */
    private var currentPage = 0
    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun onAction(action: BookListAction) {
        when (action) {
            BookListAction.Retry -> loadFirstPage()
            // Depois de uma falha, só carrega de novo quando a pessoa tocar em "Tentar novamente".
            BookListAction.LoadMore -> if (!_state.value.loadMoreFailed) loadNextPage()
            BookListAction.RetryLoadMore -> loadNextPage()
        }
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        currentPage = 0
        loadJob = viewModelScope.launch {
            _state.update { BookListUiState(title = route.title) }
            when (val result = fetch(page = 1)) {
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

        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true, loadMoreFailed = false) }
            when (val result = fetch(page = currentPage + 1)) {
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

    /** Sem query = livros populares. Com query = tema (só livros com edição em português). */
    private suspend fun fetch(page: Int): AppResult<List<Book>> =
        route.query
            ?.let { repository.searchBooks(it, page = page, onlyPortuguese = true) }
            ?: repository.getPopularBooks(page)

    /** Página incompleta = era a última. */
    private fun List<Book>.isFullPage() = size >= OpenLibraryApi.PAGE_SIZE
}
