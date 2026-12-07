package com.bookdiscovery.ui.library

import com.bookdiscovery.data.model.Book
import com.bookdiscovery.ui.components.ReadingStatus

data class LibraryBook(
    val book: Book,
    val status: ReadingStatus,
    val currentPage: Int,
    val totalPages: Int,
    )
