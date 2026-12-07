package com.example.bookdiscovery.presentation.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bookdiscovery.presentation.components.BookListItem
import com.example.bookdiscovery.presentation.components.EmptyStateView
import com.example.bookdiscovery.presentation.components.GenreChip
import com.example.bookdiscovery.presentation.components.ReadingStatus
import com.example.bookdiscovery.presentation.theme.BookDiscoveryTheme

@Composable
fun LibraryScreen(books: List<LibraryBook>) {
    var selectedStatus by remember { mutableStateOf(ReadingStatus.Reading) }
    val filteredBooks = books.filter { it.status == selectedStatus }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Minha biblioteca",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "${books.size} livros",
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
                onActionClick = {},
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filteredBooks) { libraryBook ->
                    BookListItem(
                        title = libraryBook.book.title,
                        author = libraryBook.book.authors.joinToString(", "),
                        coverUrl = libraryBook.book.coverUrl,
                        pageCount = libraryBook.totalPages,
                        readingProgress = libraryBook.currentPage.toFloat() / libraryBook.totalPages,
                        onClick = {},
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LibraryScreenPreview() {
    BookDiscoveryTheme {
        LibraryScreen(books = sampleLibraryBooks)
    }
}