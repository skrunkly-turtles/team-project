-- Run after 001_schema.sql, including on existing projects. Apply in SQL Editor as postgres.
begin;

-- Boolean false is Friends-only, not a third owner-only audience.
update public.pins set visibility = case when coalesce((payload->>'visible')::boolean, false)
  then 'public' else 'friends_only' end;
alter table public.pins drop constraint if exists pins_visibility_check;
alter table public.pins add constraint pins_visibility_check
  check (visibility in ('public', 'friends_only'));
alter table public.pins alter column visibility set default 'friends_only';

-- Normalize every existing write RPC too, so edit/save/replace retain the two-audience design.
create or replace function public.normalize_pin_audience()
returns trigger language plpgsql security definer set search_path = '' as $$
begin
  new.visibility := case when coalesce((new.payload->>'visible')::boolean, false)
    then 'public' else 'friends_only' end;
  if new.payload->>'imagePath' is not null then
    if new.payload->>'imagePath' not like 'supabase:pin-images/' || new.owner::text || '/pin-%'
       or not exists (select 1 from storage.objects o where o.bucket_id = 'pin-images'
         and 'supabase:pin-images/' || o.name = new.payload->>'imagePath') then
      raise exception 'Photo must be uploaded by the pin owner';
    end if;
  end if;
  return new;
end; $$;
drop trigger if exists normalize_pin_audience on public.pins;
create trigger normalize_pin_audience before insert or update on public.pins
  for each row execute function public.normalize_pin_audience();
revoke all on function public.normalize_pin_audience() from public, anon, authenticated;

-- Serialize ID assignment per owner, then INSERT only: concurrent creates never overwrite pins.
create or replace function public.create_my_pin(pin_data jsonb)
returns integer language plpgsql security definer set search_path = '' as $$
declare
  v_me uuid := (select auth.uid());
  v_username text;
  v_id bigint;
  v_text text;
  v_payload jsonb;
begin
  if v_me is null then raise exception 'Sign in first'; end if;
  select username into v_username from public.profiles where id = v_me for update;
  if v_username is null then raise exception 'Account does not exist'; end if;
  if pin_data is null or jsonb_typeof(pin_data) <> 'object'
     or jsonb_typeof(pin_data->'coordinate') is distinct from 'object'
     or jsonb_typeof(pin_data->'passage') is distinct from 'object'
     or jsonb_typeof(pin_data->'visible') is distinct from 'boolean'
     or jsonb_typeof(pin_data#>'{coordinate,latitude}') is distinct from 'number'
     or jsonb_typeof(pin_data#>'{coordinate,longitude}') is distinct from 'number'
     or abs((pin_data#>>'{coordinate,latitude}')::numeric) > 90
     or abs((pin_data#>>'{coordinate,longitude}')::numeric) > 180
     or coalesce(btrim(pin_data#>>'{passage,book,title}'), '') = '' then
    raise exception 'Invalid pin details';
  end if;
  v_text := btrim(pin_data#>>'{passage,passage}');
  if coalesce(v_text, '') = '' or cardinality(regexp_split_to_array(v_text, E'\\s+')) > 250 then
    raise exception 'Passage must contain 1 to 250 words';
  end if;
  select greatest(coalesce(max(pin_id), 0), 0) + 1 into v_id from public.pins where owner = v_me;
  if v_id > 2147483647 then raise exception 'No pin IDs available'; end if;
  v_payload := pin_data || jsonb_build_object('id', v_id, 'owner', v_username);
  v_payload := jsonb_set(v_payload, '{passage,word_count}',
    to_jsonb(cardinality(regexp_split_to_array(v_text, E'\\s+'))));
  insert into public.pins(owner, pin_id, payload, visibility)
    values (v_me, v_id, v_payload, 'friends_only');
  return v_id::integer;
end; $$;
revoke all on function public.create_my_pin(jsonb) from public, anon, authenticated;
grant execute on function public.create_my_pin(jsonb) to authenticated;

-- Private objects: access follows the referring pin's row-level read policy.
insert into storage.buckets(id, name, public, file_size_limit, allowed_mime_types)
  values ('pin-images', 'pin-images', false, 10485760, array['image/png', 'image/jpeg'])
on conflict (id) do update set public = false, file_size_limit = excluded.file_size_limit,
  allowed_mime_types = excluded.allowed_mime_types;
drop policy if exists pin_images_upload on storage.objects;
create policy pin_images_upload on storage.objects for insert to authenticated
  with check (bucket_id = 'pin-images' and (storage.foldername(name))[1] = (select auth.uid())::text);
drop policy if exists pin_images_read on storage.objects;
create policy pin_images_read on storage.objects for select to authenticated
  using (bucket_id = 'pin-images' and (
    (storage.foldername(name))[1] = (select auth.uid())::text
    or exists (select 1 from public.pins p where p.payload->>'imagePath' = 'supabase:pin-images/' || name)
  ));
drop policy if exists pin_images_delete on storage.objects;
create policy pin_images_delete on storage.objects for delete to authenticated
  using (bucket_id = 'pin-images' and (storage.foldername(name))[1] = (select auth.uid())::text
    and not exists (select 1 from public.pins p where p.payload->>'imagePath' = 'supabase:pin-images/' || name));

notify pgrst, 'reload schema';
commit;
