package com.bookdiscovery.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.bookdiscovery.data.model.ALL_GENRES
import com.bookdiscovery.data.model.Genre

private val Context.settingsDataStore by preferencesDataStore(
    name = "user_settings"
)

/** Tema do app. System segue o modo escuro do aparelho. */
enum class ThemeMode { System, Light, Dark }

class SettingsRepository(private val context: Context) {

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FAVORITE_GENRES = stringSetPreferencesKey("favorite_genres")

        /** Chave da versão anterior (só liga/desliga). Lida uma vez para não perder a escolha. */
        val LEGACY_DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val themeMode: Flow<ThemeMode> =
        context.settingsDataStore.data.map { prefs ->
            prefs[THEME_MODE]?.let { saved -> ThemeMode.entries.firstOrNull { it.name == saved } }
                ?: prefs[LEGACY_DARK_MODE]?.let { dark -> if (dark) ThemeMode.Dark else ThemeMode.Light }
                ?: ThemeMode.System
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[THEME_MODE] = mode.name
            prefs.remove(LEGACY_DARK_MODE)
        }
    }

    /** Gêneros escolhidos no Perfil, na ordem de ALL_GENRES. Usados nos recomendados da Home. */
    val favoriteGenres: Flow<List<Genre>> =
        context.settingsDataStore.data
            .map { prefs ->
                val ids = prefs[FAVORITE_GENRES].orEmpty()
                ALL_GENRES.filter { it.id in ids }
            }
            // O arquivo também guarda o tema: sem isso, trocar o tema recarregaria os recomendados.
            .distinctUntilChanged()

    suspend fun toggleFavoriteGenre(id: String) {
        context.settingsDataStore.edit { prefs ->
            val ids = prefs[FAVORITE_GENRES].orEmpty()
            prefs[FAVORITE_GENRES] = if (id in ids) ids - id else ids + id
        }
    }
}
