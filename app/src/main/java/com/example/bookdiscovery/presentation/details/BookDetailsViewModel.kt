package com.example.bookdiscovery.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.domain.usecase.GetBookDetailsUseCase
import com.example.bookdiscovery.presentation.common.toMessageRes
import com.example.bookdiscovery.presentation.navigation.BookDetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val getBookDetails: GetBookDetailsUseCase,
) : ViewModel() {

    private val bookId: String = savedStateHandle.toRoute<BookDetailsRoute>().bookId

    private val _state = MutableStateFlow<BookDetailsUiState>(BookDetailsUiState.Loading)
    val state: StateFlow<BookDetailsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _state.value = BookDetailsUiState.Loading
            _state.value = when (val result = getBookDetails(bookId)) {
                is AppResult.Success -> BookDetailsUiState.Success(result.data)
                is AppResult.Error -> BookDetailsUiState.Error(result.error.toMessageRes())
            }
        }
    }
}
