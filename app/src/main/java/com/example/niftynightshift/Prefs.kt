package com.example.niftynightshift

import android.content.Context

object Prefs {
    const val PREF_NAME = "my_prefs"
    const val KEY_PUBLIC_TOKEN = "public_token"
    const val KEY_ACCESS_TOKEN = "access_token"
    const val KEY_REQUEST_TOKEN = "request_token"

    fun saveAccessToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    fun getAccessToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    fun savePublicToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PUBLIC_TOKEN, token).apply()
    }

    fun getPublicToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PUBLIC_TOKEN, null)
    }
}