package com.bookdiscovery.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bookdiscovery.ui.components.BookFinderBottomBar
import com.bookdiscovery.ui.components.BookFinderDestination
import com.bookdiscovery.ui.details.BookDetailsRoot
import com.bookdiscovery.ui.home.HomeRoot
import com.bookdiscovery.ui.library.LibraryScreen
import com.bookdiscovery.ui.library.sampleLibraryBooks
import com.bookdiscovery.ui.profile.ProfileScreen
import com.bookdiscovery.ui.search.SearchRoot
import kotlinx.serialization.Serializable

/** Rotas type-safe (Navigation Compose 2.8+). */
@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data object LibraryRoute

@Serializable
data object ProfileRoute


@Serializable
data class BookDetailsRoute(val bookId: String)


/** Rota de cada aba da bottom bar. */
private fun BookFinderDestination.route(): Any = when (this) {
    BookFinderDestination.Discover -> HomeRoute
    BookFinderDestination.Search -> SearchRoute
    BookFinderDestination.Library -> LibraryRoute
    BookFinderDestination.Profile -> ProfileRoute
}

/** Aba da tela atual. null = não é aba (ex.: Detalhes), e a barra some. */
private fun NavDestination.toTab(): BookFinderDestination? = when {
    hasRoute<HomeRoute>() -> BookFinderDestination.Discover
    hasRoute<SearchRoute>() -> BookFinderDestination.Search
    hasRoute<LibraryRoute>() -> BookFinderDestination.Library
    hasRoute<ProfileRoute>() -> BookFinderDestination.Profile
    else -> null
}


@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination?.toTab()

    // Troca de aba sem empilhar telas e guardando o estado de cada uma.
    fun openTab(tab: BookFinderDestination) {
        navController.navigate(tab.route()) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }


    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentTab != null) {
                BookFinderBottomBar(current = currentTab, onSelect = { openTab(it) })
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            // consumeWindowInsets evita que os Scaffolds das telas somem a barra de status de novo.
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable<HomeRoute> {
                HomeRoot(
                    onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                    onSearch = { openTab(BookFinderDestination.Search) }, // texto ainda não é repassado
                    onScanIsbnClick = { /* TODO: tela do scanner */ },
                    onProfileClick = { openTab(BookFinderDestination.Profile) },
                )
            }

            composable<SearchRoute> {
                SearchRoot(
                    onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                )
            }
            composable<LibraryRoute> {
                LibraryScreen(books = sampleLibraryBooks)
            }

            composable<ProfileRoute> {
                ProfileScreen()
            }

            composable<BookDetailsRoute> {
                BookDetailsRoot(onBack = { navController.popBackStack() })
            }
        }
    }
}
