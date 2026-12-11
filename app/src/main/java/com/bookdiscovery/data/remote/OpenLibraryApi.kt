package com.bookdiscovery.data.remote

import com.bookdiscovery.data.remote.dto.AuthorDto
import com.bookdiscovery.data.remote.dto.SearchResponseDto
import com.bookdiscovery.data.remote.dto.WorkDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    /**
     * lang=pt faz a API devolver, junto de cada obra, a edição em português (quando existe),
     * com título e capa traduzidos. Ex.: "Atomic Habits" -> "Hábitos Atômicos".
     *
     * @param sort null = relevância; "readinglog" = mais adicionados às listas de leitura.
     */
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = PAGE_SIZE,
        @Query("sort") sort: String? = null,
        @Query("lang") lang: String = "pt",
        @Query("fields") fields: String = SEARCH_FIELDS,
    ): SearchResponseDto

    @GET("works/{id}.json")
    suspend fun getWork(@Path("id") id: String): WorkDto

    /** A obra só traz o código do autor ("OL93286A"); o nome vem daqui. */
    @GET("authors/{id}.json")
    suspend fun getAuthor(@Path("id") id: String): AuthorDto

    companion object {
        const val BASE_URL = "https://openlibrary.org/"
        const val COVERS_URL = "https://covers.openlibrary.org/b/id/"
        const val PAGE_SIZE = 20

        /** Filtro da busca: só obras com edição em português. */
        const val PORTUGUESE_FILTER = "language:por"

        private const val SEARCH_FIELDS =
            "key,title,author_name,cover_i,first_publish_year,number_of_pages_median," +
                "editions,editions.title,editions.language,editions.cover_i"
    }
}
