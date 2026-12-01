package ru.ttravel.app.ui.payments

import androidx.compose.runtime.Immutable

enum class PaymentFeedIconType {
    INTEREST,
    TRANSFER,
    TRANSPORT,
    SUPERMARKET,
    DEFAULT
}

@Immutable
data class PaymentCardUi(
    val id: String,
    val title: String,
    val last4: String,
    val balanceKopecks: Long,
    val isTravelCard: Boolean = false,
    val cardStyle: String = if (isTravelCard) "travel_leather" else "black"
)

@Immutable
data class PaymentFeedItemUi(
    val id: String,
    val dateGroup: String,
    val dayTotalKopecks: Long? = null,
    val title: String,
    val category: String,
    val amountKopecks: Long,
    val cardTitle: String,
    val cashbackBadge: String? = null,
    val iconType: PaymentFeedIconType = PaymentFeedIconType.DEFAULT
)

internal object PaymentPreviewSamples {
    val travelCard = PaymentCardUi(
        id = "card_travel",
        title = "T-travel",
        last4 = "1345",
        balanceKopecks = 4_752_300L,
        isTravelCard = true
    )

    val blackCard = PaymentCardUi(
        id = "card_black",
        title = "T-bank Black",
        last4 = "2847",
        balanceKopecks = 5_219_800L,
        isTravelCard = false
    )

    val feedItems = listOf(
        PaymentFeedItemUi(
            id = "p1",
            dateGroup = "Сегодня",
            title = "Проценты на остаток",
            category = "Проценты",
            amountKopecks = 14_719L,
            cardTitle = "Япония",
            iconType = PaymentFeedIconType.INTEREST
        ),
        PaymentFeedItemUi(
            id = "p2",
            dateGroup = "Вчера",
            dayTotalKopecks = -15_500L,
            title = "Евгений Ф.",
            category = "Переводы",
            amountKopecks = -8_999L,
            cardTitle = "Black",
            iconType = PaymentFeedIconType.TRANSFER
        ),
        PaymentFeedItemUi(
            id = "p3",
            dateGroup = "Вчера",
            dayTotalKopecks = -15_500L,
            title = "Транспорт Омска",
            category = "Местный транспорт",
            amountKopecks = -6_600L,
            cardTitle = "Дебетовая карта",
            iconType = PaymentFeedIconType.TRANSPORT
        ),
        PaymentFeedItemUi(
            id = "p4",
            dateGroup = "25 ноября",
            dayTotalKopecks = -12_900L,
            title = "Ярче!",
            category = "Супермаркеты",
            amountKopecks = -12_999L,
            cardTitle = "Деньги",
            cashbackBadge = "+1",
            iconType = PaymentFeedIconType.SUPERMARKET
        )
    )
}
