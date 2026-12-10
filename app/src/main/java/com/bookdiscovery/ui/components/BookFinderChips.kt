package com.bookdiscovery.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bookdiscovery.data.model.ReadingStatus
import com.bookdiscovery.ui.theme.BookFinderTheme
import com.bookdiscovery.ui.theme.OnSuccessContainerDark
import com.bookdiscovery.ui.theme.OnSuccessContainerLight
import com.bookdiscovery.ui.theme.SuccessContainerDark
import com.bookdiscovery.ui.theme.SuccessContainerLight

@Composable
fun GenreChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) colors.primary else colors.surfaceContainerLow, label = "chipContainer")
    val content by animateColorAsState(if (selected) colors.onPrimary else colors.onSurfaceVariant, label = "chipContent")
    val border by animateColorAsState(if (selected) colors.primary else colors.outlineVariant, label = "chipBorder")

    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, border),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .heightIn(min = 36.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

/** Texto e ícone de cada status. O enum fica em data/model porque também é salvo no banco. */
val ReadingStatus.label: String
    get() = when (this) {
        ReadingStatus.WantToRead -> "Quero ler"
        ReadingStatus.Reading -> "Lendo"
        ReadingStatus.Read -> "Lido"
    }

val ReadingStatus.icon: ImageVector
    get() = when (this) {
        ReadingStatus.WantToRead -> Icons.Outlined.BookmarkBorder
        ReadingStatus.Reading -> Icons.Outlined.AutoStories
        ReadingStatus.Read -> Icons.Outlined.CheckCircle
    }

@Composable
fun ReadingStatusChip(status: ReadingStatus, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val dark = isSystemInDarkTheme()
    val (container, content) = when (status) {
        ReadingStatus.WantToRead -> colors.secondaryContainer to colors.onSecondaryContainer
        ReadingStatus.Reading -> colors.primaryContainer to colors.onPrimaryContainer
        ReadingStatus.Read ->
            if (dark) SuccessContainerDark to OnSuccessContainerDark
            else SuccessContainerLight to OnSuccessContainerLight
    }

    Surface(modifier = modifier, shape = CircleShape, color = container, contentColor = content) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(status.icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(status.label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@PreviewLightDark
@Composable
private fun ChipsPreview() {
    BookFinderTheme {
        Surface {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenreChip("Romance", selected = true, onClick = {})
                    GenreChip("Ficção científica", selected = false, onClick = {})
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingStatus.entries.forEach { ReadingStatusChip(it) }
                }
            }
        }
    }
}