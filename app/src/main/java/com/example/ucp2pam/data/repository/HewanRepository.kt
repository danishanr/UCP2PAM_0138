package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.util.ApiResult
import com.example.ucp2pam.util.errorMessage
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/** Mengurus data katalog hewan (Read, Create, Update, Delete). */
class HewanRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    /** Mengambil seluruh hewan (terbaru di atas, sesuai urutan dari backend). */
    suspend fun getHewan(): ApiResult<List<Hewan>> {
        return when (val result = safeCall { api.getHewan() }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data ?: emptyList())
            is ApiResult.Error -> result
        }
    }

    /** Mengambil satu hewan (dipakai form Ubah). */
    suspend fun getHewanById(id: Int): ApiResult<Hewan> {
        return when (val result = safeCall { api.getHewanById(id) }) {
            is ApiResult.Success ->
                result.data.data?.let { ApiResult.Success(it) }
                    ?: ApiResult.Error("Data hewan tidak ditemukan")
            is ApiResult.Error -> result
        }
    }

    /** Menambah hewan baru (POST /hewan). */
    suspend fun createHewan(request: HewanRequest): ApiResult<Hewan> {
        return when (val result = safeCall { api.createHewan(request) }) {
            is ApiResult.Success ->
                result.data.data?.let { ApiResult.Success(it) }
                    ?: ApiResult.Error("Respons server tidak berisi data")
            is ApiResult.Error -> result
        }
    }

    /** Mengubah hewan (PUT /hewan/{id}). */
    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<Hewan> {
        return when (val result = safeCall { api.updateHewan(id, request) }) {
            is ApiResult.Success ->
                result.data.data?.let { ApiResult.Success(it) }
                    ?: ApiResult.Error("Respons server tidak berisi data")
            is ApiResult.Error -> result
        }
    }

    /** Menghapus hewan (DELETE /hewan/{id}). Mengembalikan pesan dari backend. */
    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return when (val result = safeCall { api.deleteHewan(id) }) {
            is ApiResult.Success ->
                ApiResult.Success(result.data.message ?: "Data hewan berhasil dihapus")
            is ApiResult.Error -> result
        }
    }

    /**
     * Pembungkus semua pemanggilan API:
     * - sukses            -> ApiResult.Success
     * - 401 / 403         -> token dihapus (pengguna otomatis kembali ke Login)
     * - error lain        -> ApiResult.Error dengan pesan dari backend
     * - jaringan/timeout  -> ApiResult.Error dengan pesan ramah
     */
    private suspend fun <T> safeCall(call: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = call()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                ApiResult.Success(body)
            } else if (response.code() == 401 || response.code() == 403) {
                tokenManager.clearSession()
                ApiResult.Error("Sesi berakhir, silakan login kembali.", response.code())
            } else {
                ApiResult.Error(response.errorMessage(), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi aktif.")
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            ApiResult.Error("Terjadi kesalahan: ${e.message}")
        }
    }
}