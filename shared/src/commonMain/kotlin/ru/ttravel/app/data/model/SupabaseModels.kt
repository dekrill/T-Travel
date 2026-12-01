package ru.ttravel.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val id: String,
    val name: String,
    @SerialName("avatar_preset") val avatarPreset: String = "male",
    @SerialName("active_hat_code") val activeHatCode: String? = null,
    @SerialName("invite_code") val inviteCode: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class FriendshipDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("friend_id") val friendId: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class CountryDto(
    val code: String,
    val name: String,
    @SerialName("currency_code") val currencyCode: String,
    @SerialName("exchange_rate_to_rub") val exchangeRateToRub: Double = 1.0,
    @SerialName("cover_url") val coverUrl: String? = null,
    @SerialName("greeting_phrase") val greetingPhrase: String = "Добрый день",
    @SerialName("hat_code") val hatCode: String? = null
)

@Serializable
data class CardDto(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    val title: String,
    val last4: String,
    @SerialName("card_style") val cardStyle: String = "black",
    @SerialName("balance_kopecks") val balanceKopecks: Long = 0L,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class TripDto(
    val id: String? = null,
    val title: String,
    @SerialName("country_code") val countryCode: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    @SerialName("budget_kopecks") val budgetKopecks: Long? = null,
    val status: String = "planned",
    @SerialName("cover_url") val coverUrl: String? = null,
    @SerialName("payment_card_id") val paymentCardId: String? = null,
    @SerialName("invite_code") val inviteCode: String? = null,
    @SerialName("created_by") val createdBy: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class TripMemberDto(
    val id: String? = null,
    @SerialName("trip_id") val tripId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("system_role") val systemRole: String = "participant",
    @SerialName("travel_role") val travelRole: String = "Участник",
    @SerialName("joined_at") val joinedAt: String? = null
)

@Serializable
data class ExpenseDto(
    val id: String? = null,
    @SerialName("trip_id") val tripId: String,
    @SerialName("paid_by_user_id") val paidByUserId: String,
    @SerialName("card_id") val cardId: String? = null,
    @SerialName("payment_type") val paymentType: String = "card",
    @SerialName("merchant_name") val merchantName: String,
    val category: String = "Другое",
    @SerialName("merchant_logo_key") val merchantLogoKey: String? = null,
    val address: String? = null,
    @SerialName("total_amount_kopecks") val totalAmountKopecks: Long,
    @SerialName("split_amount_kopecks") val splitAmountKopecks: Long,
    @SerialName("cashback_kopecks") val cashbackKopecks: Long = 0L,
    @SerialName("split_mode") val splitMode: String = "equal",
    @SerialName("is_shared") val isShared: Boolean = false,
    @SerialName("receipt_url") val receiptUrl: String? = null,
    val status: String = "active",
    @SerialName("dispute_reason") val disputeReason: String? = null,
    @SerialName("disputed_by") val disputedBy: String? = null,
    @SerialName("disputed_at") val disputedAt: String? = null,
    @SerialName("occurred_at") val occurredAt: String? = null,
    @SerialName("idempotency_key") val idempotencyKey: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class ExpenseSplitDto(
    val id: String? = null,
    @SerialName("expense_id") val expenseId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("share_amount_kopecks") val shareAmountKopecks: Long
)

@Serializable
data class SplitInputDto(
    @SerialName("user_id") val userId: String,
    @SerialName("share_amount_kopecks") val shareAmountKopecks: Long
)

@Serializable
data class CreateExpenseWithSplitsRpc(
    @SerialName("p_trip_id") val tripId: String,
    @SerialName("p_paid_by_user_id") val paidByUserId: String,
    @SerialName("p_card_id") val cardId: String? = null,
    @SerialName("p_payment_type") val paymentType: String = "card",
    @SerialName("p_merchant_name") val merchantName: String,
    @SerialName("p_category") val category: String = "Другое",
    @SerialName("p_merchant_logo_key") val merchantLogoKey: String? = null,
    @SerialName("p_address") val address: String? = null,
    @SerialName("p_total_amount_kopecks") val totalAmountKopecks: Long,
    @SerialName("p_split_amount_kopecks") val splitAmountKopecks: Long,
    @SerialName("p_cashback_kopecks") val cashbackKopecks: Long = 0L,
    @SerialName("p_split_mode") val splitMode: String = "equal",
    @SerialName("p_is_shared") val isShared: Boolean = false,
    @SerialName("p_receipt_url") val receiptUrl: String? = null,
    @SerialName("p_occurred_at") val occurredAt: String? = null,
    @SerialName("p_idempotency_key") val idempotencyKey: String,
    @SerialName("p_splits") val splits: List<SplitInputDto> = emptyList()
)

@Serializable
data class SettlementDto(
    val id: String? = null,
    @SerialName("trip_id") val tripId: String? = null,
    @SerialName("from_user_id") val fromUserId: String,
    @SerialName("to_user_id") val toUserId: String,
    @SerialName("from_card_id") val fromCardId: String? = null,
    @SerialName("amount_kopecks") val amountKopecks: Long,
    val kind: String = "transfer",
    val status: String = "completed",
    @SerialName("idempotency_key") val idempotencyKey: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class TripPlanItemDto(
    val id: String? = null,
    @SerialName("trip_id") val tripId: String,
    val title: String,
    @SerialName("estimated_kopecks") val estimatedKopecks: Long? = null,
    val status: String = "proposed",
    @SerialName("created_by") val createdBy: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class NotificationDto(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("trip_id") val tripId: String? = null,
    val type: String,
    val title: String,
    val body: String,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null
)
