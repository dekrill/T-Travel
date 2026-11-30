package ru.ttravel.app.data.local

/**
 * Кроссплатформенное key-value хранилище для офлайн-кэша и очереди синхронизации.
 */
expect object LocalKeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}
