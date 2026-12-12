package com.bookdiscovery.ui.home

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.ALL_GENRES
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.model.Genre
import com.bookdiscovery.data.model.combinedQuery

data class HomeUiState(
    /** Nome do onboarding. null = saudação sem nome. */
    val userName: String? = null,
    val popular: List<Book> = emptyList(),
    val recommended: List<Book> = emptyList(),
    /** Gêneros escolhidos no Perfil. Vazio = recomendação editorial padrão. */
    val favoriteGenres: List<Genre> = emptyList(),
    val genres: List<Genre> = ALL_GENRES,
    val isLoading: Boolean = false,
    /** Recarregando só os recomendados, depois de mudar os gêneros no Perfil. */
    val isLoadingRecommended: Boolean = false,
    @StringRes val errorRes: Int? = null,
) {
    /** Busca dos recomendados (e da lista aberta pelo "Explorar"). */
    val recommendedQuery: String
        get() = recommendedQueryFor(favoriteGenres)
}

sealed interface HomeAction {
    data object Retry : HomeAction
}

/** Sem preferências, recomenda ficção científica (a seleção editorial). */
internal const val RECOMMENDED_QUERY = "subject:science_fiction"

internal fun recommendedQueryFor(favorites: List<Genre>): String =
    if (favorites.isEmpty()) RECOMMENDED_QUERY else favorites.combinedQuery()
