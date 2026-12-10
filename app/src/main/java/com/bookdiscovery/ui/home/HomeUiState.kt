package com.bookdiscovery.ui.home

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.Book

data class HomeUiState(
    val popular: List<Book> = emptyList(),
    val recommended: List<Book> = emptyList(),
    val genres: List<String> = DEFAULT_GENRES,
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
)

sealed interface HomeAction {
    data object Retry : HomeAction
}

// Buscas fixas até existir um endpoint de populares/recomendados.
internal const val POPULAR_QUERY = "classic literature"
internal const val RECOMMENDED_QUERY = "science fiction"

internal val DEFAULT_GENRES = listOf(
    "Romance",
    "Ficção científica",
    "Fantasia",
    "Literatura brasileira",
    "Distopia",
)