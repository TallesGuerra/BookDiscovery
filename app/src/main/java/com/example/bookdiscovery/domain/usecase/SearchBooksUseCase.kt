package com.example.bookdiscovery.domain.usecase

import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.domain.repository.BookRepository

class SearchBooksUseCase(private val repository: BookRepository) {

    suspend operator fun invoke(query: String, page: Int = 1): AppResult<List<Book>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) return AppResult.Success(emptyList())
        return repository.searchBooks(trimmed, page)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
