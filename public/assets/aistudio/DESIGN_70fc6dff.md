# SEVENT / MITRAKU — Android Design System

> **Product context:** Mobile-first Android app that connects Indonesian UMKM owners with people/businesses offering practical partnership opportunities: promotion locations, raw-material supply, distribution, packaging, equipment, production assistance, and business development.
> **Platform:** Native Android · Kotlin · Jetpack Compose · Material 3
> **Backend:** Supabase Auth + PostgreSQL + Row Level Security
> **Design source of truth:** This document. Implement the system consistently; do not invent a second visual direction.
> **Naming note:** The Supabase project is currently named `MITRAKU Project`. Keep product naming configurable; use “MitraKu” in sample UI unless the team confirms the final competition brand.

---

## 1. Design intent

Create a calm, credible, approachable business utility for Indonesian micro and small business owners. It should feel like a useful local-business service—not a finance dashboard, social network, or generic AI-generated marketplace template.

### Visual character
- **Bright, light-blue + white** is the primary and secondary color direction.
- Friendly, clear, professional, locally grounded, and practical.
- Daily-app density: moderate. Use whitespace to separate decisions; keep discovery lists scannable.
- Mostly flat surfaces. Elevation is reserved for selected featured content and modal sheets.
- Use real content and realistic Indonesian copy; no lorem ipsum or fabricated testimonials.

### UX priorities
1. Find a relevant partner offer quickly.
2. Understand the provider, location, terms, and price model before contacting.
3. Submit a partnership request with a clear message.
4. Track request state and manage offers as a provider.
5. Build trust with complete business profiles and clear status indicators.

## 2. Color tokens

Use this one blue/white palette throughout. Do not introduce green, purple, orange, or unrelated accent colors as competing brand colors. Semantic status colors are permitted only for status labels and feedback.

| Token | Hex | Use |
|---|---|---|
| `brand-700` | `#1769AA` | Strong brand blue, pressed/selected text, high-emphasis accents |
| `brand-600` | `#2584D8` | Primary buttons, active icons, links, key action |
| `brand-500` | `#49A5EA` | Illustration accents, secondary emphasis |
| `brand-300` | `#9BD3F7` | Soft accent, selected outlines, decorative shapes |
| `brand-100` | `#E6F4FF` | Selected nav, info panels, chips, soft backgrounds |
| `brand-50` | `#F4FAFF` | App canvas tint, search background |
| `white` | `#FFFFFF` | Main surfaces, cards, input surfaces |
| `ink-900` | `#152536` | Main text and headings |
| `ink-700` | `#34495E` | Secondary headings and labels |
| `ink-500` | `#617589` | Metadata, helper text, subdued copy |
| `line-200` | `#DCE8F2` | Borders, dividers, outlined fields |
| `line-100` | `#EEF4F8` | Subtle separators |
| `success` | `#21865B` | Accepted/complete status only |
| `warning` | `#A86B12` | Pending/attention status only |
| `danger` | `#C34248` | Rejected/destructive/error status only |

### Color rules
- Default screen canvas: `brand-50` or white; avoid full-page blue backgrounds.
- Primary action: `brand-600` with white text. Use brand-700 for pressed state.
- Secondary action: white fill, `line-200` border, ink text; or `brand-100` when contextually grouped.
- Keep blue surfaces light. Never use neon cyan, blue glow, gradients, or gradient text.
- Maintain readable contrast; do not use `brand-300` for body text.
- Status colors must always include text/icon; never communicate status by color alone.

## 3. Typography

Use **Roboto** (Android-native fallback) for dependable rendering and Indonesian readability. If Google AI Studio supports font assets and the team wants a distinct typeface, use **Manrope** for headings and Roboto for body only after validating layout. Do not add font dependencies solely for decoration.

| Style | Size / line height | Weight | Use |
|---|---|---|---|
| `Display` | 28 / 34 sp | Bold | Greeting or occasional page hero, not every screen |
| `Headline` | 22 / 28 sp | SemiBold | Screen title |
| `Title` | 18 / 24 sp | SemiBold | Card title, section title |
| `Body` | 16 / 24 sp | Regular | Main descriptions, form values |
| `BodySmall` | 14 / 20 sp | Regular | Supporting copy, secondary detail |
| `Label` | 12 / 16 sp | Medium | Chips, metadata, field labels |
| `Button` | 15 / 20 sp | SemiBold | Button labels |

- Sentence case. No all-caps section headings except tiny category labels if needed.
- Indonesian copy should be natural and direct; avoid overly formal bureaucratic language.
- Avoid multiple text styles within one short sentence.

## 4. Spacing, shape, and elevation

Use a 4 dp base grid:
- `4 dp`: icon/text micro gap
- `8 dp`: compact spacing
- `12 dp`: tight content group
- `16 dp`: standard screen padding and component spacing
- `20 dp`: section spacing on compact screens
- `24 dp`: section spacing
- `32 dp`: major separation

Shape tokens:
- Small controls/chips: `10 dp`
- Input fields: `12 dp`
- Offer/business cards: `16 dp`
- Bottom sheets: `24 dp` top corners
- Primary buttons: `14 dp` (not pill-shaped by default)
- Avatars: circle

Elevation:
- Canvas and ordinary cards: flat or subtle 1–2 dp elevation.
- Search/filter panel: no shadow; use border or tint.
- Bottom sheets/dialogs: Material 3 standard elevation.
- Do not apply shadows to every card. Avoid glow and glass effects.

## 5. Navigation and app structure

Use a 4-item Material 3 bottom navigation bar for the signed-in state:
1. **Beranda** — overview, shortcuts, relevant offers
2. **Cari Mitra** — searchable/filterable offer catalog
3. **Kerja Sama** — request inbox/outbox and statuses
4. **Profil** — personal profile, businesses, own offers, settings

- Keep bottom navigation visible on primary destinations only.
- Use top app bars with page title and contextual actions; avoid oversized top bars.
- Detail, create/edit, request, and settings screens use back navigation and no bottom nav when they are focused flows.
- Navigation should preserve filters and list position when returning from details.
- Do not use drawer navigation for this small MVP.

## 6. Screen specifications

### 6.1 Authentication
**Login:** brand mark/wordmark, concise benefit statement, email, password, show/hide password, primary “Masuk”, secondary “Belum punya akun? Daftar”, password reset entry (implement only if Auth config supports it).

**Register:** full name, email, password, confirmation or validation feedback, account-type choice (`Pemilik UMKM`, `Penyedia Mitra`, `Keduanya`), terms acknowledgement if required. On successful auth, create/complete `profiles` record; do not trust client metadata as authorization.

Design: white surface, pale-blue background detail, simple typography. No splash screen that delays access unnecessarily. Auth errors shown inline or via Snackbar, not raw backend text.

### 6.2 Home (Beranda)
- Personalized greeting based on profile name, with a compact location line if city exists.
- Search field with placeholder: **“Cari mitra atau kebutuhan usaha…”**
- Quick category row/grid: Promosi, Bahan Baku, Distribusi, Kemasan, Produksi, Pengembangan, Peralatan, Lainnya. Horizontal scroll is acceptable; avoid a dense 8-icon grid if labels become cramped.
- Section “Peluang kemitraan” showing a short curated list of active offers. Data must come from Supabase; never fake counts or recommendations.
- CTA for provider: “Pasang penawaran”. Show based on account type, but account type is not a security boundary.
- If no offers exist, show a helpful empty state inviting the user/provider to create the first offer.

### 6.3 Search / Cari Mitra
- Search field at top, persistent during scroll.
- Filter chips: kategori, kota, mode layanan, harga (Gratis / Berbayar / Negosiasi).
- Optional sort: newest first. Do not implement algorithmic “recommended” ranking in MVP.
- Offer list cards with title, category, city/province, provider/business name when available, service mode, and price label.
- Use lazy lists. Empty results should offer “Hapus filter” and suggest broader search.
- Search and filters must be real and applied to database queries or clearly scoped local filtering over fetched results; no decorative controls.

### 6.4 Offer card

Card hierarchy:
1. Category label/chip.
2. Offer title (max 2 lines).
3. Provider/business identity, if resolved from profile data.
4. Location + service mode (Online / Offline / Hybrid).
5. Price: “Gratis”, formatted Rupiah, or “Negosiasi”.
6. Favorite icon button only if favorites are implemented and connected to `favorites`.

Use image only when `image_url` exists. If absent, use a restrained category icon/illustration in a light-blue field; do not generate random stock images for each card.

### 6.5 Offer detail
- Offer title and category.
- Provider identity/profile entry.
- Description, service area, city/province, service mode.
- Pricing model and amount/unit when available.
- Primary CTA **“Ajukan kerja sama”**.
- Favorite toggle if connected.
- Prevent owners from applying to their own offer; show a clear explanation.
- Display unavailable/closed offers as non-actionable.

### 6.6 Create / edit offer
Fields aligned with database:
- `title` (required)
- `category` (required, enum)
- `description` (required)
- `service_area` (optional)
- `city`, `province` (optional or collected where practical)
- `service_mode`: Online / Offline / Hybrid
- `pricing_type`: Gratis / Harga tetap / Negosiasi
- `price`, `price_unit` (only required for fixed price; price must be non-negative)
- `image_url` optional; do not block MVP on image upload
- Active toggle

Use grouped form sections, explicit labels, concise helper text, field validation, and a sticky bottom submit button when appropriate. Do not make a long form feel like a questionnaire; keep the optional fields visually secondary.

### 6.7 Partnership request
- Confirm selected offer and target business.
- Choose one of the user's businesses (`businesses`) when multiple are available; otherwise guide them to create a business profile first.
- Message field (`message`, max 1500 characters) with prompt such as “Ceritakan kebutuhan dan rencana kerja sama Anda.”
- Submit confirmation; prevent duplicate active request if database constraint/policy exists.
- Do not promise an instant response or invent delivery timelines.

### 6.8 Partnership list and request detail
Two sections/tabs: **Masuk** (provider receives requests) and **Dikirim** (owner's outgoing requests).
- Show offer, business, counterpart, created date, and status.
- Status labels: `pending` → “Menunggu”; `accepted` → “Diterima”; `rejected` → “Ditolak”; `cancelled` → “Dibatalkan”; `completed` → “Selesai”.
- Provider may accept/reject pending incoming requests. Requester may cancel their pending request. Completed status is available only when appropriate and permitted by backend policies.
- Detail view includes original request message and action buttons based on status and current user's role.
- Status updates must be persisted; do not use fake success state.

### 6.9 Messages (MVP stretch)
Messages are attached to a partnership request. Keep a simple chronological conversation screen:
- Sender distinction via alignment and subtle surface color (white/blue tint), not giant chat bubbles.
- Text only, max 2000 characters per database constraint.
- Send button disabled for empty/whitespace text.
- Only participants may read/send. If realtime setup takes time, use refresh/poll-on-screen-resume; do not simulate messages.
- If messaging cannot be implemented reliably in MVP, show request detail and omit chat entry rather than presenting a nonfunctional chat UI.

### 6.10 Profile
- Profile identity: name, bio, city/province, avatar if available.
- Account type.
- My Businesses list; create/edit business profile.
- My Offers list; create/edit/deactivate offer.
- Sign out.
- Keep settings limited to functional options; do not create placeholder settings rows.

### 6.11 Business profile create/edit
Fields aligned with `businesses`: name, category, description, address, city, province, optional logo, active status. Show the business name and location clearly in request flow.

## 7. Component design

### Buttons
- Primary: brand-600 background, white text, min height 48 dp; full width on forms.
- Secondary: white background, border line-200, ink text.
- Text button: brand-700.
- Destructive: semantic danger, only for destructive actions.
- Provide disabled, loading, and pressed states. Do not show loading forever; handle completion/error.

### Inputs
- Label above the field; placeholder is not the label.
- Minimum 48 dp touch height.
- 12 dp corner radius; neutral border, blue focus border.
- Error message below in semantic danger; field value retained after validation error.
- Use correct keyboard types, password visibility, and IME actions.

### Chips
- Category chip: light-blue surface, ink/brand text.
- Selected filter: stronger blue surface with clear check or selected state.
- Status chip: semantic tint + readable label.
- Do not use chips as decoration; every tappable chip must have a function.

### Icons
- Use Material Symbols/Compose icons consistently.
- Prefer recognizable outline icons for inactive controls, filled for selected states where available.
- Icon-only buttons require accessible content descriptions and minimum 44–48 dp target.
- No emoji as primary navigation or category iconography.

### Feedback
- Inline validation for forms.
- Snackbar for transient successful actions and recoverable failures.
- Confirmation dialog only for consequential/destructive action.
- Skeleton loading states match the eventual content geometry. Avoid full-screen spinner for ordinary data fetch.
- Retry button for network failures; distinguish empty data from failure.

## 8. Motion and interaction

- Motion is subtle, functional, and short: approximately 150–250 ms for transitions.
- Use Material motion defaults or simple fade/slide for screen changes and state changes.
- Press feedback: ripple plus small tonal change; no custom bouncing animations.
- Avoid perpetual shimmer, parallax, particle effects, animated gradients, and elaborate intro sequences.
- Respect Android reduced-motion/system settings where applicable.

## 9. Accessibility and responsive behavior

Although this is native mobile, account for small phones, large text, and system display scaling:
- Design from 360 dp width; validate 320 dp and 412+ dp.
- No horizontal overflow. Use scrollable content and adaptive arrangements.
- Minimum touch target 44 dp (prefer 48 dp).
- Support font scaling; avoid fixed-height text containers.
- Contrast target WCAG AA for text where feasible.
- Add semantics/content descriptions for meaningful images and controls; decorative graphics are excluded from accessibility tree.
- Use system status/navigation bars appropriately and account for safe insets.
- Avoid relying on color alone for status, selection, or errors.

## 10. Data contract (Supabase)

Project currently accessible: `ssuxzlhooxgkbnkpnwyd` (`MITRAKU Project`). Supabase base URL: `https://ssuxzlhooxgkbnkpnwyd.supabase.co`. Use the project's publishable key (or legacy anon key if compatibility requires), never service-role/secret keys in Android.

Existing public tables inspected; all six have RLS enabled and currently report 0 rows:

### `profiles`
- `id` → `auth.users.id`
- `full_name`, `account_type` (`umkm_owner` / `partner` / `both`), `bio`, `city`, `province`, `avatar_url`, timestamps

### `businesses`
- `id`, `owner_id`, `name`, `category`, `description`, `address`, `city`, `province`, `logo_url`, `is_active`, timestamps

### `partner_offers`
- `id`, `owner_id`, `title`, `category`, `description`, `service_area`, `city`, `province`, `service_mode` (`online` / `offline` / `hybrid`), `pricing_type` (`free` / `fixed` / `negotiable`), `price`, `price_unit`, `image_url`, `is_active`, timestamps
- categories: `promotion`, `raw_material`, `distribution`, `business_development`, `packaging`, `production`, `equipment`, `other`

### `partnership_requests`
- `id`, `business_id`, `offer_id`, `requester_id`, `message`, `status`, timestamps
- statuses: `pending`, `accepted`, `rejected`, `cancelled`, `completed`

### `partnership_messages`
- `id`, `request_id`, `sender_id`, `content`, `created_at`

### `favorites`
- `id`, `user_id`, `offer_id`, `created_at`

### Integration rules
- Use authenticated Supabase session for all protected writes.
- Respect RLS. Do not assume hidden buttons provide security.
- Keep DB calls behind repository/data-source layer; UI uses ViewModel state.
- No hardcoded demo rows or fake counters in production screens. If preview/sample content is used, clearly isolate it from live app data and label it as preview.
- Treat profile metadata as display-only; do not authorize using user-editable metadata.
- Use schema names and enum strings exactly. Map DB values to Indonesian UI labels in a single mapper.
- Handle nullable fields gracefully and don't crash on missing profile/business details.
- Do not assume migrations are recorded: the project has tables but Supabase migration list was empty at inspection. Avoid modifying schema unless necessary and explicitly approved.

## 11. Architecture and implementation boundaries

Recommended small, maintainable Compose structure:
- `ui/theme`: color, typography, shapes
- `ui/navigation`: app navigation graph and bottom-nav destinations
- `ui/screens/<feature>`: screen composables and screen state
- `ui/components`: reusable offer cards, chips, form fields, status badges
- `data/model`: typed app models and DTO mappings
- `data/repository`: Auth, Profile, Business, Offers, Requests, Favorites, Messages
- `data/supabase`: client configuration and API access
- `viewmodel`: screen state and operations (or feature ViewModels colocated)

Use MVVM with Kotlin coroutines and StateFlow. Keep dependencies lean; no Hilt requirement for the short MVP unless the generated project already uses it. Avoid overengineering, multi-module setup, elaborate domain abstractions, and custom design frameworks.

## 12. Empty, error, and loading states

- Offers empty: “Belum ada penawaran di sini.” + helpful action/search reset.
- Business missing: explain why a business profile is needed before requesting collaboration; provide create-business CTA.
- Requests empty: distinct copy for incoming and outgoing requests.
- Offline/network error: “Koneksi belum berhasil. Coba lagi.” with Retry.
- Auth error: localized, actionable, no raw stack trace or database error.
- Loading: skeletons for list/cards and disabled submit buttons with progress label.

## 13. Content and localization

- App language: Bahasa Indonesia.
- Currency: Rupiah (`Rp`) with Indonesian formatting. Do not show cents/decimal unless required.
- Location labels: city and province; avoid forcing GPS permission for basic discovery.
- Example content should be plausible and clearly sample-only in previews: e.g. “Lokasi promosi dekat kampus”, “Supplier kemasan makanan”, “Distribusi produk area Semarang”. Do not invent user ratings, testimonials, verified badges, or performance metrics.
- Avoid copywriting clichés such as “Revolusi bisnis Anda”, “Unlock potential”, “Seamless”, “Next-gen”, and exaggerated promises.

## 14. Anti-patterns — strictly avoid

- Generic AI marketplace template: hero gradient + search + 3 identical feature cards + floating blob illustrations.
- Blue gradient backgrounds, neon cyan, purple accents, glow shadows, glassmorphism.
- Every element enclosed in a card; use section spacing and dividers where clearer.
- Oversized greeting taking half the first screen.
- Fake marketplace stats, ratings, verified labels, testimonials, partner logos, and seeded records.
- Unfunctional filter chips, favorite buttons, CTA, navigation, and status buttons.
- Fake success responses, hardcoded request status, or local-only state pretending to be backend persistence.
- Emoji icons, random stock photography, broken remote image URLs.
- Overly rounded pill buttons/cards everywhere.
- Multiple competing accent colors.
- Long onboarding, unnecessary permissions, or features outside MVP.
- Raw backend exceptions shown to end users.

## 15. MVP screen priority

**P0 — must work end-to-end**
1. Login/register/logout.
2. Complete profile.
3. Create and edit business profile.
4. Browse/search/filter active offers.
5. Offer detail.
6. Create/edit/deactivate own offer.
7. Submit partnership request.
8. Incoming/outgoing request list and pending accept/reject/cancel actions as permitted by RLS.

**P1 — implement if P0 is stable**
- Favorites.
- Simple request-linked messaging.
- Profile avatar and offer image upload (only if Storage bucket/policies are ready).

**Out of scope for the 3-hour sprint**
- Payment/escrow, delivery tracking, AI recommendations, analytics dashboards, ratings/reviews, verification workflow, maps/geolocation permission, push notifications, complex chat features, multi-role admin console.

## 16. Definition of done

- Screens follow this palette, typography, spacing, and navigation.
- App is native Android Kotlin/Compose, not a WebView/PWA.
- Auth works against the connected Supabase project.
- All P0 data actions persist and read back from Supabase.
- RLS failures and network failures are handled visibly.
- No fake or placeholder controls are presented as implemented.
- Forms validate required fields and preserve input after errors.
- At least one small-phone layout and system font scaling are checked.
- Build succeeds; no unresolved imports or broken navigation.
- Demo path can be completed using two separate accounts: provider creates an offer → owner finds it and submits request → provider sees request and responds → requester sees updated status.

---

## Stitch generation note

When generating screens in Google Stitch, request **one screen at a time** and explicitly reference this design system. Start with Home, Search/Offers list, Offer Detail, Create Offer, Request flow, Requests list, and Profile. Keep screen designs aligned with native Android Material 3 conventions; use the generated visuals as guidance, not as permission to change the data model or product scope.
