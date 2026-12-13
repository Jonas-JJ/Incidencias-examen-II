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

    private fun sanitizeUrl(input: String?): String {
        if (input.isNullOrBlank()) return "http://10.0.2.2:5080/"
        var cleaned = input.trim()

        val markdownMatcher = Regex("\\[.*?\\]\\((.*?)\\)").find(cleaned)
        if (markdownMatcher != null) {
            cleaned = markdownMatcher.groupValues[1]
        }

        cleaned = cleaned
            .replace("[", "")
            .replace("]", "")
            .replace("(", "")
            .replace(")", "")
            .replace("\"", "")
            .replace("'", "")
            .trim()

        if (cleaned.contains(" ")) {
            cleaned = cleaned.substringBefore(" ")
        }

        if (cleaned.isBlank()) return "http://10.0.2.2:5080/"

        if (!cleaned.startsWith("http://", ignoreCase = true) && !cleaned.startsWith("https://", ignoreCase = true)) {
            cleaned = "http://$cleaned"
        }

        if (!cleaned.endsWith("/")) {
            cleaned = "$cleaned/"
        }

        return cleaned
    }

    fun getBaseUrl(): String {
        val saved = prefs.getString("base_url", "http://10.0.2.2:5080/")
        return sanitizeUrl(saved)
    }

    fun saveBaseUrl(url: String) {
        val sanitized = sanitizeUrl(url)
        prefs.edit().putString("base_url", sanitized).apply()
    }
}
