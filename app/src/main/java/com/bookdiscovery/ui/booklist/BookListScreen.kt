package com.bookdiscovery.ui.booklist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdiscovery.R
import com.bookdiscovery.data.MockBooks
import com.bookdiscovery.ui.components.BookListItem
import com.bookdiscovery.ui.components.BookListItemSkeleton
import com.bookdiscovery.ui.components.EmptyStateView
import com.bookdiscovery.ui.components.ErrorStateView
import com.bookdiscovery.ui.theme.BookFinderTheme
import org.koin.androidx.compose.koinViewModel

/** Ponto de entrada stateful: conecta o ViewModel à UI. */
@Composable
fun BookListRoot(
    onBookClick: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: BookListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BookListScreen(
        state = state,
        onAction = viewModel::onAction,
        onBookClick = onBookClick,
        onBack = onBack,
    )
}

/** Lista de livros de um tema: populares, recomendados ou um gênero. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    state: BookListUiState,
    onAction: (BookListAction) -> Unit,
    onBookClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val errorRes = state.errorRes
        when {
            state.isLoading -> Column(Modifier.padding(innerPadding)) {
                repeat(6) { BookListItemSkeleton() }
            }

            errorRes != null -> CenteredBox(innerPadding) {
                ErrorStateView(
                    onRetryClick = { onAction(BookListAction.Retry) },
                    description = stringResource(errorRes),
                )
            }

            state.isEmpty -> CenteredBox(innerPadding) {
                EmptyStateView(
                    onActionClick = onBack,
                    title = stringResource(R.string.book_list_empty_title),
                    description = stringResource(R.string.book_list_empty_description),
                    actionLabel = stringResource(R.string.action_back),
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                ),
            ) {
                items(state.books, key = { it.id }) { book ->
                    BookListItem(
                        title = book.title,
                        author = book.authors.joinToString(", ").ifBlank { null },
                        coverUrl = book.coverUrl,
                        year = book.firstPublishYear,
                        onClick = { onBookClick(book.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CenteredBox(innerPadding: PaddingValues, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@PreviewLightDark
@Composable
private fun BookListScreenPreview() {
    BookFinderTheme {
        BookListScreen(
            state = BookListUiState(title = "Fantasia", books = MockBooks.books, isLoading = false),
            onAction = {},
            onBookClick = {},
            onBack = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun BookListScreenLoadingPreview() {
    BookFinderTheme {
        BookListScreen(
            state = BookListUiState(title = "Fantasia"),
            onAction = {},
            onBookClick = {},
            onBack = {},
        )
    }
}
