package com.example.data.supabase

import com.example.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseProvider {
  val supabaseUrl: String
    get() = BuildConfig.SUPABASE_URL.trim()

  val supabaseAnonKey: String
    get() = BuildConfig.SUPABASE_ANON_KEY.trim()

  val isConfigured: Boolean
    get() =
      supabaseUrl.startsWith("https://") &&
        supabaseAnonKey.isNotBlank() &&
        supabaseAnonKey != "YOUR_SUPABASE_PUBLISHABLE_KEY"

  val client: SupabaseClient by lazy {
    createSupabaseClient(
      supabaseUrl = supabaseUrl.ifBlank { "https://ssuxzlhooxgkbnkpnwyd.supabase.co" },
      supabaseKey = supabaseAnonKey.ifBlank { "unconfigured-placeholder-key" },
    ) {
      install(Auth)
      install(Postgrest)
      install(Realtime)
      install(Storage)
    }
  }
}
