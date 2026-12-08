package com.example.ucp2pam_0230.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0230.R
import com.example.ucp2pam_0230.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val usernameError: Int? = null,
    val emailError: Int? = null,
    val passwordError: Int? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val done: Boolean = false,
)

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onUsername(v: String) = _state.update { it.copy(username = v, usernameError = null, error = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null, error = null) }

    fun submit() {
        val s = _state.value
        if (s.loading) return
        // Aturan sama dengan validasi di backend: username min 3 tanpa spasi, password min 8
        val usernameError = when {
            s.username.isBlank() -> R.string.err_required
            s.username.trim().length < 3 -> R.string.err_username_short
            s.username.any { it.isWhitespace() } -> R.string.err_username_space
            else -> null
        }
        val emailError = when {
            s.email.isBlank() -> R.string.err_required
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> R.string.err_email_invalid
            else -> null
        }
        val passwordError = when {
            s.password.isEmpty() -> R.string.err_required
            s.password.length < 8 -> R.string.err_password_short
            else -> null
        }
        if (usernameError != null || emailError != null || passwordError != null) {
            _state.update {
                it.copy(usernameError = usernameError, emailError = emailError, passwordError = passwordError)
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.register(s.username, s.email, s.password)
                .onSuccess { _state.update { it.copy(loading = false, done = true) } }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message) } }
        }
    }
}
