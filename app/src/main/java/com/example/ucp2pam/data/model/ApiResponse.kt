package com.example.ucp2pam.data.model

/**
 * Pembungkus respons katalog dari backend:
 * { "success": true, "message": "...", "data": ... }
 * Untuk DELETE tidak ada "data", jadi dibuat nullable.
 */
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

/**
 * Bentuk respons ERROR dari backend. Ada dua variasi:
 * 1) { "message": "..." }                      -> error biasa (login gagal, token salah, dll)
 * 2) { "success": false, "errors": [ ... ] }  -> error validasi (express-validator)
 */
data class ErrorResponse(
    val message: String? = null,
    val errors: List<ValidationError>? = null
)

data class ValidationError(
    val msg: String? = null,
    val path: String? = null
)