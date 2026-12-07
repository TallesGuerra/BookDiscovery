package com.bookdiscovery.data

import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.remote.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * @param useMockData quando true, devolve os dados fixos de [MockBooks] em vez de chamar a API.
 */
class BookRepository(
    private val api: OpenLibraryApi,
    private val useMockData: Boolean = false,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun searchBooks(query: String, page: Int = 1): AppResult<List<Book>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) return AppResult.Success(emptyList())
        if (useMockData) return MockBooks.search(trimmed)
        return safeCall { api.searchBooks(trimmed, page).docs.map { it.toDomain() } }
    }

    suspend fun getBookDetails(id: String): AppResult<BookDetails> {
        if (useMockData) return MockBooks.getDetails(id)
        return safeCall { api.getWork(id).toDomain() }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): AppResult<T> =
        withContext(ioDispatcher) {
            try {
                AppResult.Success(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                AppResult.Error(DataError.Network)
            } catch (e: HttpException) {
                AppResult.Error(
                    if (e.code() == 404) DataError.NotFound else DataError.Server(e.code())
                )
            } catch (e: Exception) {
                AppResult.Error(DataError.Unknown(e.message))
            }
        }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
