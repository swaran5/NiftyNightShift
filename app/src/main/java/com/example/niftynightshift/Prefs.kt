package com.example.niftynightshift

import android.content.Context

object Prefs {
    private const val PREF_NAME = "my_prefs"
    private const val KEY_REQUEST_TOKEN = "request_token"

    fun saveRequestToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_REQUEST_TOKEN, token).apply()
    }

    fun getRequestToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_REQUEST_TOKEN, null)
    }
}