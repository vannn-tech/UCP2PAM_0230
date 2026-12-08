package com.example.ucp2pam_0230.data.repository

import com.example.ucp2pam_0230.data.local.Session
import com.example.ucp2pam_0230.data.local.SessionStore
import com.example.ucp2pam_0230.data.remote.ApiService
import com.example.ucp2pam_0230.data.remote.LoginRequest
import com.example.ucp2pam_0230.data.remote.RegisterRequest
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val store: SessionStore,
) {
    val session: Flow<Session?> = store.session

    /** Login berhasil: token dan data pengguna disimpan sebagai sesi. */
    suspend fun login(email: String, password: String): Result<Unit> = apiCall {
        val res = api.login(LoginRequest(email.trim().lowercase(), password))
        val token = res.token
        val user = res.user
        if (token == null || user == null) throw ApiException("Respons login tidak lengkap")
        store.save(Session(token = token, userId = user.id, username = user.username))
    }

    suspend fun register(username: String, email: String, password: String): Result<Unit> = apiCall {
        api.register(RegisterRequest(username.trim(), email.trim().lowercase(), password))
        Unit
    }

    suspend fun logout() = store.clear()
}
