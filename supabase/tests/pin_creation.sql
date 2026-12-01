-- Run against an isolated test project AFTER both migrations. Everything is rolled back.
-- The user IDs/usernames below are reserved test fixtures; do not use production accounts.
begin;
insert into auth.users(id, raw_user_meta_data) values
 ('00000000-0000-0000-0000-000000000001', '{"username":"pin_test_owner_002"}'),
 ('00000000-0000-0000-0000-000000000002', '{"username":"pin_test_friend_002"}'),
 ('00000000-0000-0000-0000-000000000003', '{"username":"pin_test_stranger_002"}');
insert into public.friendships(user_a,user_b) values
 ('00000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-000000000002');
set local role authenticated;
select set_config('request.jwt.claim.sub','00000000-0000-0000-0000-000000000001',true);
select set_config('request.jwt.claims','{"sub":"00000000-0000-0000-0000-000000000001"}',true);
do $$
declare p jsonb := '{"owner":"spoofed","coordinate":{"latitude":43,"longitude":-79},
 "passage":{"book":{"title":"Title","author":"Author"},"passage":"Selected words","word_count":999},
 "description":"Test","visible":false}'; a int; b int;
begin
 a := public.create_my_pin(p); b := public.create_my_pin(p || '{"visible":true}');
 if a <> 1 or b <> 2 then raise exception 'IDs must be assigned independently'; end if;
 if not exists (select 1 from public.pins where pin_id=1 and visibility='friends_only'
   and payload->>'owner'='pin_test_owner_002' and payload#>>'{passage,word_count}'='2') then
   raise exception 'Creation must normalize ownership, visibility and word count'; end if;
 begin
   perform public.create_my_pin(jsonb_set(p,'{passage,passage}',to_jsonb(repeat('word ',251))));
   raise exception 'Expected invalid selection to be rejected';
 exception when raise_exception then
   if sqlerrm = 'Expected invalid selection to be rejected' then raise; end if;
 end;
 if (select count(*) from public.pins where owner=auth.uid()) <> 2 then
   raise exception 'Invalid creation must preserve existing pins'; end if;
 perform public.edit_my_pin(p || '{"id":2}');
 if exists(select 1 from public.pins where owner=auth.uid() and visibility<>'friends_only') then
   raise exception 'Editing false must preserve Friends-only visibility'; end if;
end; $$;
select set_config('request.jwt.claim.sub','00000000-0000-0000-0000-000000000002',true);
select set_config('request.jwt.claims','{"sub":"00000000-0000-0000-0000-000000000002"}',true);
do $$ begin
 if (select count(*) from public.pins where owner='00000000-0000-0000-0000-000000000001') <> 2 then
   raise exception 'A friend must see Friends-only pins'; end if;
 begin
   perform public.delete_my_pin(1);
   raise exception 'Expected non-owner delete to fail';
 exception when raise_exception then
   if sqlerrm='Expected non-owner delete to fail' then raise; end if;
 end;
end; $$;
select set_config('request.jwt.claim.sub','00000000-0000-0000-0000-000000000003',true);
select set_config('request.jwt.claims','{"sub":"00000000-0000-0000-0000-000000000003"}',true);
do $$ begin
 if exists(select 1 from public.pins where owner='00000000-0000-0000-0000-000000000001') then
   raise exception 'Strangers must not see Friends-only pins'; end if;
end; $$;
select set_config('request.jwt.claim.sub','00000000-0000-0000-0000-000000000001',true);
select set_config('request.jwt.claims','{"sub":"00000000-0000-0000-0000-000000000001"}',true);
select public.delete_my_pin(1);
do $$ begin
 if not exists(select 1 from public.pins where owner=auth.uid() and pin_id=2) then
   raise exception 'Deleting one pin must preserve other pins'; end if;
end; $$;
reset role;
rollback;
