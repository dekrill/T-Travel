package ru.ttravel.app.domain

import ru.ttravel.app.data.model.SettlementDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SettlementAllocatorTest {

    private fun request(
        id: String,
        amountKopecks: Long,
        createdAt: String = "2026-12-01T10:00:00"
    ) = SettlementDto(
        id = id,
        tripId = "trip-1",
        fromUserId = "alice",
        toUserId = "bob",
        amountKopecks = amountKopecks,
        kind = "request",
        status = "pending",
        idempotencyKey = "key-$id",
        createdAt = createdAt
    )

    @Test
    fun partialPaymentKeepsRequestPendingWithRemainder() {
        val result = SettlementAllocator.applyPayment(
            settlements = listOf(request("req-1", 100_000L)),
            requestIds = listOf("req-1"),
            amountKopecks = 40_000L
        )

        assertEquals(1, result.size)
        val remaining = result.single()
        assertEquals("req-1", remaining.id)
        assertEquals("pending", remaining.status)
        assertEquals(60_000L, remaining.amountKopecks)
    }

    @Test
    fun fullPaymentRemovesRequest() {
        val result = SettlementAllocator.applyPayment(
            settlements = listOf(request("req-1", 100_000L)),
            requestIds = listOf("req-1"),
            amountKopecks = 100_000L
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun paymentIsAllocatedAcrossRequestsFromOldestToNewest() {
        val result = SettlementAllocator.applyPayment(
            settlements = listOf(
                request("req-new", 50_000L, createdAt = "2026-12-02T10:00:00"),
                request("req-old", 50_000L, createdAt = "2026-12-01T10:00:00")
            ),
            requestIds = listOf("req-old", "req-new"),
            amountKopecks = 70_000L
        )

        assertEquals(1, result.size)
        assertEquals("req-new", result.single().id)
        assertEquals(30_000L, result.single().amountKopecks)
    }

    @Test
    fun paymentDoesNotTouchUnrelatedRequests() {
        val unrelated = request("req-other", 80_000L)
        val result = SettlementAllocator.applyPayment(
            settlements = listOf(request("req-1", 100_000L), unrelated),
            requestIds = listOf("req-1"),
            amountKopecks = 100_000L
        )

        assertEquals(listOf(unrelated), result)
    }

    @Test
    fun excessPaymentLeavesNoRequests() {
        val result = SettlementAllocator.applyPayment(
            settlements = listOf(request("req-1", 100_000L)),
            requestIds = listOf("req-1"),
            amountKopecks = 150_000L
        )

        assertTrue(result.isEmpty())
    }
}
