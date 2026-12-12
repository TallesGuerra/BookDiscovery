package com.bookdiscovery.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookdiscovery.data.NetworkMonitor
import com.bookdiscovery.ui.components.OfflineBanner
import org.koin.compose.koinInject
import com.bookdiscovery.ui.booklist.BookListRoot
import com.bookdiscovery.ui.components.BookFinderBottomBar
import com.bookdiscovery.ui.components.BookFinderDestination
import com.bookdiscovery.ui.details.BookDetailsRoot
import com.bookdiscovery.ui.home.HomeRoot
import com.bookdiscovery.ui.library.LibraryRoot
import com.bookdiscovery.ui.onboarding.OnboardingRoot
import com.bookdiscovery.ui.profile.ProfileScreen
import com.bookdiscovery.ui.search.SearchRoot
import kotlinx.serialization.Serializable
import androidx.compose.runtime.rememberUpdatedState

/** Rotas type-safe (Navigation Compose 2.8+). */
@Serializable
data object OnboardingRoute

@Serializable
data object HomeRoute

/** query: texto vindo da Home. Vazio quando a Busca é aberta pela bottom bar. */
@Serializable
data class SearchRoute(val query: String = "")

@Serializable
data object LibraryRoute

@Serializable
data object ProfileRoute


@Serializable
data class BookDetailsRoute(val bookId: String)

/** Lista de um tema. query null = livros populares. */
@Serializable
data class BookListRoute(val title: String, val query: String? = null)


/** Rota de cada aba da bottom bar. */
private fun BookFinderDestination.route(): Any = when (this) {
    BookFinderDestination.Discover -> HomeRoute
    BookFinderDestination.Search -> SearchRoute()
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


/** @param showOnboarding true no primeiro acesso: o app abre no onboarding em vez da Home. */
@Composable
fun AppNavHost(
    showOnboarding: Boolean,
    modifier: Modifier = Modifier,
    darkMode: Boolean = false,
    onDarkModeChange: (Boolean) -> Unit = {},
    userName: String? = null,
    totalSaved: Int = 0,
    totalRead: Int = 0
) {
    val currentDarkMode by rememberUpdatedState(darkMode)
    val currentOnDarkModeChange by rememberUpdatedState(onDarkModeChange)
    val currentUserName by rememberUpdatedState(userName)
    val currentTotalSaved by rememberUpdatedState(totalSaved)
    val currentTotalRead by rememberUpdatedState(totalRead)
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination?.toTab()
    val networkMonitor = koinInject<NetworkMonitor>()
    val isOnline by networkMonitor.isOnline.collectAsStateWithLifecycle(initialValue = true)

    // Troca de aba sem empilhar telas e guardando o estado de cada uma.
    fun openTab(tab: BookFinderDestination) {
        navController.navigate(tab.route()) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }


    Scaffold(
        // Android 8 e anteriores: ao trocar de tela, o sistema foca o primeiro campo que achar
        // e abre o teclado. Com a raiz focável, ela recebe esse foco e o teclado fica fechado.
        modifier = modifier.focusable(),
        bottomBar = {
            Column {
                // Aparece em qualquer tela, logo acima da bottom bar (ou no rodapé, onde ela não existe).
                AnimatedVisibility(
                    visible = !isOnline,
                    enter = expandVertically(),
                    exit = shrinkVertically(),
                ) {
                    OfflineBanner(
                        modifier = if (currentTab == null) Modifier.navigationBarsPadding() else Modifier,
                    )
                }
                if (currentTab != null) {
                    BookFinderBottomBar(current = currentTab, onSelect = { openTab(it) })
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (showOnboarding) OnboardingRoute else HomeRoute,
            // consumeWindowInsets evita que os Scaffolds das telas somem a barra de status de novo.
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable<OnboardingRoute> {
                OnboardingRoot(
                    onFinished = {
                        // Tira o onboarding da pilha: o "voltar" na Home fecha o app.
                        navController.navigate(HomeRoute) {
                            popUpTo<OnboardingRoute> { inclusive = true }
                        }
                    },
                )
            }

            composable<HomeRoute> {
                HomeRoot(
                    onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                    onSearch = { query ->
                        // Abre a aba Buscar já com o texto. Sem restoreState: a busca anterior
                        // da aba seria restaurada no lugar desta.
                        navController.navigate(SearchRoute(query)) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenList = { title, query -> navController.navigate(BookListRoute(title, query)) },
                    onProfileClick = { openTab(BookFinderDestination.Profile) },
                )
            }

            composable<BookListRoute> {
                BookListRoot(
                    onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                    onBack = { navController.popBackStack() },
                )
            }

            composable<SearchRoute> {
                SearchRoot(
                    onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                )
            }
            composable<LibraryRoute> {
                LibraryRoot(
                    onBookClick = { id -> navController.navigate(BookDetailsRoute(id)) },
                    // "Buscar livros" do estado vazio leva para a aba Buscar.
                    onSearchClick = { openTab(BookFinderDestination.Search) },
                )
            }

            composable<ProfileRoute> {
                ProfileScreen(
                    darkMode = currentDarkMode,
                    onDarkModeChange = currentOnDarkModeChange,
                    userName = currentUserName,
                    totalSaved = currentTotalSaved,
                    totalRead = currentTotalRead
                )
            }

            composable<BookDetailsRoute> {
                BookDetailsRoot(onBack = { navController.popBackStack() })
            }
        }
    }
}
