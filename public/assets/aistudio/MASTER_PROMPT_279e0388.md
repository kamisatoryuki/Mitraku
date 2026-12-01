# MASTER PROMPT — Build SEVENT Android MVP

Copy everything below into Google AI Studio Build after choosing **Android**. For Antigravity, run it from the project root after placing the context files there.

---

You are the senior Android engineer responsible for implementing the SEVENT competition MVP. Build the actual application, not a mockup or a plan.

## Read these sources first

Read these project files completely before coding:
- `PRD.md` — product scope and acceptance criteria.
- `DESIGN.md` — UI and native Android design specification.
- `DATABASE.md` — exact Supabase schema and security contract.
- `AGENTS.md` — engineering and security constraints.
- `sevent_mobile_mvp.sql` — source SQL schema.

If a file is not available in the workspace, ask for it only if you truly cannot proceed. Do not invent its contents.

## Build target

Create a **native Android app** using:
- Kotlin.
- Jetpack Compose.
- Material 3 with the exact custom visual direction in `DESIGN.md`.
- Supabase Kotlin SDK for Supabase Auth and PostgREST.
- A small, pragmatic MVVM + Repository structure.

Do not create a website, PWA, React app, Flutter app, or WebView wrapper. Do not add Firebase or a second backend. Do not integrate Gemini or AI features in this MVP.

## Product outcome

Implement this complete two-account demonstration:

1. Provider account registers/logs in.
2. Provider publishes an offer, for example a promotional stand.
3. UMKM owner account registers/logs in and creates a business profile.
4. UMKM owner discovers and opens the provider's offer.
5. UMKM owner submits a partnership request using the owned business profile.
6. Provider sees the incoming request and accepts or rejects it.
7. UMKM owner sees the updated request status.

The app must support both roles from one account model; do not build two separate applications.

## Supabase integration

Use this project configuration supplied by the owner:
- Project ref: `ssuxzlhooxgkbnkpnwyd`
- Project URL: `https://ssuxzlhooxgkbnkpnwyd.supabase.co`
- Publishable/anon key: **not provided in this prompt; request it or read it from local, uncommitted configuration**.

Do not guess a key. Do not put any secret or `service_role` key in the app. Use RLS as the security boundary. The project connection, remote schema, grants, Data API exposure, and RLS must be verified; do not assume the supplied SQL was already run remotely.

Use the current official Supabase Kotlin SDK documentation to select compatible stable BOM/module/Ktor versions. The MVP needs Auth and PostgREST only. Realtime and Storage are out of scope. Do not use dynamic dependency versions.

Create a single Supabase client and reuse it. Handle session restoration, signup, login, logout, profile fetch/update, and all table operations through repositories. Read authenticated user ID from the active Supabase session; never accept owner/requester/sender IDs from editable UI fields.

The signup flow should send `full_name` as user metadata if supported so the database trigger can create the profile. Do not insert a duplicate profile manually. After authentication, fetch `profiles` by `id = currentUserId`.

## Strict schema constraints

Use the schema exactly as documented:
- `profiles`
- `businesses`
- `partner_offers`
- `partnership_requests`
- `partnership_messages` (optional P1)
- `favorites` (optional P1)

Offer category values: `promotion`, `raw_material`, `distribution`, `business_development`, `packaging`, `production`, `equipment`, `other`.

Service mode values: `online`, `offline`, `hybrid`.

Pricing type values: `free`, `fixed`, `negotiable`.

Request status values: `pending`, `accepted`, `rejected`, `cancelled`, `completed`.

Critical details:
- `partner_offers` contains `owner_id`; it has **no `business_id`**. Provider identity comes from the owner profile.
- `partnership_requests` requires `business_id`, `offer_id`, `requester_id`, and `message`.
- The request's business must belong to the current user and be active.
- The referenced offer must be active and owned by someone else.
- The app must handle the partial unique index that prevents duplicate active requests for one business/offer pair.
- Locations are text only. Do not add maps, GPS distance, or proximity features.
- No Storage bucket is guaranteed. Treat image URLs as optional and use category placeholders if absent.
- RLS restricts browse to authenticated users in the supplied SQL.

## Implementation order

Build P0 in this order, but complete the end-to-end flow rather than polishing one screen in isolation:

1. Project setup, theme, navigation, Supabase config.
2. Authentication and session state.
3. Profile fetch/edit.
4. Business list/create.
5. Browse offers + search/category/location filters.
6. Offer detail + create offer.
7. Partnership request submission.
8. Sent/received activity lists.
9. Provider accept/reject and requester status refresh.
10. Empty/loading/error/success states and final polish.

P1 only after all P0 flows work: favorites, offer editing/deactivation, simple request conversation. Do not add Realtime or push notifications.

## UI requirements

- Follow the exact palette and screen hierarchy from `DESIGN.md`.
- All UI copy is Bahasa Indonesia.
- Four bottom tabs: Beranda, Jelajah, Aktivitas, Profil.
- Native Android touch, scrolling, back behavior, keyboard handling, system insets, and font scaling.
- Avoid generic AI-slop: no purple/blue gradients, glassmorphism, fake metrics, fake reviews, fake avatars/shops, excessive cards, or decorative hero banners.
- Use real Supabase content. If remote data is unavailable, show a clear empty/error state; do not silently fall back to fake live content.
- Every visible button must do something. Remove or defer nonfunctional controls.

## Engineering constraints

- Inspect generated files before modifying them. Preserve compatible project conventions.
- Keep one Android module unless the existing app already uses more.
- Use Kotlin serialization data classes matching database names/columns.
- Keep Supabase access in repositories, screen state in ViewModels/StateFlow, and UI in composables.
- Avoid unnecessary DI frameworks, local database, complex domain layers, and speculative abstractions.
- Add only compatible dependencies and pin versions.
- Never hardcode credentials into source files. Use local configuration or the platform's secret/config mechanism.
- Add concise comments only where logic is not obvious.

## Verification required

- Compile the Android project.
- Run available tests.
- Verify signup/login/session restore.
- Verify account A can create an offer.
- Verify account B can see that offer and create a business/request.
- Verify account A can receive and accept/reject the request.
- Verify account B sees updated status.
- Verify unauthorized ownership access is denied by RLS if the connected environment permits.
- Test a narrow phone viewport and keyboard-open forms.

If Supabase permission/configuration prevents remote verification, finish the code that can be completed, report the exact blocker, and do not claim the integration works. Do not silently change RLS or disable security to get a green screen.

## Final response format

When done, summarize:
1. Screens and flows implemented.
2. Whether the end-to-end two-account scenario passed.
3. Actual build/test commands and outcomes.
4. Whether Supabase remote schema/RLS were verified.
5. Remaining blockers and intentionally deferred features.
6. How to run/install the app.

Start by inspecting the workspace, then implement. Do not stop after producing a plan.
