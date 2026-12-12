package com.bookdiscovery.data

import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.remote.dto.AuthorDto
import com.bookdiscovery.data.remote.dto.BookDocDto
import com.bookdiscovery.data.remote.dto.EditionDocDto
import com.bookdiscovery.data.remote.dto.EditionsDto
import com.bookdiscovery.data.remote.dto.KeyDto
import com.bookdiscovery.data.remote.dto.SearchResponseDto
import com.bookdiscovery.data.remote.dto.WorkAuthorDto
import com.bookdiscovery.data.remote.dto.WorkDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

class BookRepositoryTest {

    private class FakeOpenLibraryApi : OpenLibraryApi {
        var lastQuery: String? = null
        var lastSort: String? = null

        /** Autores cadastrados; um código fora da lista simula falha de rede. */
        var authors = mapOf("OL1A" to "James Clear", "OL2A" to "Outro Autor")

        override suspend fun searchBooks(
            query: String,
            page: Int,
            limit: Int,
            sort: String?,
            lang: String,
            fields: String,
        ): SearchResponseDto {
            lastQuery = query
            lastSort = sort
            return SearchResponseDto(
                docs = listOf(
                    // Tem edição em português: deve aparecer o título e a capa traduzidos.
                    BookDocDto(
                        key = "/works/OL1W",
                        title = "Atomic Habits",
                        coverId = 1,
                        pageCount = 322,
                        editions = EditionsDto(
                            listOf(EditionDocDto(title = "Hábitos Atômicos", language = listOf("por"), coverId = 2)),
                        ),
                    ),
                    // Só tem edição em inglês: mantém o título original.
                    BookDocDto(
                        key = "/works/OL2W",
                        title = "The Pragmatic Programmer",
                        editions = EditionsDto(listOf(EditionDocDto(title = "Pragmatic", language = listOf("eng")))),
                    ),
                ),
            )
        }

        override suspend fun getWork(id: String) = WorkDto(
            key = "/works/$id",
            title = "Atomic Habits",
            authors = listOf("OL1A", "OL404A", "OL2A").map { WorkAuthorDto(KeyDto("/authors/$it")) },
        )

        override suspend fun getAuthor(id: String): AuthorDto =
            AuthorDto(name = authors[id] ?: throw IOException("sem rede"))
    }

    private val api = FakeOpenLibraryApi()
    private val repository = BookRepository(api, ioDispatcher = Dispatchers.Unconfined)
    private val mockRepository = BookRepository(api, useMockData = true, ioDispatcher = Dispatchers.Unconfined)

    @Test
    fun `short query returns empty without calling the api`() = runTest {
        val result = repository.searchBooks("a")
        assertEquals(AppResult.Success(emptyList<Any>()), result)
        assertNull(api.lastQuery)
    }

    @Test
    fun `query is trimmed before searching`() = runTest {
        repository.searchBooks("  habits  ")
        assertEquals("habits", api.lastQuery)
    }

    @Test
    fun `search maps work key to book id`() = runTest {
        val result = repository.searchBooks("habits") as AppResult.Success
        assertEquals("OL1W", result.data.first().id)
    }

    @Test
    fun `portuguese edition title and cover are used when they exist`() = runTest {
        val books = (repository.searchBooks("habits") as AppResult.Success).data

        assertEquals(listOf("Hábitos Atômicos", "The Pragmatic Programmer"), books.map { it.title })
        assertEquals("${OpenLibraryApi.COVERS_URL}2-M.jpg", books.first().coverUrl)
    }

    @Test
    fun `typed search is not filtered by language`() = runTest {
        repository.searchBooks("tolkien")
        assertEquals("tolkien", api.lastQuery)
    }

    @Test
    fun `theme lists only bring books with a portuguese edition`() = runTest {
        repository.searchBooks("subject:fantasy", onlyPortuguese = true)
        assertEquals("subject:fantasy language:por", api.lastQuery)
    }

    @Test
    fun `popular books are the most read in portuguese`() = runTest {
        repository.getPopularBooks()
        assertEquals(OpenLibraryApi.PORTUGUESE_FILTER, api.lastQuery)
        assertEquals("readinglog", api.lastSort)
    }

    @Test
    fun `details bring the portuguese title and author names, skipping the ones that fail`() = runTest {
        val details = (repository.getBookDetails("OL1W") as AppResult.Success).data

        assertEquals("Hábitos Atômicos", details.title)
        assertEquals(listOf("James Clear", "Outro Autor"), details.authors)
    }

    @Test
    fun `details bring the page count from the search`() = runTest {
        val details = (repository.getBookDetails("OL1W") as AppResult.Success).data

        assertEquals(322, details.pageCount)
    }

    @Test
    fun `mock details also have a page count`() = runTest {
        val details = (mockRepository.getBookDetails("mock-8") as AppResult.Success).data

        assertEquals(680, details.pageCount)
    }

    @Test
    fun `mock mode searches local data without calling the api`() = runTest {
        val result = mockRepository.searchBooks("science fiction") as AppResult.Success

        assertEquals(listOf("1984", "Duna", "Fundação"), result.data.map { it.title })
        assertNull(api.lastQuery)
    }

    @Test
    fun `mock mode understands subject queries from the genre chips`() = runTest {
        val fantasy = mockRepository.searchBooks("subject:fantasy", onlyPortuguese = true) as AppResult.Success
        val brazilian = mockRepository.searchBooks("subject:\"brazilian literature\"") as AppResult.Success

        assertEquals(listOf("O Pequeno Príncipe"), fantasy.data.map { it.title })
        assertEquals(4, brazilian.data.size)
    }

    @Test
    fun `mock mode returns not found for unknown id`() = runTest {
        val result = mockRepository.getBookDetails("unknown")

        assertEquals(AppResult.Error(DataError.NotFound), result)
    }
}
