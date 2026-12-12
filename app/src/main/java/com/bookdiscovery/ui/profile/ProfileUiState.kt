package com.bookdiscovery.ui.profile

import com.bookdiscovery.data.ThemeMode

data class ProfileUiState(
    /** null = a pessoa não informou o nome. */
    val userName: String? = null,
    val totalSaved: Int = 0,
    val totalRead: Int = 0,
    val themeMode: ThemeMode = ThemeMode.System,
    /** ids dos gêneros marcados. Mudam os recomendados da Home. */
    val favoriteGenreIds: Set<String> = emptySet(),
    /** Diálogo de alterar nome aberto. */
    val isEditingName: Boolean = false,
    /** Texto do campo no diálogo. */
    val nameDraft: String = "",
)

sealed interface ProfileAction {
    data object EditName : ProfileAction
    data class NameDraftChanged(val name: String) : ProfileAction
    data object SaveName : ProfileAction
    data object DismissNameDialog : ProfileAction
    data class ThemeModeChanged(val mode: ThemeMode) : ProfileAction
    data class GenreToggled(val genreId: String) : ProfileAction
}
