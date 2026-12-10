package com.bookdiscovery.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdiscovery.data.LibraryRepository
import com.bookdiscovery.data.model.LibraryBook
import com.bookdiscovery.data.model.ReadingStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: LibraryRepository) : ViewModel() {

    /** Livros salvos no aparelho. Atualiza sozinho quando o banco muda. */
    val books: StateFlow<List<LibraryBook>> = repository.observeLibrary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onStatusChange(bookId: String, status: ReadingStatus) {
        viewModelScope.launch { repository.updateStatus(bookId, status) }
    }

    fun onProgressChange(bookId: String, page: Int) {
        viewModelScope.launch { repository.updateProgress(bookId, page) }
    }
}
