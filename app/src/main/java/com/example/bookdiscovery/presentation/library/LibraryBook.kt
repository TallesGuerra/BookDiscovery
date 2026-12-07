package com.example.bookdiscovery.presentation.library

import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.presentation.components.ReadingStatus

data class LibraryBook(
    val book: Book,
    val status: ReadingStatus,
    val currentPage: Int,
    val totalPages: Int,
    )
