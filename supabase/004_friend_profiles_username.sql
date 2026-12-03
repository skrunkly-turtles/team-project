-- APPLY AFTER 001_schema.sql, 002_pin_creation.sql, 003_account_settings.sql.
-- No changes to existing friendship/pin interfaces, and no direct anon access.
begin;

-- Signed-in users may change only their username. Friendships continue using stable UUIDs.
-- Pin JSON includes a legacy owner string that must be rewritten in the same transaction.
create or replace function public.change_my_username(p_new_username text)
returns void language plpgsql security definer set search_path = '' as $$
declare v_me uuid := (select auth.uid()); v_old text;
begin
  if v_me is null then raise exception 'Sign in first'; end if;
  if p_new_username is null or p_new_username !~ '^[A-Za-z][A-Za-z0-9_]{2,23}$' then
    raise exception 'Invalid username';
  end if;
  select username into v_old from public.profiles where id = v_me for update;
  if v_old is null then raise exception 'Profile not found'; end if;
  if v_old = p_new_username then raise exception 'Choose a new username'; end if;
  if exists (select 1 from public.profiles where username = p_new_username) then
    raise exception 'Username already taken';
  end if;
  update public.profiles set username = p_new_username where id = v_me;
  update public.pins
    set payload = jsonb_set(payload, '{owner}', to_jsonb(p_new_username))
    where owner = v_me;
end; $$;
revoke all on function public.change_my_username(text) from public, anon, authenticated;
grant execute on function public.change_my_username(text) to authenticated;

-- Reveal only public-facing profile information to confirmed friends, never preferences.
-- The function explicitly checks friendship despite operating with elevated rights.
create or replace function public.get_friend_profile(p_username text)
returns jsonb language plpgsql security definer set search_path = '' as $$
declare v_me uuid := (select auth.uid()); v_friend uuid; v_result jsonb;
begin
  if v_me is null then raise exception 'Sign in first'; end if;
  select p.id into v_friend from public.profiles p where p.username = p_username;
  if v_friend is null or v_friend = v_me or not exists (
    select 1 from public.friendships f
    where f.user_a = least(v_me, v_friend) and f.user_b = greatest(v_me, v_friend)
  ) then raise exception 'Friend profile is not available'; end if;
  select jsonb_build_object(
    'username', p.username,
    'display_name', coalesce(a.display_name, ''),
    'bio', coalesce(a.bio, ''),
    'avatar_png', coalesce(a.avatar_png, ''),
    'pins', coalesce((
      select jsonb_agg(pin.payload order by pin.pin_id)
      from public.pins pin
      where pin.owner = p.id and pin.visibility in ('public', 'friends_only')
    ), '[]'::jsonb)
  ) into v_result
  from public.profiles p
  left join public.account_settings a on a.user_id = p.id
  where p.id = v_friend;
  return v_result;
end; $$;
revoke all on function public.get_friend_profile(text) from public, anon, authenticated;
grant execute on function public.get_friend_profile(text) to authenticated;
notify pgrst, 'reload schema';
commit;
