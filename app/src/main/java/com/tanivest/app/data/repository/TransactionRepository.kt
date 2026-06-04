package com.tanivest.app.data.repository

import android.util.Log
import com.tanivest.app.data.model.PortfolioResponse
import com.tanivest.app.data.model.TransactionRequest
import com.tanivest.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable

@Serializable
data class PortfolioInsertRequest(
    val user_email: String,
    val project_id: Long,
    val lots_owned: Int,
    val total_investment: Long
)

@Serializable
data class PortfolioUpdateRequest(
    val lots_owned: Int,
    val total_investment: Long
)

class TransactionRepository {

    private val db = SupabaseClient.client.postgrest

    private val portfolioTableName = "portfolios"

    suspend fun insertTransaction(request: TransactionRequest): Boolean {
        return try {
            db["transactions"].insert(request)
            true
        } catch (e: Exception) {
            Log.e("TransactionRepo", "Insert Transaction Error: ${e.message}")
            false
        }
    }

    suspend fun getPortfolioByEmail(email: String): List<PortfolioResponse> {
        return try {
            db[portfolioTableName]
                .select(Columns.ALL) {
                    filter {
                        eq("user_email", email)
                    }
                }
                .decodeList<PortfolioResponse>()
        } catch (e: Exception) {
            Log.e("TransactionRepo", "Get Portfolio Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun upsertPortfolio(
        userEmail: String,
        projectId: Long,
        lotsToAdd: Int,
        investmentAmount: Long
    ): Boolean {
        return try {
            val existing = db[portfolioTableName]
                .select(Columns.ALL) {
                    filter {
                        eq("user_email", userEmail)
                        eq("project_id", projectId)
                    }
                }
                .decodeSingleOrNull<PortfolioResponse>()

            if (existing != null) {
                db[portfolioTableName].update(
                    PortfolioUpdateRequest(
                        lots_owned = existing.lotsOwned + lotsToAdd,
                        total_investment = existing.totalInvestment + investmentAmount
                    )
                ) {
                    filter {
                        eq("user_email", userEmail)
                        eq("project_id", projectId)
                    }
                }
            } else {
                db[portfolioTableName].insert(
                    PortfolioInsertRequest(
                        user_email = userEmail,
                        project_id = projectId,
                        lots_owned = lotsToAdd,
                        total_investment = investmentAmount
                    )
                )
            }
            true
        } catch (e: Exception) {
            Log.e("TransactionRepo", "Upsert Portfolio Error: ${e.message}")
            false
        }
    }
}