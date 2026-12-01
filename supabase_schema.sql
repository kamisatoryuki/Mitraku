-- =============================================================================
-- Mitraku — Complete Supabase PostgreSQL + Auth + Storage + Realtime SQL
-- Jalankan seluruh script ini di Supabase Dashboard -> SQL Editor -> New query
-- =============================================================================

create extension if not exists pgcrypto;

-- Helper trigger untuk updated_at otomatis
create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

-- =============================================================================
-- 1. PROFILES
-- =============================================================================
create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default 'Pengguna',
  account_type text not null default 'umkm_owner'
    check (account_type in ('umkm_owner', 'partner', 'both')),
  bio text,
  city text,
  province text,
  avatar_url text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

drop trigger if exists trg_profiles_updated_at on public.profiles;
create trigger trg_profiles_updated_at
  before update on public.profiles
  for each row execute function public.set_updated_at();

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_name text;
  v_type text;
begin
  v_name := coalesce(
    nullif(trim(new.raw_user_meta_data ->> 'full_name'), ''),
    nullif(trim(new.raw_user_meta_data ->> 'name'), ''),
    nullif(split_part(coalesce(new.email, ''), '@', 1), ''),
    'Pengguna'
  );
  v_type := case
    when (new.raw_user_meta_data ->> 'account_type') in ('umkm_owner', 'partner', 'both')
      then new.raw_user_meta_data ->> 'account_type'
    else 'umkm_owner'
  end;

  insert into public.profiles (id, full_name, account_type)
  values (new.id, v_name, v_type)
  on conflict (id) do nothing;

  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

alter table public.profiles enable row level security;

drop policy if exists "profiles_select_authenticated" on public.profiles;
create policy "profiles_select_authenticated"
  on public.profiles for select
  to authenticated
  using (true);

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own"
  on public.profiles for update
  to authenticated
  using (auth.uid() = id)
  with check (auth.uid() = id);

-- =============================================================================
-- 2. BUSINESSES (Profil Usaha UMKM)
-- =============================================================================
create table if not exists public.businesses (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  name text not null,
  category text not null,
  description text,
  address text,
  city text not null,
  province text not null,
  logo_url text,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists idx_businesses_owner on public.businesses (owner_id);

drop trigger if exists trg_businesses_updated_at on public.businesses;
create trigger trg_businesses_updated_at
  before update on public.businesses
  for each row execute function public.set_updated_at();

alter table public.businesses enable row level security;

drop policy if exists "businesses_select_active_or_own" on public.businesses;
create policy "businesses_select_active_or_own"
  on public.businesses for select
  to authenticated
  using (is_active = true or owner_id = auth.uid());

drop policy if exists "businesses_insert_own" on public.businesses;
create policy "businesses_insert_own"
  on public.businesses for insert
  to authenticated
  with check (owner_id = auth.uid());

drop policy if exists "businesses_update_own" on public.businesses;
create policy "businesses_update_own"
  on public.businesses for update
  to authenticated
  using (owner_id = auth.uid())
  with check (owner_id = auth.uid());

drop policy if exists "businesses_delete_own" on public.businesses;
create policy "businesses_delete_own"
  on public.businesses for delete
  to authenticated
  using (owner_id = auth.uid());

-- =============================================================================
-- 3. PARTNER OFFERS (Penawaran Mitra)
-- =============================================================================
create table if not exists public.partner_offers (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  title text not null,
  category text not null
    check (category in (
      'promotion', 'raw_material', 'distribution',
      'business_development', 'packaging', 'production',
      'equipment', 'other'
    )),
  description text not null,
  service_area text,
  city text,
  province text,
  service_mode text not null default 'offline'
    check (service_mode in ('offline', 'online', 'hybrid')),
  pricing_type text not null default 'negotiable'
    check (pricing_type in ('free', 'fixed', 'negotiable')),
  price numeric(14,2) check (price is null or price >= 0),
  price_unit text,
  image_url text,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists idx_partner_offers_owner on public.partner_offers (owner_id);
create index if not exists idx_partner_offers_active_created on public.partner_offers (is_active, created_at desc);

drop trigger if exists trg_partner_offers_updated_at on public.partner_offers;
create trigger trg_partner_offers_updated_at
  before update on public.partner_offers
  for each row execute function public.set_updated_at();

alter table public.partner_offers enable row level security;

drop policy if exists "partner_offers_select_active_or_own" on public.partner_offers;
create policy "partner_offers_select_active_or_own"
  on public.partner_offers for select
  to authenticated
  using (is_active = true or owner_id = auth.uid());

drop policy if exists "partner_offers_insert_own" on public.partner_offers;
create policy "partner_offers_insert_own"
  on public.partner_offers for insert
  to authenticated
  with check (owner_id = auth.uid());

drop policy if exists "partner_offers_update_own" on public.partner_offers;
create policy "partner_offers_update_own"
  on public.partner_offers for update
  to authenticated
  using (owner_id = auth.uid())
  with check (owner_id = auth.uid());

drop policy if exists "partner_offers_delete_own" on public.partner_offers;
create policy "partner_offers_delete_own"
  on public.partner_offers for delete
  to authenticated
  using (owner_id = auth.uid());

-- =============================================================================
-- 4. PARTNERSHIP REQUESTS (Pengajuan Kemitraan)
-- =============================================================================
create table if not exists public.partnership_requests (
  id uuid primary key default gen_random_uuid(),
  business_id uuid not null references public.businesses(id) on delete cascade,
  offer_id uuid not null references public.partner_offers(id) on delete cascade,
  requester_id uuid not null references auth.users(id) on delete cascade,
  message text not null check (char_length(message) between 1 and 1500),
  status text not null default 'pending'
    check (status in ('pending', 'accepted', 'rejected', 'cancelled', 'completed')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create unique index if not exists uq_active_partnership_request
  on public.partnership_requests (business_id, offer_id)
  where status in ('pending', 'accepted');

create index if not exists idx_partnership_requests_requester on public.partnership_requests (requester_id);
create index if not exists idx_partnership_requests_offer on public.partnership_requests (offer_id);

drop trigger if exists trg_partnership_requests_updated_at on public.partnership_requests;
create trigger trg_partnership_requests_updated_at
  before update on public.partnership_requests
  for each row execute function public.set_updated_at();

alter table public.partnership_requests enable row level security;

drop policy if exists "partnership_requests_select_participants" on public.partnership_requests;
create policy "partnership_requests_select_participants"
  on public.partnership_requests for select
  to authenticated
  using (
    requester_id = auth.uid()
    or exists (
      select 1 from public.partner_offers o
      where o.id = offer_id and o.owner_id = auth.uid()
    )
  );

drop policy if exists "partnership_requests_insert_valid" on public.partnership_requests;
create policy "partnership_requests_insert_valid"
  on public.partnership_requests for insert
  to authenticated
  with check (
    requester_id = auth.uid()
    and exists (
      select 1 from public.businesses b
      where b.id = business_id and b.owner_id = auth.uid() and b.is_active = true
    )
    and exists (
      select 1 from public.partner_offers o
      where o.id = offer_id and o.is_active = true and o.owner_id <> auth.uid()
    )
  );

drop policy if exists "partnership_requests_update_participants" on public.partnership_requests;
create policy "partnership_requests_update_participants"
  on public.partnership_requests for update
  to authenticated
  using (
    requester_id = auth.uid()
    or exists (
      select 1 from public.partner_offers o
      where o.id = offer_id and o.owner_id = auth.uid()
    )
  )
  with check (
    (
      exists (
        select 1 from public.partner_offers o
        where o.id = offer_id and o.owner_id = auth.uid()
      )
      and status in ('pending', 'accepted', 'rejected', 'completed')
    )
    or (
      requester_id = auth.uid() and status = 'cancelled'
    )
  );

-- =============================================================================
-- 5. PARTNERSHIP MESSAGES (Chat Negosiasi Per Pengajuan)
-- =============================================================================
create table if not exists public.partnership_messages (
  id uuid primary key default gen_random_uuid(),
  request_id uuid not null references public.partnership_requests(id) on delete cascade,
  sender_id uuid not null references auth.users(id) on delete cascade,
  content text not null check (char_length(content) between 1 and 2000),
  created_at timestamptz not null default now()
);

create index if not exists idx_partnership_messages_request on public.partnership_messages (request_id, created_at);

alter table public.partnership_messages enable row level security;

drop policy if exists "partnership_messages_select_participants" on public.partnership_messages;
create policy "partnership_messages_select_participants"
  on public.partnership_messages for select
  to authenticated
  using (
    exists (
      select 1
      from public.partnership_requests r
      join public.partner_offers o on o.id = r.offer_id
      where r.id = request_id
        and (r.requester_id = auth.uid() or o.owner_id = auth.uid())
    )
  );

drop policy if exists "partnership_messages_insert_participants" on public.partnership_messages;
create policy "partnership_messages_insert_participants"
  on public.partnership_messages for insert
  to authenticated
  with check (
    sender_id = auth.uid()
    and exists (
      select 1
      from public.partnership_requests r
      join public.partner_offers o on o.id = r.offer_id
      where r.id = request_id
        and (r.requester_id = auth.uid() or o.owner_id = auth.uid())
    )
  );

-- =============================================================================
-- 6. FAVORITES (Penawaran Tersimpan)
-- =============================================================================
create table if not exists public.favorites (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  offer_id uuid not null references public.partner_offers(id) on delete cascade,
  created_at timestamptz not null default now(),
  unique (user_id, offer_id)
);

alter table public.favorites enable row level security;

drop policy if exists "favorites_select_own" on public.favorites;
create policy "favorites_select_own"
  on public.favorites for select
  to authenticated
  using (user_id = auth.uid());

drop policy if exists "favorites_insert_own" on public.favorites;
create policy "favorites_insert_own"
  on public.favorites for insert
  to authenticated
  with check (user_id = auth.uid());

drop policy if exists "favorites_delete_own" on public.favorites;
create policy "favorites_delete_own"
  on public.favorites for delete
  to authenticated
  using (user_id = auth.uid());

-- =============================================================================
-- 7. GLOBAL CHAT MESSAGES (Global Chat + Mention + Lampiran File)
-- =============================================================================
create table if not exists public.global_chat_messages (
  id uuid primary key default gen_random_uuid(),
  sender_id uuid not null references auth.users(id) on delete cascade,
  content text not null default '',
  mentioned_user_ids text[] not null default '{}',
  file_url text,
  file_name text,
  file_mime_type text,
  file_size_bytes bigint,
  created_at timestamptz not null default now(),
  check (char_length(trim(content)) > 0 or file_url is not null)
);

create index if not exists idx_global_chat_messages_created on public.global_chat_messages (created_at desc);

alter table public.global_chat_messages enable row level security;

drop policy if exists "global_chat_select_authenticated" on public.global_chat_messages;
create policy "global_chat_select_authenticated"
  on public.global_chat_messages for select
  to authenticated
  using (true);

drop policy if exists "global_chat_insert_own" on public.global_chat_messages;
create policy "global_chat_insert_own"
  on public.global_chat_messages for insert
  to authenticated
  with check (sender_id = auth.uid());

-- =============================================================================
-- 8. STORAGE BUCKET & POLICIES ('sevent-media')
-- =============================================================================
insert into storage.buckets (id, name, public)
values ('sevent-media', 'sevent-media', true)
on conflict (id) do update set public = true;

drop policy if exists "sevent_media_public_read" on storage.objects;
create policy "sevent_media_public_read"
  on storage.objects for select
  to public
  using (bucket_id = 'sevent-media');

drop policy if exists "sevent_media_auth_upload" on storage.objects;
create policy "sevent_media_auth_upload"
  on storage.objects for insert
  to authenticated
  with check (
    bucket_id = 'sevent-media'
    and (storage.foldername(name))[2] = auth.uid()::text
  );

drop policy if exists "sevent_media_auth_update" on storage.objects;
create policy "sevent_media_auth_update"
  on storage.objects for update
  to authenticated
  using (
    bucket_id = 'sevent-media'
    and (storage.foldername(name))[2] = auth.uid()::text
  );

drop policy if exists "sevent_media_auth_delete" on storage.objects;
create policy "sevent_media_auth_delete"
  on storage.objects for delete
  to authenticated
  using (
    bucket_id = 'sevent-media'
    and (storage.foldername(name))[2] = auth.uid()::text
  );

-- =============================================================================
-- 9. REALTIME PUBLICATION (Opsional & Aman dijalankan ulang)
-- =============================================================================
do $$
begin
  if exists (select 1 from pg_publication where pubname = 'supabase_realtime') then
    if not exists (
      select 1 from pg_publication_tables
      where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'partnership_requests'
    ) then
      alter publication supabase_realtime add table public.partnership_requests;
    end if;

    if not exists (
      select 1 from pg_publication_tables
      where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'partnership_messages'
    ) then
      alter publication supabase_realtime add table public.partnership_messages;
    end if;

    if not exists (
      select 1 from pg_publication_tables
      where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'global_chat_messages'
    ) then
      alter publication supabase_realtime add table public.global_chat_messages;
    end if;
  end if;
end;
$$;
