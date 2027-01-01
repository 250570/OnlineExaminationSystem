package com.example.online_examination_system.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveRememberMe(rememberMe: Boolean, email: String = "", role: String = "") {
        prefs.edit().apply {
            putBoolean(KEY_REMEMBER_ME, rememberMe)
            if (rememberMe) {
                putString(KEY_SAVED_EMAIL, email.trim())
                if (role.isNotBlank()) {
                    putString(KEY_SAVED_ROLE, role)
                }
            } else {
                remove(KEY_SAVED_EMAIL)
                remove(KEY_SAVED_ROLE)
            }
            apply()
        }
    }

    fun isRememberMeEnabled(): Boolean = prefs.getBoolean(KEY_REMEMBER_ME, false)

    fun getSavedEmail(): String = prefs.getString(KEY_SAVED_EMAIL, "") ?: ""

    fun getSavedRole(): String = prefs.getString(KEY_SAVED_ROLE, "Student") ?: "Student"

    fun saveActiveSessionToken(token: String) {
        prefs.edit().putString(KEY_SESSION_TOKEN, token).apply()
    }

    fun getActiveSessionToken(): String = prefs.getString(KEY_SESSION_TOKEN, "") ?: ""

    fun clearSession() {
        prefs.edit()
            .putBoolean(KEY_REMEMBER_ME, false)
            .remove(KEY_SAVED_EMAIL)
            .remove(KEY_SAVED_ROLE)
            .remove(KEY_SESSION_TOKEN)
            .apply()
    }

    companion object {
        private const val PREF_NAME = "online_exam_prefs"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_SAVED_EMAIL = "saved_email"
        private const val KEY_SAVED_ROLE = "saved_role"
        private const val KEY_SESSION_TOKEN = "active_session_token"
    }
}
