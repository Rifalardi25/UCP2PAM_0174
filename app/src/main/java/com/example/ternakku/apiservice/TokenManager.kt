package com.example.ternakku.apiservice

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun simpanSesi(token: String, username: String, userId: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USERNAME, username)
            .putString(KEY_USER_ID, userId)
            .apply()
    }

    fun ambilToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun ambilUsername(): String? = prefs.getString(KEY_USERNAME, null)

    fun isSudahLogin(): Boolean = !ambilToken().isNullOrBlank()

    fun hapusSesi() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "ternakku_session_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USERNAME = "username"
        private const val KEY_USER_ID = "user_id"
    }
}