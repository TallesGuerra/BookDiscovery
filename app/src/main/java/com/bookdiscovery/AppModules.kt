package com.bookdiscovery

import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.ui.details.BookDetailsViewModel
import com.bookdiscovery.ui.home.HomeViewModel
import com.bookdiscovery.ui.search.SearchViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * true: o app usa os dados fixos de MockBooks.
 * false: o app chama a API do OpenLibrary.
 */
private const val USE_MOCK_DATA = true

private val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
    single {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                    else HttpLoggingInterceptor.Level.NONE
                }
            )
            .build()
    }
    single<OpenLibraryApi> {
        Retrofit.Builder()
            .baseUrl(OpenLibraryApi.BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OpenLibraryApi::class.java)
    }
}

private val appModule = module {
    single { BookRepository(api = get(), useMockData = USE_MOCK_DATA) }
    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::BookDetailsViewModel)
}

val appModules = listOf(networkModule, appModule)
