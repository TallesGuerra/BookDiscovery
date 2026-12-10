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

class MainActivity : ComponentActivity() {

    private val userProfile: UserProfileRepository by inject()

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
            BookDiscoveryTheme {
                showOnboarding?.let { AppNavHost(showOnboarding = it) }
            }
        }
    }
}
