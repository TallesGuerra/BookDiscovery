package com.bookdiscovery.ui.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdiscovery.R
import com.bookdiscovery.data.model.BookDetails
import com.bookdiscovery.ui.components.BookCoverImage
import com.bookdiscovery.ui.components.BookFinderPrimaryButton
import com.bookdiscovery.ui.components.BookFinderSecondaryButton
import com.bookdiscovery.ui.components.ErrorStateView
import com.bookdiscovery.ui.theme.BookDiscoveryTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun BookDetailsRoot(
    onBack: () -> Unit,
    viewModel: BookDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isSaved by viewModel.isSaved.collectAsStateWithLifecycle()

    BookDetailsScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        isSaved = isSaved,
        onToggleLibrary = viewModel::toggleLibrary,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    state: BookDetailsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    isSaved: Boolean,
    onToggleLibrary: () -> Unit,
) {

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.details_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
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
                    actionLabel = stringResource(R.string.action_retry),
                )

                is BookDetailsUiState.Success -> BookDetailsContent(
                    book = state.book,
                    isSaved = isSaved,
                    onToggleLibrary = onToggleLibrary,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookDetailsContent(
    book: BookDetails,
    isSaved: Boolean,
    onToggleLibrary: () -> Unit,
) {

    var isSynopsisExpanded by rememberSaveable(book.id) {
        mutableStateOf(false)
    }

    var hasSynopsisOverflow by rememberSaveable(book.id) {
        mutableStateOf(false)
    }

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
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .height(260.dp)
                .aspectRatio(2f / 3f),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            if (book.authors.isNotEmpty()) {
                Text(
                    text = book.authors.joinToString(", "),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            book.firstPublishDate?.let {
                Text(
                    text = stringResource(R.string.details_first_published, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (isSaved) {
            BookFinderSecondaryButton(
                stringResource(R.string.details_remove_from_library),
                onClick = onToggleLibrary,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            BookFinderPrimaryButton(
                stringResource(R.string.details_add_to_library),
                onClick = onToggleLibrary,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.details_subject),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = book.subjects.firstOrNull()
                            ?: stringResource(R.string.details_unavailable),
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.details_pages),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = book.pageCount?.toString()
                            ?: stringResource(R.string.details_unavailable),
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.details_synopsis),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = book.description
                    ?: stringResource(R.string.details_no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (isSynopsisExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { result ->
                    if (!isSynopsisExpanded) {
                        hasSynopsisOverflow = result.hasVisualOverflow
                    }
                },
            )

            if (hasSynopsisOverflow || isSynopsisExpanded) {
                TextButton(
                    onClick = {
                        isSynopsisExpanded = !isSynopsisExpanded
                    },
                ) {
                    Text(
                        text = stringResource(
                            if (isSynopsisExpanded) {
                                R.string.details_read_less
                            } else {
                                R.string.details_read_more
                            }
                        ),
                    )
                }
            }
        }

        if (book.subjects.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                book.subjects.forEach { subject ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Text(
                            text = subject,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BookDetailsScreenPreview() {
    BookDiscoveryTheme {
        BookDetailsScreen(
            state = BookDetailsUiState.Success(
                BookDetails(
                    id = "OL262758W",
                    title = "A Hora da Estrela",
                    description = "Publicado pouco antes da morte de Clarice Lispector, o romance acompanha a trajetória de Macabéa, uma jovem datilógrafa alagoana que tenta sobreviver no Rio de Janeiro.",
                    coverUrl = null,
                    subjects = listOf("Romance", "Literatura brasileira"),
                    firstPublishDate = "1977",
                    authors = listOf("Clarice Lispector"),
                    pageCount = 88,
                )
            ),
            onBack = {},
            onRetry = {},
            isSaved = false,
            onToggleLibrary = {},
        )
    }
}
