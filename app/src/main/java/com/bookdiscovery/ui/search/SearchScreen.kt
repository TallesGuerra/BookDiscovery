package com.bookdiscovery.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.bookdiscovery.R
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.ui.components.BookFinderSearchBar
import com.bookdiscovery.ui.components.BookListItem
import com.bookdiscovery.ui.components.BookListItemSkeleton
import com.bookdiscovery.ui.components.ErrorStateView
import com.bookdiscovery.ui.theme.BookDiscoveryTheme
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.res.pluralStringResource

/** Ponto de entrada stateful: conecta o ViewModel à UI. */
@Composable
fun SearchRoot(
    onBookClick: (String) -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(state = state, onAction = viewModel::onAction, onBookClick = onBookClick)
}

/** UI stateless: fácil de testar e de pré-visualizar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    state: SearchUiState,
    onAction: (SearchAction) -> Unit,
    onBookClick: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.search_title),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            BookFinderSearchBar(
                query = state.query,
                onQueryChange = {
                    onAction(SearchAction.QueryChanged(it))
                },
                onSearch = {},
                onScanIsbnClick = {
                    // TODO: Integrar leitor de ISBN, se for preciso
                },
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    state.isLoading -> Column(modifier = Modifier.fillMaxSize()) {
                        repeat(3) { BookListItemSkeleton() }
                    }

                    state.errorRes != null -> ErrorStateView(
                        description = stringResource(state.errorRes),
                        onRetryClick = { onAction(SearchAction.Retry) },
                        actionLabel = stringResource(R.string.action_retry),
                    )

                    state.showEmptyResult -> Text(
                        text = stringResource(R.string.search_empty),
                        style = MaterialTheme.typography.bodyLarge,
                    )

                    state.books.isEmpty() -> Text(
                        text = stringResource(R.string.search_start),
                        style = MaterialTheme.typography.bodyLarge,
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.search_results_count,
                                    state.books.size,
                                    state.books.size,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(state.books, key = { it.id }) { book ->
                            BookListItem(
                                title = book.title,
                                author = book.authors.joinToString(", "),
                                coverUrl = book.coverUrl,
                                year = book.firstPublishYear,
                                onClick = { onBookClick(book.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    BookDiscoveryTheme {
        SearchScreen(
            state = SearchUiState(
                query = "tolkien",
                books = listOf(
                    Book("OL27448W", "The Lord of the Rings", listOf("J.R.R. Tolkien"), null, 1954),
                    Book("OL262758W", "The Hobbit", listOf("J.R.R. Tolkien"), null, 1937),
                ),
            ),
            onAction = {},
            onBookClick = {},
        )
    }
}
