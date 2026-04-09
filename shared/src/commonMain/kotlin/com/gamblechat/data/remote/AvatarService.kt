package com.gamblechat.data.remote

import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType

class AvatarService {
    private val storage = SupabaseProvider.client.storage

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): String {
        val bucket = storage["avatars"]
        val path = "$userId/avatar.jpg"

        bucket.upload(path, imageBytes) {
            upsert = true
            contentType = ContentType.Image.JPEG
        }

        return bucket.publicUrl(path)
    }
}
