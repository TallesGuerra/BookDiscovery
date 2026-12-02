package com.example.bookdiscovery.core

/** Erros de domínio, independentes de framework (Retrofit/OkHttp). */
sealed interface DataError {
    data object Network : DataError
    data object NotFound : DataError
    data class Server(val code: Int) : DataError
    data class Unknown(val message: String?) : DataError
}

/** Resultado tipado trafegado entre as camadas. */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: DataError) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Error -> this
}
