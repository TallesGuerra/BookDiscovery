package com.bookdiscovery.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.bookdiscovery.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import coil3.compose.AsyncImage
import com.bookdiscovery.ui.theme.BookFinderTheme
import com.bookdiscovery.ui.theme.MonoSmall
import kotlin.math.roundToInt

@Composable
fun BookCoverImage(
    coverUrl: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        )
        if (coverUrl != null) {
            AsyncImage(
                model = coverUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Carrossel: largura padrão. Grade: passe `width = Dp.Unspecified`. */
@Composable
fun BookCard(
    title: String,
    author: String?,
    coverUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 128.dp,
) {
    val sizeModifier = if (width.isSpecified) Modifier.width(width) else Modifier.fillMaxWidth()

    Column(
        modifier = modifier
            .then(sizeModifier)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BookCoverImage(coverUrl = coverUrl, modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        Column(Modifier.padding(horizontal = 2.dp, vertical = 4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!author.isNullOrBlank()) {
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * `readingProgress` entre 0f e 1f exibe a barra de leitura.
 * `currentPage` junto com `pageCount` troca "322 páginas" por "50 de 322 páginas".
 */
@Composable
fun BookListItem(
    title: String,
    author: String?,
    coverUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    year: Int? = null,
    pageCount: Int? = null,
    readingProgress: Float? = null,
    currentPage: Int? = null,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BookCoverImage(
            coverUrl = coverUrl,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(width = 56.dp, height = 80.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!author.isNullOrBlank()) {
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val pages = pageCount?.let { total ->
                if (currentPage != null) stringResource(R.string.book_pages_read, currentPage, total)
                else stringResource(R.string.book_pages_total, total)
            }
            val meta = listOfNotNull(year?.toString(), pages).joinToString(" • ")
            if (meta.isNotEmpty()) {
                Text(text = meta, style = MonoSmall, color = colors.onSurfaceVariant)
            }
            if (readingProgress != null) {
                val progress = readingProgress.coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.weight(1f).height(4.dp),
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                    )
                    Text(text = "${(progress * 100).roundToInt()}%", style = MonoSmall, color = colors.primary)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BookCardPreview() {
    BookFinderTheme {
        Surface {
            Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BookCard(title = "Torto Arado", author = "Itamar Vieira Junior", coverUrl = null, onClick = {})
                BookCard(title = "Cem Anos de Solidão", author = "Gabriel García Márquez", coverUrl = null, onClick = {})
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BookListItemPreview() {
    BookFinderTheme {
        Surface {
            Column {
                BookListItem("O Avesso da Pele", "Jeferson Tenório", null, onClick = {}, year = 2020, pageCount = 192)
                BookListItem("Grande Sertão: Veredas", "Guimarães Rosa", null, onClick = {}, year = 1956, pageCount = 560, readingProgress = 0.42f, currentPage = 235)
            }
        }
    }
}