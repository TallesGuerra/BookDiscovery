package com.example.bookdiscovery.presentation.profile

import androidx.compose.material3.FilterChip
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.material3.Switch
import androidx.compose.material3.MaterialTheme


import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun ProfileScreen() {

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
                        Color(0xFF005452),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MC",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Marina Costa",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Leitora de ficção e ensaios",
                    fontSize = 14.sp,
                    color = Color.Gray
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
                count = 12,
                numberColor = Color(0xFF005452),
                modifier = Modifier.weight(1f)
            )

            StatisticsCard(
                title = "Livros lidos",
                count = 7,
                numberColor = Color(0xFFB56545),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        GenrePreferences()
        Spacer(modifier = Modifier.height(24.dp))

        ProfileSettings()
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
            containerColor = Color(0xFFF3EEE5)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.DarkGray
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

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen()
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
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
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

                        onClick = {
                            selectedGenres =
                                if (genre in selectedGenres) {
                                    selectedGenres - genre
                                } else {
                                    selectedGenres + genre
                                }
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
fun ProfileSettings() {

    var darkMode by remember {
        mutableStateOf(false)
    }

    Column {

        Text(
            text = "Configurações",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceVariant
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

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Modo escuro",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = if (darkMode) {
                                "Ativado"
                            } else {
                                "Desativado"
                            },
                            fontSize = 12.sp
                        )
                    }

                    Switch(
                        checked = darkMode,
                        onCheckedChange = {
                            darkMode = it
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Idioma

                Text(
                    text = "Idioma",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Português (Brasil)",
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Configurações gerais

                Text(
                    text = "Configurações gerais",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
