package com.bookdiscovery.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdiscovery.R
import com.bookdiscovery.data.MockBooks
import com.bookdiscovery.data.model.Book
import com.bookdiscovery.ui.components.BookCard
import com.bookdiscovery.ui.components.BookCardSkeleton
import com.bookdiscovery.ui.components.BookCoverImage
import com.bookdiscovery.ui.components.BookFinderSearchBar
import com.bookdiscovery.ui.components.ErrorStateView
import com.bookdiscovery.ui.components.GenreChip
import com.bookdiscovery.ui.theme.BookFinderTheme
import org.koin.androidx.compose.koinViewModel
import java.util.Calendar

/** Ponto de entrada stateful: conecta o ViewModel à UI. */
@Composable
fun HomeRoot(
    onBookClick: (String) -> Unit,
    onSearch: (String) -> Unit,
    onOpenList: (title: String, query: String?) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onAction = viewModel::onAction,
        onBookClick = onBookClick,
        onSearch = onSearch,
        onOpenList = onOpenList,
        onProfileClick = onProfileClick,
        modifier = modifier,
    )
}

/** UI stateless. */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAction: (HomeAction) -> Unit,
    onBookClick: (String) -> Unit,
    onSearch: (String) -> Unit,
    onOpenList: (title: String, query: String?) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        val errorRes = state.errorRes
        if (errorRes != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                ErrorStateView(
                    onRetryClick = { onAction(HomeAction.Retry) },
                    description = stringResource(errorRes),
                )
            }
        } else {
            HomeContent(
                state = state,
                innerPadding = innerPadding,
                onBookClick = onBookClick,
                onSearch = onSearch,
                onOpenList = onOpenList,
                onProfileClick = onProfileClick,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeContent(
    state: HomeUiState,
    innerPadding: PaddingValues,
    onBookClick: (String) -> Unit,
    onSearch: (String) -> Unit,
    onOpenList: (title: String, query: String?) -> Unit,
    onProfileClick: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = innerPadding.calculateTopPadding(),
            bottom = innerPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item(key = "header") {
            Column {
                HomeHeader(userName = state.userName, onProfileClick = onProfileClick)
                BookFinderSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = onSearch,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        item(key = "popular") {
            val popularTitle = stringResource(R.string.home_section_popular)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = popularTitle,
                    actionLabel = stringResource(R.string.home_section_popular_action),
                    onAction = { onOpenList(popularTitle, null) }, // null = populares
                )
                BookCarousel(
                    books = state.popular,
                    isLoading = state.isLoading,
                    onBookClick = onBookClick,
                )
            }
        }

        item(key = "recommended") {
            val recommendedTitle = stringResource(R.string.home_recommended_title)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = stringResource(R.string.home_section_recommended))
                EditorialCard(
                    coverUrl = state.recommended.firstOrNull()?.coverUrl,
                    onClick = { onOpenList(recommendedTitle, RECOMMENDED_QUERY) },
                )
            }
        }

        item(key = "genres") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = stringResource(R.string.home_section_genres))
                FlowRow(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.genres.forEach { genre ->
                        GenreChip(
                            label = genre.label,
                            selected = false,
                            onClick = { onOpenList(genre.label, genre.query) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(userName: String?, onProfileClick: () -> Unit) {
    val greetingRes = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> R.string.home_greeting_morning
            in 12..17 -> R.string.home_greeting_afternoon
            else -> R.string.home_greeting_evening
        }
    }
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            val greeting = stringResource(greetingRes)
            Text(
                text = if (userName == null) greeting
                else stringResource(R.string.home_greeting_with_name, greeting, userName),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
            )
        }
        Surface(
            onClick = onProfileClick,
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = stringResource(R.string.home_open_profile),
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun BookCarousel(
    books: List<Book>,
    isLoading: Boolean,
    onBookClick: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (isLoading && books.isEmpty()) {
            items(3) { BookCardSkeleton() }
        } else {
            items(books, key = { it.id }) { book ->
                BookCard(
                    title = book.title,
                    author = book.authors.firstOrNull(),
                    coverUrl = book.coverUrl,
                    onClick = { onBookClick(book.id) },
                )
            }
        }
    }
}

@Composable
private fun EditorialCard(coverUrl: String?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BookCoverImage(
                coverUrl = coverUrl,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(width = 64.dp, height = 96.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_recommended_overline).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondary,
                )
                Text(
                    text = stringResource(R.string.home_recommended_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.home_recommended_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = colors.outline,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    BookFinderTheme {
        HomeScreen(
            state = HomeUiState(popular = MockBooks.books, recommended = MockBooks.books),
            onAction = {},
            onBookClick = {},
            onSearch = {},
            onOpenList = { _, _ -> },
            onProfileClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenLoadingPreview() {
    BookFinderTheme {
        HomeScreen(
            state = HomeUiState(isLoading = true),
            onAction = {},
            onBookClick = {},
            onSearch = {},
            onOpenList = { _, _ -> },
            onProfileClick = {},
        )
    }
}