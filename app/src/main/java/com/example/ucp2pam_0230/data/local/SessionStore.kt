package com.example.ucp2pam_0230.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

/** Sesi login yang disimpan di DataStore agar pengguna tidak perlu login ulang. */
data class Session(
    val token: String,
    val userId: String,
    val username: String,
)

class SessionStore(private val context: Context) {
    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
    }

    /** null berarti belum login. */
    val session: Flow<Session?> = context.sessionDataStore.data.map { p ->
        val token = p[Keys.TOKEN]
        if (token == null) {
            null
        } else {
            Session(
                token = token,
                userId = p[Keys.USER_ID] ?: "",
                username = p[Keys.USERNAME] ?: "",
            )
        }
    }

    suspend fun current(): Session? = session.first()

    suspend fun save(s: Session) {
        context.sessionDataStore.edit { p ->
            p[Keys.TOKEN] = s.token
            p[Keys.USER_ID] = s.userId
            p[Keys.USERNAME] = s.username
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
