package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ucp2pam.data.AppContainer

/** Pabrik ViewModel. */
class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(SessionViewModel::class.java) ->
                SessionViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(KatalogViewModel::class.java) ->
                KatalogViewModel(container.hewanRepository) as T
            else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}