package ru.ttravel.app.ui.qr

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.KeyboardAwareBackHandler
import ru.ttravel.app.ui.components.TPrimaryButton
import kotlin.math.abs

/**
 * Матрица сгенерированного QR-кода (ISO/IEC 18004, уровень коррекции M, Byte mode).
 */
class QrCodeMatrix(
    val size: Int,
    private val modules: BooleanArray
) {
    fun isDark(row: Int, col: Int): Boolean = modules[row * size + col]
}

/**
 * Кроссплатформенный генератор QR-кодов (версии 1..3, Byte mode, ECC-M) без внешних зависимостей.
 */
object QrCodeGenerator {
    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewords: Int,
        val alignmentCoords: IntArray
    )

    private val versions = listOf(
        VersionSpec(1, 21, 16, 10, intArrayOf()),
        VersionSpec(2, 25, 28, 16, intArrayOf(6, 18)),
        VersionSpec(3, 29, 44, 26, intArrayOf(6, 22))
    )

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    fun encode(content: String): QrCodeMatrix {
        val rawBytes = content.encodeToByteArray()
        val spec = versions.firstOrNull { spec ->
            // 4 бита режима + 8 бит длины + 8*N данных + до 4 бит терминатора <= dataCodewords * 8
            rawBytes.size <= spec.dataCodewords - 2
        } ?: versions.last()
        val trimmedBytes = rawBytes.copyOf(minOf(rawBytes.size, spec.dataCodewords - 2))

        val data = encodeDataCodewords(trimmedBytes, spec.dataCodewords)
        val ec = computeReedSolomonEc(data, spec.ecCodewords)
        val allCodewords = data + ec

        val size = spec.size
        val baseModules = BooleanArray(size * size)
        val isFunction = BooleanArray(size * size)

        placeFunctionPatterns(size, spec.alignmentCoords, baseModules, isFunction)
        placeDataBits(size, allCodewords, baseModules, isFunction)

        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestModules = baseModules

        for (mask in 0 until 8) {
            val candidate = baseModules.copyOf()
            applyMask(size, mask, candidate, isFunction)
            placeFormatInfo(size, formatBitsEccM(mask), candidate)
            val penalty = calculatePenalty(size, candidate)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestModules = candidate
            }
        }
        // bestMask already applied inside bestModules
        return QrCodeMatrix(size, bestModules)
    }

    internal fun formatBitsEccM(mask: Int): Int {
        // ECC Level M = 00, mask = 0..7
        val data = mask and 0x7
        var rem = data shl 10
        val poly = 0x537
        for (bit in 14 downTo 10) {
            if (((rem ushr bit) and 1) != 0) {
                rem = rem xor (poly shl (bit - 10))
            }
        }
        return ((data shl 10) or rem) xor 0x5412
    }

    private fun encodeDataCodewords(bytes: ByteArray, dataCodewords: Int): IntArray {
        val bits = ArrayList<Int>(dataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        appendBits(0b0100, 4) // Byte mode
        appendBits(bytes.size, 8)
        for (b in bytes) {
            appendBits(b.toInt() and 0xFF, 8)
        }

        val totalBits = dataCodewords * 8
        val terminatorLen = minOf(4, totalBits - bits.size)
        repeat(terminatorLen) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        val result = IntArray(dataCodewords)
        var idx = 0
        var bitPos = 0
        while (bitPos < bits.size && idx < dataCodewords) {
            var byteVal = 0
            for (k in 0 until 8) {
                byteVal = (byteVal shl 1) or bits[bitPos + k]
            }
            result[idx++] = byteVal
            bitPos += 8
        }
        var padToggle = true
        while (idx < dataCodewords) {
            result[idx++] = if (padToggle) 0xEC else 0x11
            padToggle = !padToggle
        }
        return result
    }

    private fun gfMul(a: Int, b: Int): Int =
        if (a == 0 || b == 0) 0 else gfExp[gfLog[a] + gfLog[b]]

    private fun computeReedSolomonEc(data: IntArray, ecLen: Int): IntArray {
        var gen = intArrayOf(1)
        for (i in 0 until ecLen) {
            val next = IntArray(gen.size + 1)
            for (j in gen.indices) {
                next[j] = next[j] xor gen[j]
                next[j + 1] = next[j + 1] xor gfMul(gen[j], gfExp[i])
            }
            gen = next
        }

        val rem = IntArray(data.size + ecLen)
        data.copyInto(rem)
        for (i in data.indices) {
            val factor = rem[i]
            if (factor != 0) {
                for (j in gen.indices) {
                    rem[i + j] = rem[i + j] xor gfMul(gen[j], factor)
                }
            }
        }
        return rem.copyOfRange(data.size, data.size + ecLen)
    }

    private fun placeFunctionPatterns(
        size: Int,
        alignmentCoords: IntArray,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        fun setFn(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                modules[r * size + c] = dark
                isFunction[r * size + c] = true
            }
        }

        fun placeFinder(top: Int, left: Int) {
            for (dr in -1..7) {
                for (dc in -1..7) {
                    val dist = maxOf(abs(dr - 3), abs(dc - 3))
                    val dark = dist == 3 || dist <= 1
                    setFn(top + dr, left + dc, dark)
                }
            }
        }

        placeFinder(0, 0)
        placeFinder(0, size - 7)
        placeFinder(size - 7, 0)

        for (cr in alignmentCoords) {
            for (cc in alignmentCoords) {
                if (isFunction[cr * size + cc]) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val dist = maxOf(abs(dr), abs(dc))
                        setFn(cr + dr, cc + dc, dist == 2 || dist == 0)
                    }
                }
            }
        }

        for (i in 8 until size - 8) {
            val dark = (i % 2 == 0)
            if (!isFunction[6 * size + i]) setFn(6, i, dark)
            if (!isFunction[i * size + 6]) setFn(i, 6, dark)
        }

        setFn(size - 8, 8, true)

        // Резервируем ячейки под format info (значения запишутся позже)
        for (i in 0..8) {
            if (i != 6) {
                setFn(8, i, false)
                setFn(i, 8, false)
            }
        }
        for (i in size - 7 until size) {
            setFn(i, 8, false)
        }
        for (i in size - 8 until size) {
            setFn(8, i, false)
        }
        setFn(size - 8, 8, true)
    }

    private fun placeDataBits(
        size: Int,
        codewords: IntArray,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        val totalBits = codewords.size * 8
        var bitIdx = 0
        var upward = true
        var col = size - 1
        while (col >= 1) {
            if (col == 6) col--
            for (step in 0 until size) {
                val row = if (upward) size - 1 - step else step
                for (offset in 0..1) {
                    val c = col - offset
                    if (!isFunction[row * size + c]) {
                        val dark = if (bitIdx < totalBits) {
                            val cw = codewords[bitIdx ushr 3]
                            ((cw ushr (7 - (bitIdx and 7))) and 1) != 0
                        } else {
                            false
                        }
                        modules[row * size + c] = dark
                        bitIdx++
                    }
                }
            }
            upward = !upward
            col -= 2
        }
    }

    private fun applyMask(
        size: Int,
        mask: Int,
        modules: BooleanArray,
        isFunction: BooleanArray
    ) {
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (isFunction[r * size + c]) continue
                val invert = when (mask) {
                    0 -> (r + c) % 2 == 0
                    1 -> r % 2 == 0
                    2 -> c % 3 == 0
                    3 -> (r + c) % 3 == 0
                    4 -> ((r / 2) + (c / 3)) % 2 == 0
                    5 -> ((r * c) % 2) + ((r * c) % 3) == 0
                    6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
                    else -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
                }
                if (invert) {
                    modules[r * size + c] = !modules[r * size + c]
                }
            }
        }
    }

    private fun placeFormatInfo(size: Int, formatBits: Int, modules: BooleanArray) {
        fun bit(index: Int): Boolean = ((formatBits ushr index) and 1) != 0

        // Верхний левый блок: биты 14..0
        for (i in 0..5) modules[8 * size + i] = bit(14 - i)
        modules[8 * size + 7] = bit(8)
        modules[8 * size + 8] = bit(7)
        modules[7 * size + 8] = bit(6)
        for (i in 0..5) modules[(5 - i) * size + 8] = bit(5 - i)

        // Нижний левый и верхний правый блоки
        for (i in 0..6) modules[(size - 1 - i) * size + 8] = bit(14 - i)
        for (i in 0..7) modules[8 * size + (size - 8 + i)] = bit(7 - i)
    }

    private fun calculatePenalty(size: Int, modules: BooleanArray): Int {
        var penalty = 0

        // Правило 1: 5+ одинаковых подряд по горизонтали и вертикали
        for (r in 0 until size) {
            var runColor = modules[r * size]
            var runLen = 1
            for (c in 1 until size) {
                val v = modules[r * size + c]
                if (v == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = v
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }
        for (c in 0 until size) {
            var runColor = modules[c]
            var runLen = 1
            for (r in 1 until size) {
                val v = modules[r * size + c]
                if (v == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) penalty += 3 + (runLen - 5)
                    runColor = v
                    runLen = 1
                }
            }
            if (runLen >= 5) penalty += 3 + (runLen - 5)
        }

        // Правило 2: блоки 2x2 одного цвета
        for (r in 0 until size - 1) {
            for (c in 0 until size - 1) {
                val v = modules[r * size + c]
                if (modules[r * size + c + 1] == v &&
                    modules[(r + 1) * size + c] == v &&
                    modules[(r + 1) * size + c + 1] == v
                ) {
                    penalty += 3
                }
            }
        }

        // Правило 3: паттерн 1011101 с 4 белыми с одной из сторон
        fun checkFinderLike(line: (Int) -> Boolean): Int {
            var count = 0
            for (i in 0..size - 11) {
                val forward = line(i) && !line(i + 1) && line(i + 2) && line(i + 3) && line(i + 4) &&
                    !line(i + 5) && line(i + 6) && !line(i + 7) && !line(i + 8) && !line(i + 9) && !line(i + 10)
                val backward = !line(i) && !line(i + 1) && !line(i + 2) && !line(i + 3) && line(i + 4) &&
                    !line(i + 5) && line(i + 6) && line(i + 7) && line(i + 8) && !line(i + 9) && line(i + 10)
                if (forward || backward) count += 40
            }
            return count
        }
        for (r in 0 until size) penalty += checkFinderLike { c -> modules[r * size + c] }
        for (c in 0 until size) penalty += checkFinderLike { r -> modules[r * size + c] }

        // Правило 4: баланс тёмных модулей около 50%
        var darkCount = 0
        for (m in modules) if (m) darkCount++
        val total = size * size
        val percent = (darkCount * 100) / total
        val prev5 = abs(percent - (percent % 5) - 50) / 5
        val next5 = abs(percent + (5 - (percent % 5)) % 5 - 50) / 5
        penalty += minOf(prev5, next5) * 10

        return penalty
    }
}

/**
 * Отрисовывает сканируемый QR-код для строки [content] с тихой зоной по краям.
 */
@Composable
fun QrCodeCanvas(
    content: String,
    modifier: Modifier = Modifier,
    darkColor: Color = Color(0xFF2D2D2D),
    lightColor: Color = Color.White,
    quietZoneModules: Int = 2
) {
    val matrix = remember(content) { QrCodeGenerator.encode(content) }
    Canvas(
        modifier = modifier.background(lightColor)
    ) {
        val totalModules = matrix.size + quietZoneModules * 2
        val moduleSize = minOf(size.width, size.height) / totalModules.toFloat()
        val drawSize = moduleSize * totalModules
        val offsetX = (size.width - drawSize) / 2f
        val offsetY = (size.height - drawSize) / 2f

        for (r in 0 until matrix.size) {
            for (c in 0 until matrix.size) {
                if (matrix.isDark(r, c)) {
                    drawRect(
                        color = darkColor,
                        topLeft = Offset(
                            x = offsetX + (c + quietZoneModules) * moduleSize,
                            y = offsetY + (r + quietZoneModules) * moduleSize
                        ),
                        size = Size(moduleSize + 0.5f, moduleSize + 0.5f)
                    )
                }
            }
        }
    }
}

/**
 * Единый модальный оверлей с QR-кодом (для профиля или поездки) и кнопкой сканирования.
 * Закрывается тапом по затемнённой области вокруг белой карточки.
 */
@Composable
fun QrCodeModalOverlay(
    title: String,
    code: String?,
    isLoading: Boolean = false,
    onDismiss: () -> Unit,
    onScanQrClick: () -> Unit
) {
    val normalizedCode = code?.trim()?.uppercase()?.takeIf { it.isNotBlank() }

    KeyboardAwareBackHandler(
        canNavigateBack = true,
        onNavigateBack = onDismiss
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 31.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(16.dp),
            color = TWhite,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        normalizedCode != null -> {
                            QrCodeCanvas(
                                content = normalizedCode,
                                modifier = Modifier.fillMaxSize(),
                                darkColor = Color(0xFF2D2D2D),
                                lightColor = TWhite,
                                quietZoneModules = 2
                            )
                        }
                        isLoading -> {
                            CircularProgressIndicator(
                                color = TPurple,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        else -> {
                            Text(
                                text = "Не удалось загрузить QR-код",
                                fontSize = 14.sp,
                                color = TSecondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(22.dp))

                TPrimaryButton(
                    text = "Сканировать QR-код",
                    onClick = onScanQrClick,
                    height = 54.dp
                )
            }
        }
    }
}
