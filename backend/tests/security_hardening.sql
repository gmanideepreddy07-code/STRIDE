begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(11);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values
 ('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002'),
 ('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000003');

set local role authenticated;
-- User 1 starts a relay inviting User 2 and User 3 (who are not friends with each other) and logs a run.
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
select set_config('stride.relay',public.team_relay('start',null,'{"days":7,"rest":3,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002","10000000-0000-4000-8000-000000000003"]}'::jsonb,null,current_date)->0->>'id',true);
select public.team_relay('run',current_setting('stride.relay')::uuid,null,array[current_date],current_date);

-- Before joining, User 2 sees neither User 3 (non-friend) nor User 1's run dates.
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select is(
 (select count(*)::integer from jsonb_array_elements(public.team_relay('list',null,null,null,current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000003'),
 0,'Non-friend teammate hidden');
insert into stride_test_results select is(
 jsonb_array_length((select x->'legs' from jsonb_array_elements(public.team_relay('list',null,null,null,current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000001')),
 0,'Unjoined invitee cannot read legs');
insert into stride_test_results select is(
 (select x->>'joined_day' from jsonb_array_elements(public.team_relay('list',null,null,null,current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000001'),
 null,'Unjoined invitee cannot read join date');

-- After joining, User 2 sees User 1's legs, but still never sees non-friend User 3.
select public.team_relay('join',current_setting('stride.relay')::uuid,null,null,current_date);
insert into stride_test_results select is(
 jsonb_array_length((select x->'legs' from jsonb_array_elements(public.team_relay('list',null,null,null,current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000001')),
 1,'Joined friend sees legs');
insert into stride_test_results select is(
 (select count(*)::integer from jsonb_array_elements(public.team_relay('list',null,null,null,current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000003'),
 0,'Non-friend remains hidden after join');

-- Unfriending removes the guest from unfinished relays.
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
select public.remove_friend('10000000-0000-4000-8000-000000000002');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select is(public.team_relay('list',null,null,null,current_date),'[]'::jsonb,'Unfriended guest removed from unfinished relay');

-- compare_friend('share') is rate-limited via share_windows.
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select throws_ok($$select * from stride_private.share_windows$$,'42501',null,'Share windows are private');
select public.compare_friend('share','10000000-0000-4000-8000-000000000003','steps',1,current_date-1,5000,1);
reset role;
update stride_private.share_windows set calls=299,opened=clock_timestamp() where member='10000000-0000-4000-8000-000000000001';
set local role authenticated;
insert into stride_test_results select lives_ok($$select public.compare_friend('share','10000000-0000-4000-8000-000000000003','steps',1,current_date-1,5100,1)$$ ,'Share call 300 succeeds');
insert into stride_test_results select throws_ok($$select public.compare_friend('share','10000000-0000-4000-8000-000000000003','steps',1,current_date-1,5200,1)$$ ,'P0001','Try again later','Share call 301 waits');

-- Blocking hides historical messages from blocked author in circle('read').
select set_config('stride.room',public.circle('create',null,'Room',array['10000000-0000-4000-8000-000000000003']::uuid[],null)#>>'{}',true);
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
select public.circle('join',current_setting('stride.room')::uuid,null,null,null);
select public.circle('send',current_setting('stride.room')::uuid,'Message from C',null,'30000000-0000-4000-8000-000000000001');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(jsonb_array_length(public.circle('read',current_setting('stride.room')::uuid,null,null,null)),1,'Room owner sees friend message before block');
select public.set_friend_block('10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select is(jsonb_array_length(public.circle('read',current_setting('stride.room')::uuid,null,null,null)),0,'Blocked author messages hidden from room history');

reset role;
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
