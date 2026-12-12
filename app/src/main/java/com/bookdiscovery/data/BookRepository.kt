package com.bookdiscovery.data

import com.bookdiscovery.data.model.Book
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.data.remote.dto.BookDocDto
import com.bookdiscovery.data.remote.portugueseEdition
import com.bookdiscovery.data.remote.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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

    /**
     * Aceita texto livre ("tolkien") ou busca por assunto ("subject:fantasy").
     * Assuntos funcionam melhor em inglês, porque é como o OpenLibrary os cadastra.
     *
     * Sempre que existir, o título e a capa vêm da edição em português.
     * @param onlyPortuguese true = só livros que têm edição em português (listas por tema).
     */
    suspend fun searchBooks(
        query: String,
        page: Int = 1,
        onlyPortuguese: Boolean = false,
    ): AppResult<List<Book>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) return AppResult.Success(emptyList())
        if (useMockData) return MockBooks.search(trimmed)
        val q = if (onlyPortuguese) "$trimmed ${OpenLibraryApi.PORTUGUESE_FILTER}" else trimmed
        return safeCall { api.searchBooks(q, page).docs.map { it.toDomain() } }
    }

    /** Livros com edição em português mais adicionados às listas de leitura. */
    suspend fun getPopularBooks(page: Int = 1): AppResult<List<Book>> {
        if (useMockData) return MockBooks.popular()
        return safeCall {
            api.searchBooks(OpenLibraryApi.PORTUGUESE_FILTER, page, sort = SORT_MOST_READ)
                .docs.map { it.toDomain() }
        }
    }

    suspend fun getBookDetails(id: String): AppResult<BookDetails> {
        if (useMockData) return MockBooks.getDetails(id)
        return safeCall {
            coroutineScope {
                val searchDoc = async { getSearchDoc(id) }
                val work = api.getWork(id)
                val authors = getAuthorNames(work.authorIds)
                val doc = searchDoc.await()
                work.toDomain(
                    authors = authors,
                    portugueseEdition = doc?.portugueseEdition(),
                    pageCount = doc?.pageCount,
                )
            }
        }
    }

    /**
     * A obra buscada pela busca: traz o título e a capa em português e o número de páginas,
     * que o endpoint da obra não tem. Se falhar, os Detalhes abrem só com os dados da obra.
     */
    private suspend fun getSearchDoc(workId: String): BookDocDto? = optional {
        api.searchBooks("key:/works/$workId", limit = 1).docs.firstOrNull()
    }

    /** Busca os nomes em paralelo. Se um autor falhar, os Detalhes abrem sem ele. */
    private suspend fun getAuthorNames(ids: List<String>): List<String> = coroutineScope {
        ids.take(MAX_AUTHORS)
            .map { id -> async { optional { api.getAuthor(id).name } } }
            .awaitAll()
            .filterNotNull()
    }

    /** Para dados extras: em caso de erro devolve null em vez de derrubar a tela. */
    private suspend fun <T> optional(block: suspend () -> T?): T? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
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
        private const val MAX_AUTHORS = 3
        private const val SORT_MOST_READ = "readinglog"
    }
}
