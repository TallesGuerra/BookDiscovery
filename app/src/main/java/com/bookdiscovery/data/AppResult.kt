package com.bookdiscovery.data

import androidx.annotation.StringRes
import com.bookdiscovery.R

sealed interface DataError {
    data object Network : DataError
    data object NotFound : DataError
    data class Server(val code: Int) : DataError
    data class Unknown(val message: String?) : DataError
}

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: DataError) : AppResult<Nothing>
}

@StringRes
fun DataError.toMessageRes(): Int = when (this) {
    DataError.Network -> R.string.error_network
    DataError.NotFound -> R.string.error_not_found
    is DataError.Server -> R.string.error_server
    is DataError.Unknown -> R.string.error_unknown
}
