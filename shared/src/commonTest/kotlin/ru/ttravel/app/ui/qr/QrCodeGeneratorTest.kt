package ru.ttravel.app.ui.qr

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QrCodeGeneratorTest {

    @Test
    fun formatBitsMatchIso18004TableForEccM() {
        val expectedEccM = listOf(
            0x5412, 0x5125, 0x5E7C, 0x5B4B,
            0x45F9, 0x40CE, 0x4F97, 0x4AA0
        )
        for (mask in 0 until 8) {
            assertEquals(expectedEccM[mask], QrCodeGenerator.formatBitsEccM(mask))
        }
    }

    @Test
    fun encodesInviteCodeWithValidFinderTimingAndDarkModule() {
        val matrix = QrCodeGenerator.encode("AB12CD")
        assertEquals(21, matrix.size)

        // Внешняя рамка верхнего левого finder pattern (7x7)
        for (i in 0 until 7) {
            assertTrue(matrix.isDark(0, i))
            assertTrue(matrix.isDark(6, i))
            assertTrue(matrix.isDark(i, 0))
            assertTrue(matrix.isDark(i, 6))
        }
        // Белый разделитель вокруг finder pattern
        for (i in 0 until 8) {
            assertFalse(matrix.isDark(7, i))
            assertFalse(matrix.isDark(i, 7))
        }
        // Обязательный тёмный модуль (4*1 + 9, 8) = (13, 8)
        assertTrue(matrix.isDark(matrix.size - 8, 8))
    }

    @Test
    fun scalesUpToVersion2And3ForLongerStrings() {
        assertEquals(25, QrCodeGenerator.encode("https://ttravel.app/AB12").size)
        assertEquals(29, QrCodeGenerator.encode("https://ttravel.app/profile/AB12CD3456").size)
    }
}
