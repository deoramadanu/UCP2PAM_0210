package com.ternakku.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ternakku.app.data.repository.ApiResult
import com.ternakku.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val email: String = "",
    val baseUrl: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = authRepository.isLoggedIn(),
            username = authRepository.getCurrentUsername(),
            email = authRepository.getCurrentEmail(),
            baseUrl = authRepository.getBaseUrl()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Masukkan alamat email yang valid") }
            return
        }
        if (password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Password wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val result = authRepository.login(cleanEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            username = result.data.username,
                            email = result.data.email ?: cleanEmail,
                            errorMessage = null,
                            successMessage = result.message ?: "Login berhasil"
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val cleanUser = username.trim()
        val cleanEmail = email.trim()

        when {
            cleanUser.length < 3 -> {
                _uiState.update { it.copy(errorMessage = "Username minimal 3 karakter") }
                return
            }
            cleanUser.contains(" ") -> {
                _uiState.update { it.copy(errorMessage = "Username tidak boleh mengandung spasi") }
                return
            }
            cleanEmail.isBlank() || !cleanEmail.contains("@") -> {
                _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
                return
            }
            password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "Password minimal 8 karakter") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    registerSuccess = false
                )
            }
            when (val result = authRepository.register(cleanUser, cleanEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true,
                            successMessage = result.message ?: "Registrasi berhasil! Silakan login."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun updateBaseUrl(newUrl: String) {
        authRepository.saveBaseUrl(newUrl)
        _uiState.update {
            it.copy(
                baseUrl = authRepository.getBaseUrl(),
                successMessage = "URL server diperbarui ke ${authRepository.getBaseUrl()}"
            )
        }
    }

    fun logout(expiredMessage: String? = null) {
        authRepository.logout()
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                username = "",
                email = "",
                isLoading = false,
                errorMessage = expiredMessage,
                successMessage = if (expiredMessage == null) "Berhasil keluar dari akun" else null
            )
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                successMessage = null,
                registerSuccess = false
            )
        }
    }
}
