package com.bookdiscovery.ui.details

import androidx.annotation.StringRes
import com.bookdiscovery.data.model.BookDetails

sealed interface BookDetailsUiState {
    data object Loading : BookDetailsUiState
    data class Success(val book: BookDetails) : BookDetailsUiState
    data class Error(@StringRes val messageRes: Int) : BookDetailsUiState
}
