# AGENTS.md — SEVENT Android Project Rules

These instructions apply to every coding task in this repository.

## 1. Product and platform invariants

- Build **SEVENT as a native Android application**, not a website, PWA, Flutter app, or WebView wrapper.
- Use Kotlin and Jetpack Compose. Use Material 3 primitives only as a foundation; follow `DESIGN.md` for the actual interface.
- Read `PRD.md`, `DESIGN.md`, and `DATABASE.md` before implementing a feature.
- The source database contract is `DATABASE.md` and `sevent_mobile_mvp.sql`. Do not invent tables, columns, enum values, or relationships.
- Keep the product focused on matching UMKM with partners who provide promotion spaces, raw materials, distribution, packaging, production, equipment, or business-development support.

## 2. Minimal implementation rule

- Build the smallest complete flow that works. Do not build abstractions for hypothetical future requirements.
- Prefer one Android app module, a small set of feature packages, ViewModels/StateFlows, and repositories for data access.
- Do not add Hilt/Koin, multi-module architecture, a domain/use-case layer for every operation, a local database, a custom design system framework, or a generic networking layer unless the existing project already depends on it or a concrete need is demonstrated.
- Reuse existing working code. Inspect the repository before changing build files or replacing project structure.
- No large refactor while implementing a feature. Do not overwrite working configuration without a reason.

## 3. UI and design constraints

- All user-facing text is Bahasa Indonesia.
- Follow `DESIGN.md`: warm off-white background, forest-green primary actions, near-black text, restrained amber accent, clean typography, subtle borders, and compact useful cards.
- Do not use generic AI-generated dashboard patterns: no purple/blue gradient backgrounds, glassmorphism, glowing blobs, oversized hero banners, fake charts, decorative statistics, fake testimonials, or random icon grids.
- Never invent users, shops, reviews, ratings, verification badges, transaction counts, or business results. Seed data must be labelled as demo data.
- Do not render buttons for features that do not work. Every visible CTA must navigate or perform its stated action.
- Support loading, empty, success, validation, and recoverable error states.
- Respect system bars, keyboard insets, font scaling, and accessible touch targets.

## 4. Supabase and security rules

- Use the official Supabase Kotlin SDK modules needed for the MVP: Auth and PostgREST. Add only dependencies required by the generated Android project and verify compatible versions from current official documentation.
- Use Supabase URL and publishable/anon key from local, non-committed configuration. These client values are not a substitute for security; RLS is mandatory.
- **Never put `service_role`, secret API keys, database passwords, or admin tokens in Android code, BuildConfig, resources, assets, or Git.**
- Never bypass RLS. Never trust client-supplied `owner_id`, `requester_id`, or `sender_id`; derive them from the authenticated Supabase session.
- The `profiles` row is created by the SQL auth trigger. Do not insert duplicate profiles on registration. Fetch/update the existing row after signup/login.
- Browse data requires an authenticated session under the current SQL policies. Do not present anonymous browsing as supported unless policies are deliberately changed and reviewed.
- Handle Auth errors, PostgREST errors, empty results, duplicate active request constraint errors, and network failures visibly. Do not silently convert failures to success.
- Do not assume Storage buckets, Realtime publication, or remote schema migrations exist.
- Do not change SQL or RLS to make a screen work without explaining the exact gap and proposing the smallest secure change.

## 5. Database invariants

- `profiles.account_type`: `umkm_owner`, `partner`, `both`.
- Offer categories: `promotion`, `raw_material`, `distribution`, `business_development`, `packaging`, `production`, `equipment`, `other`.
- `service_mode`: `online`, `offline`, `hybrid`.
- `pricing_type`: `free`, `fixed`, `negotiable`.
- Request statuses: `pending`, `accepted`, `rejected`, `cancelled`, `completed`.
- `partner_offers` has `owner_id`; it does **not** have `business_id` in the current schema. Show the provider using the owner's `profiles` record.
- `partnership_requests` uses `business_id`, `offer_id`, `requester_id`, `message`, and `status` exactly as defined in `DATABASE.md`.
- An active duplicate request for the same `(business_id, offer_id)` is prevented by a partial unique index for `pending`/`accepted` statuses. Translate this into helpful Indonesian copy.
- `partnership_messages` is secondary scope. Do not spend time on realtime chat before the core request flow works.
- `favorites` is optional and lower priority than request submission/status handling.

## 6. Build and verification

- Inspect current Gradle, Kotlin, Compose, and SDK versions before editing dependency declarations. Do not guess a version or use dynamic `+` versions.
- Keep dependency versions compatible and pin them through the existing version catalog/BOM convention.
- Compile after structural changes. Run available unit tests and Android lint if configured.
- Verify each main flow against a real emulator/device and the target Supabase project when credentials and permissions are available.
- If remote Supabase access is unavailable, state that integration is not verified. Do not fabricate records or claim queries passed.
- Do not claim an APK was installed, a build passed, or an RLS policy was tested unless the command/device/project actually confirmed it.

## 7. Required final report

At the end, report briefly:
1. What was implemented.
2. Which required flows were tested and the result.
3. Build command and actual build outcome.
4. Supabase project connection and RLS verification status.
5. Features intentionally deferred.
6. Known bugs or blockers.

Never hide skipped checks. A working but smaller MVP is better than a large unverified implementation.
