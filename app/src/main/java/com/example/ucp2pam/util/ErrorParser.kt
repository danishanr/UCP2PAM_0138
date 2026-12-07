package com.example.ucp2pam.util

import com.example.ucp2pam.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response

/**
 * Mengambil pesan error dari body respons gagal backend.
 * Mendukung dua bentuk: { "message": "..." } dan { "errors": [ { "msg": "..." } ] }.
 */
fun <T> Response<T>.errorMessage(): String {
    val fallback = "Terjadi kesalahan (kode ${code()})"
    return try {
        val raw = errorBody()?.string()
        if (raw.isNullOrBlank()) {
            fallback
        } else {
            val parsed = Gson().fromJson(raw, ErrorResponse::class.java)
            parsed?.message ?: parsed?.errors?.firstOrNull()?.msg ?: fallback
        }
    } catch (e: Exception) {
        fallback
    }
}