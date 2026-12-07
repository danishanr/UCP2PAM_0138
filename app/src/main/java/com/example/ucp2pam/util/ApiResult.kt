package com.example.ucp2pam.util

/**
 * Hasil sebuah pemanggilan API: berhasil membawa data,
 * atau gagal membawa pesan (dan kode HTTP bila ada).
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}