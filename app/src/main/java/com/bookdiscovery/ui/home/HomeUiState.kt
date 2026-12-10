package com.bookdiscovery.ui.home

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.Book

data class HomeUiState(
    /** Nome do onboarding. null = saudação sem nome. */
    val userName: String? = null,
    val popular: List<Book> = emptyList(),
    val recommended: List<Book> = emptyList(),
    val genres: List<Genre> = DEFAULT_GENRES,
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
)

sealed interface HomeAction {
    data object Retry : HomeAction
}

/** label aparece no chip; query vai para a busca (assunto em inglês, como no OpenLibrary). */
data class Genre(val label: String, val query: String)

internal const val RECOMMENDED_QUERY = "subject:science_fiction"

/**
 * Assuntos escolhidos testando a API: os genéricos ("technology", "history") trazem
 * romances que só citam o tema. "-subject:fiction" tira a ficção dos gêneros de não ficção.
 */
internal val DEFAULT_GENRES = listOf(
    Genre("Romance", "subject:romance"),
    Genre("Ficção científica", "subject:science_fiction"),
    Genre("Fantasia", "subject:fantasy"),
    Genre("Literatura brasileira", "subject:\"brazilian literature\""),
    Genre("Tecnologia", "subject:\"information technology\""),
    Genre("Programação", "subject:\"computer programming\""),
    Genre("Negócios", "subject:business -subject:fiction"),
    Genre("Autoajuda", "subject:self-help"),
    Genre("História", "subject:\"world history\""),
    Genre("Biografias", "subject:biography -subject:fiction"),
    Genre("Suspense", "subject:thriller"),
    Genre("Terror", "subject:horror"),
    Genre("Distopia", "subject:dystopias"),
    Genre("Poesia", "subject:poetry"),
    Genre("Quadrinhos", "subject:\"graphic novels\""),
)
