package com.tanivest.app.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.data.model.TransactionRequest
import com.tanivest.app.data.repository.AuthRepository
import com.tanivest.app.data.repository.FundingRepository
import com.tanivest.app.data.repository.ProfileRepository
import com.tanivest.app.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckoutViewModel : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Ready(val project: FundingResponse, val saldo: Long) : UiState
        data class Error(val message: String) : UiState
    }

    sealed interface PaymentState {
        object Idle : PaymentState
        object Processing : PaymentState
        object Success : PaymentState
        data class Error(val message: String) : PaymentState
    }

    private val fundingRepo     = FundingRepository()
    private val profileRepo     = ProfileRepository()
    private val transactionRepo = TransactionRepository()
    private val authRepo        = AuthRepository()

    private val _uiState      = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

    fun loadProject(projectId: Long) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val project = fundingRepo.getProjectById(projectId)
                    ?: throw Exception("Proyek tidak ditemukan")
                val email   = authRepo.getCurrentUserEmail()
                val profile = profileRepo.getProfile(email)
                _uiState.value = UiState.Ready(project, profile?.saldo ?: 0L)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Gagal memuat data")
            }
        }
    }

    fun confirmPayment(projectId: Long, lotsCount: Int) {
        viewModelScope.launch {
            _paymentState.value = PaymentState.Processing
            try {
                val email   = authRepo.getCurrentUserEmail()
                val profile = profileRepo.getProfile(email)
                    ?: throw Exception("Profil tidak ditemukan")
                val project = fundingRepo.getProjectById(projectId)
                    ?: throw Exception("Proyek tidak ditemukan")

                val totalCost = project.pricePerLot * lotsCount

                if (project.lotsAvailable < lotsCount) {
                    _paymentState.value = PaymentState.Error("Lot yang tersedia tidak mencukupi")
                    return@launch
                }

                if (profile.saldo < totalCost) {
                    _paymentState.value = PaymentState.Error("Saldo tidak mencukupi. Silakan deposit terlebih dahulu.")
                    return@launch
                }

                // 1. Catat transaksi riwayat
                val txSuccess = transactionRepo.insertTransaction(
                    TransactionRequest(
                        userEmail       = email,
                        transactionType = "BELI_LOT",
                        amount          = totalCost
                    )
                )
                if (!txSuccess) throw Exception("Gagal mencatat transaksi ke database")

                // 2. Update / buat portfolio
                val portoSuccess = transactionRepo.upsertPortfolio(
                    userEmail        = email,
                    projectId        = projectId,
                    lotsToAdd        = lotsCount,
                    investmentAmount = totalCost
                )
                if (!portoSuccess) throw Exception("Gagal memperbarui data portofolio. Cek nama tabel di Supabase!")

                // 3. Tambah sold_lots di proyek
                fundingRepo.incrementSoldLots(projectId, lotsCount)

                // 4. Kurangi saldo user terakhir
                val saldoSuccess = profileRepo.updateSaldo(email, profile.saldo - totalCost)
                if (!saldoSuccess) throw Exception("Gagal memotong saldo profil")

                _paymentState.value = PaymentState.Success

            } catch (e: Exception) {
                _paymentState.value = PaymentState.Error(e.message ?: "Transaksi gagal diproses")
            }
        }
    }

    fun resetPaymentState() {
        _paymentState.value = PaymentState.Idle
    }
}
