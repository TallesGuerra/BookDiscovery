package com.bookdiscovery.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Arquivo próprio do perfil. Dois DataStores não podem usar o mesmo arquivo,
// então as configurações (ex.: modo escuro) ficam em outro.
private val Context.profileDataStore by preferencesDataStore("user_profile")

/**
 * Perfil local: fica só no aparelho, sem login nem servidor.
 * O nome é pedido no onboarding e pode ficar em branco.
 */
class UserProfileRepository(private val context: Context) {

    val onboardingCompleted: Flow<Boolean> =
        context.profileDataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }

    /** null = a pessoa ainda não informou o nome. */
    val userName: Flow<String?> =
        context.profileDataStore.data.map { it[USER_NAME] }

    /** Fecha o onboarding. Nome em branco não é salvo. */
    suspend fun completeOnboarding(name: String) {
        context.profileDataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED] = true
            name.trim().takeIf { it.isNotEmpty() }?.let { prefs[USER_NAME] = it }
        }
    }

    suspend fun setUserName(name: String) {
        context.profileDataStore.edit { prefs ->
            val trimmed = name.trim()
            if (trimmed.isEmpty()) prefs.remove(USER_NAME) else prefs[USER_NAME] = trimmed
        }
    }

    private companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
    }
}
