package com.example.bookdiscovery.data.remote

import com.example.bookdiscovery.data.remote.dto.SearchResponseDto
import com.example.bookdiscovery.data.remote.dto.WorkDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int = PAGE_SIZE,
        @Query("fields") fields: String = "key,title,author_name,cover_i,first_publish_year",
    ): SearchResponseDto

    @GET("works/{id}.json")
    suspend fun getWork(@Path("id") id: String): WorkDto

    companion object {
        const val BASE_URL = "https://openlibrary.org/"
        const val COVERS_URL = "https://covers.openlibrary.org/b/id/"
        const val PAGE_SIZE = 20
    }
}
