package com.bookdiscovery.data.model

data class LibraryBook(
    val book: Book,
    val status: ReadingStatus,
    val currentPage: Int,
    val totalPages: Int,
)
