package com.example.bookdiscovery.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.bookdiscovery.presentation.components.BookFinderPrimaryButton
import com.example.bookdiscovery.presentation.theme.BookFinderTheme

@Composable
fun EmptyStateView(
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Nenhum livro por aqui ainda",
    description: String = "Explore gêneros e listas para encontrar sua próxima leitura.",
    actionLabel: String = "Descobrir livros",
) = StateView(
    icon = Icons.Outlined.AutoStories,
    iconContainer = MaterialTheme.colorScheme.surfaceContainerHigh,
    iconTint = MaterialTheme.colorScheme.primary,
    title = title,
    description = description,
    actionLabel = actionLabel,
    onAction = onActionClick,
    modifier = modifier,
)

@Composable
fun ErrorStateView(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Não foi possível carregar",
    description: String = "Verifique sua conexão e tente novamente.",
    actionLabel: String = "Tentar novamente",
) = StateView(
    icon = Icons.Outlined.CloudOff,
    iconContainer = MaterialTheme.colorScheme.errorContainer,
    iconTint = MaterialTheme.colorScheme.onErrorContainer,
    title = title,
    description = description,
    actionLabel = actionLabel,
    onAction = onRetryClick,
    modifier = modifier,
)

@Composable
private fun StateView(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(72.dp).background(iconContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )
        Spacer(Modifier.height(24.dp))
        BookFinderPrimaryButton(text = actionLabel, onClick = onAction)
    }
}

@PreviewLightDark
@Composable
private fun EmptyStateViewPreview() {
    BookFinderTheme {
        Surface { EmptyStateView(onActionClick = {}) }
    }
}

@PreviewLightDark
@Composable
private fun ErrorStateViewPreview() {
    BookFinderTheme {
        Surface { ErrorStateView(onRetryClick = {}) }
    }
}