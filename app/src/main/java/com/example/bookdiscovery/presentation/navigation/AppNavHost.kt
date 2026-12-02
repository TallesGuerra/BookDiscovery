package com.example.bookdiscovery.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bookdiscovery.presentation.details.BookDetailsRoot
import com.example.bookdiscovery.presentation.search.SearchRoot
import kotlinx.serialization.Serializable

/** Rotas type-safe (Navigation Compose 2.8+). */
@Serializable
data object SearchRoute

@Serializable
data class BookDetailsRoute(val bookId: String)

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = SearchRoute, modifier = modifier) {
        composable<SearchRoute> {
            SearchRoot(
                onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
            )
        }
        composable<BookDetailsRoute> {
            BookDetailsRoot(onBack = { navController.popBackStack() })
        }
    }
}
