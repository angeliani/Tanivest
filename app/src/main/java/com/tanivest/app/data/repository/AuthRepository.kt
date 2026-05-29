package com.tanivest.app.data.repository

import com.tanivest.app.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class AuthRepository {

    private val auth = SupabaseClient.client.auth

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ) {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject {
                put("full_name", JsonPrimitive(fullName))
            }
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
        auth.signOut()
    }

    fun isLoggedIn(): Boolean {
        return auth.currentSessionOrNull() != null
    }

    fun getCurrentUserName(): String {
        val metadata = auth.currentUserOrNull()?.userMetadata
        return try {
            metadata?.get("full_name")
                ?.toString()
                ?.removeSurrounding("\"")
                ?: "Pengguna"
        } catch (e: Exception) {
            "Pengguna"
        }
    }

    fun getCurrentUserEmail(): String {
        return auth.currentUserOrNull()?.email ?: ""
    }
}
