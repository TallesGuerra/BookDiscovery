package com.example.bookdiscovery.presentation.details

import androidx.annotation.StringRes
import com.example.bookdiscovery.domain.model.BookDetails

sealed interface BookDetailsUiState {
    data object Loading : BookDetailsUiState
    data class Success(val book: BookDetails) : BookDetailsUiState
    data class Error(@StringRes val messageRes: Int) : BookDetailsUiState
}
