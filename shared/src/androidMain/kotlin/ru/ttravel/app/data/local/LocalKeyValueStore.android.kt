package ru.ttravel.app.data.local

import android.content.Context
import android.content.SharedPreferences

object AndroidAppContext {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    internal fun require(): Context =
        checkNotNull(appContext) { "AndroidAppContext.init(context) must be called in MainActivity" }
}

actual object LocalKeyValueStore {
    private const val PREFS_NAME = "ttravel_offline_store"

    private val prefs: SharedPreferences
        get() = AndroidAppContext.require().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    actual fun getString(key: String): String? = prefs.getString(key, null)

    actual fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    actual fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}
