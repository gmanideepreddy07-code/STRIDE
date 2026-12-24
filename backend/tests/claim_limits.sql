begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(17);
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
insert into stride_private.team_relays(id,creator,starts,days,rest,meters,runs_only,created_at)
values ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','10000000-0000-4000-8000-000000000002',current_date-3,7,3,1000,false,now()-interval '3 days');
insert into stride_private.team_runners(relay,member,joined_at)
values ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',auth.uid(),now());
set local role authenticated;
insert into stride_test_results select throws_ok($$select public.everyone_challenge('create',null,'steps',5000,current_date+2)$$,'P0001','Invalid day','Cannot schedule steps two days ahead');
insert into stride_test_results select throws_ok($$select public.compare_friend('share','10000000-0000-4000-8000-000000000002','steps',1,current_date+1,10,1)$$,'P0001','Invalid snapshot','No future summaries');
insert into stride_test_results select throws_ok($$select public.team_relay('run','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',null,array_fill(current_date,array[100]),current_date)$$,'P0001','Too many dates','Bound submitted arrays');
select public.team_relay('run','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',null,array[current_date-3,current_date-2,current_date-1,current_date],current_date);
reset role;
insert into stride_test_results select is((select count(*) from stride_private.team_legs where day<=current_date-2),0::bigint,'No legs before joining');
insert into stride_test_results select is((select count(*) from stride_private.challenge_done),0::bigint,'No instant completion by backfill');
set local role authenticated;
select public.relay('leg',current_date);
select public.relay('leg',current_date);
reset role;
insert into stride_test_results select is((select count(*) from stride_private.relay_legs),1::bigint,'Legacy retry counts once');

set local role authenticated;
select public.everyone_challenge('create',null,'steps',5000,current_date);
select public.everyone_challenge('claim',(public.everyone_challenge('list',null,null,null,null)->'items'->0->>'id')::uuid,null,null,null);
insert into stride_test_results select throws_ok($$do $loop$ begin for i in 1..80 loop
 perform public.everyone_challenge('claim',(public.everyone_challenge('list',null,null,null,null)->'items'->0->>'id')::uuid,null,null,null);
end loop; end $loop$ $$,'P0001','Try again later','Challenge claim flood limited');
insert into stride_test_results select throws_ok($$do $loop$ begin for i in 1..80 loop
 perform public.relay('leg',current_date);
end loop; end $loop$ $$,'P0001','Try again later','Legacy replay flood limited');
insert into stride_test_results select throws_ok($$do $loop$ begin for i in 1..80 loop
 perform public.team_relay('run','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',null,array[current_date],current_date);
end loop; end $loop$ $$,'P0001','Try again later','Team replay flood limited');

select public.team_relay('start',null,'{"days":7,"rest":3,"meters":1000,"runs_only":false,"friends":[]}',null,current_date);
select public.team_relay('start',null,'{"days":7,"rest":3,"meters":1000,"runs_only":false,"friends":[]}',null,current_date);
reset role;
insert into stride_test_results select is((select count(*) from stride_private.team_relays where creator=auth.uid()),1::bigint,'Start retry preserves relay');
update stride_private.team_relays set starts=(now() at time zone 'UTC'-interval '12 hours')::date-9 where creator=auth.uid();
select set_config('stride.old',(select id::text from stride_private.team_relays where creator=auth.uid() and cancelled_at is null),true);
set local role authenticated;
insert into stride_test_results select throws_ok($q$select public.team_relay('run',current_setting('stride.old')::uuid,null,array[current_date-5],(now() at time zone 'UTC'-interval '12 hours')::date-1)$q$,'P0001',null,'Cannot extend grace by rolling clock back');
reset role;

-- A late watch upload on the second grace day still earns a single postcard.
update stride_private.team_relays set starts=current_date-8 where id=current_setting('stride.old')::uuid;
update stride_private.team_runners set joined_at=now()-interval '8 days', joined_day=current_date-8
 where relay=current_setting('stride.old')::uuid and member=auth.uid();
set local role authenticated;
insert into stride_test_results select lives_ok($q$
 select public.team_relay('run',current_setting('stride.old')::uuid,null,
   array[current_date-8,current_date-7,current_date-5,current_date-2],current_date)
$q$,'Watch sync accepted on final grace day');
select public.team_relay('run',current_setting('stride.old')::uuid,null,
 array[current_date-8,current_date-7,current_date-5,current_date-2],current_date);
reset role;
insert into stride_test_results select is(
 (select sum(amount) from stride_private.challenge_done where member=auth.uid() and metric='team_relay'),
 50::bigint,'Late upload and replay pay once');

-- Older clients send yesterday when the watch syncs after midnight.
set local role authenticated;
insert into stride_test_results select lives_ok($q$select public.relay('leg',current_date-1)$q$,'Legacy late sync');
reset role;
update stride_private.claim_windows set calls=59,opened=clock_timestamp() where member=auth.uid();
set local role authenticated;
insert into stride_test_results select lives_ok($q$select public.relay('leg',current_date)$q$,'Call 60 succeeds');
insert into stride_test_results select throws_ok($q$select public.relay('leg',current_date)$q$,
 'P0001','Try again later','Call 61 waits');
reset role;
update stride_private.claim_windows set opened=clock_timestamp()-interval '61 seconds' where member=auth.uid();
set local role authenticated;
insert into stride_test_results select lives_ok($q$select public.relay('leg',current_date)$q$,'Next window reopens');
reset role;
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
