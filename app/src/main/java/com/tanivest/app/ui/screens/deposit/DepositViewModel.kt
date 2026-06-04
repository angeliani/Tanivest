package com.tanivest.app.ui.screens.deposit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.model.TransactionRequest
import com.tanivest.app.data.repository.AuthRepository
import com.tanivest.app.data.repository.ProfileRepository
import com.tanivest.app.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DepositViewModel : ViewModel() {

    sealed interface DepositState {
        object Idle : DepositState
        object Processing : DepositState
        data class Success(val newBalance: Long) : DepositState
        data class Error(val message: String) : DepositState
    }

    private val authRepo        = AuthRepository()
    private val profileRepo     = ProfileRepository()
    private val transactionRepo = TransactionRepository()

    private val _depositState = MutableStateFlow<DepositState>(DepositState.Idle)
    val depositState: StateFlow<DepositState> = _depositState.asStateFlow()

    private val _currentBalance = MutableStateFlow(0L)
    val currentBalance: StateFlow<Long> = _currentBalance.asStateFlow()

    init {
        loadBalance()
    }

    private fun loadBalance() {
        viewModelScope.launch {
            try {
                val email   = authRepo.getCurrentUserEmail()
                val profile = profileRepo.getProfile(email)
                _currentBalance.value = profile?.saldo ?: 0L
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    fun deposit(amount: Long) {
        if (amount <= 0) {
            _depositState.value = DepositState.Error("Nominal harus lebih dari 0")
            return
        }
        viewModelScope.launch {
            _depositState.value = DepositState.Processing
            try {
                val email      = authRepo.getCurrentUserEmail()
                val profile    = profileRepo.getProfile(email)
                    ?: throw Exception("Profil tidak ditemukan")
                val newBalance = profile.saldo + amount

                profileRepo.updateSaldo(email, newBalance)
                transactionRepo.insertTransaction(
                    TransactionRequest(
                        userEmail       = email,
                        transactionType = "DEPOSIT",
                        amount          = amount
                    )
                )
                _currentBalance.value = newBalance
                _depositState.value   = DepositState.Success(newBalance)
            } catch (e: Exception) {
                _depositState.value = DepositState.Error(e.message ?: "Deposit gagal")
            }
        }
    }

    fun resetState() {
        _depositState.value = DepositState.Idle
    }
}
