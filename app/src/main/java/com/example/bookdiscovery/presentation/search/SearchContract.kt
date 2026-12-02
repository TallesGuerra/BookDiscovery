package com.example.bookdiscovery.presentation.search

import androidx.annotation.StringRes
import com.example.bookdiscovery.domain.model.Book

data class SearchUiState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
) {
    val showEmptyResult: Boolean
        get() = !isLoading && errorRes == null && books.isEmpty() && query.isNotBlank()
}

sealed interface SearchAction {
    data class QueryChanged(val query: String) : SearchAction
    data object Retry : SearchAction
}
