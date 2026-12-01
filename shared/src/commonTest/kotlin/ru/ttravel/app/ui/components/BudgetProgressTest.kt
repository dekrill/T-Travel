package ru.ttravel.app.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class BudgetProgressTest {

    @Test
    fun calculatesBudgetFractionAndClampsOverBudgetToFull() {
        assertEquals(0f, computeBudgetProgressFraction(0L, 15_000_000L))
        assertEquals(0f, computeBudgetProgressFraction(0L, 0L))
        assertEquals(0.5f, computeBudgetProgressFraction(75_000_00L, 150_000_00L), 0.0001f)
        assertEquals(1f, computeBudgetProgressFraction(150_00L, 100_00L))
        assertEquals(1f, computeBudgetProgressFraction(500_00L, 0L))
    }

    @Test
    fun formatsProgressAmountsCleanlyWithoutTrailingZeroCents() {
        assertEquals("12 216", formatProgressAmountKopecks(1_221_600L))
        assertEquals("150 000", formatProgressAmountKopecks(15_000_000L))
        assertEquals("150", formatProgressAmountKopecks(15_000L))
        assertEquals("100", formatProgressAmountKopecks(10_000L))
        assertEquals("590,12", formatProgressAmountKopecks(59_012L))
    }
}
