package ru.ttravel.app.data.local

import platform.Foundation.NSUserDefaults

actual object LocalKeyValueStore {
    private const val KEY_PREFIX = "ttravel_offline_"
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    actual fun getString(key: String): String? =
        defaults.stringForKey(KEY_PREFIX + key)

    actual fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = KEY_PREFIX + key)
    }

    actual fun remove(key: String) {
        defaults.removeObjectForKey(KEY_PREFIX + key)
    }
}
