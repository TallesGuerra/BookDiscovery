package com.bookdiscovery.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bookdiscovery.ui.details.BookDetailsRoot
import com.bookdiscovery.ui.home.HomeRoot
import com.bookdiscovery.ui.search.SearchRoot
import kotlinx.serialization.Serializable

/** Rotas type-safe (Navigation Compose 2.8+). */
@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data class BookDetailsRoute(val bookId: String)

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = HomeRoute, modifier = modifier) {
        composable<HomeRoute> {
            HomeRoot(
                onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                onSearch = { navController.navigate(SearchRoute) }, // texto ainda não é repassado
                onScanIsbnClick = { /* TODO: tela do scanner */ },
                onProfileClick = { /* TODO: ligar ao Perfil com a bottom bar */ },
            )
        }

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
