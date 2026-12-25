begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(5);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');

set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select is(public.team_relay('start',null,'{"days":7,"rest":2,"meters":3000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"]}',null,current_date)->0->>'route','goa','old client defaults to Goa');
insert into stride_test_results select is(public.team_relay('start',null,'{"days":7,"rest":2,"meters":3000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"],"route":"pune"}',null,current_date)->0->>'route','pune','Pune stored');
insert into stride_test_results select is(public.team_relay('start',null,'{"days":7,"rest":2,"meters":3000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"],"route":"ooty"}',null,current_date)->0->>'route','ooty','Ooty stored');
insert into stride_test_results select throws_ok($test$select public.team_relay('start',null,'{"days":7,"rest":2,"meters":3000,"runs_only":false,"friends":["10000000-0000-4000-8000-000000000002"],"route":"unknown"}',null,current_date)$test$,'23514',null,'unknown route rejected');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);

insert into stride_test_results select is(public.team_relay('list',null,null,null,current_date)->0->>'route','ooty','friend sees the starter route');
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
