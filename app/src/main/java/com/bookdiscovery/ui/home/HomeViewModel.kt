package com.bookdiscovery.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.AppResult
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.UserProfileRepository
import com.bookdiscovery.data.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: BookRepository,
    userProfile: UserProfileRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
        // Acompanha o nome: se a pessoa mudar no Perfil, a saudação atualiza sozinha.
        userProfile.userName
            .onEach { name -> _state.update { it.copy(userName = name) } }
            .launchIn(viewModelScope)
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Retry -> load()
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorRes = null) }

            val popularDeferred = async { repository.getPopularBooks() }
            val recommendedDeferred = async { repository.searchBooks(RECOMMENDED_QUERY, onlyPortuguese = true) }
            val popular = popularDeferred.await()
            val recommended = recommendedDeferred.await()

            val popularBooks = (popular as? AppResult.Success)?.data.orEmpty().take(MAX_BOOKS)
            val recommendedBooks = (recommended as? AppResult.Success)?.data.orEmpty().take(MAX_BOOKS)

            // Só mostra erro se nada carregou.
            val error = (popular as? AppResult.Error) ?: (recommended as? AppResult.Error)
            val showError = error != null && popularBooks.isEmpty() && recommendedBooks.isEmpty()

            _state.update {
                it.copy(
                    popular = popularBooks,
                    recommended = recommendedBooks,
                    isLoading = false,
                    errorRes = if (showError) error?.error?.toMessageRes() else null,
                )
            }
        }
    }

    private companion object {
        const val MAX_BOOKS = 10
    }
}