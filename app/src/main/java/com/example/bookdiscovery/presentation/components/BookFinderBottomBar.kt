package com.example.bookdiscovery.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.bookdiscovery.presentation.theme.BookFinderTheme

enum class BookFinderDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Discover("Descobrir", Icons.Filled.Explore, Icons.Outlined.Explore),
    Search("Buscar", Icons.Filled.Search, Icons.Outlined.Search),
    Library("Biblioteca", Icons.Filled.LocalLibrary, Icons.Outlined.LocalLibrary),
    Profile("Perfil", Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun BookFinderBottomBar(
    current: BookFinderDestination,
    onSelect: (BookFinderDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        NavigationBar(containerColor = colors.surfaceContainerLow, tonalElevation = 0.dp) {
            BookFinderDestination.entries.forEach { destination ->
                val selected = destination == current
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(destination) },
                    icon = {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = null,
                        )
                    },
                    label = { Text(destination.label, style = MaterialTheme.typography.labelMedium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.primary,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primary.copy(alpha = 0.12f),
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BookFinderBottomBarPreview() {
    BookFinderTheme {
        Surface {
            BookFinderBottomBar(current = BookFinderDestination.Discover, onSelect = {})
        }
    }
}