package com.example.ucp2pam.util

/**
 * Konfigurasi umum aplikasi.
 */
object Constants {
    /**
     * Alamat backend.
     * - Emulator Android: 10.0.2.2 mewakili "localhost" komputer Anda.
     * - HP asli: ganti dengan IP laptop di jaringan WiFi yang sama,
     *   misalnya "http://192.168.1.10:3000/api/v1/".
     * Wajib diakhiri tanda "/" karena dibutuhkan Retrofit.
     */
    const val BASE_URL = "http://localhost:3000/api/v1/"
}