package com.example.bookdiscovery.presentation.library
import com.example.bookdiscovery.domain.model.Book

data class LibraryBook(
    val book: Book,
    val status: ReadingStatus,
    val currentPage: Int,
    val totalPages: Int,
    )
