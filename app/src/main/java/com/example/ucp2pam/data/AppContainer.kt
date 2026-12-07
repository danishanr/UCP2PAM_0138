package com.example.ucp2pam.data

import android.content.Context
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.remote.RetrofitClient
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.HewanRepository

/** Pembuat objek bersama (TokenManager, ApiService, Repository). */
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context.applicationContext)
    private val apiService = RetrofitClient.create(tokenManager)

    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = HewanRepository(apiService, tokenManager)
}