package com.ucenm.incidencias_app_examen_ll

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("incidencias_prefs", Context.MODE_PRIVATE)

    fun saveSession(token: String, email: String) {
        prefs.edit()
            .putString("jwt_token", token)
            .putString("user_email", email)
            .apply()
    }

    fun getToken(): String? = prefs.getString("jwt_token", null)

    fun getEmail(): String? = prefs.getString("user_email", null)

    fun clearSession() {
        prefs.edit()
            .remove("jwt_token")
            .remove("user_email")
            .apply()
    }

    fun getBaseUrl(): String = prefs.getString("base_url", "http://10.0.2.2:5080/") ?: "http://10.0.2.2:5080/"

    fun saveBaseUrl(url: String) {
        val normalized = if (url.trim().endsWith("/")) url.trim() else "${url.trim()}/"
        prefs.edit().putString("base_url", normalized).apply()
    }
}
