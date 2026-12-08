package com.example.ucp2pam_0230.data.remote

import com.example.ucp2pam_0230.data.local.SessionStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkConfig {
    /**
     * Alamat backend.
     * - Emulator Android : http://10.0.2.2:3000/
     * - Perangkat fisik  : http://<IP-laptop>:3000/ (satu jaringan Wi-Fi dengan laptop)
     */
    const val BASE_URL = "http://localhost:3000/"
    const val TIMEOUT_SECONDS = 15L
}

class NetworkModule(sessionStore: SessionStore) {
    private val json = Json { ignoreUnknownKeys = true }

    // Level BASIC: hanya baris permintaan, agar password dan token tidak masuk log
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionStore))
        .addInterceptor(logging)
        .connectTimeout(NetworkConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(NetworkConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(NetworkConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(NetworkConfig.BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)
}

/**
 * Menyertakan JWT pada setiap permintaan (header Authorization: Bearer).
 * Bila server menolak token (401/403) pada endpoint selain auth, sesi dihapus
 * sehingga aplikasi otomatis kembali ke layar Login.
 */
class AuthInterceptor(private val store: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = runBlocking { store.current()?.token }
        val newRequest = if (token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        val response = chain.proceed(newRequest)
        val isAuthEndpoint = request.url.encodedPath.contains("/auth/")
        if (token != null && !isAuthEndpoint && (response.code == 401 || response.code == 403)) {
            runBlocking { store.clear() }
        }
        return response
    }
}
