package com.example.ternakku.data.local

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("ternakku_prefs", Context.MODE_PRIVATE)

    fun saveSession(token: String, username: String) {
        prefs.edit()
            .putString("JWT_TOKEN", token)
            .putString("USERNAME", username)
            .apply()
    }

    fun getToken(): String? = prefs.getString("JWT_TOKEN", null)

    fun getUsername(): String = prefs.getString("USERNAME", "Admin") ?: "Admin"

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}