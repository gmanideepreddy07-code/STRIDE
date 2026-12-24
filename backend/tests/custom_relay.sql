begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(29);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002'),('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000003');
set local role anon;
insert into stride_test_results select throws_ok($q$select public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)$q$,'42501',null,'Anonymous denied');
set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select throws_ok($q$select public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":7,"rest":0,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"]}'::jsonb,null,current_date)$q$,'23514',null,'A week needs a rest day');
insert into stride_test_results select throws_ok($q$select public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":7,"rest":4,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"]}'::jsonb,null,current_date)$q$,'23514',null,'More running than resting');
insert into stride_test_results select throws_ok($q$select public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":31,"rest":5,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"]}'::jsonb,null,current_date)$q$,'23514',null,'Thirty days at most');
insert into stride_test_results select throws_ok($q$select public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":7,"rest":3,"meters":500,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"]}'::jsonb,null,current_date)$q$,'23514',null,'One kilometre at least');
insert into stride_test_results select throws_ok($q$select public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":7,"rest":3,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"]}'::jsonb,null,current_date-4)$q$,'P0001','Invalid day','No backdated start');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select throws_ok($q$select public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":7,"rest":3,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000003"]}'::jsonb,null,current_date)$q$,'P0001','Choose up to nine friends','Only friends can be invited');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(jsonb_array_length(public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":7,"rest":3,"meters":5000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002","10000000-0000-4000-8000-000000000003"]}'::jsonb,null,current_date)->0->'team'),3,'Started with two invitations');
select set_config('stride.relay',public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)->0->>'id',true);
insert into stride_test_results select throws_ok($q$select public.team_relay('edit',null,null,null,current_date)$q$,'P0001','Unknown action','Settings cannot be changed');
insert into stride_test_results select throws_ok($q$select public.team_relay('leave',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)$q$,'P0001','Cancel your own relay instead','The creator cancels');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select is(public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)->0->'team'->1->>'joined','false','The invitation waits');
insert into stride_test_results select throws_ok($q$select public.team_relay('run',nullif(current_setting('stride.relay',true),'')::uuid,null,array[current_date],current_date)$q$,'P0001','Join first','No runs before joining');
insert into stride_test_results select throws_ok($q$select public.team_relay('cancel',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)$q$,'P0001','Only the person who started it can cancel','Guests cannot cancel');
insert into stride_test_results select is((select count(*)::integer from jsonb_array_elements(public.team_relay('join',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)->0->'team') x where (x->>'joined')::boolean),2,'Joined');
insert into stride_test_results select is(jsonb_array_length((select x->'legs' from jsonb_array_elements(public.team_relay('run',nullif(current_setting('stride.relay',true),'')::uuid,null,array[current_date-1,current_date,current_date,current_date+1],current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000002')),1,'Only today counts, once');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(jsonb_array_length((select x->'legs' from jsonb_array_elements(public.team_relay('run',nullif(current_setting('stride.relay',true),'')::uuid,null,array[current_date],current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000001')),1,'Both count on the same day');
insert into stride_test_results select throws_ok($q$select * from stride_private.team_legs$q$,'42501',null,'Legs are private');
reset role;
update stride_private.team_relays set starts=current_date-5;
update stride_private.team_runners set joined_day=current_date-5, joined_at=now()-interval '5 days' where joined_at is not null;
set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select throws_ok($q$select public.team_relay('join',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)$q$,'P0001','It is too late to join this relay','Too late to finish');
insert into stride_test_results select is(public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date),'[]'::jsonb,'A late invitation disappears');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is((select x->>'finished' from jsonb_array_elements(public.team_relay('run',nullif(current_setting('stride.relay',true),'')::uuid,null,array[current_date-5,current_date-4,current_date-3,current_date-2],current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000001'),'true','Every run done finishes it');
insert into stride_test_results select is(jsonb_array_length((select x->'legs' from jsonb_array_elements(public.team_relay('run',nullif(current_setting('stride.relay',true),'')::uuid,null,array[current_date-2,current_date-1],current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000001')),4,'Rest days are never extra legs');
insert into stride_test_results select is((select x->>'xp' from jsonb_array_elements(public.everyone_challenge('list',null,null,null,null)->'board') x where x->>'member'='10000000-0000-4000-8000-000000000001'),'50','Finishing pays 50 XP once');
insert into stride_test_results select is((select x->>'xp' from jsonb_array_elements(public.everyone_challenge('list',null,null,null,null)->'board') x where x->>'member'='10000000-0000-4000-8000-000000000002'),'0','A teammate finishes their own');
reset role;
insert into public.blocked_users values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');
set local role authenticated;
insert into stride_test_results select is((select count(*)::integer from jsonb_array_elements(public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)->0->'team') x where x->>'member'='10000000-0000-4000-8000-000000000002'),0,'A block hides a teammate');
insert into stride_test_results select is(jsonb_array_length(public.team_relay('start',nullif(current_setting('stride.relay',true),'')::uuid,'{"days":25,"rest":5,"meters":5000,"runs_only":false,"friends":[]}'::jsonb,null,current_date)),2,'A finished relay keeps its postcard');
select set_config('stride.relay',public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)->0->>'id',true);
insert into stride_test_results select is(public.team_relay('list',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)->0->>'days','25','The new settings hold');
insert into stride_test_results select is(jsonb_array_length(public.team_relay('cancel',nullif(current_setting('stride.relay',true),'')::uuid,null,null,current_date)),1,'Cancelled at once');
insert into stride_test_results select throws_ok($q$select public.team_relay('run',nullif(current_setting('stride.relay',true),'')::uuid,null,array[current_date],current_date)$q$,'P0001','This relay is no longer running','Nothing counts after cancelling');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select is(public.team_relay('list',null,null,null,current_date)->0->>'cancelled','false','Friends keep running after I finish');
reset role;
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
