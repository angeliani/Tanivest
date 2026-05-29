package com.tanivest.app.data.model

data class ProjectModel(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val imageUrl: String = "",
    val pricePerLot: Long = 0L,
    val totalLots: Int = 0,
    val lotsSold: Int = 0,
    val roiPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val supervisorName: String = "",
    val supervisorImageUrl: String = "",
    val category: String = "",
    val description: String = "",
    val landArea: String = "",
    val address: String = "",
    val status: String = "active"
)

data class UserModel(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val balance: Long = 0L,
    val totalInvestment: Long = 0L,
    val totalDividend: Long = 0L,
    val isPremium: Boolean = false
)

data class TransactionModel(
    val id: String = "",
    val userId: String = "",
    val projectId: String = "",
    val projectTitle: String = "",
    val lotsCount: Int = 0,
    val totalAmount: Long = 0L,
    val type: String = "",
    val status: String = "",
    val createdAt: String = ""
)

data class PortfolioItem(
    val projectId: String = "",
    val projectTitle: String = "",
    val projectImageUrl: String = "",
    val supervisorName: String = "",
    val lotsOwned: Int = 0,
    val totalInvestment: Long = 0L,
    val estimatedDividend: Long = 0L,
    val status: String = "active"
)
