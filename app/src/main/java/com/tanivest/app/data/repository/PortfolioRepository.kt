package com.tanivest.app.data.repository

import com.tanivest.app.data.local.PortfolioDao
import com.tanivest.app.data.local.PortfolioEntity
import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.data.model.PortfolioResponse
import com.tanivest.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow

class PortfolioRepository(private val dao: PortfolioDao) {

    private val db = SupabaseClient.client.postgrest

    fun getLocalPortfolio(email: String): Flow<List<PortfolioEntity>> {
        return dao.getPortfolioByEmail(email)
    }

    suspend fun fetchPortfolios(email: String): Pair<List<PortfolioEntity>, Boolean> {
        return try {
            val remotePortfolios = db["portfolios"]
                .select(Columns.ALL) {
                    filter { eq("user_email", email) }
                }
                .decodeList<PortfolioResponse>()

            if (remotePortfolios.isEmpty()) {
                dao.deleteByEmail(email)
                return Pair(emptyList(), true)
            }

            val entities = remotePortfolios.mapNotNull { portfolio ->
                try {
                    val project = db["projects"]
                        .select(Columns.ALL) {
                            filter { eq("id", portfolio.projectId) }
                        }
                        .decodeSingleOrNull<FundingResponse>()

                    PortfolioEntity(
                        id              = portfolio.id,
                        userEmail       = portfolio.userEmail,
                        projectId       = portfolio.projectId,
                        lotsOwned       = portfolio.lotsOwned,
                        totalInvestment = portfolio.totalInvestment,
                        projectTitle    = project?.title ?: "",
                        projectCategory = project?.category ?: "",
                        projectLocation = project?.location ?: "",
                        pricePerLot     = project?.pricePerLot ?: 0L,
                        roiPercentage   = project?.roiPercentage ?: 0f,
                        tenorMonths     = project?.tenorMonths ?: 0,
                        mentorName      = project?.mentorName ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }

            dao.deleteByEmail(email)
            dao.insertAll(entities)
            Pair(entities, true)

        } catch (e: Exception) {
            val cached = dao.getCachedPortfolios(email)
            Pair(cached, false)
        }
    }

    suspend fun getTotalInvestment(email: String): Long {
        return dao.getTotalInvestment(email) ?: 0L
    }
}
