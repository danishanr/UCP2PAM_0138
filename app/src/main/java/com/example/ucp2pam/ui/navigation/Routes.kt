package com.example.ucp2pam.ui.navigation

/** Daftar alamat layar. */
object Routes {
    const val LOGIN = "login"
    const val KATALOG = "katalog"

    // Layar form dipakai untuk Tambah (id = -1) dan Ubah (id = id hewan).
    const val ARG_ID = "id"
    const val NEW_ID = -1
    const val FORM = "form?id={id}"

    /** Membuat alamat form, mis. form() -> "form?id=-1", form(3) -> "form?id=3". */
    fun form(id: Int = NEW_ID) = "form?id=$id"
}