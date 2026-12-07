package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.data.repository.HewanRepository
import com.example.ucp2pam.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh kondisi layar Katalog. */
data class KatalogUiState(
    val items: List<Hewan> = emptyList(),   // semua data dari backend
    val query: String = "",                 // teks pencarian
    val isLoading: Boolean = false,
    val errorMessage: String? = null,       // error saat memuat daftar
    val infoMessage: String? = null         // pesan singkat (Snackbar): hasil simpan/hapus
) {
    /** Data yang tampil: hasil filter nama/jenis dari teks pencarian (Search). */
    val filteredItems: List<Hewan>
        get() {
            val q = query.trim()
            return if (q.isEmpty()) items
            else items.filter {
                it.nama.contains(q, ignoreCase = true) || it.jenis.contains(q, ignoreCase = true)
            }
        }
}

class KatalogViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    init {
        loadHewan()
    }

    /** Mengambil data dari backend. */
    fun loadHewan() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = repository.getHewan()) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, items = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
    }

    /** DELETE: hapus di backend, lalu buang dari daftar lokal bila berhasil. */
    fun deleteHewan(id: Int) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = repository.deleteHewan(id)) {
                is ApiResult.Success ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = it.items.filterNot { h -> h.id == id },
                            infoMessage = result.data
                        )
                    }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, infoMessage = result.message) }
            }
        }
    }

    /** Menampilkan pesan singkat (dipanggil setelah kembali dari form). */
    fun showMessage(message: String) {
        _uiState.update { it.copy(infoMessage = message) }
    }

    /** Dipanggil layar setelah Snackbar ditampilkan. */
    fun onMessageShown() {
        _uiState.update { it.copy(infoMessage = null) }
    }
}