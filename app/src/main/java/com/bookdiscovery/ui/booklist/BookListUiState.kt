package com.bookdiscovery.ui.booklist

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.Book

data class BookListUiState(
    val title: String = "",
    val books: List<Book> = emptyList(),
    /** Primeira página: mostra o skeleton no lugar da lista. */
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
    /** Páginas seguintes: mostra um indicador no fim da lista. */
    val isLoadingMore: Boolean = false,
    /** false quando a última página veio incompleta: não há mais livros. */
    val canLoadMore: Boolean = true,
    /** A página seguinte falhou: o fim da lista mostra "Tentar novamente". */
    val loadMoreFailed: Boolean = false,
) {
    val isEmpty: Boolean
        get() = !isLoading && errorRes == null && books.isEmpty()
}

sealed interface BookListAction {
    /** Tenta de novo a primeira página. */
    data object Retry : BookListAction

    /** A pessoa chegou perto do fim da lista. */
    data object LoadMore : BookListAction

    /** Tenta de novo a página que falhou. */
    data object RetryLoadMore : BookListAction
}
