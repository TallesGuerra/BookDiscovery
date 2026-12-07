package com.example.bookdiscovery.presentation.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bookdiscovery.presentation.theme.BookDiscoveryTheme

@Composable
fun LibraryScreen(books: List<LibraryBook>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Minha biblioteca",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = "${books.size} livros",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LibraryScreenPreview() {
    BookDiscoveryTheme {
        LibraryScreen(books = sampleLibraryBooks)
    }
}

