package com.example.ucp2pam_0230.ui.katalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0230.data.remote.HewanDto
import com.example.ucp2pam_0230.data.repository.AuthRepository
import com.example.ucp2pam_0230.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KatalogUiState(
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val error: String? = null,
    val items: List<HewanDto> = emptyList(),
    val query: String = "",
) {
    /** Hasil pencarian: backend tidak punya endpoint cari, jadi disaring di aplikasi. */
    val visible: List<HewanDto>
        get() = if (query.isBlank()) {
            items
        } else {
            items.filter {
                it.nama.contains(query.trim(), ignoreCase = true) ||
                    it.jenis.contains(query.trim(), ignoreCase = true)
            }
        }
}

class KatalogViewModel(
    private val hewanRepo: HewanRepository,
    private val authRepo: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(KatalogUiState())
    val state: StateFlow<KatalogUiState> = _state.asStateFlow()

    fun onQuery(v: String) = _state.update { it.copy(query = v) }

    /** Memuat ulang daftar. Spinner penuh hanya pada pemuatan pertama. */
    fun reload() {
        viewModelScope.launch {
            _state.update { it.copy(refreshing = it.items.isNotEmpty(), loading = it.items.isEmpty(), error = null) }
            hewanRepo.getAll()
                .onSuccess { list ->
                    _state.update { it.copy(loading = false, refreshing = false, items = list, error = null) }
                }
                .onFailure { e ->
                    _state.update { it.copy(loading = false, refreshing = false, error = e.message) }
                }
        }
    }

    fun logout() {
        viewModelScope.launch { authRepo.logout() }
    }
}
