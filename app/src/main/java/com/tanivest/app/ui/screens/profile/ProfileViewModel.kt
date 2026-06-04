package com.tanivest.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.repository.AuthRepository
import com.tanivest.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Success(
            val email: String,
            val name: String,
            val saldo: Long
        ) : UiState
        data class Error(val message: String) : UiState
    }

    private val authRepo    = AuthRepository()
    private val profileRepo = ProfileRepository()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val email   = authRepo.requireCurrentUserEmail()
                val name    = authRepo.getCurrentUserName()
                val profile = profileRepo.getProfile(email)
                _uiState.value = UiState.Success(
                    email = email,
                    name  = name.ifBlank {
                        if (email.contains("@")) email.substringBefore("@") else "Pengguna"
                    },
                    saldo = profile?.saldo ?: 0L
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Gagal memuat profil")
            }
        }
    }
}