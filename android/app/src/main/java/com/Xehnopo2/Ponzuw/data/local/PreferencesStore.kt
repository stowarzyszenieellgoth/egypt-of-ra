package com.Xehnopo2.Ponzuw.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("egypt_of_ra_store", Context.MODE_PRIVATE)

    fun int(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun putInt(key: String, value: Int) = prefs.edit().putInt(key, value).apply()

    fun bool(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun putBool(key: String, value: Boolean) = prefs.edit().putBoolean(key, value).apply()

    fun text(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun putText(key: String, value: String) = prefs.edit().putString(key, value).apply()

    fun has(key: String): Boolean = prefs.contains(key)

    fun clearAll() = prefs.edit().clear().apply()
}
