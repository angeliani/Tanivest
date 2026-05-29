package com.tanivest.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.model.Funding
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * HomeViewModel.kt — ViewModel untuk HomeScreen.
 * Path: app/src/main/java/com/tanivest/app/ui/screens/home/HomeViewModel.kt
 *
 * Menggunakan MVVM + StateFlow + sealed interface UiState.
 * Saat ini menggunakan dummy data. Nanti bisa diganti dengan
 * Repository + Supabase call tanpa mengubah HomeScreen.
 *
 * Kompatibel API 24+.
 */
class HomeViewModel : ViewModel() {

    // ── UiState ─────────────────────────────────────────────────────────────
    sealed interface UiState {
        object Loading : UiState
        data class Success(
            val userName: String,
            val balance: Long,
            val balanceChangePercent: Double,
            val popularFundings: List<Funding>
        ) : UiState
        data class Error(val message: String) : UiState
    }

    // ── StateFlow publik ─────────────────────────────────────────────────────
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // ── Init: muat data saat ViewModel pertama kali dibuat ──────────────────
    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            // Simulasi network delay agar Loading state terlihat
            delay(600L)
            _uiState.value = UiState.Success(
                userName            = "Felix",
                balance             = 1_600_000L,
                balanceChangePercent = 2.4,
                popularFundings     = getDummyFundings()
            )
        }
    }

    fun retry() = loadHomeData()

    // ── Dummy Data ───────────────────────────────────────────────────────────
    private fun getDummyFundings(): List<Funding> = listOf(
        Funding(
            id                 = "F001",
            title              = "Pertanian Padi",
            location           = "Jawa Barat, Indonesia",
            category           = "Pertanian",
            imageUrl           = "",
            pricePerLot        = 500_000L,
            totalLots          = 800,
            lotsSold           = 207,
            roiPerYear         = 6.01,
            apyPercentage      = 12.0,
            rating             = 4.8,
            supervisorName     = "Samsudin",
            supervisorImageUrl = "",
            supervisorRole     = "Pengawas Proyek",
            description        = "Pertanian yang berada di Jawa Barat berfokus pada hasil panen padi. " +
                                 "Memiliki sekitar 10 petani yang mengurus lahan pertanian ini dan " +
                                 "sedang membutuhkan pendanaan untuk melanjutkan siklus pertanian.",
            landArea           = "8 Hektar",
            address            = "Cipendawa, Kec. Pacet, Kab. Cianjur, Jawa Barat"
        ),
        Funding(
            id                 = "F002",
            title              = "Perkebunan Jagung",
            location           = "Jawa Timur, Indonesia",
            category           = "Perkebunan",
            imageUrl           = "",
            pricePerLot        = 750_000L,
            totalLots          = 600,
            lotsSold           = 412,
            roiPerYear         = 8.5,
            apyPercentage      = 14.0,
            rating             = 4.9,
            supervisorName     = "Siti Rahma",
            supervisorImageUrl = "",
            supervisorRole     = "Pengawas Proyek",
            description        = "Perkebunan jagung hibrida seluas 12 hektar di Jawa Timur. " +
                                 "Menggunakan teknologi smart farming untuk optimalisasi hasil panen.",
            landArea           = "12 Hektar",
            address            = "Kec. Kepanjen, Kab. Malang, Jawa Timur"
        ),
        Funding(
            id                 = "F003",
            title              = "Kebun Cabai Rawit",
            location           = "Jawa Tengah, Indonesia",
            category           = "Perkebunan",
            imageUrl           = "",
            pricePerLot        = 300_000L,
            totalLots          = 1_000,
            lotsSold           = 823,
            roiPerYear         = 10.2,
            apyPercentage      = 16.0,
            rating             = 4.7,
            supervisorName     = "Budi Santoso",
            supervisorImageUrl = "",
            supervisorRole     = "Mentor",
            description        = "Kebun cabai rawit organik di lereng Gunung Merbabu. " +
                                 "Permintaan pasar ekspor yang tinggi menjamin hasil panen terjual.",
            landArea           = "5 Hektar",
            address            = "Kec. Selo, Kab. Boyolali, Jawa Tengah"
        ),
        Funding(
            id                 = "F004",
            title              = "Sawah Organik",
            location           = "Bali, Indonesia",
            category           = "Pertanian",
            imageUrl           = "",
            pricePerLot        = 1_000_000L,
            totalLots          = 400,
            lotsSold           = 156,
            roiPerYear         = 7.8,
            apyPercentage      = 13.0,
            rating             = 5.0,
            supervisorName     = "I Wayan Agus",
            supervisorImageUrl = "",
            supervisorRole     = "Pengawas Proyek",
            description        = "Sawah organik bersertifikat internasional di Tabanan Bali. " +
                                 "Memasok beras premium ke restoran berbintang.",
            landArea           = "6 Hektar",
            address            = "Kec. Baturiti, Kab. Tabanan, Bali"
        )
    )
}
