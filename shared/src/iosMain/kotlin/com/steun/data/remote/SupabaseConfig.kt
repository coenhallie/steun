package com.steun.data.remote

import platform.Foundation.NSBundle

actual object SupabaseConfig {
    actual val url: String = NSBundle.mainBundle.objectForInfoDictionaryKey("SUPABASE_URL") as? String
        ?: error("SUPABASE_URL not found in Info.plist — add it via Secrets.xcconfig")
    actual val key: String = NSBundle.mainBundle.objectForInfoDictionaryKey("SUPABASE_KEY") as? String
        ?: error("SUPABASE_KEY not found in Info.plist — add it via Secrets.xcconfig")
}
