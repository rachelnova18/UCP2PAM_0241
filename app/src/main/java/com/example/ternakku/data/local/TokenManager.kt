package com.example.ternakku.data.local

import android.content.Context

class TokenManager(context: Context) {
    // Membuat/membuka file penyimpanan lokal privat khusus aplikasi TernakKU
    private val prefs = context.getSharedPreferences("ternakku_prefs", Context.MODE_PRIVATE)

    // Menyimpan token JWT dan username saat login berhasil (dipanggil di Repository)
    fun saveSession(token: String, username: String) {
        prefs.edit()
            .putString("JWT_TOKEN", token)
            .putString("USERNAME", username)
            .apply()
    }

    // Mengambil token JWT untuk AuthInterceptor & cek status login (null jika belum login)
    fun getToken(): String? = prefs.getString("JWT_TOKEN", null)

    // Mengambil username untuk ditampilkan di HomeScreen (default "Admin" jika kosong)
    fun getUsername(): String = prefs.getString("USERNAME", "Admin") ?: "Admin"

    // Menghapus semua data sesi saat pengguna menekan tombol Logout
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}