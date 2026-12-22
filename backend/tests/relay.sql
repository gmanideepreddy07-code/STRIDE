begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(19);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');
select set_config('stride.monday',(date_trunc('week',current_date::timestamp)::date)::text,true);
set local role anon;
insert into stride_test_results select throws_ok($$select public.relay('list',current_date)$$,'42501',null,'Anonymous denied');
set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select throws_ok($$select public.relay('leg',current_date)$$,'P0001','Add a friend first','Nobody to run with');
insert into stride_test_results select is(public.relay('list',current_date)->'goal','null'::jsonb,'No route without friends');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(public.relay('list',current_date)->>'goal','6','Two people run six legs');
insert into stride_test_results select throws_ok($$select public.relay('leg',current_date+3)$$,'P0001','Invalid day','No future legs');
insert into stride_test_results select throws_ok($$select public.relay('leg',current_date-4)$$,'P0001','Invalid day','No old legs');
insert into stride_test_results select throws_ok($$select public.relay(null,current_date)$$,'P0001','Unknown action','Unknown action refused');
insert into stride_test_results select is(jsonb_array_length(public.relay('leg',current_date)->'legs'),1,'A leg moves the baton');
insert into stride_test_results select is(jsonb_array_length(public.relay('leg',current_date)->'legs'),1,'One leg a day');
insert into stride_test_results select is(public.relay('list',current_date)->'mine'->>0,current_date::text,'My own day is marked');
insert into stride_test_results select is(jsonb_array_length(public.relay('list',current_date)->'postcards'),0,'Nothing earned early');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select is(jsonb_array_length(public.relay('list',current_date)->'legs'),0,'Strangers see nothing');
insert into stride_test_results select throws_ok($$select * from stride_private.relay_legs$$,'42501',null,'Legs are private');
reset role;
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000003');
insert into stride_private.relay_legs(member,day) select '10000000-0000-4000-8000-000000000002',current_setting('stride.monday')::date+i from generate_series(0,4) i;
set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(public.relay('list',current_date)->>'goal','6','A new friend never moves the baton back');
insert into stride_test_results select is(jsonb_array_length(public.relay('list',current_date)->'postcards'->0->'runners'),2,'A friend running the last leg finishes it for me');
insert into stride_test_results select is((select x->>'xp' from jsonb_array_elements(public.everyone_challenge('list',null,null,null,null)->'board') x where x->>'member'='10000000-0000-4000-8000-000000000001'),'50','A finished week pays 50 XP once');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select is(jsonb_array_length(public.relay('list',current_date)->'postcards'),0,'No postcard without running');
insert into stride_test_results select is(public.relay('list',current_date)->>'goal','6','Each person has their own relay');
insert into stride_test_results select is(jsonb_array_length(public.relay('list',current_date)->'legs'),1,'Only direct friends are visible');
reset role;
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
