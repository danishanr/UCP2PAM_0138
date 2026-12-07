package com.example.ucp2pam.data.remote

import com.example.ucp2pam.data.model.ApiResponse
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.model.LoginRequest
import com.example.ucp2pam.data.model.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Daftar endpoint backend. Path bersifat relatif terhadap BASE_URL
 * (http://.../api/v1/), jadi TIDAK diawali tanda "/".
 * Semua endpoint /hewan butuh token; header-nya ditambahkan AuthInterceptor.
 */
interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiResponse<Any>>
}