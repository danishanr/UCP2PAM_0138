package com.example.ucp2pam.data.model

/** Body untuk POST /auth/login */
data class LoginRequest(
    val email: String,
    val password: String
)

/**
 * Respons login sukses:
 * { "message": "Login Berhasil", "token": "...", "user": { "id": "...", "username": "..." } }
 */
data class LoginResponse(
    val message: String? = null,
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val username: String
)