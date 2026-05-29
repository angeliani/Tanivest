package com.tanivest.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    sealed interface AuthUiState {
        object Idle : AuthUiState
        object Loading : AuthUiState
        data class Success(val message: String) : AuthUiState
        data class Error(val message: String) : AuthUiState
    }

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(repository.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    fun login(email: String, password: String) {
        // Validasi dasar
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email dan password tidak boleh kosong")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Password minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                repository.login(email.trim(), password)
                _isLoggedIn.value = true
                _uiState.value = AuthUiState.Success("Login berhasil")
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("Invalid login credentials", ignoreCase = true) == true ->
                        "Email atau password salah. Coba lagi."
                    e.message?.contains("Email not confirmed", ignoreCase = true) == true ->
                        "Email belum diverifikasi. Cek inbox kamu."
                    e.message?.contains("network", ignoreCase = true) == true ->
                        "Tidak ada koneksi internet. Coba lagi."
                    else -> "Login gagal: ${e.message ?: "Coba lagi."}"
                }
                _uiState.value = AuthUiState.Error(msg)
            }
        }
    }

    fun register(fullName: String, email: String, password: String) {
        // Validasi dasar
        if (fullName.isBlank()) {
            _uiState.value = AuthUiState.Error("Nama lengkap tidak boleh kosong")
            return
        }
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = AuthUiState.Error("Format email tidak valid")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Password minimal 6 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                repository.register(fullName.trim(), email.trim(), password)
                _uiState.value = AuthUiState.Success("Registrasi berhasil! Cek email untuk verifikasi.")
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("already registered", ignoreCase = true) == true ->
                        "Email sudah terdaftar. Silakan login."
                    e.message?.contains("network", ignoreCase = true) == true ->
                        "Tidak ada koneksi internet. Coba lagi."
                    else -> "Registrasi gagal: ${e.message ?: "Coba lagi."}"
                }
                _uiState.value = AuthUiState.Error(msg)
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
