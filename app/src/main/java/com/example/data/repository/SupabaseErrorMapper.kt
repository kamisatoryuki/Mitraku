package com.example.data.repository

import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import java.io.IOException

object SupabaseErrorMapper {
  fun toUserMessage(error: Throwable, fallback: String = "Terjadi kendala. Coba lagi."): String {
    val raw = error.message.orEmpty()
    val lower = raw.lowercase()

    if (error is IOException || error is HttpRequestException ||
      lower.contains("unable to resolve host") ||
      lower.contains("timeout") ||
      lower.contains("network") ||
      lower.contains("failed to connect")
    ) {
      return "Koneksi belum berhasil. Periksa internet Anda lalu coba lagi."
    }

    if (error is AuthRestException) {
      return when {
        lower.contains("invalid login credentials") -> "Email atau kata sandi belum sesuai."
        lower.contains("email not confirmed") ->
          "Email belum dikonfirmasi. Cek kotak masuk Anda terlebih dahulu."
        lower.contains("user already registered") || lower.contains("already been registered") ->
          "Email ini sudah terdaftar. Silakan masuk dengan akun Anda."
        lower.contains("password") && lower.contains("6") ->
          "Kata sandi minimal 6 karakter."
        lower.contains("rate limit") ->
          "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."
        lower.contains("invalid") && lower.contains("email") ->
          "Format email belum valid."
        else -> "Gagal memproses autentikasi. Periksa kembali data Anda."
      }
    }

    if (error is PostgrestRestException) {
      val code = error.code.orEmpty()
      return when {
        code == "23505" || lower.contains("duplicate key") || lower.contains("unique") ->
          "Usaha ini sudah memiliki pengajuan aktif untuk penawaran ini."
        code == "42501" || lower.contains("row-level security") || lower.contains("permission denied") ->
          "Anda tidak memiliki izin untuk melakukan tindakan ini."
        code == "PGRST205" || code == "42P01" || lower.contains("could not find the table") ->
          "Tabel fitur ini belum tersedia di database Supabase. Pastikan tabel sudah dibuat."
        code == "23503" ->
          "Data referensi tidak ditemukan atau sudah tidak aktif."
        code == "23514" ->
          "Data yang diisi belum memenuhi ketentuan yang berlaku."
        lower.contains("jwt") || lower.contains("not authenticated") ->
          "Sesi Anda telah berakhir. Silakan masuk kembali."
        else -> fallback
      }
    }

    return when {
      lower.contains("supabase_anon_key") || lower.contains("unconfigured") ->
        "Konfigurasi Supabase belum diisi. Atur SUPABASE_ANON_KEY di panel Secrets."
      else -> fallback
    }
  }
}
