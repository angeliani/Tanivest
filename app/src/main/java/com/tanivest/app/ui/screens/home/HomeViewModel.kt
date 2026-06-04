package com.tanivest.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.data.repository.AuthRepository
import com.tanivest.app.data.repository.FundingRepository
import com.tanivest.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Success(
            val userName: String,
            val balance: Long,
            val balanceChangePercent: Double,
            val popularFundings: List<FundingResponse>,
            val hasNotification: Boolean = false
        ) : UiState
        data class Error(val message: String) : UiState
    }

    private val authRepo    = AuthRepository()
    private val profileRepo = ProfileRepository()
    private val fundingRepo = FundingRepository()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val email = authRepo.requireCurrentUserEmail()

                val rawName = authRepo.getCurrentUserName()
                val name    = rawName.ifBlank {
                    if (email.contains("@")) email.substringBefore("@") else "Pengguna"
                }

                val profile  = profileRepo.getProfile(email)
                val balance  = profile?.saldo ?: 0L
                val fundings = fundingRepo.getAllProjects()

                _uiState.value = UiState.Success(
                    userName             = name,
                    balance              = balance,
                    balanceChangePercent = 0.0,
                    popularFundings      = fundings,
                    hasNotification      = false
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun retry() = loadHomeData()
}