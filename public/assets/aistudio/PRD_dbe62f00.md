# PRD — SEVENT

**Product type:** Android native app · UMKM partnership marketplace  
**Release target:** Competition MVP  
**Primary locale:** Bahasa Indonesia  
**Backend:** Supabase  
**Status:** Build specification

## 1. Product summary

SEVENT is a mobile platform that connects UMKM owners with individuals or businesses that can provide resources and services needed to run or grow a small business.

Examples include access to a promotional stand, raw-material suppliers, distribution partners, packaging providers, production assistance, equipment providers, and business-development support.

The product is not a general social network and does not process payments. It helps two sides find each other, understand an offer, and start a structured partnership request.

## 2. Problem statement

UMKM owners frequently need resources outside their own operation. Potential partners may already have those resources but lack a focused channel to reach relevant businesses. Discovery is fragmented, and initial collaboration details often have to be exchanged manually without a clear request status.

SEVENT provides a simple directory of concrete offers and a request flow tied to the UMKM profile that needs the service.

## 3. Goals

1. Let an UMKM owner discover relevant partner offers.
2. Let a service/resource provider publish a clear offer.
3. Let an UMKM submit a partnership request using one of their business profiles.
4. Let the provider accept or reject the request.
5. Let both parties understand the current request status.
6. Deliver these flows in a usable Android app with a consistent, accessible interface.

## 4. Non-goals for this MVP

- Payment, escrow, invoicing, commissions, or subscriptions.
- Public ratings, reviews, testimonials, identity verification, or guarantees.
- Logistics, shipment tracking, stock management, or order fulfilment.
- AI recommendations, chatbot, or NL2SQL.
- Map view, GPS distance, and proximity ranking.
- Complex admin dashboard or analytics.
- Realtime chat, push notifications, or email notifications.
- Multi-language support.
- iOS, web, or PWA build.

## 5. Users and permissions

### 5.1 UMKM owner

Wants to find a resource/service, evaluate its coverage and pricing, then send a request using an owned business profile.

### 5.2 Partner/provider

Wants to publish an offer, receive requests from UMKM, and accept or reject them.

### 5.3 Both

One account can perform both sets of actions. The account type is descriptive and must not be treated as the security boundary. Ownership and permissions are enforced by Supabase RLS.

Database account values:
- `umkm_owner`
- `partner`
- `both`

## 6. Core user journey

### Provider journey

1. Register or log in.
2. Complete personal profile.
3. Open **Profil** or **Beranda** and choose **Buat penawaran**.
4. Enter title, category, description, service coverage, city/province, service mode, and pricing.
5. Publish the offer.
6. Open **Aktivitas → Masuk**.
7. Review a request and choose **Terima** or **Tolak**.

### UMKM journey

1. Register or log in.
2. Complete personal profile and create an UMKM business profile.
3. Open **Jelajah** and filter/search offers.
4. Open offer details.
5. Choose **Ajukan kerja sama**.
6. Select an owned business and write a short message.
7. Submit and view the request in **Aktivitas → Dikirim**.
8. See the updated status when the provider responds.

One user can switch between the journeys without creating a second account.

## 7. Functional requirements

### P0 — required for MVP demonstration

| ID | Requirement | Expected behavior |
|---|---|---|
| AUTH-01 | Register | Create Supabase Auth account with name metadata; handle email confirmation/session state |
| AUTH-02 | Login/logout | Sign in and sign out; restore valid session on app launch |
| PROF-01 | View/edit profile | Fetch and update the current user's `profiles` row |
| BIZ-01 | Create business profile | Save an UMKM business with required name, category, city, and province |
| BIZ-02 | List own businesses | Only show business profiles owned by current user |
| OFFER-01 | Browse offers | List active offers visible to authenticated users |
| OFFER-02 | Search/filter offers | Filter by text, category, and city/province; filter only supported fields |
| OFFER-03 | Offer detail | Show actual provider profile, description, service mode, location, and pricing |
| OFFER-04 | Create offer | Provider publishes an offer with valid category and pricing fields |
| REQUEST-01 | Submit request | Select own active business, enter message, and create a pending request |
| REQUEST-02 | Sent requests | Show requests where `requester_id` equals current user |
| REQUEST-03 | Received requests | Show requests for offers owned by current user |
| REQUEST-04 | Respond to request | Offer owner can accept or reject a pending request |
| REQUEST-05 | Status visibility | Requester sees current status after refresh/reload |
| UX-01 | UI states | Loading, empty, validation, success, and recoverable error states exist in main flows |

### P1 — only after all P0 flows are stable

- Save/unsave offers with `favorites`.
- Edit/deactivate own offers.
- View a request-scoped conversation using `partnership_messages`, with manual refresh if implemented.

### P2 — not for current build

- Realtime chat, push notifications, profile photos/uploads, storage, map discovery, analytics, payments, and AI functions.

## 8. Screen inventory

1. Splash/session gate (brief; no fake loading animation).
2. Login.
3. Register.
4. Optional profile completion/edit.
5. Home.
6. Explore/search + filters.
7. Offer detail.
8. Create/edit offer.
9. Create business profile.
10. Activity with `Dikirim` and `Masuk` segments.
11. Request detail/respond.
12. Profile with own businesses and offers.

Navigation and exact visual treatment are specified in `DESIGN.md`.

## 9. Data requirements

The current contract consists of six tables:

- `profiles`
- `businesses`
- `partner_offers`
- `partnership_requests`
- `partnership_messages`
- `favorites`

See `DATABASE.md` for the exact columns, values, relationships, constraints, and RLS expectations. Do not use a mock repository as the final implementation. Temporary demo data must be labelled and removed/replaced before judging.

## 10. Business rules

- A user can have one account and may have account type `both`.
- A provider is identified by `partner_offers.owner_id` and its matching `profiles` record.
- An offer is not attached to a business record in the current schema.
- A request must reference an active business owned by the requester and an active offer owned by another user.
- `requester_id` must come from the authenticated session, never from form input.
- An active duplicate request for the same business and offer is not allowed while its status is `pending` or `accepted`.
- Only the offer owner should accept/reject a received request. The requester may cancel a pending request if that action is surfaced.
- Offer pricing must distinguish `free`, `fixed`, and `negotiable`.
- All user-facing content and validation messages are in Bahasa Indonesia.

## 11. Quality and acceptance criteria

A release candidate is acceptable when:

- A fresh user can register and sign in (subject to the configured Supabase email-confirmation policy).
- The profile created by the database trigger is fetched and can be updated.
- The user can save an UMKM business profile.
- A provider can create an active offer.
- A different account can find and open that offer.
- The second account can submit a request with its own business profile.
- The provider can see the incoming request and accept/reject it.
- The requester can see the resulting status.
- Data ownership and access are protected by RLS; hiding controls is not treated as security.
- Main screens handle empty, loading, error, and success cases.
- The app compiles and is installed/tested on an Android emulator or phone.
- No service-role key or secret is present in source control or the APK.

## 12. Demo scenario

Use two separate test accounts:

**Account A — Provider**
- Name: Penyedia Stand Kota
- Publishes: “Stand Promosi Area Kampus”
- Category: `promotion`
- Mode: `offline`
- Pricing: `fixed` or `negotiable`

**Account B — UMKM owner**
- Name: Pemilik Usaha Roti
- Creates business: “Roti Pagi”
- Finds the offer and submits: “Kami ingin mengetahui ketersediaan stand untuk promosi produk roti kami.”

Then sign in as Account A and accept the request. Return to Account B and confirm the status shows **Diterima**.

Use clearly identified test accounts and demo content; do not present them as real businesses or verified partners.

## 13. Competition positioning

The product is most directly aligned with SDG 8 — Decent Work and Economic Growth — because it helps small businesses access partners and supporting services. It can also relate to SDG 12 when offers strengthen responsible production and supply chains. This is positioning, not a claim that the app has already measured social impact.
