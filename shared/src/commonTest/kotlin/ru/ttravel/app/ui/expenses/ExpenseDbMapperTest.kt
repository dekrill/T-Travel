package ru.ttravel.app.ui.expenses

import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.ExpenseSplitDto
import ru.ttravel.app.data.model.SettlementDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.ui.payments.PaymentFeedIconType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpenseDbMapperTest {

    @Test
    fun debtorDeltaIsNegativeUntilPaid() {
        val expense = ExpenseDto(
            id = "exp-1",
            tripId = "trip-1",
            paidByUserId = "kirill",
            merchantName = "Наличные",
            category = "Наличные",
            totalAmountKopecks = 100_000L,
            splitAmountKopecks = 50_000L,
            isShared = true,
            idempotencyKey = "key-1"
        )
        val splits = listOf(
            ExpenseSplitDto(expenseId = "exp-1", userId = "polina", shareAmountKopecks = 50_000L)
        )

        assertEquals(-50_000L, ExpenseDbMapper.computeUserDeltaForExpense(expense, splits, "kirill"))
        assertEquals(-50_000L, ExpenseDbMapper.computeUserDeltaForExpense(expense, splits, "polina"))
    }

    @Test
    fun payerDeltaFlipsFromNegativeToPositiveAfterCompletedTransfer() {
        val expense = ExpenseDto(
            id = "exp-1",
            tripId = "trip-1",
            paidByUserId = "kirill",
            merchantName = "Наличные",
            category = "Наличные",
            totalAmountKopecks = 612_300L,
            splitAmountKopecks = 612_300L,
            isShared = true,
            idempotencyKey = "key-1"
        )
        val splitsByExpenseId = mapOf(
            "exp-1" to listOf(
                ExpenseSplitDto(expenseId = "exp-1", userId = "polina", shareAmountKopecks = 612_300L)
            )
        )

        val beforeTransfer = ExpenseDbMapper.computeExpenseUserDeltas(
            expenses = listOf(expense),
            splitsByExpenseId = splitsByExpenseId,
            settlements = emptyList(),
            currentUserId = "kirill"
        )
        assertEquals(-612_300L, beforeTransfer["exp-1"])

        val completedTransfer = SettlementDto(
            id = "set-1",
            tripId = "trip-1",
            fromUserId = "polina",
            toUserId = "kirill",
            amountKopecks = 612_300L,
            kind = "transfer",
            status = "completed",
            idempotencyKey = "key-set"
        )
        val afterTransfer = ExpenseDbMapper.computeExpenseUserDeltas(
            expenses = listOf(expense),
            splitsByExpenseId = splitsByExpenseId,
            settlements = listOf(completedTransfer),
            currentUserId = "kirill"
        )
        assertEquals(+612_300L, afterTransfer["exp-1"])
    }

    @Test
    fun equalSplitIncludingPayerTracksOnlyOthersShareInDelta() {
        val expense = ExpenseDto(
            id = "exp-equal",
            tripId = "trip-1",
            paidByUserId = "kirill",
            merchantName = "Наличные",
            category = "Наличные",
            totalAmountKopecks = 100_000L,
            splitAmountKopecks = 50_000L,
            isShared = true,
            idempotencyKey = "key-eq"
        )
        val splitsByExpenseId = mapOf(
            "exp-equal" to listOf(
                ExpenseSplitDto(expenseId = "exp-equal", userId = "kirill", shareAmountKopecks = 50_000L),
                ExpenseSplitDto(expenseId = "exp-equal", userId = "polina", shareAmountKopecks = 50_000L)
            )
        )

        val before = ExpenseDbMapper.computeExpenseUserDeltas(
            expenses = listOf(expense),
            splitsByExpenseId = splitsByExpenseId,
            settlements = emptyList(),
            currentUserId = "kirill"
        )
        assertEquals(-50_000L, before["exp-equal"])

        val transfer = SettlementDto(
            id = "set-eq",
            tripId = "trip-1",
            fromUserId = "polina",
            toUserId = "kirill",
            amountKopecks = 50_000L,
            kind = "transfer",
            status = "completed",
            idempotencyKey = "key-set-eq"
        )
        val after = ExpenseDbMapper.computeExpenseUserDeltas(
            expenses = listOf(expense),
            splitsByExpenseId = splitsByExpenseId,
            settlements = listOf(transfer),
            currentUserId = "kirill"
        )
        assertEquals(+50_000L, after["exp-equal"])
    }

    @Test
    fun paymentFeedDoesNotShowOthersExpensesOrPendingRequestsAsCompletedTransfers() {
        val users = mapOf(
            "kirill" to UserProfileDto(id = "kirill", name = "Кирилл"),
            "polina" to UserProfileDto(id = "polina", name = "Полина")
        )
        val kirillExpense = ExpenseDto(
            id = "exp-1",
            tripId = "trip-1",
            paidByUserId = "kirill",
            merchantName = "Кофе",
            category = "Еда",
            totalAmountKopecks = 50_000L,
            splitAmountKopecks = 50_000L,
            isShared = true,
            idempotencyKey = "key-exp"
        )
        val pendingRequest = SettlementDto(
            id = "set-1",
            tripId = "trip-1",
            fromUserId = "polina",
            toUserId = "kirill",
            amountKopecks = 50_000L,
            kind = "request",
            status = "pending",
            idempotencyKey = "key-req"
        )

        val polinaFeed = ExpenseDbMapper.toPaymentFeedItems(
            expenses = listOf(kirillExpense),
            settlements = listOf(pendingRequest),
            cardsById = emptyMap(),
            usersById = users,
            currentUserId = "polina"
        )
        assertTrue(polinaFeed.isEmpty())

        val completedTransfer = pendingRequest.copy(kind = "transfer", status = "completed")
        val polinaAfterTransfer = ExpenseDbMapper.toPaymentFeedItems(
            expenses = listOf(kirillExpense),
            settlements = listOf(completedTransfer),
            cardsById = emptyMap(),
            usersById = users,
            currentUserId = "polina"
        )
        assertEquals(1, polinaAfterTransfer.size)
        assertEquals("Переводы", polinaAfterTransfer.single().category)
        assertEquals(-50_000L, polinaAfterTransfer.single().amountKopecks)
        assertEquals(PaymentFeedIconType.TRANSFER, polinaAfterTransfer.single().iconType)

        val kirillFeed = ExpenseDbMapper.toPaymentFeedItems(
            expenses = listOf(kirillExpense),
            settlements = listOf(pendingRequest),
            cardsById = emptyMap(),
            usersById = users,
            currentUserId = "kirill"
        )
        assertEquals(1, kirillFeed.size)
        assertEquals("Кофе", kirillFeed.single().title)
        assertEquals(-50_000L, kirillFeed.single().amountKopecks)
        assertTrue(kirillFeed.none { it.iconType == PaymentFeedIconType.TRANSFER })
    }
}
