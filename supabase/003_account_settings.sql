-- Run ONCE on the existing shared Supabase project after 001_schema.sql and 002_pin_creation.sql.
-- Additive migration. Does not change User, profiles, pins, friendships, or Auth.
begin;

create table if not exists public.account_settings (
  user_id uuid primary key references public.profiles(id) on delete cascade,
  display_name text not null default '' check (char_length(display_name) <= 60),
  bio text not null default '' check (char_length(bio) <= 280),
  avatar_png text not null default '' check (char_length(avatar_png) <= 200000),
  confirm_logout boolean not null default true
);

alter table public.account_settings enable row level security;
revoke all on public.account_settings from public, anon, authenticated;
grant select on public.account_settings to authenticated;
drop policy if exists account_settings_owner_read on public.account_settings;
create policy account_settings_owner_read on public.account_settings for select to authenticated
  using (user_id = (select auth.uid()));

-- Authenticated callers cannot choose another user_id or write directly to the table.
create or replace function public.save_my_account_settings(
  p_display_name text, p_bio text, p_avatar_png text, p_confirm_logout boolean)
returns void language plpgsql security definer set search_path = '' as $$
declare v_user uuid := (select auth.uid());
begin
  if v_user is null then raise exception 'Sign in first'; end if;
  if p_display_name is null or char_length(p_display_name) > 60
     or p_bio is null or char_length(p_bio) > 280
     or p_avatar_png is null or char_length(p_avatar_png) > 200000
     or p_confirm_logout is null then
    raise exception 'Invalid account settings';
  end if;
  if p_avatar_png <> '' and p_avatar_png !~ '^[A-Za-z0-9+/]+={0,2}$' then
    raise exception 'Invalid avatar encoding';
  end if;
  insert into public.account_settings (user_id, display_name, bio, avatar_png, confirm_logout)
    values (v_user, p_display_name, p_bio, p_avatar_png, p_confirm_logout)
  on conflict (user_id) do update set
    display_name = excluded.display_name,
    bio = excluded.bio,
    avatar_png = excluded.avatar_png,
    confirm_logout = excluded.confirm_logout;
end; $$;
revoke all on function public.save_my_account_settings(text,text,text,boolean)
  from public, anon, authenticated;
grant execute on function public.save_my_account_settings(text,text,text,boolean)
  to authenticated;
notify pgrst, 'reload schema';
commit;
