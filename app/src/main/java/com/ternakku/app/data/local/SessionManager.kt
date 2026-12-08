package com.ternakku.app.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveSession(token: String, userId: String, username: String, email: String?) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email ?: "")
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "Peternak") ?: "Peternak"

    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_EMAIL)
            .apply()
    }

    fun getBaseUrl(): String {
        val saved = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        return ensureTrailingSlash(saved)
    }

    fun saveBaseUrl(url: String) {
        val cleaned = ensureTrailingSlash(url.trim())
        prefs.edit().putString(KEY_BASE_URL, cleaned).apply()
    }

    private fun ensureTrailingSlash(url: String): String {
        if (url.isBlank()) return DEFAULT_BASE_URL
        val withScheme = if (url.startsWith("http://") || url.startsWith("https://")) {
            url
        } else {
            "http://$url"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    companion object {
        private const val PREF_NAME = "ternakku_session_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_BASE_URL = "api_base_url"

        // 10.0.2.2 mengarah ke localhost komputer host saat berjalan di Android Emulator
        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/"
    }
}
