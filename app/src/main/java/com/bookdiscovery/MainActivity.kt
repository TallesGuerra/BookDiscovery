package com.bookdiscovery

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.bookdiscovery.data.SettingsRepository
import com.bookdiscovery.data.ThemeMode
import com.bookdiscovery.data.UserProfileRepository
import com.bookdiscovery.ui.navigation.AppNavHost
import com.bookdiscovery.ui.theme.BookDiscoveryTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/** Mesmas cores que o enableEdgeToEdge() usa por padrão atrás da barra de navegação. */
private val LIGHT_NAV_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DARK_NAV_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

class MainActivity : ComponentActivity() {

    private val userProfile: UserProfileRepository by inject()
    private val settings: SettingsRepository by inject()

    /** null enquanto lê o DataStore. Nesse tempo a splash continua na tela. */
    private var showOnboarding: Boolean? by mutableStateOf(null)

    /** null até ler o tema salvo: assim o app não abre claro e depois troca para escuro. */
    private var themeMode: ThemeMode? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Precisa vir antes do super.onCreate.
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition { showOnboarding == null || themeMode == null }
        lifecycleScope.launch {
            showOnboarding = !userProfile.onboardingCompleted.first()
        }
        lifecycleScope.launch {
            settings.themeMode.collect { themeMode = it }
        }

        setContent {
            val darkTheme = when (themeMode) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.System, null -> isSystemInDarkTheme()
            }

            // Os ícones das barras do sistema seguem o tema do app.
            // Sem isso, no modo escuro os ícones ficam escuros sobre o fundo escuro e somem.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = LIGHT_NAV_SCRIM,
                        darkScrim = DARK_NAV_SCRIM,
                    ) { darkTheme },
                )
                onDispose {}
            }

            BookDiscoveryTheme(darkTheme = darkTheme) {
                showOnboarding?.let { AppNavHost(showOnboarding = it) }
            }
        }
    }
}
