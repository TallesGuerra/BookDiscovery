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

    /** Marca como lido e, se souber o total de páginas, completa o progresso (100%). */
    fun onMarkAsRead(libraryBook: LibraryBook) {
        viewModelScope.launch {
            repository.updateStatus(libraryBook.book.id, ReadingStatus.Read)
            if (libraryBook.totalPages > 0) {
                repository.updateProgress(libraryBook.book.id, libraryBook.totalPages)
            }
        }
    }

    /** Salva a página atual, sempre entre 0 e o total de páginas. */
    fun onProgressChange(libraryBook: LibraryBook, page: Int) {
        val safePage = if (libraryBook.totalPages > 0) {
            page.coerceIn(0, libraryBook.totalPages)
        } else {
            page.coerceAtLeast(0)
        }
        viewModelScope.launch { repository.updateProgress(libraryBook.book.id, safePage) }
    }
}