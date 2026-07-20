package br.com.gucalabs.arqhub.core.data.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.gucalabs.arqhub.core.domain.model.UserRole
import br.com.gucalabs.arqhub.core.utils.JwtDecoder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class SessionManager(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val SELECTED_ACCOUNT_ID_KEY = stringPreferencesKey("selected_account_id")
        private val SELECTED_FARM_ID_KEY = stringPreferencesKey("selected_farm_id")
        private val ONBOARDING_COMPLETED_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("onboarding_completed")
    }

    val token: Flow<String?> = dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    val refreshToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN_KEY]
    }

    val userName: Flow<String?> = token.map { jwt ->
        jwt?.let { JwtDecoder.decode(it)?.name }
    }

    val userEmail: Flow<String?> = token.map { jwt ->
        jwt?.let { JwtDecoder.decode(it)?.email }
    }

    val userRole: Flow<UserRole?> = token.map { jwt ->
        jwt?.let { UserRole.fromValue(JwtDecoder.decode(it)?.role) }
    }

    val primaryAccountId: Flow<String?> = token.map { jwt ->
        jwt?.let { JwtDecoder.decode(it)?.subject }
    }

    val selectedAccountId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[SELECTED_ACCOUNT_ID_KEY]
    }

    val selectedFarmId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[SELECTED_FARM_ID_KEY]
    }

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED_KEY] ?: false
    }

    suspend fun saveTokens(token: String, refreshToken: String) {
        dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
            preferences[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    suspend fun saveSelectedAccountId(id: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_ACCOUNT_ID_KEY] = id
        }
    }

    suspend fun clearSelectedAccount() {
        dataStore.edit { preferences ->
            preferences.remove(SELECTED_ACCOUNT_ID_KEY)
        }
    }

    suspend fun saveSelectedFarmId(id: String) {
        dataStore.edit { preferences ->
            preferences[SELECTED_FARM_ID_KEY] = id
        }
    }

    suspend fun clearSelectedFarm() {
        dataStore.edit { preferences ->
            preferences.remove(SELECTED_FARM_ID_KEY)
        }
    }

    suspend fun completeOnboarding() {
        dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(SELECTED_ACCOUNT_ID_KEY)
            preferences.remove(SELECTED_FARM_ID_KEY)
        }
    }

    suspend fun isUserLoggedIn(): Boolean {
        return token.firstOrNull() != null
    }
}
