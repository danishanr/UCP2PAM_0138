package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.ucp2pam.data.AppContainer

/** Pabrik ViewModel. */
@Suppress("UNCHECKED_CAST")
class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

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

    /**
     * Versi dengan "extras": dipakai FormViewModel karena butuh SavedStateHandle
     * (berisi argumen route, yaitu id hewan).
     */
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        if (modelClass.isAssignableFrom(FormViewModel::class.java)) {
            return FormViewModel(container.hewanRepository, extras.createSavedStateHandle()) as T
        }
        return create(modelClass)
    }
}