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
