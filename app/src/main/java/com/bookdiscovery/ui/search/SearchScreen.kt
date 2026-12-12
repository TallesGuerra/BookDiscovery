package com.bookdiscovery.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdiscovery.R
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.ui.components.BookCoverImage
import com.bookdiscovery.ui.components.BookFinderSearchBar
import com.bookdiscovery.ui.components.BookListItemSkeleton
import com.bookdiscovery.ui.components.EmptyStateView
import com.bookdiscovery.ui.components.ErrorStateView
import com.bookdiscovery.ui.components.GenreChip
import com.bookdiscovery.ui.theme.BookDiscoveryTheme
import com.bookdiscovery.ui.theme.MonoSmall
import org.koin.androidx.compose.koinViewModel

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
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    state.isLoading -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        repeat(3) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                BookListItemSkeleton()
                            }
                        }
                    }

                    state.errorRes != null -> ErrorStateView(
                        description = stringResource(state.errorRes),
                        onRetryClick = { onAction(SearchAction.Retry) },
                        actionLabel = stringResource(R.string.action_retry),
                    )

                    state.showEmptyResult -> EmptyStateView(
                        title = stringResource(R.string.search_empty),
                        description = stringResource(R.string.search_empty_description),
                        actionLabel = stringResource(R.string.search_clear),
                        onActionClick = {
                            onAction(SearchAction.QueryChanged(""))
                        },
                    )

                    state.books.isEmpty() -> SearchInitialState()

                    else -> SearchResults(
                        state = state,
                        onAction = onAction,
                        onBookClick = onBookClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResults(
    state: SearchUiState,
    onAction: (SearchAction) -> Unit,
    onBookClick: (String) -> Unit,
) {
    // Uma busca nova volta a lista para o topo.
    val listState = key(state.query) { rememberLazyListState() }

    // Perto do fim da lista (faltando LOAD_MORE_THRESHOLD itens), pede a próxima página.
    val nearEnd by remember(listState) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= listState.layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD
        }
    }
    // books.size na chave: se a página nova couber toda na tela, ainda estamos no fim e pede outra.
    LaunchedEffect(nearEnd, state.books.size) {
        if (nearEnd && state.canLoadMore) onAction(SearchAction.LoadMore)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "results-count") {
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
            SearchBookCard(
                book = book, onClick = { onBookClick(book.id) },
            )
        }

        when {
            state.isLoadingMore -> item(key = "loading-more") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    BookListItemSkeleton()
                }
            }

            state.loadMoreFailed -> item(key = "load-more-error") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.book_list_load_more_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(onClick = { onAction(SearchAction.RetryLoadMore) }) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }
        }
    }
}

private const val LOAD_MORE_THRESHOLD = 5
@Composable
private fun SearchInitialState() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    color = colors.surfaceContainerHigh,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(32.dp),
            )
        }

        Text(
            text = stringResource(R.string.search_start_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )

        Text(
            text = stringResource(R.string.search_start),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SearchBookCard(
    book: Book,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BookCoverImage(
                coverUrl = book.coverUrl,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(
                    width = 56.dp,
                    height = 80.dp,
                ),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = book.authors.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                book.firstPublishYear?.let { year ->
                    Text(
                        text = year.toString(),
                        style = MonoSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.primary,
            )
        }
    }
}

@Composable
private fun SearchFilters(
    onGenreClick: () -> Unit,
    onAuthorClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GenreChip(
            label = stringResource(R.string.search_filter_genre),
            selected = false,
            onClick = onGenreClick,
        )

        GenreChip(
            label = stringResource(R.string.search_filter_author),
            selected = false,
            onClick = onAuthorClick,
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchFiltersPreview() {
    BookDiscoveryTheme {
        SearchFilters(
            onGenreClick = {},
            onAuthorClick = {},
        )
    }
}

@PreviewLightDark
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

@PreviewLightDark
@Composable
private fun SearchInitialPreview() {
    BookDiscoveryTheme {
        SearchScreen(
            state = SearchUiState(),
            onAction = {},
            onBookClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchLoadingPreview() {
    BookDiscoveryTheme {
        SearchScreen(
            state = SearchUiState(
                query = "tolkien",
                isLoading = true,
            ),
            onAction = {},
            onBookClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchEmptyPreview() {
    BookDiscoveryTheme {
        SearchScreen(
            state = SearchUiState(
                query = "xyz123",
            ),
            onAction = {},
            onBookClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchErrorPreview() {
    BookDiscoveryTheme {
        SearchScreen(
            state = SearchUiState(
                query = "tolkien",
                errorRes = R.string.error_network,
            ),
            onAction = {},
            onBookClick = {},
        )
    }
}
