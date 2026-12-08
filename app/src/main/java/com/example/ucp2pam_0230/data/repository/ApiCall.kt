package com.example.ucp2pam_0230.data.repository

import com.example.ucp2pam_0230.data.remote.MessageResponse
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

private val errorJson = Json { ignoreUnknownKeys = true }

/** Galat yang pesannya siap ditampilkan kepada pengguna. */
class ApiException(message: String, val code: Int = 0) : Exception(message)

private fun HttpException.toApiException(): ApiException {
    val body = try {
        response()?.errorBody()?.string()
    } catch (e: IOException) {
        null
    }
    val parsed = try {
        if (body.isNullOrBlank()) null else errorJson.decodeFromString<MessageResponse>(body)
    } catch (e: Exception) {
        null
    }
    // Server mengirim { message } atau, untuk validasi, { errors: [{ msg }] }
    val text = parsed?.message?.takeIf { it.isNotBlank() }
        ?: parsed?.errors?.mapNotNull { it.msg }?.joinToString("\n")?.takeIf { it.isNotBlank() }
        ?: "Terjadi kesalahan (kode ${code()})"
    return ApiException(text, code())
}

private fun Throwable.toUserFacing(): Throwable = when (this) {
    is ApiException -> this
    is HttpException -> toApiException()
    is IOException -> ApiException("Tidak dapat terhubung ke server. Pastikan backend berjalan.")
    else -> ApiException(message ?: "Terjadi kesalahan tak terduga")
}

/** Menjalankan pemanggilan API dan membungkus hasilnya sebagai Result. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.toUserFacing())
    }
