package ru.ttravel.app.ui.expenses

import androidx.compose.runtime.Immutable
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.components.formatRubles
import kotlin.math.abs

/**
 * Форматирует сумму в копейках [Long] с использованием [formatRubles] (без Float/Double).
 * Например: 2135600L -> "21 356 ₽", 1435617L -> "14 356,17 ₽".
 */
fun formatKopecks(
    amountKopecks: Long,
    showPlusSign: Boolean = false,
    showCurrency: Boolean = true,
    alwaysShowKopecks: Boolean = false
): String {
    val absKopecks = abs(amountKopecks)
    val rubles = absKopecks / 100L
    val kopecks = absKopecks % 100L
    val rublesText = formatRubles(rubles)
    val fraction = if (alwaysShowKopecks || kopecks != 0L) {
        "," + kopecks.toString().padStart(2, '0')
    } else {
        ""
    }
    val sign = when {
        amountKopecks < 0L -> "-"
        amountKopecks > 0L && showPlusSign -> "+"
        else -> ""
    }
    val currency = if (showCurrency) " ₽" else ""
    return "$sign$rublesText$fraction$currency"
}

/**
 * Форматирует сумму в копейках для текстового поля ввода.
 */
fun formatEditableKopecks(amountKopecks: Long): String {
    if (amountKopecks <= 0L) return ""
    val rubles = amountKopecks / 100L
    val kopecks = amountKopecks % 100L
    val rublesText = formatRubles(rubles)
    return if (kopecks != 0L) {
        "$rublesText,${kopecks.toString().padStart(2, '0')}"
    } else {
        rublesText
    }
}

/**
 * Нормализует пользовательский ввод денежной суммы (разрешает цифры и не более одного разделителя,
 * максимум 2 знака после запятой).
 */
fun sanitizeKopecksInput(raw: String): String {
    val cleaned = raw.replace(" ", "")
        .replace("\u00A0", "")
        .replace("₽", "")
        .replace('.', ',')
    val result = StringBuilder()
    var hasComma = false
    var decimalDigits = 0
    for (ch in cleaned) {
        when {
            ch.isDigit() -> {
                if (hasComma) {
                    if (decimalDigits < 2) {
                        result.append(ch)
                        decimalDigits++
                    }
                } else {
                    result.append(ch)
                }
            }
            ch == ',' && !hasComma -> {
                if (result.isEmpty()) {
                    result.append('0')
                }
                result.append(',')
                hasComma = true
            }
        }
    }
    return result.toString()
}

/**
 * Парсит строковый ввод суммы строго в копейки [Long] без использования Float/Double.
 */
fun parseKopecksInput(raw: String): Long? {
    val normalized = sanitizeKopecksInput(raw)
    if (normalized.isEmpty()) return null
    val parts = normalized.split(',')
    val rublesPart = parts[0]
    if (rublesPart.isEmpty()) return null
    val rubles = rublesPart.toLongOrNull() ?: return null
    if (rubles > Long.MAX_VALUE / 100L) return null

    val kopecks = if (parts.size > 1) {
        val frac = parts[1].padEnd(2, '0').take(2)
        frac.toLongOrNull() ?: return null
    } else {
        0L
    }
    val total = rubles * 100L + kopecks
    return if (total >= 0L) total else null
}

/**
 * Делит сумму в копейках поровну с распределением остатка по первым участникам
 * (строго целочисленная арифметика [Long]).
 */
fun splitKopecksEqually(
    totalKopecks: Long,
    participants: List<TripParticipantUi>
): List<ParticipantShareUi> {
    if (participants.isEmpty()) return emptyList()
    val safeTotal = totalKopecks.coerceAtLeast(0L)
    val base = safeTotal / participants.size
    val remainder = safeTotal % participants.size
    return participants.mapIndexed { index, participant ->
        val extra = if (index < remainder) 1L else 0L
        ParticipantShareUi(participant = participant, shareKopecks = base + extra)
    }
}

enum class ExpensePaymentType {
    CARD,
    CASH
}

enum class ExpenseStatus {
    ACTIVE,
    DISPUTED
}

enum class SplitMode {
    EQUAL,
    BY_SHARES
}

enum class SplitSuccessOrigin {
    CARD_EXPENSE,
    CASH_EXPENSE
}

@Immutable
data class TripParticipantUi(
    val id: String,
    val name: String,
    val subtitle: String,
    val role: TripRole = TripRole.MEMBER,
    val hat: CountryHat = CountryHat.NONE,
    val avatarPreset: String = "male",
    val isOrganizer: Boolean = false
)

@Immutable
data class ParticipantShareUi(
    val participant: TripParticipantUi,
    val shareKopecks: Long
)

@Immutable
data class ParticipantDebtUi(
    val participant: TripParticipantUi,
    val amountKopecks: Long
)

@Immutable
data class TripSummaryHeaderUi(
    val tripTitle: String,
    val durationLabel: String,
    val organizerName: String,
    val cardLabel: String,
    val groupNamesLabel: String,
    val participants: List<TripParticipantUi> = emptyList()
)

@Immutable
data class ExpenseOperationUi(
    val id: String,
    val merchantName: String,
    val category: String,
    val cardTitle: String,
    val cardLast4: String = "2846",
    val cardBalanceKopecks: Long? = null,
    val dateGroup: String,
    val dateTimeLabel: String,
    val totalAmountKopecks: Long,
    val splitDeltaKopecks: Long? = null,
    val cashbackKopecks: Long = 0L,
    val isSplit: Boolean = false,
    val paymentType: ExpensePaymentType = ExpensePaymentType.CARD,
    val status: ExpenseStatus = ExpenseStatus.ACTIVE,
    val disputeReason: String? = null,
    val address: String? = null,
    val receiptAttached: Boolean = false,
    val receiptUrl: String? = null,
    val logoKey: String? = null,
    val splits: List<ParticipantShareUi> = emptyList()
)

internal object ExpensePreviewSamples {
    val kirill = TripParticipantUi(
        id = "kirill",
        name = "Кирилл",
        subtitle = "Организатор",
        role = TripRole.ORGANIZER,
        hat = CountryHat.NONE,
        isOrganizer = true
    )
    val polina = TripParticipantUi(
        id = "polina",
        name = "Полина",
        subtitle = "3 поездки вместе",
        role = TripRole.MEMBER,
        hat = CountryHat.VIETNAM,
        avatarPreset = "female"
    )
    val eva = TripParticipantUi(
        id = "eva",
        name = "Ева",
        subtitle = "В поездке",
        role = TripRole.MEMBER,
        hat = CountryHat.NONE,
        avatarPreset = "female"
    )

    val chuvachkiHeader = TripSummaryHeaderUi(
        tripTitle = "ЧУВАЧКИ",
        durationLabel = "Время путешествия: 14 дней",
        organizerName = "Организатор: Кирилл",
        cardLabel = "Карта путешествия: T-bank Black • 2847",
        groupNamesLabel = "Группа: Полина, Ева",
        participants = listOf(polina, eva, kirill)
    )

    val asicsSplit = ExpenseOperationUi(
        id = "exp_asics",
        merchantName = "AsicsTiger",
        category = "Гипермаркет",
        cardTitle = "Black",
        cardLast4 = "2846",
        cardBalanceKopecks = 47_133_45L,
        dateGroup = "Сегодня",
        dateTimeLabel = "3 декабря, 13:02",
        totalAmountKopecks = 21_356_00L,
        splitDeltaKopecks = -13_754_00L,
        cashbackKopecks = 23_00L,
        isSplit = true,
        address = "Япония, 〒135-8707 Tokyo, Minato City, Daiba, 1 Chome−7−1 アクアシティお台場 3F",
        logoKey = "asicstiger",
        splits = listOf(
            ParticipantShareUi(polina, 6_123_00L),
            ParticipantShareUi(eva, 7_631_00L)
        )
    )

    val asicsUnsplit = asicsSplit.copy(
        totalAmountKopecks = -21_356_00L,
        splitDeltaKopecks = null,
        isSplit = false,
        splits = emptyList()
    )

    val rtmartPositive = ExpenseOperationUi(
        id = "exp_rtmart_1",
        merchantName = "RT-mart",
        category = "Гипермаркет",
        cardTitle = "T-travel",
        cardLast4 = "1345",
        cardBalanceKopecks = 47_523_00L,
        dateGroup = "2 декабря",
        dateTimeLabel = "2 декабря, 18:40",
        totalAmountKopecks = 590_12L,
        splitDeltaKopecks = 123_09L,
        isSplit = true,
        logoKey = "rtmart"
    )

    val adidasUnsplit = ExpenseOperationUi(
        id = "exp_adidas",
        merchantName = "Adidas",
        category = "Спортмаркет",
        cardTitle = "Black",
        cardLast4 = "2846",
        cardBalanceKopecks = 47_133_45L,
        dateGroup = "1 декабря",
        dateTimeLabel = "1 декабря, 13:02",
        totalAmountKopecks = -16_784_00L,
        cashbackKopecks = 19_00L,
        isSplit = false,
        address = "Япония, 〒135-8707 Tokyo, Minato City, Daiba, 1 Chome−7−1 アクアシティお台場 3F",
        logoKey = "adidas"
    )

    val popMartPositive = ExpenseOperationUi(
        id = "exp_popmart",
        merchantName = "POP MART",
        category = "Магазин игрушек",
        cardTitle = "T-travel",
        cardLast4 = "1345",
        dateGroup = "1 декабря",
        dateTimeLabel = "1 декабря, 15:10",
        totalAmountKopecks = 9_435_00L,
        splitDeltaKopecks = 2_358_75L,
        isSplit = true,
        logoKey = "popmart"
    )

    val rtmartSecond = ExpenseOperationUi(
        id = "exp_rtmart_2",
        merchantName = "RT-mart",
        category = "Гипермаркет",
        cardTitle = "T-travel",
        cardLast4 = "1345",
        dateGroup = "1 декабря",
        dateTimeLabel = "1 декабря, 11:20",
        totalAmountKopecks = 1_020_68L,
        splitDeltaKopecks = 255_17L,
        isSplit = true,
        logoKey = "rtmart"
    )

    val sampleOperations = listOf(
        asicsSplit,
        rtmartPositive,
        adidasUnsplit,
        popMartPositive,
        rtmartSecond
    )

    val sampleUnsplitOperations = listOf(
        asicsUnsplit,
        adidasUnsplit
    )

    val sampleDebtors = listOf(
        ParticipantDebtUi(polina, 6_123_00L),
        ParticipantDebtUi(eva, 7_631_00L)
    )
}
