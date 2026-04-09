package com.gamblechat.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseProvider {

    private const val SUPABASE_URL = "https://kpnpbxlqxrmwsreepoew.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImtwbnBieGxxeHJtd3NyZWVwb2V3Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzI1NzQ5OTAsImV4cCI6MjA4ODE1MDk5MH0.mem5sHqdqzwNM_Vc7fVQdZEgLpqtI_XavzXU0gKH6-U"

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY,
    ) {
        install(Auth) {
            scheme = "gamblechat"
            host = "login-callback"
        }
        install(Postgrest)
        install(Realtime)
        install(Functions)
        install(Storage)
    }
}
