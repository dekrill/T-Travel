package ru.ttravel.app.data.repository

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.model.CreateExpenseWithSplitsRpc
import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.ExpenseSplitDto
import ru.ttravel.app.data.model.FriendshipDto
import ru.ttravel.app.data.model.NotificationDto
import ru.ttravel.app.data.model.SettlementDto
import ru.ttravel.app.data.model.SplitInputDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.TripMemberDto
import ru.ttravel.app.data.model.TripPlanItemDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.offline.OfflineSyncStore
import ru.ttravel.app.data.offline.OperationType
import ru.ttravel.app.data.offline.PendingOperation
import ru.ttravel.app.data.remote.SupabaseClientProvider

/**
 * Основной репозиторий приложения: Supabase (Postgrest, Auth, Storage) + локальная офлайн-очередь.
 */
class TTravelRepository(
    private val offlineStore: OfflineSyncStore = OfflineSyncStore(),
    private val json: Json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
) {
    private val client get() = SupabaseClientProvider.client

    val isBackendConfigured: Boolean
        get() = SupabaseClientProvider.isConfigured

    suspend fun ensureSignedIn(
        defaultName: String,
        avatarPreset: String = "male"
    ): Result<UserProfileDto> = runCatching {
        check(isBackendConfigured) { "Supabase is not configured" }
        client.auth.awaitInitialization()
        if (client.auth.currentSessionOrNull() == null) {
            client.auth.signInAnonymously()
        }
        val uid = checkNotNull(client.auth.currentUserOrNull()?.id) { "Failed to get auth user id" }

        val existing = client.postgrest.from("users")
            .select { filter { eq("id", uid) } }
            .decodeList<UserProfileDto>()
            .firstOrNull()

        if (existing != null) {
            existing
        } else {
            val created = UserProfileDto(
                id = uid,
                name = defaultName,
                avatarPreset = avatarPreset
            )
            client.postgrest.from("users")
                .upsert(created) { select() }
                .decodeSingle<UserProfileDto>()
        }
    }

    suspend fun updateProfile(name: String, avatarPreset: String): Result<Unit> = runCatching {
        val uid = currentUserId() ?: return@runCatching
        client.postgrest.from("users").update(
            {
                set("name", name)
                set("avatar_preset", avatarPreset)
            }
        ) {
            filter { eq("id", uid) }
        }
    }

    fun currentUserId(): String? {
        if (!isBackendConfigured) return null
        return runCatching { client.auth.currentUserOrNull()?.id }.getOrNull()
    }

    suspend fun fetchCountries(): Result<List<CountryDto>> = runCatching {
        client.postgrest.from("countries")
            .select()
            .decodeList<CountryDto>()
    }

    suspend fun fetchFriends(): Result<List<UserProfileDto>> = runCatching {
        val uid = checkNotNull(currentUserId()) { "Not signed in" }
        val friendships = client.postgrest.from("friendships")
            .select { filter { eq("user_id", uid) } }
            .decodeList<FriendshipDto>()
        val friendIds = friendships.map { it.friendId }.distinct()
        if (friendIds.isEmpty()) return@runCatching emptyList()

        client.postgrest.from("users")
            .select { filter { isIn("id", friendIds) } }
            .decodeList<UserProfileDto>()
    }

    suspend fun addFriendByCode(inviteCode: String): Result<UserProfileDto?> = runCatching {
        val friendId = client.postgrest.rpc(
            function = "add_friend_by_code",
            parameters = buildJsonObject { put("p_invite_code", inviteCode) }
        ).decodeAs<String>()

        client.postgrest.from("users")
            .select { filter { eq("id", friendId) } }
            .decodeList<UserProfileDto>()
            .firstOrNull()
    }

    suspend fun fetchTrips(): Result<List<TripDto>> = runCatching {
        val trips = client.postgrest.from("trips")
            .select { order("start_date", Order.DESCENDING) }
            .decodeList<TripDto>()
        offlineStore.cacheTrips(trips)
        trips
    }.recoverCatching { err ->
        val cached = offlineStore.getCachedTrips()
        if (cached.isNotEmpty()) cached else throw err
    }

    suspend fun createTrip(trip: TripDto): Result<TripDto> = runCatching {
        val uid = currentUserId() ?: ensureSignedIn(defaultName = "Кирилл").getOrThrow().id
        val tripToInsert = if (trip.createdBy.isBlank() || trip.createdBy != uid) {
            trip.copy(createdBy = uid)
        } else {
            trip
        }
        client.postgrest.from("trips")
            .insert(tripToInsert) { select() }
            .decodeSingle<TripDto>()
    }

    suspend fun updateTrip(
        tripId: String,
        title: String,
        countryCode: String,
        startDate: String,
        endDate: String,
        budgetKopecks: Long?,
        coverUrl: String? = null
    ): Result<TripDto> = runCatching {
        val rows = client.postgrest.from("trips").update(
            {
                set("title", title)
                set("country_code", countryCode)
                set("start_date", startDate)
                set("end_date", endDate)
                set("budget_kopecks", budgetKopecks)
                if (coverUrl != null) {
                    set("cover_url", coverUrl)
                }
            }
        ) {
            filter { eq("id", tripId) }
            select()
        }.decodeList<TripDto>()

        val updated = rows.firstOrNull()
            ?: error("Поездка не обновлена (нет прав организатора или миграция RLS не применена)")

        val cached = offlineStore.getCachedTrips().map {
            if (it.id == tripId) updated else it
        }
        offlineStore.cacheTrips(cached)
        updated
    }

    suspend fun uploadTripCover(tripId: String, imageBytes: ByteArray): Result<String> = runCatching {
        val uniqueSuffix = kotlin.random.Random.nextInt(100000, 999999)
        val path = "$tripId/cover_$uniqueSuffix.jpg"
        val bucket = client.storage.from("trip-covers")
        bucket.upload(path, imageBytes) { upsert = true }
        bucket.publicUrl(path)
    }

    suspend fun updateTripCover(tripId: String, coverUrl: String?): Result<TripDto> = runCatching {
        val rpcRows = runCatching {
            client.postgrest.rpc(
                function = "update_trip_cover",
                parameters = buildJsonObject {
                    put("p_trip_id", tripId)
                    put("p_cover_url", coverUrl)
                }
            ).decodeList<TripDto>()
        }.getOrNull()

        val rows = rpcRows ?: client.postgrest.from("trips").update(
            {
                set("cover_url", coverUrl)
            }
        ) {
            filter { eq("id", tripId) }
            select()
        }.decodeList<TripDto>()

        val updated = rows.firstOrNull()
            ?: error("Не удалось обновить обложку поездки")

        val cached = offlineStore.getCachedTrips().map {
            if (it.id == tripId) updated else it
        }
        offlineStore.cacheTrips(cached)
        updated
    }

    suspend fun fetchUsersByIds(userIds: List<String>): Result<List<UserProfileDto>> = runCatching {
        val unique = userIds.distinct().filter { it.isNotBlank() }
        if (unique.isEmpty()) return@runCatching emptyList()
        client.postgrest.from("users")
            .select { filter { isIn("id", unique) } }
            .decodeList<UserProfileDto>()
    }

    suspend fun fetchCardById(cardId: String): Result<CardDto?> = runCatching {
        client.postgrest.from("cards")
            .select { filter { eq("id", cardId) } }
            .decodeList<CardDto>()
            .firstOrNull()
    }

    suspend fun addMembersToTrip(tripId: String, userIds: List<String>): Result<Unit> = runCatching {
        val uniqueIds = userIds.distinct().filter { it.isNotBlank() }
        if (uniqueIds.isEmpty()) return@runCatching
        val rows = uniqueIds.map { uid ->
            TripMemberDto(
                tripId = tripId,
                userId = uid,
                systemRole = "participant",
                travelRole = "Участник"
            )
        }
        client.postgrest.from("trip_members").upsert(rows) {
            onConflict = "trip_id,user_id"
        }
    }

    suspend fun removeMembersFromTrip(tripId: String, userIds: List<String>): Result<Unit> = runCatching {
        val uniqueIds = userIds.distinct().filter { it.isNotBlank() }
        if (uniqueIds.isEmpty()) return@runCatching
        client.postgrest.from("trip_members").delete {
            filter {
                eq("trip_id", tripId)
                isIn("user_id", uniqueIds)
            }
        }
    }

    suspend fun deleteTrip(tripId: String): Result<Unit> = runCatching {
        client.postgrest.from("trips").delete {
            filter { eq("id", tripId) }
        }
        val cached = offlineStore.getCachedTrips().filterNot { it.id == tripId }
        offlineStore.cacheTrips(cached)
    }

    suspend fun leaveTrip(tripId: String): Result<Unit> = runCatching {
        val uid = checkNotNull(currentUserId()) { "Not signed in" }
        client.postgrest.from("trip_members").delete {
            filter {
                eq("trip_id", tripId)
                eq("user_id", uid)
            }
        }
        val cached = offlineStore.getCachedTrips().filterNot { it.id == tripId }
        offlineStore.cacheTrips(cached)
    }

    suspend fun joinTripByCode(inviteCode: String): Result<String> = runCatching {
        client.postgrest.rpc(
            function = "join_trip_by_code",
            parameters = buildJsonObject { put("p_invite_code", inviteCode) }
        ).decodeAs<String>()
    }

    suspend fun fetchTripMembers(tripId: String): Result<List<TripMemberDto>> = runCatching {
        client.postgrest.from("trip_members")
            .select { filter { eq("trip_id", tripId) } }
            .decodeList<TripMemberDto>()
    }

    suspend fun fetchMyTripRoles(): Result<Map<String, TripMemberDto>> = runCatching {
        val uid = currentUserId() ?: return@runCatching emptyMap()
        client.postgrest.from("trip_members")
            .select { filter { eq("user_id", uid) } }
            .decodeList<TripMemberDto>()
            .associateBy { it.tripId }
    }

    suspend fun fetchCards(): Result<List<CardDto>> = runCatching {
        val uid = checkNotNull(currentUserId()) { "Not signed in" }
        client.postgrest.from("cards")
            .select { filter { eq("user_id", uid) } }
            .decodeList<CardDto>()
    }

    suspend fun fetchTripExpenses(tripId: String): Result<List<ExpenseDto>> = runCatching {
        val remote = client.postgrest.from("expenses")
            .select {
                filter { eq("trip_id", tripId) }
                order("occurred_at", Order.DESCENDING)
            }
            .decodeList<ExpenseDto>()
        offlineStore.cacheExpenses(tripId, remote)
        mergeWithPendingExpenses(tripId, remote)
    }.recoverCatching { err ->
        val cached = offlineStore.getCachedExpenses(tripId)
        val merged = mergeWithPendingExpenses(tripId, cached)
        if (merged.isNotEmpty()) merged else throw err
    }

    private fun mergeWithPendingExpenses(tripId: String, remote: List<ExpenseDto>): List<ExpenseDto> {
        val existingKeys = remote.map { it.idempotencyKey }.toSet()
        val pending = offlineStore.getPendingOperations()
            .asSequence()
            .filter { it.type == OperationType.CREATE_EXPENSE }
            .mapNotNull { it.expensePayload }
            .filter { it.tripId == tripId && it.idempotencyKey !in existingKeys }
            .map { rpc ->
                ExpenseDto(
                    id = "pending-${rpc.idempotencyKey}",
                    tripId = rpc.tripId,
                    paidByUserId = rpc.paidByUserId,
                    cardId = rpc.cardId,
                    paymentType = rpc.paymentType,
                    merchantName = rpc.merchantName,
                    category = rpc.category,
                    merchantLogoKey = rpc.merchantLogoKey,
                    address = rpc.address,
                    totalAmountKopecks = rpc.totalAmountKopecks,
                    splitAmountKopecks = rpc.splitAmountKopecks,
                    cashbackKopecks = rpc.cashbackKopecks,
                    splitMode = rpc.splitMode,
                    isShared = rpc.isShared,
                    receiptUrl = rpc.receiptUrl,
                    occurredAt = rpc.occurredAt,
                    idempotencyKey = rpc.idempotencyKey
                )
            }
            .toList()
        return pending + remote
    }

    suspend fun fetchExpenseSplits(expenseIds: List<String>): Result<List<ExpenseSplitDto>> = runCatching {
        if (expenseIds.isEmpty()) return@runCatching emptyList()
        client.postgrest.from("expense_splits")
            .select { filter { isIn("expense_id", expenseIds) } }
            .decodeList<ExpenseSplitDto>()
    }

    /**
     * Offline-first добавление расхода: сначала сохраняет в локальную очередь с UUID v4,
     * сразу пытается отправить через идемпотентный RPC. При отсутствии сети операция останется в очереди.
     */
    suspend fun createExpenseOfflineFirst(
        tripId: String,
        paidByUserId: String,
        merchantName: String,
        category: String,
        totalAmountKopecks: Long,
        splitAmountKopecks: Long,
        splits: List<SplitInputDto>,
        cardId: String? = null,
        paymentType: String = "card",
        address: String? = null,
        cashbackKopecks: Long = 0L,
        splitMode: String = "equal",
        receiptUrl: String? = null,
        occurredAt: String? = null
    ): Result<String> {
        val idempotencyKey = offlineStore.generateUuidV4()
        val payload = CreateExpenseWithSplitsRpc(
            tripId = tripId,
            paidByUserId = paidByUserId,
            cardId = cardId,
            paymentType = paymentType,
            merchantName = merchantName,
            category = category,
            address = address,
            totalAmountKopecks = totalAmountKopecks,
            splitAmountKopecks = splitAmountKopecks,
            cashbackKopecks = cashbackKopecks,
            splitMode = splitMode,
            isShared = splits.isNotEmpty(),
            receiptUrl = receiptUrl,
            occurredAt = occurredAt,
            idempotencyKey = idempotencyKey,
            splits = splits
        )

        offlineStore.enqueueOperation(
            PendingOperation(
                idempotencyKey = idempotencyKey,
                type = OperationType.CREATE_EXPENSE,
                expensePayload = payload
            )
        )

        return runCatching {
            val remoteId = client.postgrest.rpc(
                function = "create_expense_with_splits",
                parameters = json.encodeToJsonElement(payload).jsonObject
            ).decodeAs<String>()
            offlineStore.removeOperation(idempotencyKey)
            remoteId
        }
    }

    suspend fun disputeExpense(expenseId: String, reason: String): Result<Unit> = runCatching {
        val uid = checkNotNull(currentUserId()) { "Not signed in" }
        client.postgrest.from("expenses").update(
            {
                set("status", "disputed")
                set("dispute_reason", reason)
                set("disputed_by", uid)
            }
        ) {
            filter { eq("id", expenseId) }
        }
    }

    suspend fun resolveDispute(expenseId: String): Result<Unit> = runCatching {
        client.postgrest.from("expenses").update(
            {
                set("status", "active")
                set("dispute_reason", null as String?)
            }
        ) {
            filter { eq("id", expenseId) }
        }
    }

    suspend fun uploadReceipt(tripId: String, expenseId: String, imageBytes: ByteArray): Result<String> = runCatching {
        val path = "$tripId/$expenseId.jpg"
        val bucket = client.storage.from("receipts")
        bucket.upload(path, imageBytes) { upsert = true }
        bucket.publicUrl(path)
    }

    suspend fun fetchSettlements(tripId: String): Result<List<SettlementDto>> = runCatching {
        client.postgrest.from("settlements")
            .select {
                filter { eq("trip_id", tripId) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<SettlementDto>()
    }

    suspend fun createSettlementOfflineFirst(
        tripId: String,
        fromUserId: String,
        toUserId: String,
        amountKopecks: Long,
        fromCardId: String? = null,
        kind: String = "transfer"
    ): Result<SettlementDto?> {
        val idempotencyKey = offlineStore.generateUuidV4()
        val settlement = SettlementDto(
            tripId = tripId,
            fromUserId = fromUserId,
            toUserId = toUserId,
            fromCardId = fromCardId,
            amountKopecks = amountKopecks,
            kind = kind,
            status = if (kind == "transfer") "completed" else "pending",
            idempotencyKey = idempotencyKey
        )

        offlineStore.enqueueOperation(
            PendingOperation(
                idempotencyKey = idempotencyKey,
                type = OperationType.CREATE_SETTLEMENT,
                settlementPayload = settlement
            )
        )

        return runCatching {
            val saved = client.postgrest.from("settlements")
                .upsert(settlement) {
                    onConflict = "idempotency_key"
                    select()
                }
                .decodeList<SettlementDto>()
                .firstOrNull()
            offlineStore.removeOperation(idempotencyKey)
            saved
        }
    }

    suspend fun syncPendingQueue(): Int {
        val pending = offlineStore.getPendingOperations()
        var syncedCount = 0
        for (op in pending) {
            val ok = when (op.type) {
                OperationType.CREATE_EXPENSE -> {
                    val payload = op.expensePayload ?: continue
                    runCatching {
                        client.postgrest.rpc(
                            function = "create_expense_with_splits",
                            parameters = json.encodeToJsonElement(payload).jsonObject
                        )
                    }.isSuccess
                }
                OperationType.CREATE_SETTLEMENT -> {
                    val payload = op.settlementPayload ?: continue
                    runCatching {
                        client.postgrest.from("settlements")
                            .upsert(payload) {
                                onConflict = "idempotency_key"
                            }
                    }.isSuccess
                }
            }
            if (ok) {
                offlineStore.removeOperation(op.idempotencyKey)
                syncedCount++
            }
        }
        return syncedCount
    }

    fun pendingCount(): Int = offlineStore.getPendingOperations().size

    suspend fun fetchPlanItems(tripId: String): Result<List<TripPlanItemDto>> = runCatching {
        client.postgrest.from("trip_plan_items")
            .select {
                filter { eq("trip_id", tripId) }
                order("created_at", Order.ASCENDING)
            }
            .decodeList<TripPlanItemDto>()
    }

    suspend fun addPlanItem(tripId: String, title: String, estimatedKopecks: Long?): Result<TripPlanItemDto> = runCatching {
        val uid = checkNotNull(currentUserId()) { "Not signed in" }
        client.postgrest.from("trip_plan_items")
            .insert(
                TripPlanItemDto(
                    tripId = tripId,
                    title = title,
                    estimatedKopecks = estimatedKopecks,
                    createdBy = uid
                )
            ) { select() }
            .decodeSingle<TripPlanItemDto>()
    }

    suspend fun fetchNotifications(): Result<List<NotificationDto>> = runCatching {
        val uid = checkNotNull(currentUserId()) { "Not signed in" }
        client.postgrest.from("notifications")
            .select {
                filter { eq("user_id", uid) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<NotificationDto>()
    }

    /**
     * Находит профиль пользователя по его коду приглашения (для ссылки на профиль).
     * В отличие от addFriendByCode, только показывает профиль и не добавляет в друзья.
     */
    suspend fun fetchProfileByInviteCode(inviteCode: String): Result<UserProfileDto?> = runCatching {
        val code = inviteCode.trim().uppercase()
        if (code.isEmpty()) return@runCatching null
        client.postgrest.from("users")
            .select { filter { eq("invite_code", code) } }
            .decodeList<UserProfileDto>()
            .firstOrNull()
    }
}
