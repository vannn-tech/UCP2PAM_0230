package com.example.ucp2pam_0230.ui.katalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0230.data.remote.HewanDto
import com.example.ucp2pam_0230.data.repository.HewanRepository
import com.example.ucp2pam_0230.ui.components.UiState
import com.example.ucp2pam_0230.ui.navigation.ARG_ID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val hewan: UiState<HewanDto> = UiState.Loading,
    val deleting: Boolean = false,
    val deleteError: String? = null,
    val deleted: Boolean = false,
)

class HewanDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repo: HewanRepository,
) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[ARG_ID])

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            // Jangan kembali ke spinner bila data sudah tampil (misalnya saat refresh setelah edit)
            if (_state.value.hewan !is UiState.Success) _state.update { it.copy(hewan = UiState.Loading) }
            repo.getById(id)
                .onSuccess { h -> _state.update { it.copy(hewan = UiState.Success(h)) } }
                .onFailure { e -> _state.update { it.copy(hewan = UiState.Error(e.message.orEmpty())) } }
        }
    }

    fun delete() {
        if (_state.value.deleting) return
        viewModelScope.launch {
            _state.update { it.copy(deleting = true, deleteError = null) }
            repo.delete(id)
                .onSuccess { _state.update { it.copy(deleting = false, deleted = true) } }
                .onFailure { e -> _state.update { it.copy(deleting = false, deleteError = e.message) } }
        }
    }

    fun clearDeleteError() = _state.update { it.copy(deleteError = null) }
}
