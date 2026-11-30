package ru.ttravel.app.domain

import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.ExpenseSplitDto
import ru.ttravel.app.data.model.SettlementDto
import kotlin.test.Test
import kotlin.test.assertEquals

class DebtCalculatorTest {

    @Test
    fun splitEquallyAssignsRemainderKopeckToRecipient() {
        val splits = DebtCalculator.splitEqually(
            amountKopecks = 1000L,
            participantIds = listOf("kirill", "polina", "eva"),
            remainderRecipientId = "kirill"
        )

        assertEquals(3, splits.size)
        assertEquals(334L, splits.first { it.userId == "kirill" }.shareAmountKopecks)
        assertEquals(333L, splits.first { it.userId == "polina" }.shareAmountKopecks)
        assertEquals(333L, splits.first { it.userId == "eva" }.shareAmountKopecks)
        assertEquals(1000L, splits.sumOf { it.shareAmountKopecks })
    }

    @Test
    fun calculatesBalancesExcludesDisputedAndAppliesSettlements() {
        val expenses = listOf(
            ExpenseDto(
                id = "e1",
                tripId = "t1",
                paidByUserId = "kirill",
                merchantName = "AsicsTiger",
                totalAmountKopecks = 2135600L,
                splitAmountKopecks = 1375400L,
                status = "active",
                idempotencyKey = "k1"
            ),
            ExpenseDto(
                id = "e2",
                tripId = "t1",
                paidByUserId = "polina",
                merchantName = "Спорный чек",
                totalAmountKopecks = 500000L,
                splitAmountKopecks = 500000L,
                status = "disputed",
                disputeReason = "Ошибочная сумма",
                idempotencyKey = "k2"
            )
        )
        val splits = mapOf(
            "e1" to listOf(
                ExpenseSplitDto(expenseId = "e1", userId = "polina", shareAmountKopecks = 612300L),
                ExpenseSplitDto(expenseId = "e1", userId = "eva", shareAmountKopecks = 763100L)
            ),
            "e2" to listOf(
                ExpenseSplitDto(expenseId = "e2", userId = "kirill", shareAmountKopecks = 500000L)
            )
        )
        val settlements = listOf(
            SettlementDto(
                tripId = "t1",
                fromUserId = "polina",
                toUserId = "kirill",
                amountKopecks = 612300L,
                kind = "transfer",
                status = "completed",
                idempotencyKey = "s1"
            )
        )

        val balances = DebtCalculator.calculateNetBalances(expenses, splits, settlements)
        assertEquals(763100L, balances["kirill"])
        assertEquals(-763100L, balances["eva"])
        assertEquals(null, balances["polina"])

        val transfers = DebtCalculator.minimizeTransfers(balances)
        assertEquals(
            listOf(DebtTransfer(fromUserId = "eva", toUserId = "kirill", amountKopecks = 763100L)),
            transfers
        )
    }
}
