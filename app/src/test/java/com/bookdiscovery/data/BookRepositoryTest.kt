package com.bookdiscovery.data

import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.remote.dto.BookDocDto
import com.bookdiscovery.data.remote.dto.SearchResponseDto
import com.bookdiscovery.data.remote.dto.WorkDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookRepositoryTest {

    private class FakeOpenLibraryApi : OpenLibraryApi {
        var lastQuery: String? = null

        override suspend fun searchBooks(
            query: String,
            page: Int,
            limit: Int,
            fields: String,
        ): SearchResponseDto {
            lastQuery = query
            return SearchResponseDto(
                docs = listOf(
                    BookDocDto(key = "/works/OL1W", title = "Dune", authorNames = listOf("Frank Herbert")),
                ),
            )
        }

        override suspend fun getWork(id: String): WorkDto = error("unused")
    }

    private val api = FakeOpenLibraryApi()
    private val repository = BookRepository(api, ioDispatcher = Dispatchers.Unconfined)

    @Test
    fun `short query returns empty without calling the api`() = runTest {
        val result = repository.searchBooks("a")
        assertEquals(AppResult.Success(emptyList<Any>()), result)
        assertNull(api.lastQuery)
    }

    @Test
    fun `query is trimmed before searching`() = runTest {
        repository.searchBooks("  dune  ")
        assertEquals("dune", api.lastQuery)
    }

    @Test
    fun `search maps work key to book id`() = runTest {
        val result = repository.searchBooks("dune") as AppResult.Success
        assertEquals("OL1W", result.data.first().id)
    }

    @Test
    fun `mock mode searches local data without calling the api`() = runTest {
        val mockRepository = BookRepository(api, useMockData = true, ioDispatcher = Dispatchers.Unconfined)

        val result = mockRepository.searchBooks("science fiction") as AppResult.Success

        assertEquals(listOf("1984", "Duna", "Fundação"), result.data.map { it.title })
        assertNull(api.lastQuery)
    }

    @Test
    fun `mock mode returns not found for unknown id`() = runTest {
        val mockRepository = BookRepository(api, useMockData = true, ioDispatcher = Dispatchers.Unconfined)

        val result = mockRepository.getBookDetails("unknown")

        assertEquals(AppResult.Error(DataError.NotFound), result)
    }
}
