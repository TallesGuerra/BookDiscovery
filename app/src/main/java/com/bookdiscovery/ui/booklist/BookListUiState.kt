package com.bookdiscovery.ui.booklist

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.Book

data class BookListUiState(
    val title: String = "",
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
) {
    val isEmpty: Boolean
        get() = !isLoading && errorRes == null && books.isEmpty()
}

sealed interface BookListAction {
    data object Retry : BookListAction
}
