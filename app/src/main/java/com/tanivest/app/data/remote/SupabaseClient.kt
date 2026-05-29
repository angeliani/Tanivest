package com.tanivest.app.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {

    private const val SUPABASE_URL = "https://rhwmeuxjkjqiuafruxft.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InJod21ldXhqa2pxaXVhZnJ1eGZ0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzk1OTcwMTMsImV4cCI6MjA5NTE3MzAxM30.zfRzCbswwLbtjR4wmWrscHmVbfKU2_AASxkHCrpdPgI"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
    }
}