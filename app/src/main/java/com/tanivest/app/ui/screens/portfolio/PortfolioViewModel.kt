package com.tanivest.app.ui.screens.portfolio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.local.DatabaseProvider
import com.tanivest.app.data.local.PortfolioEntity
import com.tanivest.app.data.repository.AuthRepository
import com.tanivest.app.data.repository.PortfolioRepository
import com.tanivest.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PortfolioViewModel(application: Application) : AndroidViewModel(application) {

    sealed interface UiState {
        object Loading : UiState
        data class Success(
            val portfolios: List<PortfolioEntity>,
            // Fix #5: totalInvestment di-sum dari daftar portofolio yang valid
            val totalInvestment: Long,
            val currentBalance: Long
            // Fix #6: isOffline dihapus — tidak ada lagi mode offline
        ) : UiState
        data class Error(val message: String) : UiState
    }

    private val dao           = DatabaseProvider.getDatabase(application).portfolioDao()
    private val portfolioRepo = PortfolioRepository(dao)
    private val profileRepo   = ProfileRepository()
    private val authRepo      = AuthRepository()

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadPortfolio()
    }

    fun loadPortfolio() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val email = authRepo.requireCurrentUserEmail()
                val (portfolios, _) = portfolioRepo.fetchPortfolios(email)
                val totalInvestment = portfolios.sumOf { it.totalInvestment }
                val profile = try { profileRepo.getProfile(email) } catch (e: Exception) { null }

                _uiState.value = UiState.Success(
                    portfolios      = portfolios,
                    totalInvestment = totalInvestment,
                    currentBalance  = profile?.saldo ?: 0L
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Gagal memuat portofolio")
            }
        }
    }

    fun refresh() = loadPortfolio()
}