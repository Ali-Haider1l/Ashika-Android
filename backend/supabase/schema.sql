-- Ashika TV backend schema. Apply in Supabase SQL Editor.
create extension if not exists pgcrypto;

create table if not exists public.channels (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  category text not null,
  country text,
  logo_url text,
  stream_url text not null,
  epg_id text,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index if not exists channels_active_category_idx on public.channels(is_active, category);

create table if not exists public.sports_events (
  id uuid primary key default gen_random_uuid(),
  provider_id text,
  sport text not null,
  competition text,
  home_team text not null,
  away_team text not null,
  home_logo text,
  away_logo text,
  start_time timestamptz not null,
  status text not null default 'scheduled',
  home_score text,
  away_score text,
  source_url text,
  is_published boolean not null default true,
  updated_at timestamptz not null default now(),
  unique(sport, provider_id)
);
create index if not exists sports_events_schedule_idx on public.sports_events(is_published, start_time);

create table if not exists public.epg_programs (
  id uuid primary key default gen_random_uuid(),
  channel_id uuid not null references public.channels(id) on delete cascade,
  title text not null,
  description text,
  start_time timestamptz not null,
  end_time timestamptz not null,
  created_at timestamptz not null default now(),
  check (end_time > start_time)
);
create index if not exists epg_programs_channel_time_idx on public.epg_programs(channel_id, start_time);

create table if not exists public.app_settings (
  key text primary key,
  value jsonb not null,
  is_public boolean not null default false,
  updated_at timestamptz not null default now()
);

alter table public.channels enable row level security;
alter table public.sports_events enable row level security;
alter table public.epg_programs enable row level security;
alter table public.app_settings enable row level security;
-- Client access is intentionally denied; server functions use the service-role key.
