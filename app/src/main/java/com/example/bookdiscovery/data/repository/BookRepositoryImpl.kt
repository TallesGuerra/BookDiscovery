package com.example.bookdiscovery.data.repository

import com.example.bookdiscovery.core.AppResult
import com.example.bookdiscovery.core.DataError
import com.example.bookdiscovery.data.mapper.toDomain
import com.example.bookdiscovery.data.remote.OpenLibraryApi
import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.domain.model.BookDetails
import com.example.bookdiscovery.domain.repository.BookRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class BookRepositoryImpl(
    private val api: OpenLibraryApi,
    private val ioDispatcher: CoroutineDispatcher,
) : BookRepository {

    override suspend fun searchBooks(query: String, page: Int): AppResult<List<Book>> =
        safeCall { api.searchBooks(query, page).docs.map { it.toDomain() } }

    override suspend fun getBookDetails(id: String): AppResult<BookDetails> =
        safeCall { api.getWork(id).toDomain() }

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
}
