package com.example.reserved.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ReservedSession", Context.MODE_PRIVATE)
    private val EDITOR_KEY_EMAIL = "user_email"

    fun saveUserSession(email: String) {
        val editor = prefs.edit()
        editor.putString(EDITOR_KEY_EMAIL, email)
        editor.apply()
    }

    fun getUserEmail(): String? {
        return prefs.getString(EDITOR_KEY_EMAIL, null)
    }

    fun isLoggedIn(): Boolean {
        return getUserEmail() != null
    }

    fun logout() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}