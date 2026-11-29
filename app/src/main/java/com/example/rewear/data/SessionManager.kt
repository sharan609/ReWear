package com.example.rewear.data

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("rewear_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_DEMO_MODE = "demo_mode"
        private const val KEY_BASE_URL = "base_url"
        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/"
    }

    var token: String?
        get() = prefs.getString(KEY_TOKEN, null)
        private set(value) {
            prefs.edit().putString(KEY_TOKEN, value).apply()
        }

    var rememberMe: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER_ME, true)
        set(value) {
            prefs.edit().putBoolean(KEY_REMEMBER_ME, value).apply()
        }

    var isDemoMode: Boolean
        get() = prefs.getBoolean(KEY_DEMO_MODE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_DEMO_MODE, value).apply()
        }

    var baseUrl: String
        get() = normalizeUrl(prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL)
        set(value) {
            prefs.edit().putString(KEY_BASE_URL, normalizeUrl(value)).apply()
        }

    fun saveSession(token: String, user: UserProfile, remember: Boolean) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.fullName)
            .putString(KEY_USER_EMAIL, user.email)
            .putBoolean(KEY_REMEMBER_ME, remember)
            .putBoolean(KEY_DEMO_MODE, false)
            .apply()
    }

    fun saveUser(user: UserProfile) {
        prefs.edit()
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.fullName)
            .putString(KEY_USER_EMAIL, user.email)
            .apply()
    }

    fun getUser(): UserProfile? {
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        val name = prefs.getString(KEY_USER_NAME, null) ?: ""
        val email = prefs.getString(KEY_USER_EMAIL, null) ?: ""
        return UserProfile(id = id, fullName = name, email = email)
    }

    fun isLoggedIn(): Boolean = isDemoMode || !token.isNullOrBlank()

    fun clearSession() {
        val savedBaseUrl = baseUrl
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .putBoolean(KEY_DEMO_MODE, false)
            .putString(KEY_BASE_URL, savedBaseUrl)
            .apply()
    }

    private fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim().ifBlank { DEFAULT_BASE_URL }
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }
}
