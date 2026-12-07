package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.util.ApiResult
import com.example.ucp2pam.util.errorMessage
import kotlinx.coroutines.CancellationException
import java.io.IOException

/** Mengurus autentikasi: login, simpan token, dan logout. */
class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    /** Token tersimpan (null = belum login). Dipakai Tahap 6 untuk menentukan halaman awal. */
    val tokenFlow = tokenManager.tokenFlow
    val usernameFlow = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): ApiResult<LoginResponse> {
        return try {
            val response = api.login(LoginRequest(email.trim(), password))
            val body = response.body()

            if (response.isSuccessful && body != null) {
                // Simpan token supaya pengguna tetap login setelah app ditutup.
                tokenManager.saveSession(body.token, body.user.username)
                ApiResult.Success(body)
            } else {
                // Contoh: 401 "Password salah" / "User tidak ditemukan"
                ApiResult.Error(response.errorMessage(), response.code())
            }
        } catch (e: IOException) {
            // Termasuk timeout: server mati, jaringan putus, atau BASE_URL salah.
            ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi aktif.")
        } catch (e: Exception) {
            if (e is CancellationException) throw e  // jangan menelan pembatalan coroutine
            ApiResult.Error("Terjadi kesalahan: ${e.message}")
        }
    }

    /** Menghapus token dari penyimpanan. */
    suspend fun logout() = tokenManager.clearSession()
}