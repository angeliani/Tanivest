package com.tanivest.app.data.repository

import com.tanivest.app.data.model.ProfileResponse
import com.tanivest.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ProfileRepository {

    private val db   = SupabaseClient.client.postgrest
    private val auth = SupabaseClient.client.auth

    private fun getCurrentUserId(): String {
        return auth.currentUserOrNull()?.id
            ?: throw Exception("Sesi tidak ditemukan. Silakan login ulang.")
    }

    suspend fun getProfile(email: String): ProfileResponse? {
        return try {
            val userId = try { getCurrentUserId() } catch (e: Exception) { null }

            if (userId != null) {
                db["profiles"]
                    .select(Columns.ALL) {
                        filter { eq("id", userId) }
                    }
                    .decodeSingleOrNull<ProfileResponse>()
            } else {
                db["profiles"]
                    .select(Columns.ALL) {
                        filter { eq("email", email) }
                    }
                    .decodeSingleOrNull<ProfileResponse>()
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateSaldo(email: String, newSaldo: Long): Boolean {
        return try {
            val userId = getCurrentUserId()
            db["profiles"].update(
                buildJsonObject { put("saldo", newSaldo) }
            ) {
                filter { eq("id", userId) }
            }
            true
        } catch (e: Exception) {
            // Fallback update by email jika UUID gagal
            try {
                db["profiles"].update(
                    buildJsonObject { put("saldo", newSaldo) }
                ) {
                    filter { eq("email", email) }
                }
                true
            } catch (e2: Exception) {
                false
            }
        }
    }
}
