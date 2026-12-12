package com.bookdiscovery.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.LibraryRepository
import com.bookdiscovery.data.SettingsRepository
import com.bookdiscovery.data.UserProfileRepository
import com.bookdiscovery.data.model.ReadingStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userProfile: UserProfileRepository,
    private val settings: SettingsRepository,
    library: LibraryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        // Nome, biblioteca, tema e gêneros ficam salvos no aparelho; a tela acompanha qualquer mudança.
        combine(
            userProfile.userName,
            library.observeLibrary(),
            settings.themeMode,
            settings.favoriteGenres,
        ) { name, books, theme, genres ->
            _state.update {
                it.copy(
                    userName = name,
                    totalSaved = books.size,
                    totalRead = books.count { book -> book.status == ReadingStatus.Read },
                    themeMode = theme,
                    favoriteGenreIds = genres.mapTo(HashSet()) { genre -> genre.id },
                )
            }
        }
            .launchIn(viewModelScope)
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.EditName -> _state.update {
                it.copy(isEditingName = true, nameDraft = it.userName.orEmpty())
            }
            is ProfileAction.NameDraftChanged -> _state.update { it.copy(nameDraft = action.name) }
            ProfileAction.SaveName -> {
                val name = _state.value.nameDraft
                _state.update { it.copy(isEditingName = false) }
                // Nome em branco apaga o nome salvo (a Home volta para a saudação sem nome).
                viewModelScope.launch { userProfile.setUserName(name) }
            }
            ProfileAction.DismissNameDialog -> _state.update { it.copy(isEditingName = false) }
            is ProfileAction.ThemeModeChanged -> viewModelScope.launch { settings.setThemeMode(action.mode) }
            is ProfileAction.GenreToggled -> viewModelScope.launch { settings.toggleFavoriteGenre(action.genreId) }
        }
    }
}
