package com.example.ucp2pam.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data hewan (tabel Hewan di backend).
 * @SerializedName menghubungkan nama field JSON (tanggal_lahir)
 * dengan nama properti Kotlin (tanggalLahir).
 */
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,  // format YYYY-MM-DD
    val harga: Int,
    val status: String                                                  // "tersedia" / "terjual"
)

/** Body untuk POST /hewan (tambah) dan PUT /hewan/{id} (ubah). */
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)