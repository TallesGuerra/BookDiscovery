package com.bookdiscovery.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.bookdiscovery.R
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookdiscovery.data.model.LibraryBook
import com.bookdiscovery.data.model.ReadingStatus
import com.bookdiscovery.ui.components.BookListItem
import com.bookdiscovery.ui.components.EmptyStateView
import com.bookdiscovery.ui.components.GenreChip
import com.bookdiscovery.ui.components.label
import com.bookdiscovery.ui.theme.BookDiscoveryTheme

@Composable
fun LibraryScreen(
    books: List<LibraryBook>,
    onBookClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onStatusChange: (String, ReadingStatus) -> Unit,
    onMarkAsRead: (LibraryBook) -> Unit,
    onProgressChange: (LibraryBook, Int) -> Unit,
) {
    var selectedStatus by remember { mutableStateOf(ReadingStatus.Reading) }
    var bookToUpdate by remember { mutableStateOf<LibraryBook?>(null) }
    val filteredBooks = books.filter { it.status == selectedStatus }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Minha biblioteca",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            // Em português o Android trata 0 como singular ("0 livro"), por isso o zero tem texto próprio.
            text = if (books.isEmpty()) stringResource(R.string.library_count_zero)
            else pluralStringResource(R.plurals.library_count, books.size, books.size),
            style = MaterialTheme.typography.bodyMedium,
        )

        Row(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReadingStatus.entries.forEach { status ->
                GenreChip(
                    label = status.label,
                    selected = status == selectedStatus,
                    onClick = { selectedStatus = status },
                )
            }
        }

        if (filteredBooks.isEmpty()) {
            EmptyStateView(
                title = "Nenhum livro aqui",
                description = "Os livros marcados como \"${selectedStatus.label}\" vão aparecer aqui.",
                actionLabel = "Buscar livros",
                onActionClick = onSearchClick,
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filteredBooks, key = { it.book.id }) { libraryBook ->
                    Column {
                        BookListItem(
                            title = libraryBook.book.title,
                            author = libraryBook.book.authors.joinToString(", "),
                            coverUrl = libraryBook.book.coverUrl,
                            // totalPages = 0 quando ainda não sabemos o número de páginas
                            pageCount = libraryBook.totalPages.takeIf { it > 0 },
                            readingProgress = if (libraryBook.totalPages > 0) {
                                libraryBook.currentPage.toFloat() / libraryBook.totalPages
                            } else null,
                            // "50 de 322 páginas" só depois de começar; em "Quero ler" fica o total.
                            currentPage = libraryBook.currentPage.takeIf {
                                libraryBook.status != ReadingStatus.WantToRead
                            },
                            onClick = { onBookClick(libraryBook.book.id) },
                        )

                        when (libraryBook.status) {
                            ReadingStatus.WantToRead -> TextButton(
                                onClick = { onStatusChange(libraryBook.book.id, ReadingStatus.Reading) },
                            ) { Text("Começar a ler") }

                            ReadingStatus.Reading -> Row {
                                TextButton(onClick = { bookToUpdate = libraryBook }) {
                                    Text("Atualizar página")
                                }
                                TextButton(onClick = { onMarkAsRead(libraryBook) }) {
                                    Text("Marcar como lido")
                                }
                            }

                            ReadingStatus.Read -> Unit
                        }
                    }
                }
            }
        }
    }

    bookToUpdate?.let { libraryBook ->
        UpdatePageDialog(
            currentPage = libraryBook.currentPage,
            onConfirm = { page ->
                onProgressChange(libraryBook, page)
                bookToUpdate = null
            },
            onDismiss = { bookToUpdate = null },
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun LibraryScreenPreview() {
    BookDiscoveryTheme {
        LibraryScreen(
            books = sampleLibraryBooks,
            onBookClick = {},
            onSearchClick = {},
            onStatusChange = { _, _ -> },
            onMarkAsRead = {},
            onProgressChange = { _, _ -> },
        )
    }
}