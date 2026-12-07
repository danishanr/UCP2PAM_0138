package com.example.ucp2pam.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Satu file penyimpanan bernama "session" untuk seluruh app.
private val Context.dataStore by preferencesDataStore(name = "session")

/**
 * Menyimpan dan membaca sesi login (token JWT dan username) di HP.
 * Cukup dibuat SATU kali untuk seluruh app (dilakukan di Tahap 5).
 */
class TokenManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_USERNAME = stringPreferencesKey("username")
    }

    /** Aliran token: null berarti belum login. */
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }

    val usernameFlow: Flow<String?> = context.dataStore.data.map { it[KEY_USERNAME] }

    /** Membaca token saat ini satu kali. */
    suspend fun getToken(): String? = tokenFlow.first()

    /** Dipanggil setelah login sukses. */
    suspend fun saveSession(token: String, username: String) {
        context.dataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_USERNAME] = username
        }
    }

    /** Dipanggil saat logout atau token ditolak (401/403). */
    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}