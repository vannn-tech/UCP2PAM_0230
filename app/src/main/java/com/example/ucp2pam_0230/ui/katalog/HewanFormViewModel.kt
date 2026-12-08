package com.example.ucp2pam_0230.ui.katalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0230.R
import com.example.ucp2pam_0230.data.remote.HewanRequest
import com.example.ucp2pam_0230.data.repository.HewanRepository
import com.example.ucp2pam_0230.ui.navigation.ARG_ID
import com.example.ucp2pam_0230.ui.navigation.NO_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val namaError: Int? = null,
    val jenisError: Int? = null,
    val hargaError: Int? = null,
    val loading: Boolean = false,
    val loadError: String? = null,
    val saving: Boolean = false,
    val saveError: String? = null,
    val done: Boolean = false,
)

class HewanFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: HewanRepository,
) : ViewModel() {
    /** NO_ID berarti mode tambah; selain itu mode ubah. */
    private val id: Int = savedStateHandle[ARG_ID] ?: NO_ID
    val isEdit: Boolean = id != NO_ID

    private val _state = MutableStateFlow(HewanFormUiState(loading = isEdit))
    val state: StateFlow<HewanFormUiState> = _state.asStateFlow()

    init {
        if (isEdit) load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, loadError = null) }
            repo.getById(id)
                .onSuccess { h ->
                    _state.update {
                        it.copy(
                            loading = false,
                            nama = h.nama,
                            jenis = h.jenis,
                            tanggalLahir = h.tanggalLahir?.take(10).orEmpty(),
                            harga = h.harga.toString(),
                            status = h.status,
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, loadError = e.message) } }
        }
    }

    fun onNama(v: String) = _state.update { it.copy(nama = v, namaError = null, saveError = null) }
    fun onJenis(v: String) = _state.update { it.copy(jenis = v, jenisError = null, saveError = null) }
    fun onTanggalLahir(v: String) = _state.update { it.copy(tanggalLahir = v, saveError = null) }
    fun onHarga(v: String) = _state.update { it.copy(harga = v.filter(Char::isDigit), hargaError = null, saveError = null) }
    fun onStatus(v: String) = _state.update { it.copy(status = v, saveError = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val namaError = if (s.nama.isBlank()) R.string.err_required else null
        val jenisError = if (s.jenis.isBlank()) R.string.err_required else null
        val harga = s.harga.toIntOrNull()
        val hargaError = when {
            s.harga.isBlank() -> R.string.err_required
            harga == null || harga <= 0 -> R.string.err_harga_invalid
            else -> null
        }
        if (namaError != null || jenisError != null || hargaError != null || harga == null) {
            _state.update { it.copy(namaError = namaError, jenisError = jenisError, hargaError = hargaError) }
            return
        }
        val request = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = s.tanggalLahir.ifBlank { null },
            harga = harga,
            status = s.status,
        )
        viewModelScope.launch {
            _state.update { it.copy(saving = true, saveError = null) }
            val result = if (isEdit) repo.update(id, request) else repo.create(request)
            result
                .onSuccess { _state.update { it.copy(saving = false, done = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, saveError = e.message) } }
        }
    }
}
