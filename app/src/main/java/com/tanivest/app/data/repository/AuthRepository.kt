package com.tanivest.app.data.repository

import com.tanivest.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.delay
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class AuthRepository {

    private val auth = SupabaseClient.client.auth
    private val db   = SupabaseClient.client.postgrest

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ) {
        // daftarkan user di Supabase Auth
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject {
                put("full_name", JsonPrimitive(fullName))
            }
        }

        // menunggu agar session Auth selesai dibuat
        delay(500L)

        // ambil UUID user yang baru saja dibuat
        val userId = try { getCurrentUserId() } catch (e: Exception) { null }

        // INSERT baris profil ke tabel profiles
        try {
            if (userId != null) {
                db["profiles"].insert(
                    buildJsonObject {
                        put("id",    JsonPrimitive(userId))
                        put("email", JsonPrimitive(email))
                        put("saldo", JsonPrimitive(0L))
                    }
                )
            }
        } catch (e: Exception) {
        }
    }

    suspend fun login(email: String, password: String) {
        try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        } catch (e: Exception) {
            if (auth.currentSessionOrNull() == null) {
                throw e
            }
        }
    }

    suspend fun logout() {
        try {
            auth.signOut()
        } catch (e: Exception) {
        }
    }

    fun isLoggedIn(): Boolean {
        return auth.currentSessionOrNull() != null
    }

    // ambil UUID dari session Auth
    private fun getCurrentUserId(): String {
        return auth.currentUserOrNull()?.id
            ?: throw Exception("Sesi tidak ditemukan. Silakan login ulang.")
    }

    fun getCurrentUserName(): String {
        val metadata = auth.currentUserOrNull()?.userMetadata
        return try {
            val name = metadata?.get("full_name")
                ?.toString()
                ?.removeSurrounding("\"")
                ?.trim()
            if (!name.isNullOrBlank()) name
            else {
                // ambil dari email sebelum '@'
                val emailValue = auth.currentUserOrNull()?.email ?: ""
                if (emailValue.contains("@")) emailValue.substringBefore("@") else "Pengguna"
            }
        } catch (e: Exception) {
            val emailValue = auth.currentUserOrNull()?.email ?: ""
            if (emailValue.contains("@")) emailValue.substringBefore("@") else "Pengguna"
        }
    }

    fun getCurrentUserEmail(): String {
        return auth.currentUserOrNull()?.email ?: ""
    }

    suspend fun requireCurrentUserEmail(): String {
        repeat(3) { attempt ->
            val email = auth.currentUserOrNull()?.email
            if (!email.isNullOrBlank()) return email
            if (attempt < 2) delay(300L)
        }
        throw Exception("Sesi pengguna tidak ditemukan. Silakan login ulang.")
    }
}