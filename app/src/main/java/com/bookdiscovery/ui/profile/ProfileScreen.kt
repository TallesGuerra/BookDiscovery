package com.bookdiscovery.ui.profile


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bookdiscovery.ui.theme.BookFinderTheme


@Composable
fun ProfileScreen(
    darkMode: Boolean = false,
    onDarkModeChange: (Boolean) -> Unit = {},
    userName: String? = null,
    totalSaved: Int = 0,
    totalRead: Int = 0
) {
    val displayName = userName?.takeIf {
        it.isNotBlank()
    } ?: "Leitor"

    val initials = displayName.trim()
        .split(Regex("\\s+"))
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // Cabeçalho do perfil

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.headlineMedium

                )

                Text(
                    text = "Leitora de ficção e ensaios",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant

                )
            }
        }

        // Espaçamento entre as seções

        Spacer(modifier = Modifier.height(24.dp))

        // Cartões de estatísticas

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            StatisticsCard(
                title = "Total de livros salvos",
                count = totalSaved,
                numberColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )

            StatisticsCard(
                title = "Livros lidos",
                count = totalRead,
                numberColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        GenrePreferences()
        Spacer(modifier = Modifier.height(24.dp))

        ProfileSettings(
            darkMode = darkMode,
            onDarkModeChange = onDarkModeChange
        )
    }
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
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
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


@Preview(
    name = "Light",
    showBackground = true,
    widthDp = 360,
    heightDp = 740
)
@Composable
fun ProfileScreenPreview() {
    BookFinderTheme(darkTheme = false) {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            ProfileScreen()
        }
    }
}

@Preview(
    name = "Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 740
)
@Composable
fun ProfileScreenDarkPreview() {
    BookFinderTheme(darkTheme = true) {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            ProfileScreen(darkMode = true)
        }
    }
}


// Preferências literárias do leitor

@Composable
fun GenrePreferences() {

    var selectedGenres by remember {
        mutableStateOf(
            listOf("Romance", "Ficção Científica")
        )
    }

    val genres = listOf(
        "Romance",
        "Ficção Científica",
        "Mistério",
        "Fantasia"
    )

    Column {

        Text(
            text = "Preferências de gênero",
            style = MaterialTheme.typography.titleLarge

        )

        Spacer(modifier = Modifier.height(12.dp))

        genres.chunked(2).forEach { group ->

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                group.forEach { genre ->

                    FilterChip(
                        selected = genre in selectedGenres,
                        shape = RoundedCornerShape(50),

                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),

                        onClick = {
                            selectedGenres =
                                if (genre in selectedGenres) {
                                    selectedGenres - genre
                                } else {
                                    selectedGenres + genre
                                }
                        },

                        leadingIcon = if (genre in selectedGenres) {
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

                        label = {
                            Text(genre)
                        }

                    )
                }
            }
        }
    }
}


// Configurações do perfil

@Composable
fun ProfileSettings(
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    Column {

        Text(
            text = "Configurações",
            style = MaterialTheme.typography.titleLarge

        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            ),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // Modo escuro

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Icon(
                        imageVector = Icons.Filled.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Modo escuro",
                            style = MaterialTheme.typography.titleMedium

                        )

                        Text(
                            text = if (darkMode) {
                                "Ativado"
                            } else {
                                "Desativado"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = darkMode,
                        onCheckedChange = onDarkModeChange
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Idioma


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Idioma",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Português (Brasil)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }


                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Configurações gerais


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Configurações gerais",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

            }
        }
    }
}
