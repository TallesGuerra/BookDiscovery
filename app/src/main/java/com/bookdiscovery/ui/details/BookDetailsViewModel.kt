package com.bookdiscovery.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bookdiscovery.data.AppResult
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.LibraryRepository
import com.bookdiscovery.data.toMessageRes
import com.bookdiscovery.ui.navigation.BookDetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BookRepository,
    private val libraryRepository: LibraryRepository,
) : ViewModel() {

    private val bookId: String = savedStateHandle.toRoute<BookDetailsRoute>().bookId

    private val _state = MutableStateFlow<BookDetailsUiState>(BookDetailsUiState.Loading)
    val state: StateFlow<BookDetailsUiState> = _state.asStateFlow()

    val isSaved = libraryRepository.observeIsSaved(bookId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    init {
        load()
    }

    fun retry() = load()

    fun toggleLibrary() {
        val book = (_state.value as? BookDetailsUiState.Success)?.book ?: return

        viewModelScope.launch {
            if (isSaved.value) {
                libraryRepository.remove(book.id)
            } else {
                libraryRepository.add(book)
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = BookDetailsUiState.Loading
            _state.value = when (val result = repository.getBookDetails(bookId)) {
                is AppResult.Success -> BookDetailsUiState.Success(result.data)
                is AppResult.Error -> BookDetailsUiState.Error(result.error.toMessageRes())
            }
        }
    }
}
