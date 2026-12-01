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
            return -expense.splitAmountKopecks
        }
        val myShare = splits.firstOrNull { it.userId == currentUserId }?.shareAmountKopecks ?: 0L
        return -myShare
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
            isOrganizer = isOrg
        )
    }

    fun toExpenseOperationUi(
        expense: ExpenseDto,
        splits: List<ExpenseSplitDto>,
        participantsById: Map<String, TripParticipantUi>,
        cardsById: Map<String, CardDto>,
        currentUserId: String?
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
        val delta = computeUserDeltaForExpense(expense, splits, currentUserId)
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

    fun toPaymentCardUi(card: CardDto): PaymentCardUi = PaymentCardUi(
        id = card.id ?: card.last4,
        title = card.title,
        last4 = card.last4,
        balanceKopecks = card.balanceKopecks,
        isTravelCard = card.cardStyle.startsWith("travel") || card.cardStyle == "t_travel"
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
                PaymentFeedItemUi(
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
                PaymentFeedItemUi(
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

        return expenseItems + settlementItems
    }
}
