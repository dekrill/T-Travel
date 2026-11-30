package ru.ttravel.app.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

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
            install(Auth)
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    }
}
