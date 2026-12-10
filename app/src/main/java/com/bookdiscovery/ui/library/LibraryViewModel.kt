package com.bookdiscovery.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.LibraryRepository
import com.bookdiscovery.data.model.LibraryBook
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LibraryViewModel(repository: LibraryRepository) : ViewModel() {

    /** Livros salvos no aparelho. Atualiza sozinho quando o banco muda. */
    val books: StateFlow<List<LibraryBook>> = repository.observeLibrary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
