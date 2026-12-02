package com.example.bookdiscovery.di

import com.example.bookdiscovery.BuildConfig
import com.example.bookdiscovery.data.remote.OpenLibraryApi
import com.example.bookdiscovery.data.repository.BookRepositoryImpl
import com.example.bookdiscovery.domain.repository.BookRepository
import com.example.bookdiscovery.domain.usecase.GetBookDetailsUseCase
import com.example.bookdiscovery.domain.usecase.SearchBooksUseCase
import com.example.bookdiscovery.presentation.details.BookDetailsViewModel
import com.example.bookdiscovery.presentation.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

val networkModule = module {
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

val dataModule = module {
    single<BookRepository> { BookRepositoryImpl(api = get(), ioDispatcher = Dispatchers.IO) }
}

val domainModule = module {
    factoryOf(::SearchBooksUseCase)
    factoryOf(::GetBookDetailsUseCase)
}

val presentationModule = module {
    viewModelOf(::SearchViewModel)
    viewModelOf(::BookDetailsViewModel)
}

val appModules = listOf(networkModule, dataModule, domainModule, presentationModule)
