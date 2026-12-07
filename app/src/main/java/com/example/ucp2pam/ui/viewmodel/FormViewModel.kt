package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.repository.HewanRepository
import com.example.ucp2pam.ui.navigation.Routes
import com.example.ucp2pam.util.ApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/** Seluruh kondisi layar form (Tambah / Ubah). */
data class FormUiState(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",             // disimpan sebagai teks, diubah ke Int saat simpan
    val tanggalLahir: String = "",      // format YYYY-MM-DD
    val status: String = "tersedia",    // "tersedia" / "terjual"
    val namaError: String? = null,
    val jenisError: String? = null,
    val hargaError: String? = null,
    val tanggalError: String? = null,
    val isEditMode: Boolean = false,
    val isLoadingData: Boolean = false, // memuat data lama (mode Ubah)
    val isSaving: Boolean = false,
    val errorMessage: String? = null,   // error dari server / jaringan
    val savedMessage: String? = null    // terisi saat simpan berhasil
)

class FormViewModel(
    private val repository: HewanRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // id dari route "form?id={id}". -1 berarti mode Tambah.
    private val hewanId: Int = savedStateHandle.get<Int>(Routes.ARG_ID) ?: Routes.NEW_ID
    private val isEdit = hewanId != Routes.NEW_ID

    private val _uiState = MutableStateFlow(FormUiState(isEditMode = isEdit))
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    init {
        if (isEdit) loadExisting()
    }

    /** Mode Ubah: isi form dengan data hewan dari backend. */
    private fun loadExisting() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingData = true, errorMessage = null) }

            when (val result = repository.getHewanById(hewanId)) {
                is ApiResult.Success -> {
                    val h = result.data
                    _uiState.update {
                        it.copy(
                            isLoadingData = false,
                            nama = h.nama,
                            jenis = h.jenis,
                            harga = h.harga.toString(),
                            tanggalLahir = h.tanggalLahir?.take(10) ?: "",
                            status = h.status
                        )
                    }
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoadingData = false, errorMessage = result.message) }
            }
        }
    }

    fun onNamaChange(v: String) =
        _uiState.update { it.copy(nama = v, namaError = null, errorMessage = null) }

    fun onJenisChange(v: String) =
        _uiState.update { it.copy(jenis = v, jenisError = null, errorMessage = null) }

    fun onHargaChange(v: String) =
        // Hanya angka yang diterima.
        _uiState.update { it.copy(harga = v.filter { c -> c.isDigit() }, hargaError = null, errorMessage = null) }

    fun onTanggalChange(v: String) =
        _uiState.update { it.copy(tanggalLahir = v, tanggalError = null, errorMessage = null) }

    fun onStatusChange(v: String) =
        _uiState.update { it.copy(status = v) }

    /** Memvalidasi form, lalu memanggil Create (POST) atau Update (PUT). */
    fun save() {
        val s = _uiState.value
        if (s.isSaving || s.isLoadingData) return

        val namaError = if (s.nama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisError = if (s.jenis.isBlank()) "Jenis hewan wajib diisi" else null

        val hargaInt = s.harga.toIntOrNull()
        val hargaError = when {
            s.harga.isBlank() -> "Harga wajib diisi"
            hargaInt == null -> "Harga terlalu besar atau tidak valid"
            hargaInt <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }

        val tanggal = s.tanggalLahir.trim()
        val tanggalError = when {
            tanggal.isEmpty() -> "Tanggal lahir wajib diisi"
            !isValidDate(tanggal) -> "Gunakan format YYYY-MM-DD dengan tanggal yang valid"
            else -> null
        }

        if (namaError != null || jenisError != null || hargaError != null || tanggalError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    hargaError = hargaError,
                    tanggalError = tanggalError
                )
            }
            return
        }

        val request = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = tanggal,
            harga = hargaInt!!,
            status = s.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            val result = if (isEdit) repository.updateHewan(hewanId, request)
            else repository.createHewan(request)

            when (result) {
                is ApiResult.Success ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedMessage = if (isEdit) "Data hewan berhasil diperbarui"
                            else "Data hewan berhasil ditambahkan"
                        )
                    }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }

    /** Memeriksa format dan keabsahan tanggal (mis. 2024-02-30 ditolak). */
    private fun isValidDate(value: String): Boolean {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(value)) return false
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value) != null
        } catch (e: ParseException) {
            false
        }
    }
}