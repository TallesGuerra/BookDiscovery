package com.bookdiscovery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.bookdiscovery.data.UserProfileRepository
import com.bookdiscovery.ui.navigation.AppNavHost
import com.bookdiscovery.ui.theme.BookDiscoveryTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import com.bookdiscovery.data.SettingsRepository
import androidx.compose.runtime.collectAsState
import com.bookdiscovery.data.LibraryRepository
import com.bookdiscovery.data.model.ReadingStatus

class MainActivity : ComponentActivity() {

    private val userProfile: UserProfileRepository by inject()

    private val settingsRepository: SettingsRepository by inject()
    private val libraryRepository: LibraryRepository by inject()

    /** null enquanto lê o DataStore. Nesse tempo a splash continua na tela. */
    private var showOnboarding: Boolean? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Precisa vir antes do super.onCreate.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition { showOnboarding == null }
        lifecycleScope.launch {
            showOnboarding = !userProfile.onboardingCompleted.first()
        }

        setContent {
            val libraryBooks by libraryRepository.observeLibrary()
                .collectAsState(initial = emptyList())

            val totalSaved = libraryBooks.size
            val totalRead = libraryBooks.count {
                it.status == ReadingStatus.Read
            }
            val userName by userProfile.userName.collectAsState(
                initial = null
            )
            val darkMode by settingsRepository.darkMode.collectAsState(
                initial = false
            )
            BookDiscoveryTheme(darkTheme = darkMode) {
                showOnboarding?.let {
                    AppNavHost(
                        showOnboarding = it,
                        darkMode = darkMode,
                        userName = userName,
                        totalSaved = totalSaved,
                        totalRead = totalRead,
                        onDarkModeChange = { enabled ->
                            lifecycleScope.launch {
                                settingsRepository.setDarkMode(enabled)
                            }
                        }
                    )
                }
            }
        }
    }
}
