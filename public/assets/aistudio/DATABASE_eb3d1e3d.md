# DATABASE — SEVENT Supabase Contract

**Source:** `sevent_mobile_mvp.sql` in this kit.  
**Backend:** Supabase PostgreSQL + Auth + Data API.  
**Project ref supplied by owner:** `ssuxzlhooxgkbnkpnwyd`  
**Important:** This document describes the intended schema in the SQL file. It does not prove that the schema is already applied to the remote project.

## 1. Database usage rules

- Use the current Supabase authenticated session as the source of the current user ID.
- Supabase Kotlin SDK calls the Data API. Make sure the relevant tables are exposed in Data API settings and the necessary SQL grants and RLS policies exist.
- The app uses a publishable/anon key. RLS decides what a signed-in user can access.
- Never embed a `service_role` key or database password in the Android client.
- If a request returns empty unexpectedly, check authentication, RLS, grants, and Data API exposure before rewriting the UI.

## 2. Tables and columns

### `public.profiles`

One row per Supabase Auth user. Created automatically by `on_auth_user_created` trigger.

| Column | Type | Nullable / default | Meaning |
|---|---|---|---|
| `id` | uuid | PK, references `auth.users(id)` | Same ID as authenticated user |
| `full_name` | text | not null, default `Pengguna` | Display name |
| `account_type` | text | not null, default `umkm_owner` | `umkm_owner`, `partner`, `both` |
| `bio` | text | nullable | Short profile description |
| `city` | text | nullable | User city |
| `province` | text | nullable | User province |
| `avatar_url` | text | nullable | Optional remote image URL |
| `created_at` | timestamptz | not null, default now | Creation time |
| `updated_at` | timestamptz | not null, default now | Updated by trigger |

### `public.businesses`

UMKM/business profiles owned by a user.

| Column | Type | Nullable / default | Meaning |
|---|---|---|---|
| `id` | uuid | PK, generated | Business ID |
| `owner_id` | uuid | not null, references auth.users | Must be current user when creating |
| `name` | text | not null | Business name |
| `category` | text | not null | Free-text business category |
| `description` | text | nullable | Description |
| `address` | text | nullable | Optional street/address text |
| `city` | text | not null | City |
| `province` | text | not null | Province |
| `logo_url` | text | nullable | Optional URL; Storage not configured by this SQL |
| `is_active` | boolean | not null, default true | Visibility/active flag |
| `created_at` | timestamptz | not null, default now | Creation time |
| `updated_at` | timestamptz | not null, default now | Updated by trigger |

### `public.partner_offers`

Offers from a service/resource provider. **There is no `business_id` column in this table.** Provider identity is the owner profile.

| Column | Type | Nullable / default | Meaning |
|---|---|---|---|
| `id` | uuid | PK, generated | Offer ID |
| `owner_id` | uuid | not null, references auth.users | Provider account |
| `title` | text | not null | Offer title |
| `category` | text | not null, checked | One of the category values below |
| `description` | text | not null | Full offer description |
| `service_area` | text | nullable | Coverage detail |
| `city` | text | nullable | City |
| `province` | text | nullable | Province |
| `service_mode` | text | not null, default `offline` | `online`, `offline`, `hybrid` |
| `pricing_type` | text | not null, default `negotiable` | `free`, `fixed`, `negotiable` |
| `price` | numeric(14,2) | nullable, >= 0 | Required if pricing_type is `fixed` |
| `price_unit` | text | nullable | e.g. per hari/per kg/per paket |
| `image_url` | text | nullable | Optional URL; Storage not configured by this SQL |
| `is_active` | boolean | not null, default true | Active offers are discoverable |
| `created_at` | timestamptz | not null, default now | Creation time |
| `updated_at` | timestamptz | not null, default now | Updated by trigger |

Offer category values:

| Stored value | Indonesian label |
|---|---|
| `promotion` | Promosi |
| `raw_material` | Bahan baku |
| `distribution` | Distribusi |
| `business_development` | Pengembangan usaha |
| `packaging` | Kemasan |
| `production` | Produksi |
| `equipment` | Peralatan |
| `other` | Lainnya |

### `public.partnership_requests`

A request from an UMKM business to the owner of an offer.

| Column | Type | Nullable / default | Meaning |
|---|---|---|---|
| `id` | uuid | PK, generated | Request ID |
| `business_id` | uuid | not null, FK businesses.id | UMKM business selected by requester |
| `offer_id` | uuid | not null, FK partner_offers.id | Target offer |
| `requester_id` | uuid | not null, FK auth.users.id | Set from current auth user |
| `message` | text | not null, max 1,500 chars | Introductory request message |
| `status` | text | not null, default `pending` | One of statuses below |
| `created_at` | timestamptz | not null, default now | Creation time |
| `updated_at` | timestamptz | not null, default now | Updated by trigger |

Status values: `pending`, `accepted`, `rejected`, `cancelled`, `completed`.

Partial unique index: one pair `(business_id, offer_id)` cannot have another row while its current row is `pending` or `accepted`. Rejected/cancelled rows do not block a later request.

### `public.partnership_messages`

Request-scoped messages. P1 only; not required for the core MVP demo.

| Column | Type | Nullable / default | Meaning |
|---|---|---|---|
| `id` | uuid | PK, generated | Message ID |
| `request_id` | uuid | not null, FK partnership_requests.id | Parent request |
| `sender_id` | uuid | not null, FK auth.users.id | Must equal current user |
| `content` | text | not null, 1–2,000 chars | Message text |
| `created_at` | timestamptz | not null, default now | Creation time |

### `public.favorites`

Saved offers. P1/lower priority.

| Column | Type | Nullable / default | Meaning |
|---|---|---|---|
| `id` | uuid | PK, generated | Favorite ID |
| `user_id` | uuid | not null, FK auth.users.id | Current user |
| `offer_id` | uuid | not null, FK partner_offers.id | Saved offer |
| `created_at` | timestamptz | not null, default now | Creation time |

Unique pair: `(user_id, offer_id)`.

## 3. Relationships

- `auth.users 1 — 1 profiles`
- `auth.users 1 — many businesses` through `businesses.owner_id`
- `auth.users 1 — many partner_offers` through `partner_offers.owner_id`
- `businesses 1 — many partnership_requests` through `business_id`
- `partner_offers 1 — many partnership_requests` through `offer_id`
- `partnership_requests 1 — many partnership_messages` through `request_id`
- `auth.users 1 — many favorites` through `user_id`
- `partner_offers 1 — many favorites` through `offer_id`

## 4. RLS behavior in the supplied SQL

| Table | SELECT | INSERT | UPDATE | DELETE |
|---|---|---|---|---|
| `profiles` | Authenticated users can read profile rows | Profile is created by auth trigger | Own row | Not granted |
| `businesses` | Active businesses or own businesses | Own `owner_id` | Own row | Own row |
| `partner_offers` | Active offers or own offers | Own `owner_id` | Own row | Own row |
| `partnership_requests` | Requester or owner of referenced offer | Own requester + own active business + active offer owned by someone else | Offer owner can update; requester can cancel own pending request | Not granted |
| `partnership_messages` | Participants of related request | Participant and own sender_id | Not granted | Not granted |
| `favorites` | Own rows | Own `user_id` | Not granted | Own rows |

RLS policies are not a substitute for client-side UX checks, and client-side checks are not a substitute for RLS.

### Important operational note

The supplied SQL grants table-level access to authenticated for several operations and uses RLS to filter rows. However, Data API exposure is separately configured in Supabase project settings. Verify that these tables are exposed and role grants are effective. If they are not exposed, fix the project's Data API settings/privileges with least privilege; do not disable RLS.

## 5. Auth trigger behavior

`handle_new_user()` creates `profiles` after a user is inserted into `auth.users`.

It takes the initial name from `raw_user_meta_data.full_name`, then `name`, then the email prefix, then `Pengguna`. The app should send `full_name` as user metadata at signup if the SDK flow supports it.

After signup/login:
1. Read the current authenticated user ID.
2. Fetch `profiles` where `id` equals that ID.
3. If the profile is temporarily unavailable, show a recoverable message and retry; do not create a second arbitrary profile row.

## 6. Required client-side ownership values

| Operation | Required owner/sender field |
|---|---|
| Insert `businesses` | `owner_id = current authenticated user ID` |
| Insert `partner_offers` | `owner_id = current authenticated user ID` |
| Insert `partnership_requests` | `requester_id = current authenticated user ID`; business must belong to same user |
| Insert `partnership_messages` | `sender_id = current authenticated user ID` |
| Insert `favorites` | `user_id = current authenticated user ID` |

Never show these IDs as editable fields. The database RLS must validate them.

## 7. Query requirements for app screens

- Browse: `partner_offers` where `is_active = true`; order by `created_at` descending. Apply category/city/province/service_mode filters only when selected.
- Provider identity: fetch `profiles` using `partner_offers.owner_id`.
- My offers: `partner_offers.owner_id = currentUserId`.
- My businesses: `businesses.owner_id = currentUserId` and `is_active = true` (unless the screen explicitly lists inactive items).
- Sent requests: `partnership_requests.requester_id = currentUserId`.
- Received requests: identify the current user's offer IDs from `partner_offers.owner_id = currentUserId`, then retrieve requests whose `offer_id` is in that ID list. Avoid assuming an unverified nested PostgREST relationship syntax.
- Request detail: load the request, its referenced offer, its business, and provider/requester profiles as permitted by RLS.
- Messages: load by `request_id`, only after confirming the request is accessible.
- Favorites: `favorites.user_id = currentUserId`.

## 8. Current limitations — do not fake support

- `partner_offers` has no `business_id` link.
- Locations are text fields; no coordinates/geospatial query.
- No Storage bucket is created by this SQL. `logo_url` and `image_url` are optional strings only.
- No Realtime publication setup is included.
- No notification table or push-token registration is included.
- No reviews, ratings, verification status, payments, or admin table exists.
- Browsing is restricted to authenticated users by the supplied policies.

## 9. Required verification before demo

1. Confirm all six tables exist in the expected Supabase project.
2. Confirm the auth trigger creates a `profiles` row on signup.
3. Confirm authenticated users can read active offers/businesses.
4. Confirm one user cannot update another user's profile, business, or offer.
5. Confirm a requester cannot submit a request for another user's business.
6. Confirm a provider can see requests addressed to their own offers and update status.
7. Confirm an unrelated account cannot read a request or its messages.
8. Confirm Data API exposure and grants are active without disabling RLS.

If these checks cannot be run, report the integration as unverified.
