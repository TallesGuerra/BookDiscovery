package com.example.bookdiscovery.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.bookdiscovery.domain.model.Book
import com.example.bookdiscovery.presentation.components.BookListItem
import com.example.bookdiscovery.presentation.components.ErrorStateView
import com.example.bookdiscovery.presentation.components.BookListItemSkeleton
import com.example.bookdiscovery.presentation.theme.BookDiscoveryTheme
import org.koin.androidx.compose.koinViewModel
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton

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
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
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
            OutlinedTextField(
                value = state.query,
                onValueChange = { onAction(SearchAction.QueryChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onAction(SearchAction.QueryChanged("")) }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = stringResource(R.string.search_clear)
                            )
                        }
                    }
                },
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
