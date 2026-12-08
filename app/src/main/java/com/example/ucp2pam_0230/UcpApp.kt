package com.example.ucp2pam_0230

import android.app.Application
import com.example.ucp2pam_0230.data.local.SessionStore
import com.example.ucp2pam_0230.data.remote.NetworkModule
import com.example.ucp2pam_0230.data.repository.AuthRepository
import com.example.ucp2pam_0230.data.repository.HewanRepository

/** Wadah dependensi sederhana (tanpa library DI). */
class AppContainer(app: Application) {
    val sessionStore = SessionStore(app)
    private val network = NetworkModule(sessionStore)
    val authRepository = AuthRepository(network.api, sessionStore)
    val hewanRepository = HewanRepository(network.api)
}

class UcpApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
