package com.bookdiscovery.ui.booklist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bookdiscovery.data.AppResult
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.toMessageRes
import com.bookdiscovery.ui.navigation.BookListRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookListViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<BookListRoute>()

    private val _state = MutableStateFlow(BookListUiState(title = route.title))
    val state: StateFlow<BookListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onAction(action: BookListAction) {
        when (action) {
            BookListAction.Retry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorRes = null) }
            // Sem query = livros populares. Com query = tema (só livros com edição em português).
            val result = route.query
                ?.let { repository.searchBooks(it, onlyPortuguese = true) }
                ?: repository.getPopularBooks()

            _state.update {
                when (result) {
                    is AppResult.Success -> it.copy(books = result.data, isLoading = false)
                    is AppResult.Error -> it.copy(isLoading = false, errorRes = result.error.toMessageRes())
                }
            }
        }
    }
}
