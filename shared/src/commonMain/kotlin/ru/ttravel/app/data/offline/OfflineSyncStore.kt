package ru.ttravel.app.data.offline

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.ttravel.app.data.local.LocalKeyValueStore
import ru.ttravel.app.data.model.CreateExpenseWithSplitsRpc
import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.SettlementDto
import ru.ttravel.app.data.model.TripDto
import kotlin.random.Random

@Serializable
data class PendingOperation(
    val idempotencyKey: String,
    val type: OperationType,
    val expensePayload: CreateExpenseWithSplitsRpc? = null,
    val settlementPayload: SettlementDto? = null,
    /** Запросы долга, которые нужно уменьшить/закрыть после проведения перевода. */
    val requestIds: List<String> = emptyList()
)

@Serializable
enum class OperationType {
    CREATE_EXPENSE,
    CREATE_SETTLEMENT
}

/**
 * Локальный офлайн-кэш поездок/трат и persistent-очередь неотправленных операций.
 * Все pending-операции сразу учитываются локально и отправляются при восстановлении сети.
 */
class OfflineSyncStore(
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    fun generateUuidV4(): String {
        val bytes = Random.nextBytes(16)
        bytes[6] = ((bytes[6].toInt() and 0x0F) or 0x40).toByte()
        bytes[8] = ((bytes[8].toInt() and 0x3F) or 0x80).toByte()
        val hex = bytes.joinToString("") { b ->
            val v = b.toInt() and 0xFF
            v.toString(16).padStart(2, '0')
        }
        return "${hex.substring(0, 8)}-${hex.substring(8, 12)}-${hex.substring(12, 16)}-${hex.substring(16, 20)}-${hex.substring(20, 32)}"
    }

    fun getPendingOperations(): List<PendingOperation> {
        val raw = LocalKeyValueStore.getString(KEY_PENDING_OPS) ?: return emptyList()
        return runCatching { json.decodeFromString<List<PendingOperation>>(raw) }
            .getOrDefault(emptyList())
    }

    fun enqueueOperation(operation: PendingOperation) {
        val current = getPendingOperations()
        if (current.any { it.idempotencyKey == operation.idempotencyKey }) return
        savePendingOperations(current + operation)
    }

    fun removeOperation(idempotencyKey: String) {
        val updated = getPendingOperations().filterNot { it.idempotencyKey == idempotencyKey }
        savePendingOperations(updated)
    }

    private fun savePendingOperations(list: List<PendingOperation>) {
        LocalKeyValueStore.putString(KEY_PENDING_OPS, json.encodeToString(list))
    }

    fun cacheTrips(trips: List<TripDto>, userId: String? = null) {
        val suffix = userId?.takeIf { it.isNotBlank() } ?: "anon"
        LocalKeyValueStore.putString("${KEY_CACHED_TRIPS}_$suffix", json.encodeToString(trips))
    }

    fun getCachedTrips(userId: String? = null): List<TripDto> {
        val suffix = userId?.takeIf { it.isNotBlank() } ?: "anon"
        val raw = LocalKeyValueStore.getString("${KEY_CACHED_TRIPS}_$suffix") ?: return emptyList()
        return runCatching { json.decodeFromString<List<TripDto>>(raw) }
            .getOrDefault(emptyList())
    }

    fun cacheExpenses(tripId: String, expenses: List<ExpenseDto>) {
        LocalKeyValueStore.putString("$KEY_CACHED_EXPENSES$tripId", json.encodeToString(expenses))
    }

    fun getCachedExpenses(tripId: String): List<ExpenseDto> {
        val raw = LocalKeyValueStore.getString("$KEY_CACHED_EXPENSES$tripId") ?: return emptyList()
        return runCatching { json.decodeFromString<List<ExpenseDto>>(raw) }
            .getOrDefault(emptyList())
    }

    private companion object {
        const val KEY_PENDING_OPS = "pending_operations"
        const val KEY_CACHED_TRIPS = "cached_trips"
        const val KEY_CACHED_EXPENSES = "cached_expenses_"
    }
}
