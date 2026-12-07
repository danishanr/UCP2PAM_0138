package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Mengelola status sesi login untuk seluruh app. */
class SessionViewModel(private val repository: AuthRepository) : ViewModel() {

    /** Halaman awal, ditentukan SEKALI saat app dibuka. null = masih membaca penyimpanan. */
    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    /** Status login terkini: true / false, null = belum terbaca. Dipakai untuk proteksi halaman. */
    val isLoggedIn: StateFlow<Boolean?> = repository.tokenFlow
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val username: StateFlow<String?> = repository.usernameFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch {
            val token = repository.tokenFlow.first()
            _startDestination.value =
                if (token.isNullOrBlank()) Routes.LOGIN else Routes.KATALOG
        }
    }

    /** Menghapus token; AppNavHost otomatis memindahkan pengguna ke Login. */
    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}