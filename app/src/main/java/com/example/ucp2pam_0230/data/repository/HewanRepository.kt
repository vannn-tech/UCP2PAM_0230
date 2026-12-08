package com.example.ucp2pam_0230.data.repository

import com.example.ucp2pam_0230.data.remote.ApiService
import com.example.ucp2pam_0230.data.remote.HewanDto
import com.example.ucp2pam_0230.data.remote.HewanRequest

class HewanRepository(private val api: ApiService) {
    suspend fun getAll(): Result<List<HewanDto>> = apiCall { api.getHewan().data }

    suspend fun getById(id: Int): Result<HewanDto> = apiCall {
        api.getHewanById(id).data ?: throw ApiException("Hewan tidak ditemukan")
    }

    suspend fun create(request: HewanRequest): Result<Unit> = apiCall {
        api.createHewan(request)
        Unit
    }

    suspend fun update(id: Int, request: HewanRequest): Result<Unit> = apiCall {
        api.updateHewan(id, request)
        Unit
    }

    suspend fun delete(id: Int): Result<Unit> = apiCall {
        api.deleteHewan(id)
        Unit
    }
}
