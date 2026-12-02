package com.example.bookdiscovery.domain.usecase

import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.domain.model.BookDetails
import com.example.bookdiscovery.domain.repository.BookRepository

class GetBookDetailsUseCase(private val repository: BookRepository) {
    suspend operator fun invoke(id: String): AppResult<BookDetails> = repository.getBookDetails(id)
}
