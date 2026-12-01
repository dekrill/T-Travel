package ru.ttravel.app.ui.expenses

import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.ExpenseSplitDto
import ru.ttravel.app.data.model.SettlementDto
import ru.ttravel.app.data.model.TripMemberDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.payments.PaymentCardUi
import ru.ttravel.app.ui.payments.PaymentFeedIconType
import ru.ttravel.app.ui.payments.PaymentFeedItemUi
import ru.ttravel.app.ui.trips.CalendarDate
import ru.ttravel.app.ui.trips.hatFromCode

/**
 * Преобразование DTO моделей Supabase в UI-модели экранов трат и платежей.
 */
object ExpenseDbMapper {

    fun computeUserDeltaForExpense(
        expense: ExpenseDto,
        splits: List<ExpenseSplitDto>,
        currentUserId: String?
    ): Long {
        if (currentUserId.isNullOrBlank()) return 0L
        if (expense.paidByUserId == currentUserId) {
            if (splits.isEmpty()) return -expense.splitAmountKopecks
            val othersTotal = splits
                .filter { it.userId != currentUserId && it.shareAmountKopecks > 0L }
                .sumOf { it.shareAmountKopecks }
            return -othersTotal
        }
        val myShare = splits.firstOrNull { it.userId == currentUserId }?.shareAmountKopecks ?: 0L
        return -myShare
    }

    /**
     * Вычисляет дельту по каждой операции поездки с учётом выполненных переводов (`settlements`).
     * Пока плательщику не вернули долю других участников, его дельта отрицательная (красная);
     * после получения подтверждённого перевода долга знак меняется на `+` (зелёный).
     */
    fun computeExpenseUserDeltas(
        expenses: List<ExpenseDto>,
        splitsByExpenseId: Map<String, List<ExpenseSplitDto>>,
        settlements: List<SettlementDto>,
        currentUserId: String?
    ): Map<String, Long> {
        if (currentUserId.isNullOrBlank()) return emptyMap()

        val incomingPoolBySender = mutableMapOf<String, Long>()
        for (st in settlements) {
            if (st.kind == "transfer" && st.status == "completed" && st.toUserId == currentUserId) {
                incomingPoolBySender[st.fromUserId] =
                    (incomingPoolBySender[st.fromUserId] ?: 0L) + st.amountKopecks
            }
        }

        val orderedExpenses = expenses.sortedWith(
            compareBy<ExpenseDto>({ it.occurredAt ?: "" }, { it.id ?: it.idempotencyKey })
        )
        val result = mutableMapOf<String, Long>()
        for (expense in orderedExpenses) {
            val expKey = expense.id ?: expense.idempotencyKey
            val splits = splitsByExpenseId[expense.id].orEmpty()
            if (expense.paidByUserId == currentUserId) {
                if (expense.status == "disputed") {
                    result[expKey] = 0L
                    continue
                }
                val otherSplits = splits.filter { it.userId != currentUserId && it.shareAmountKopecks > 0L }
                if (otherSplits.isEmpty()) {
                    result[expKey] = if (splits.isEmpty()) -expense.splitAmountKopecks else 0L
                } else {
                    var totalOthers = 0L
                    var totalRepaid = 0L
                    for (split in otherSplits) {
                        totalOthers += split.shareAmountKopecks
                        val available = incomingPoolBySender[split.userId] ?: 0L
                        val covered = minOf(split.shareAmountKopecks, available)
                        if (covered > 0L) {
                            incomingPoolBySender[split.userId] = available - covered
                            totalRepaid += covered
                        }
                    }
                    val unpaid = (totalOthers - totalRepaid).coerceAtLeast(0L)
                    result[expKey] = when {
                        totalOthers > 0L && unpaid == 0L -> +totalOthers
                        unpaid > 0L -> -unpaid
                        else -> 0L
                    }
                }
            } else {
                val myShare = splits.firstOrNull { it.userId == currentUserId }?.shareAmountKopecks ?: 0L
                result[expKey] = -myShare
            }
        }
        return result
    }

    fun formatDateGroup(occurredAt: String?): String {
        if (occurredAt.isNullOrBlank()) return "Сегодня"
        val parsed = CalendarDate.parseIsoOrNull(occurredAt.take(10)) ?: return "Недавние"
        return parsed.toDayMonthGenitive(includeYear = false)
    }

    fun formatDateTimeLabel(occurredAt: String?): String {
        if (occurredAt.isNullOrBlank()) return "Сегодня"
        val dateLabel = formatDateGroup(occurredAt)
        val timeStart = occurredAt.indexOf('T').takeIf { it >= 0 }
            ?: occurredAt.indexOf(' ').takeIf { it >= 0 }
            ?: return dateLabel
        val timePart = occurredAt.substring(timeStart + 1).take(5)
        return if (timePart.length == 5 && timePart[2] == ':') {
            "$dateLabel, $timePart"
        } else {
            dateLabel
        }
    }

    fun toTripParticipantUi(
        profile: UserProfileDto,
        member: TripMemberDto?,
        organizerId: String?
    ): TripParticipantUi {
        val isOrg = (member?.systemRole == "organizer") || (profile.id == organizerId)
        val role = if (isOrg) TripRole.ORGANIZER else TripRole.MEMBER
        val travelRole = member?.travelRole
        val subtitle = when {
            isOrg -> "Организатор"
            !travelRole.isNullOrBlank() -> travelRole
            else -> "Участник"
        }
        return TripParticipantUi(
            id = profile.id,
            name = profile.name,
            subtitle = subtitle,
            role = role,
            hat = hatFromCode(profile.activeHatCode),
            avatarPreset = profile.avatarPreset,
            isOrganizer = isOrg
        )
    }

    fun toExpenseOperationUi(
        expense: ExpenseDto,
        splits: List<ExpenseSplitDto>,
        participantsById: Map<String, TripParticipantUi>,
        cardsById: Map<String, CardDto>,
        currentUserId: String?,
        overrideDeltaKopecks: Long? = null
    ): ExpenseOperationUi {
        val card = expense.cardId?.let { cardsById[it] }
        val isCash = expense.paymentType == "cash"
        val cardTitle = when {
            isCash -> "Наличные"
            card != null -> card.title
            else -> "Карта"
        }
        val shareItems = splits.map { split ->
            val participant = participantsById[split.userId] ?: TripParticipantUi(
                id = split.userId,
                name = "Участник",
                subtitle = "Участник"
            )
            ParticipantShareUi(participant = participant, shareKopecks = split.shareAmountKopecks)
        }
        val delta = overrideDeltaKopecks ?: computeUserDeltaForExpense(expense, splits, currentUserId)
        val isSplit = expense.isShared || shareItems.isNotEmpty()
        return ExpenseOperationUi(
            id = expense.id ?: expense.idempotencyKey,
            merchantName = expense.merchantName,
            category = expense.category,
            cardTitle = cardTitle,
            cardLast4 = card?.last4 ?: "2846",
            cardBalanceKopecks = card?.balanceKopecks,
            dateGroup = formatDateGroup(expense.occurredAt),
            dateTimeLabel = formatDateTimeLabel(expense.occurredAt),
            totalAmountKopecks = expense.totalAmountKopecks,
            splitDeltaKopecks = if (delta != 0L) delta else null,
            cashbackKopecks = expense.cashbackKopecks,
            isSplit = isSplit,
            paymentType = if (isCash) ExpensePaymentType.CASH else ExpensePaymentType.CARD,
            status = if (expense.status == "disputed") ExpenseStatus.DISPUTED else ExpenseStatus.ACTIVE,
            disputeReason = expense.disputeReason,
            address = expense.address,
            receiptAttached = !expense.receiptUrl.isNullOrBlank(),
            receiptUrl = expense.receiptUrl,
            logoKey = expense.merchantLogoKey,
            splits = shareItems
        )
    }

    fun isTravelCardStyle(cardStyle: String): Boolean {
        val style = cardStyle.lowercase()
        return style.startsWith("travel") || style == "t_travel"
    }

    fun toPaymentCardUi(card: CardDto): PaymentCardUi = PaymentCardUi(
        id = card.id ?: card.last4,
        title = card.title,
        last4 = card.last4,
        balanceKopecks = card.balanceKopecks,
        isTravelCard = isTravelCardStyle(card.cardStyle),
        cardStyle = card.cardStyle
    )

    fun toPaymentFeedItems(
        expenses: List<ExpenseDto>,
        settlements: List<SettlementDto>,
        cardsById: Map<String, CardDto>,
        usersById: Map<String, UserProfileDto>,
        currentUserId: String?
    ): List<PaymentFeedItemUi> {
        // В персональной ленте «Платежи» показываем только собственные покупки текущего пользователя,
        // а не чужие траты в виде зелёного прихода.
        val expenseItems = expenses
            .filter { it.paidByUserId == currentUserId }
            .map { exp ->
                val cardLabel = when {
                    exp.paymentType == "cash" -> "Наличные"
                    exp.cardId != null -> cardsById[exp.cardId]?.title ?: "Карта"
                    else -> "Карта"
                }
                val iconType = when {
                    "транспорт" in exp.category.lowercase() -> PaymentFeedIconType.TRANSPORT
                    "маркет" in exp.category.lowercase() || "магазин" in exp.category.lowercase() ->
                        PaymentFeedIconType.SUPERMARKET
                    else -> PaymentFeedIconType.DEFAULT
                }
                val cashbackLabel = if (exp.cashbackKopecks > 0L) {
                    "+${exp.cashbackKopecks / 100L}"
                } else {
                    null
                }
                exp to PaymentFeedItemUi(
                    id = "exp_${exp.id ?: exp.idempotencyKey}",
                    dateGroup = formatDateGroup(exp.occurredAt),
                    title = exp.merchantName,
                    category = exp.category,
                    amountKopecks = -exp.totalAmountKopecks,
                    cardTitle = cardLabel,
                    cashbackBadge = cashbackLabel,
                    iconType = iconType
                )
            }

        // В личной ленте «Платежи» показываем только выполненные переводы (kind == "transfer", status == "completed"),
        // чтобы неподтверждённый запрос на перевод не выглядел как уже списанная/переведённая сумма.
        val settlementItems = settlements.mapNotNull { st ->
            if (st.kind == "transfer" && st.status == "completed") {
                val isOutgoing = st.fromUserId == currentUserId
                val peerId = if (isOutgoing) st.toUserId else st.fromUserId
                val peerName = usersById[peerId]?.name ?: "Участник"
                val cardLabel = st.fromCardId?.let { cardsById[it]?.title } ?: "Перевод"
                st to PaymentFeedItemUi(
                    id = "set_${st.id ?: st.idempotencyKey}",
                    dateGroup = formatDateGroup(st.createdAt),
                    title = peerName,
                    category = "Переводы",
                    amountKopecks = if (isOutgoing) -st.amountKopecks else st.amountKopecks,
                    cardTitle = cardLabel,
                    iconType = PaymentFeedIconType.TRANSFER
                )
            } else {
                null
            }
        }

        val combined = buildList {
            expenseItems.forEach { (exp, item) ->
                add((exp.occurredAt ?: exp.createdAt ?: "") to item)
            }
            settlementItems.forEach { (st, item) ->
                add((st.createdAt ?: "") to item)
            }
        }
        return combined
            .sortedByDescending { (ts, _) -> ts.ifBlank { "9999-12-31T23:59:59" } }
            .map { it.second }
    }
}
