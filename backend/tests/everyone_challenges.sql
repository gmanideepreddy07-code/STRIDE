begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(18);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');
set local role anon;
insert into stride_test_results select throws_ok($$select public.everyone_challenge('list',null,null,null,null)$$,'42501',null,'Anonymous denied');
set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select throws_ok($$select public.everyone_challenge('create',null,'steps',5000,current_date)$$,'P0001','Add a friend first','Nobody to challenge');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(jsonb_array_length(public.everyone_challenge('create',null,'distance',5000,current_date)->'items'),1,'Friend sends a preset');
insert into stride_test_results select is(jsonb_array_length(public.everyone_challenge('create',null,'distance',5000,current_date)->'items'),1,'Retry is idempotent');
insert into stride_test_results select throws_ok($$select public.everyone_challenge('create',null,'distance',3000,current_date)$$,'P0001','Already sent','One per stat and day');
insert into stride_test_results select throws_ok($$select public.everyone_challenge('create',null,'steps',90000,current_date)$$,'23514',null,'Presets only');
insert into stride_test_results select throws_ok($$select public.everyone_challenge('create',null,'steps',5000,current_date+3)$$,'P0001','Invalid day','No distant days');
select set_config('stride.item',public.everyone_challenge('list',null,null,null,null)->'items'->0->>'id',true);
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000003',true);
insert into stride_test_results select is(jsonb_array_length(public.everyone_challenge('list',null,null,null,null)->'items'),0,'Strangers see nothing');
insert into stride_test_results select throws_ok($$select public.everyone_challenge('claim',current_setting('stride.item')::uuid,null,null,null)$$,'P0001','Unavailable','Strangers cannot claim');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select is(public.everyone_challenge('list',null,null,null,null)->'items'->0->>'target','5000','Every friend gets it');
insert into stride_test_results select is(public.everyone_challenge('claim',current_setting('stride.item')::uuid,null,null,null)->'board'->0,'{"member":"10000000-0000-4000-8000-000000000002","xp":50}'::jsonb,'Finishing earns 50 XP');
insert into stride_test_results select is(public.everyone_challenge('claim',current_setting('stride.item')::uuid,null,null,null)->'board'->0->>'xp','50','A second claim adds nothing');
insert into stride_test_results select lives_ok($$select public.everyone_challenge('create',null,'distance',2000,current_date)$$,'Another friend sends the same stat');
insert into stride_test_results select is((select public.everyone_challenge('claim',(i->>'id')::uuid,null,null,null)->'board'->0->>'xp' from jsonb_array_elements(public.everyone_challenge('list',null,null,null,null)->'items') i where i->>'target'='2000'),'50','Same stat and day pays once');
insert into stride_test_results select is((select jsonb_array_length(i->'finished') from jsonb_array_elements(public.everyone_challenge('list',null,null,null,null)->'items') i where i->>'target'='5000'),1,'Only finishers are listed');
insert into stride_test_results select throws_ok($$select * from stride_private.challenge_done$$,'42501',null,'Ledger is private');
reset role;
update stride_private.challenges set day=current_date-4 where id=current_setting('stride.item')::uuid;
set local role authenticated;
insert into stride_test_results select throws_ok($$select public.everyone_challenge('claim',current_setting('stride.item')::uuid,null,null,null)$$,'P0001','Closed','Old challenges close');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(jsonb_array_length(public.everyone_challenge('list',null,null,null,null)->'board'),2,'Board holds you and your friends');
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
