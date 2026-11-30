package ru.ttravel.app.domain

import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.ExpenseSplitDto
import ru.ttravel.app.data.model.SettlementDto
import ru.ttravel.app.data.model.SplitInputDto

data class DebtTransfer(
    val fromUserId: String,
    val toUserId: String,
    val amountKopecks: Long
)

/**
 * Денежные расчёты строго в копейках (Long).
 * Спорные расходы (status == "disputed") временно исключаются из взаиморасчётов.
 */
object DebtCalculator {

    /**
     * Делит сумму в копейках поровну. «Лишняя» копейка (остаток от деления)
     * начисляется [remainderRecipientId] (или первому участнику, если его нет в списке).
     */
    fun splitEqually(
        amountKopecks: Long,
        participantIds: List<String>,
        remainderRecipientId: String
    ): List<SplitInputDto> {
        require(amountKopecks >= 0) { "Amount must be non-negative" }
        val uniqueIds = participantIds.distinct()
        if (uniqueIds.isEmpty()) return emptyList()

        val base = amountKopecks / uniqueIds.size
        val remainder = amountKopecks % uniqueIds.size
        val recipientIndex = uniqueIds.indexOf(remainderRecipientId).let { if (it >= 0) it else 0 }

        return uniqueIds.mapIndexed { index, userId ->
            val extra = if (index == recipientIndex) remainder else 0L
            SplitInputDto(userId = userId, shareAmountKopecks = base + extra)
        }
    }

    /**
     * Считает чистый баланс каждого участника:
     * баланс > 0 — ему должны; баланс < 0 — он должен.
     */
    fun calculateNetBalances(
        expenses: List<ExpenseDto>,
        splitsByExpenseId: Map<String, List<ExpenseSplitDto>>,
        settlements: List<SettlementDto>
    ): Map<String, Long> {
        val balances = mutableMapOf<String, Long>()

        for (expense in expenses) {
            if (expense.status == "disputed") continue
            val expenseId = expense.id ?: continue
            val splits = splitsByExpenseId[expenseId].orEmpty()
            if (splits.isEmpty()) continue

            val totalShared = splits.sumOf { it.shareAmountKopecks }
            balances[expense.paidByUserId] = (balances[expense.paidByUserId] ?: 0L) + totalShared
            for (split in splits) {
                balances[split.userId] = (balances[split.userId] ?: 0L) - split.shareAmountKopecks
            }
        }

        for (settlement in settlements) {
            if (settlement.kind != "transfer" || settlement.status != "completed") continue
            balances[settlement.fromUserId] = (balances[settlement.fromUserId] ?: 0L) + settlement.amountKopecks
            balances[settlement.toUserId] = (balances[settlement.toUserId] ?: 0L) - settlement.amountKopecks
        }

        return balances.filterValues { it != 0L }
    }

    /**
     * Жадный алгоритм минимизации переводов: на каждом шаге сводит самого крупного
     * должника и самого крупного кредитора на минимальную из двух сумм.
     */
    fun minimizeTransfers(netBalances: Map<String, Long>): List<DebtTransfer> {
        val debtors = netBalances
            .filterValues { it < 0L }
            .map { (userId, balance) -> MutableEntry(userId, -balance) }
            .toMutableList()
        val creditors = netBalances
            .filterValues { it > 0L }
            .map { (userId, balance) -> MutableEntry(userId, balance) }
            .toMutableList()

        val result = mutableListOf<DebtTransfer>()

        while (debtors.isNotEmpty() && creditors.isNotEmpty()) {
            debtors.sortByDescending { it.amount }
            creditors.sortByDescending { it.amount }

            val debtor = debtors.first()
            val creditor = creditors.first()
            val transferAmount = minOf(debtor.amount, creditor.amount)

            if (transferAmount > 0L) {
                result.add(
                    DebtTransfer(
                        fromUserId = debtor.userId,
                        toUserId = creditor.userId,
                        amountKopecks = transferAmount
                    )
                )
            }

            debtor.amount -= transferAmount
            creditor.amount -= transferAmount

            if (debtor.amount == 0L) debtors.removeAt(0)
            if (creditor.amount == 0L) creditors.removeAt(0)
        }

        return result
    }

    private class MutableEntry(
        val userId: String,
        var amount: Long
    )
}
