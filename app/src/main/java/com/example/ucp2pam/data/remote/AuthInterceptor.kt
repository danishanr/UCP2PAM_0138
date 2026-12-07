package com.example.ucp2pam.data.remote

import com.example.ucp2pam.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * "Penjaga pintu" setiap request: jika sudah ada token tersimpan,
 * tambahkan header  Authorization: Bearer <token>.
 * Ini yang dicek middleware JWT di backend.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // Interceptor berjalan di thread latar belakang, jadi runBlocking aman di sini.
        val token = runBlocking { tokenManager.getToken() }

        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()

        return chain.proceed(request)
    }
}