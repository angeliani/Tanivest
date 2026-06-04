package com.tanivest.app.ui.screens.detail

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

class DetailViewModel : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Success(val project: FundingResponse, val saldo: Long) : UiState
        data class Error(val message: String) : UiState
    }

    private val fundingRepo = FundingRepository()
    private val profileRepo = ProfileRepository()
    private val authRepo    = AuthRepository()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadProject(projectId: Long) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val project = fundingRepo.getProjectById(projectId)
                    ?: throw Exception("Proyek tidak ditemukan")
                val email   = authRepo.getCurrentUserEmail()
                val profile = profileRepo.getProfile(email)
                _uiState.value = UiState.Success(project, profile?.saldo ?: 0L)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Gagal memuat proyek")
            }
        }
    }
}
