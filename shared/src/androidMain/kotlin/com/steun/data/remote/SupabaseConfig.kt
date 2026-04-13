package com.steun.data.remote

import com.steun.shared.BuildConfig

actual object SupabaseConfig {
    actual val url: String = BuildConfig.SUPABASE_URL
    actual val key: String = BuildConfig.SUPABASE_KEY
}
