package ru.ttravel.app.domain

import ru.ttravel.app.data.model.SettlementDto

/**
 * Распределение суммы перевода по выставленным запросам долга.
 *
 * Запросы (`kind = "request", status = "pending"`) уменьшаются на оплаченную
 * сумму, начиная с самого старого. Если перевод покрывает запрос не полностью,
 * запрос остаётся `pending` с остатком — благодаря этому кнопка «Гасить долг»
 * продолжает показывать актуальную сумму долга. Полностью покрытые запросы
 * убираются из списка.
 */
object SettlementAllocator {

    fun applyPayment(
        settlements: List<SettlementDto>,
        requestIds: Collection<String>,
        amountKopecks: Long
    ): List<SettlementDto> {
        val ids = requestIds.filter { it.isNotBlank() }.toSet()
        if (amountKopecks <= 0L || ids.isEmpty()) return settlements

        val result = settlements.toMutableList()
        val indices = result.indices
            .filter { index ->
                val row = result[index]
                row.id != null &&
                    row.id in ids &&
                    row.kind == "request" &&
                    row.status == "pending"
            }
            .sortedBy { result[it].createdAt ?: "" }

        var remaining = amountKopecks
        for (index in indices) {
            if (remaining <= 0L) break
            val request = result[index]
            val covered = minOf(remaining, request.amountKopecks)
            result[index] = request.copy(amountKopecks = request.amountKopecks - covered)
            remaining -= covered
        }

        return result.filterNot { row ->
            row.id != null &&
                row.id in ids &&
                row.kind == "request" &&
                row.status == "pending" &&
                row.amountKopecks <= 0L
        }
    }
}
