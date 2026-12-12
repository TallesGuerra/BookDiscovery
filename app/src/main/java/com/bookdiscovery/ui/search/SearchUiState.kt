package com.bookdiscovery.ui.search

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.Book

data class SearchUiState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    /** Carregando a próxima página (rodapé da lista). */
    val isLoadingMore: Boolean = false,
    /** false depois de uma página incompleta: não há mais resultados. */
    val canLoadMore: Boolean = false,
    /** A próxima página falhou: o rodapé mostra "Tentar novamente". */
    val loadMoreFailed: Boolean = false,
) {
    val showEmptyResult: Boolean
        get() = !isLoading && errorRes == null && books.isEmpty() && query.isNotBlank()
}

sealed interface SearchAction {
    data class QueryChanged(val query: String) : SearchAction
    data object Retry : SearchAction
    /** A lista chegou perto do fim. */
    data object LoadMore : SearchAction
    data object RetryLoadMore : SearchAction
}
