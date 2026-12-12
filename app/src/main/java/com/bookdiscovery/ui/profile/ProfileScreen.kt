package com.bookdiscovery.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdiscovery.R
import com.bookdiscovery.data.ThemeMode
import com.bookdiscovery.data.model.ALL_GENRES
import com.bookdiscovery.ui.components.UserAvatar
import com.bookdiscovery.ui.theme.BookFinderTheme
import org.koin.androidx.compose.koinViewModel

/** Ponto de entrada stateful: conecta o ViewModel à UI. */
@Composable
fun ProfileRoot(viewModel: ProfileViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileScreen(state = state, onAction = viewModel::onAction)
}

/** UI stateless: fácil de testar e de pré-visualizar. */
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onAction: (ProfileAction) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ProfileHeader(
            userName = state.userName,
            onEditClick = { onAction(ProfileAction.EditName) },
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Cartões de estatísticas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatisticsCard(
                title = stringResource(R.string.profile_total_saved),
                count = state.totalSaved,
                numberColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatisticsCard(
                title = stringResource(R.string.profile_total_read),
                count = state.totalRead,
                numberColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        GenrePreferences(
            selectedIds = state.favoriteGenreIds,
            onGenreClick = { onAction(ProfileAction.GenreToggled(it)) },
        )

        Spacer(modifier = Modifier.height(24.dp))

        ProfileSettings(
            themeMode = state.themeMode,
            onThemeModeChange = { onAction(ProfileAction.ThemeModeChanged(it)) },
        )
    }

    if (state.isEditingName) {
        EditNameDialog(
            name = state.nameDraft,
            onNameChange = { onAction(ProfileAction.NameDraftChanged(it)) },
            onSave = { onAction(ProfileAction.SaveName) },
            onDismiss = { onAction(ProfileAction.DismissNameDialog) },
        )
    }
}

/** Avatar, nome e o botão de alterar o nome. */
@Composable
private fun ProfileHeader(
    userName: String?,
    onEditClick: () -> Unit,
) {
    val name = userName?.takeIf { it.isNotBlank() }

    Row(verticalAlignment = Alignment.CenterVertically) {
        UserAvatar(name = name, size = 56.dp)

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = name ?: stringResource(R.string.profile_no_name),
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        IconButton(onClick = onEditClick) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.profile_edit_name),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun EditNameDialog(
    name: String,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    // Cursor no fim do nome atual, pronto para apagar ou completar.
    var field by remember { mutableStateOf(TextFieldValue(name, TextRange(name.length))) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit_name)) },
        text = {
            // Daqui para dentro, a janela é a do diálogo.
            val windowInfo = LocalWindowInfo.current
            val keyboard = LocalSoftwareKeyboardController.current
            // Abre já com o teclado no campo. Espera a janela do diálogo ganhar foco:
            // antes disso o Android ignora o pedido de teclado.
            LaunchedEffect(Unit) {
                snapshotFlow { windowInfo.isWindowFocused }.first { it }
                focusRequester.requestFocus()
                keyboard?.show()
            }
            Column {
                Text(
                    text = stringResource(R.string.onboarding_name_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = field,
                    onValueChange = {
                        field = it
                        onNameChange(it.text)
                    },
                    label = { Text(stringResource(R.string.onboarding_name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSave() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

// Componente reutilizável de estatísticas
@Composable
fun StatisticsCard(
    title: String,
    count: Int,
    numberColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = count.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = numberColor
            )
        }
    }
}

// Preferências literárias: os gêneros marcados mudam os recomendados da Home.
@Composable
fun GenrePreferences(
    selectedIds: Set<String>,
    onGenreClick: (String) -> Unit,
) {
    Column {
        Text(
            text = stringResource(R.string.profile_genres_title),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.profile_genres_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            ALL_GENRES.forEach { genre ->
                val selected = genre.id in selectedIds
                FilterChip(
                    selected = selected,
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    onClick = { onGenreClick(genre.id) },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        null
                    },
                    label = { Text(genre.label) }
                )
            }
        }
    }
}

// Configurações do perfil
@Composable
fun ProfileSettings(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    Column {
        Text(
            text = stringResource(R.string.profile_settings_title),
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.profile_theme),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sistema = segue o modo escuro do aparelho.
                val options = listOf(
                    ThemeMode.System to R.string.profile_theme_system,
                    ThemeMode.Light to R.string.profile_theme_light,
                    ThemeMode.Dark to R.string.profile_theme_dark,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    options.forEachIndexed { index, (mode, label) ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                            // Mesmas cores dos chips de gênero selecionados.
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primary,
                                activeContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            label = { Text(stringResource(label), maxLines = 1) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Light", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ProfileScreenPreview() {
    BookFinderTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                state = ProfileUiState(userName = "Ana Souza", totalSaved = 12, totalRead = 4),
                onAction = {},
            )
        }
    }
}

@Preview(name = "Dark, sem nome", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ProfileScreenDarkPreview() {
    BookFinderTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                state = ProfileUiState(themeMode = ThemeMode.Dark),
                onAction = {},
            )
        }
    }
}

@Preview(name = "Alterar nome", showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ProfileEditNamePreview() {
    BookFinderTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                state = ProfileUiState(userName = "Ana", isEditingName = true, nameDraft = "Ana"),
                onAction = {},
            )
        }
    }
}
