
package com.example.bookdiscovery.presentation.library
import com.example.bookdiscovery.presentation.components.ReadingStatus
import com.example.bookdiscovery.domain.model.Book

val sampleLibraryBooks = listOf(
    LibraryBook(
        book = Book(id = "1", title = "A Hora da Estrela", authors = listOf("Clarice Lispector"), coverUrl = null, firstPublishYear = 1977),
        status = ReadingStatus.Reading,
        currentPage = 66,
        totalPages = 88,
    ),
    LibraryBook(
        book = Book(id = "2", title = "Duna", authors = listOf("Frank Herbert"), coverUrl = null, firstPublishYear = 1965),
        status = ReadingStatus.WantToRead,
        currentPage = 277,
        totalPages = 600,
    ),
    LibraryBook(
        book = Book(id = "3", title = "Dom Casmurro", authors = listOf("Machado de Assis"), coverUrl = null, firstPublishYear = 1899),
        status = ReadingStatus.WantToRead,
        currentPage = 0,
        totalPages = 256,
    ),
)
