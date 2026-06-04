package com.tanivest.app.data.repository

import com.tanivest.app.data.model.FundingResponse
import com.tanivest.app.data.remote.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.put

class FundingRepository {

    private val db = SupabaseClient.client.postgrest

    suspend fun getAllProjects(): List<FundingResponse> {
        return try {
            db["projects"]
                .select(Columns.ALL)
                .decodeList<FundingResponse>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getProjectById(id: Long): FundingResponse? {
        return try {
            db["projects"]
                .select(Columns.ALL) {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingleOrNull<FundingResponse>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun incrementSoldLots(projectId: Long, additionalLots: Int): Boolean {
        return try {
            val current = getProjectById(projectId) ?: return false
            val newSoldLots = current.soldLots + additionalLots
            db["projects"].update(
                value = kotlinx.serialization.json.buildJsonObject {
                    put("sold_lots", newSoldLots)
                }
            ) {
                filter {
                    eq("id", projectId)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
