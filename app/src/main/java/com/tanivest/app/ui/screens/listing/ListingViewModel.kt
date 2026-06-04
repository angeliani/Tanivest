package com.tanivest.app.ui.screens.listing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.data.repository.FundingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ListingViewModel : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Success(val projects: List<FundingResponse>) : UiState
        data class Error(val message: String) : UiState
    }

    private val fundingRepo = FundingRepository()

    private val _uiState     = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _searchQuery    = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private var allProjects: List<FundingResponse> = emptyList()

    val categories = listOf("Semua", "Pertanian", "Perkebunan", "Peternakan")

    init {
        loadProjects()
    }

    fun loadProjects() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                allProjects = fundingRepo.getAllProjects()
                applyFilters()
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Gagal memuat proyek")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        applyFilters()
    }

    private fun applyFilters() {
        val query    = _searchQuery.value.lowercase().trim()
        val category = _selectedCategory.value

        val filtered = allProjects.filter { project ->
            val matchesSearch   = query.isEmpty() || project.title.lowercase().contains(query)
            val matchesCategory = category == "Semua" || project.category == category
            matchesSearch && matchesCategory
        }
        _uiState.value = UiState.Success(filtered)
    }

    fun retry() = loadProjects()
}
