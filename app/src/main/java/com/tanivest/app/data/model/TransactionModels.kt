package com.tanivest.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionRequest(
    @SerialName("user_email") val userEmail: String,
    @SerialName("transaction_type") val transactionType: String,
    @SerialName("amount") val amount: Long
)

@Serializable
data class TransactionResponse(
    @SerialName("id") val id: Long = 0L,
    @SerialName("user_email") val userEmail: String = "",
    @SerialName("transaction_type") val transactionType: String = "",
    @SerialName("amount") val amount: Long = 0L,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class PortfolioResponse(
    @SerialName("id") val id: Long = 0L,
    @SerialName("user_email") val userEmail: String = "",
    @SerialName("project_id") val projectId: Long = 0L,
    @SerialName("lots_owned") val lotsOwned: Int = 0,
    @SerialName("total_investment") val totalInvestment: Long = 0L
)
