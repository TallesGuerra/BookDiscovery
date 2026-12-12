package com.bookdiscovery

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import androidx.room.Room
import com.bookdiscovery.data.BookRepository
import com.bookdiscovery.data.LibraryRepository
import com.bookdiscovery.data.NetworkMonitor
import com.bookdiscovery.data.SettingsRepository
import com.bookdiscovery.data.UserProfileRepository
import com.bookdiscovery.data.local.BookDatabase
import com.bookdiscovery.data.remote.OpenLibraryApi
import com.bookdiscovery.ui.booklist.BookListViewModel
import com.bookdiscovery.ui.details.BookDetailsViewModel
import com.bookdiscovery.ui.home.HomeViewModel
import com.bookdiscovery.ui.library.LibraryViewModel
import com.bookdiscovery.ui.navigation.BookListRoute
import com.bookdiscovery.ui.navigation.SearchRoute
import com.bookdiscovery.ui.onboarding.OnboardingViewModel
import com.bookdiscovery.ui.profile.ProfileViewModel
import com.bookdiscovery.ui.search.SearchViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * true: o app usa os dados fixos de MockBooks.
 * false: o app chama a API do OpenLibrary.
 */
private const val USE_MOCK_DATA = false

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

private val databaseModule = module {
    single {
        Room.databaseBuilder(androidContext(), BookDatabase::class.java, "bookdiscovery.db").build()
    }
    single { get<BookDatabase>().libraryDao() }
    single { LibraryRepository(dao = get()) }
}

private val appModule = module {
    single { BookRepository(api = get(), useMockData = USE_MOCK_DATA) }
    single { UserProfileRepository(context = androidContext()) }
    single { NetworkMonitor(context = androidContext()) }
    single { SettingsRepository(androidContext()) }
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::BookDetailsViewModel)
    viewModelOf(::LibraryViewModel)
    viewModelOf(::ProfileViewModel)
    // A rota é lida aqui, e não no ViewModel, para ele poder ser testado sem Android.
    viewModel {
        SearchViewModel(initialQuery = get<SavedStateHandle>().toRoute<SearchRoute>().query, repository = get())
    }
    viewModel {
        BookListViewModel(route = get<SavedStateHandle>().toRoute<BookListRoute>(), repository = get())
    }
}

val appModules = listOf(networkModule, databaseModule, appModule)
