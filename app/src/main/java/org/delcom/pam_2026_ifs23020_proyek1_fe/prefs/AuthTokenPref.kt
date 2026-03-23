package org.delcom.pam_2026_ifs23020_proyek1_fe.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ✅ HANYA SATU KALI DEKLARASI
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class AuthTokenPref(private val context: Context) {

    companion object {
        private val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    }

    // ✅ ambil token
    val authToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[AUTH_TOKEN_KEY]
    }

    val refreshToken: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[REFRESH_TOKEN_KEY]
    }

    // ✅ simpan token
    suspend fun saveTokens(authToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[AUTH_TOKEN_KEY] = authToken
            prefs[REFRESH_TOKEN_KEY] = refreshToken
        }
    }

    // ✅ hapus token
    suspend fun clearTokens() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    // optional getter (biar fleksibel)
    fun getAuthToken(): Flow<String?> = authToken
    fun getRefreshToken(): Flow<String?> = refreshToken
}