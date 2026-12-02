package com.example.bookdiscovery.domain.usecase

import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.domain.model.BookDetails
import com.example.bookdiscovery.domain.repository.BookRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchBooksUseCaseTest {

    private class FakeBookRepository : BookRepository {
        var lastQuery: String? = null
        override suspend fun searchBooks(query: String, page: Int): AppResult<List<Book>> {
            lastQuery = query
            return AppResult.Success(listOf(Book("1", "Dune", listOf("Frank Herbert"), null, 1965)))
        }
        override suspend fun getBookDetails(id: String): AppResult<BookDetails> = error("unused")
    }

    private val repository = FakeBookRepository()
    private val useCase = SearchBooksUseCase(repository)

    @Test
    fun `short query returns empty without hitting repository`() = runTest {
        val result = useCase("a")
        assertEquals(AppResult.Success(emptyList<Book>()), result)
        assertEquals(null, repository.lastQuery)
    }

    @Test
    fun `query is trimmed before searching`() = runTest {
        useCase("  dune  ")
        assertEquals("dune", repository.lastQuery)
    }
}
