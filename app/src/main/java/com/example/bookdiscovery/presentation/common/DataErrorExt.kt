package com.example.bookdiscovery.presentation.common

import androidx.annotation.StringRes
import com.example.bookdiscovery.R
import com.example.bookdiscovery.core.DataError

@StringRes
fun DataError.toMessageRes(): Int = when (this) {
    DataError.Network -> R.string.error_network
    DataError.NotFound -> R.string.error_not_found
    is DataError.Server -> R.string.error_server
    is DataError.Unknown -> R.string.error_unknown
}
