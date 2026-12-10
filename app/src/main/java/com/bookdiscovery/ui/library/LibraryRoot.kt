package com.bookdiscovery.ui.library

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

/** Ponto de entrada stateful: entrega os livros do banco para a LibraryScreen. */
@Composable
fun LibraryRoot(
    onBookClick: (String) -> Unit = {},
    onSearchClick: () -> Unit = {},
    viewModel: LibraryViewModel = koinViewModel(),
) {
    val books by viewModel.books.collectAsStateWithLifecycle()
    LibraryScreen(
        books = books,
        onBookClick = onBookClick,
        onSearchClick = onSearchClick,
        onStatusChange = viewModel::onStatusChange,
        onMarkAsRead = viewModel::onMarkAsRead,
        onProgressChange = viewModel::onProgressChange,
    )
}