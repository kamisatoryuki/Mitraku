# SEVENT — Android MVP Kit

Paket konteks untuk membangun aplikasi kemitraan UMKM SEVENT sebagai **Android native app** menggunakan **Kotlin + Jetpack Compose + Supabase**.

## Isi paket

| File | Dipakai untuk |
|---|---|
| `PRD.md` | Masalah, pengguna, scope, user stories, dan acceptance criteria |
| `DESIGN.md` | Arah visual, navigasi, komponen, dan spesifikasi layar |
| `AGENTS.md` | Aturan permanen untuk coding agent Antigravity |
| `DATABASE.md` | Kontrak skema Supabase, relasi, enum, dan aturan RLS |
| `MASTER_PROMPT.md` | Satu prompt utama untuk memulai implementasi |
| `sevent_mobile_mvp.sql` | SQL sumber skema yang menjadi acuan `DATABASE.md` |

## Cara pakai — Google AI Studio

1. Buka Google AI Studio → Build → pilih **Android** (bukan Web).
2. Tambahkan/import file-file dalam paket ini ke konteks project bila fitur file tersedia.
3. Salin isi `MASTER_PROMPT.md` ke prompt utama.
4. Isi konfigurasi Supabase yang diminta agent dengan URL project dan publishable key.
5. Pastikan agent memakai skema di `DATABASE.md`; jangan mengasumsikan file SQL sudah dijalankan ke project remote.
6. Setelah generasi, uji register/login, buat profil usaha, buat penawaran, ajukan kerja sama, dan ubah status permintaan.

Jika AI Studio tidak menyertakan `AGENTS.md` otomatis, itu tidak masalah: aturan pentingnya sudah diringkas di `MASTER_PROMPT.md`. Untuk Antigravity IDE, letakkan `AGENTS.md` di root repository agar dibaca sebagai workspace rule.

## Keputusan teknis utama

- Platform: Android native.
- Bahasa: Kotlin.
- UI: Jetpack Compose + Material 3, dengan styling khusus sesuai `DESIGN.md`.
- Backend: Supabase Auth + PostgreSQL Data API melalui Supabase Kotlin SDK.
- Arsitektur: sederhana, satu module Android, MVVM ringan + Repository; jangan menambah Clean Architecture berlapis untuk MVP.
- Tidak memakai Firebase, server Node, webview, atau backend kedua.
- Belum memakai Supabase Storage, Realtime, payment, maps, atau AI pada MVP.

## Status database

`sevent_mobile_mvp.sql` adalah sumber skema yang disiapkan untuk SEVENT. Keberadaan file ini **tidak membuktikan** SQL telah diterapkan ke project Supabase remote. Cocokkan tabel, grants, Data API exposure, dan RLS di dashboard sebelum menguji aplikasi.

Project ref yang diberikan: `ssuxzlhooxgkbnkpnwyd`.

Jangan menyimpan `service_role`/secret key di aplikasi Android. Gunakan publishable/anon key dan RLS yang benar.
