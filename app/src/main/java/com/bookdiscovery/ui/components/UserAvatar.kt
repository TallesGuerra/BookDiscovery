package com.bookdiscovery.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.bookdiscovery.ui.theme.BookFinderTheme

/**
 * Avatar do perfil: as iniciais do nome ou, sem nome, o ícone de pessoa.
 * @param onClick null = só exibe, sem toque.
 * @param contentDescription texto lido pelo leitor de tela quando o avatar é clicável.
 */
@Composable
fun UserAvatar(
    name: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
) {
    val initials = name?.initials()?.takeIf { it.isNotEmpty() }
    val colors = MaterialTheme.colorScheme
    val content: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            if (initials != null) {
                Text(
                    text = initials,
                    // O texto cresce junto com o avatar (40dp → 16sp, 56dp → 22sp).
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = MaterialTheme.typography.titleMedium.fontSize * (size / 40.dp),
                    ),
                    color = colors.onPrimary,
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(size * 0.5f),
                )
            }
        }
    }
    val avatarModifier = modifier
        .size(size)
        .then(
            if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
            else Modifier
        )

    if (onClick != null) {
        Surface(onClick = onClick, modifier = avatarModifier, shape = CircleShape, color = colors.primary, content = content)
    } else {
        Surface(modifier = avatarModifier, shape = CircleShape, color = colors.primary, content = content)
    }
}

/** Até duas iniciais: "Ana Souza" vira "AS". */
private fun String.initials(): String =
    trim().split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

@PreviewLightDark
@Composable
private fun UserAvatarPreview() {
    BookFinderTheme {
        Row {
            UserAvatar(name = "Ana Souza", size = 56.dp)
            UserAvatar(name = "Talles", size = 40.dp)
            UserAvatar(name = null, size = 40.dp)
        }
    }
}
