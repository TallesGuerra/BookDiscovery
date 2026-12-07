package com.example.bookdiscovery.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bookdiscovery.R
import com.example.bookdiscovery.domain.model.BookDetails
import com.example.bookdiscovery.presentation.components.BookCoverImage
import com.example.bookdiscovery.presentation.components.ErrorStateView
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.aspectRatio
import com.example.bookdiscovery.presentation.theme.BookDiscoveryTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun BookDetailsRoot(
    onBack: () -> Unit,
    viewModel: BookDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BookDetailsScreen(state = state, onBack = onBack, onRetry = viewModel::retry)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    state: BookDetailsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                BookDetailsUiState.Loading -> CircularProgressIndicator()
                is BookDetailsUiState.Error -> ErrorStateView(
                    description = stringResource(state.messageRes),
                    onRetryClick = onRetry,
                )
                is BookDetailsUiState.Success -> BookDetailsContent(state.book)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookDetailsContent(book: BookDetails) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BookCoverImage(
            coverUrl = book.coverUrl,
            contentDescription = book.title,
            modifier = Modifier.height(280.dp).aspectRatio(2f / 3f),
        )
        Text(text = book.title, style = MaterialTheme.typography.headlineSmall)
        book.firstPublishDate?.let {
            Text(
                text = stringResource(R.string.details_first_published, it),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = book.description ?: stringResource(R.string.details_no_description),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.fillMaxWidth(),
        )
        if (book.subjects.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                book.subjects.forEach { subject ->
                    AssistChip(onClick = {}, label = { Text(subject) })
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookDetailsScreenPreview() {
    BookDiscoveryTheme {
        BookDetailsScreen(
            state = BookDetailsUiState.Success(
                BookDetails(
                    id = "OL262758W",
                    title = "The Hobbit",
                    description = "A great modern classic and the prelude to The Lord of the Rings.",
                    coverUrl = null,
                    subjects = listOf("Fantasy", "Dragons", "Adventure"),
                    firstPublishDate = "1937",
                )
            ),
            onBack = {},
            onRetry = {},
        )
    }
}
