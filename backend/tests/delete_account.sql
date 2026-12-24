begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(10);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');

select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_private.challenges(creator,metric,target,day) select id,'steps',5000,current_date from public.profiles;
insert into stride_private.challenge_done(member,metric,day,target) select id,'steps',current_date,5000 from public.profiles;
insert into stride_private.team_relays(creator,starts,days,rest,meters,runs_only)
 values(auth.uid(),current_date,7,2,1000,false);
insert into stride_private.team_runners(relay,member,joined_at)
 select r.id,p.id,now() from stride_private.team_relays r cross join public.profiles p;
insert into stride_private.team_legs select relay,member,current_date from stride_private.team_runners;
insert into stride_private.rooms(owner_id,name) values(auth.uid(),'Example');
insert into stride_private.chat(id,room,author,body) select gen_random_uuid(),id,auth.uid(),'Example' from stride_private.rooms;
insert into stride_private.reports(reporter,message) select '10000000-0000-4000-8000-000000000002',id from stride_private.chat;
set local role anon;
insert into stride_test_results select throws_ok($$select public.delete_my_account()$$,'42501',null,'Anonymous deletion denied');
set local role authenticated;
insert into stride_test_results select throws_ok($$select public.delete_my_account('10000000-0000-4000-8000-000000000002'::uuid)$$,'42883',null,'No target argument');
insert into stride_test_results select lives_ok($$select public.delete_my_account()$$,'Caller can delete self');
insert into stride_test_results select lives_ok($$select public.delete_my_account()$$,'Retry is safe');
reset role;
insert into stride_test_results select is((select count(*) from auth.users where id=auth.uid()),0::bigint,'Auth user removed');
insert into stride_test_results select is((select count(*) from auth.users),2::bigint,'Other accounts survive');
insert into stride_test_results select is((select count(*) from stride_private.challenge_done),2::bigint,'Other XP survives');
insert into stride_test_results select is((select count(*) from stride_private.challenges),2::bigint,'Other challenges survive');
insert into stride_test_results select is((select count(*) from stride_private.team_legs)+(select count(*) from stride_private.team_runners)+(select count(*) from stride_private.team_relays)+(select count(*) from stride_private.reports),0::bigint,'Hosted relay and report references removed');
do $scan$
declare t record; present boolean;
begin
 for t in select schemaname,tablename from pg_tables where schemaname in ('public','stride_private') loop
  execute format('select exists(select from %I.%I x where to_jsonb(x)::text like $1)',t.schemaname,t.tablename)
    into present using '%'||auth.uid()::text||'%';
  if present then raise exception 'Remaining data in %',t.tablename; end if;
 end loop;
end $scan$;
insert into stride_test_results select is((select count(*) from public.profiles),2::bigint,'Both unrelated profiles remain');
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
