package com.example.ucp2pam_0230.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Auth ----------

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val username: String, val email: String, val password: String)

@Serializable
data class UserDto(val id: String, val username: String)

/** Balasan login: { message, token, user } (token berada di level paling atas). */
@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String? = null,
    val user: UserDto? = null,
)

// ---------- Umum ----------

/** Bentuk balasan sederhana, juga dipakai untuk membaca pesan galat dari server. */
@Serializable
data class MessageResponse(
    val message: String? = null,
    val errors: List<FieldError>? = null,
)

@Serializable
data class FieldError(val msg: String? = null)

// ---------- Hewan (katalog) ----------

@Serializable
data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String,
)

@Serializable
data class HewanResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: HewanDto? = null,
)

@Serializable
data class HewanListResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: List<HewanDto> = emptyList(),
)
