package ru.ttravel.app.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.exception.NoSessionFoundException
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.ttravel.app.data.local.LocalKeyValueStore

private class PersistentSessionManager : SessionManager {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    override suspend fun saveSession(session: UserSession) {
        LocalKeyValueStore.putString(KEY_AUTH_SESSION, json.encodeToString(session))
    }

    override suspend fun loadSession(): UserSession {
        val raw = LocalKeyValueStore.getString(KEY_AUTH_SESSION)
            ?: throw NoSessionFoundException()
        return runCatching { json.decodeFromString<UserSession>(raw) }.getOrNull()
            ?: throw NoSessionFoundException()
    }

    override suspend fun deleteSession() {
        LocalKeyValueStore.remove(KEY_AUTH_SESSION)
    }

    private companion object {
        const val KEY_AUTH_SESSION = "supabase_auth_session"
    }
}

/**
 * Единая точка доступа к клиенту Supabase для Android и iOS.
 * Ключи подставляются на этапе сборки из локального .env через SupabaseSecrets.
 */
object SupabaseClientProvider {
    val isConfigured: Boolean
        get() = SupabaseSecrets.URL.isNotBlank() && SupabaseSecrets.PUBLISHABLE_KEY.isNotBlank()

    val client: SupabaseClient by lazy {
        check(isConfigured) {
            "Supabase URL/Key не настроены. Проверьте .env в корне проекта."
        }
        createSupabaseClient(
            supabaseUrl = SupabaseSecrets.URL,
            supabaseKey = SupabaseSecrets.PUBLISHABLE_KEY
        ) {
            install(Auth) {
                sessionManager = PersistentSessionManager()
            }
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    }
}
