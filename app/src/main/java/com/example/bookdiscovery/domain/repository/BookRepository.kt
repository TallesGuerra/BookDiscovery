package com.example.bookdiscovery.domain.repository

import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.domain.model.BookDetails

interface BookRepository {
    suspend fun searchBooks(query: String, page: Int): AppResult<List<Book>>
    suspend fun getBookDetails(id: String): AppResult<BookDetails>
}
