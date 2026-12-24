begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(9);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');

-- Day 3. The invitation has been waiting since day 1.
insert into stride_private.team_relays(id,creator,starts,days,rest,meters,runs_only,created_at)
values ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','10000000-0000-4000-8000-000000000002',current_date-2,7,2,5000,false,now()-interval '2 days');
insert into stride_private.team_runners(relay,member,joined_at,joined_day)
select r.id,p.id,case when p.id=r.creator then r.created_at end,case when p.id=r.creator then r.starts end
from stride_private.team_relays r cross join public.profiles p
where r.id='aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa' and p.username in ('stride_test_a','stride_test_b');

set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
select set_config('stride.id','aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',true);
select set_config('stride.joined',(public.team_relay('join',current_setting('stride.id')::uuid,null,null,current_date)->0)::text,true);
insert into stride_test_results select is(
 (select t->>'joined_day' from jsonb_array_elements(current_setting('stride.joined')::jsonb->'team') t
  where t->>'member'=auth.uid()::text),current_date::text,'Guest joined on day 3');
insert into stride_test_results select is(
 (select t->>'joined_day' from jsonb_array_elements(current_setting('stride.joined')::jsonb->'team') t
  where t->>'member'<>auth.uid()::text),(current_date-2)::text,'Creator joined on day 1');
insert into stride_test_results select is(current_setting('stride.joined')::jsonb->'schedule',
 jsonb_build_object('starts',current_date-2,'days',7,'rest',2),'Full schedule available to updated clients');

-- A stale client sends all three days. Only day 3 is eligible.
select public.team_relay('run',current_setting('stride.id')::uuid,null,array[current_date-2,current_date-1,current_date],current_date);
reset role;
insert into stride_test_results select is((select array_agg(day) from stride_private.team_legs where relay=current_setting('stride.id')::uuid),
 array[current_date],'Pre-join days never count');

-- Advance the fixture four days. The watch has readings on every day.
update stride_private.team_relays set starts=starts-4,created_at=created_at-interval '4 days' where id=current_setting('stride.id')::uuid;
update stride_private.team_runners set joined_day=joined_day-4,joined_at=joined_at-interval '4 days' where relay=current_setting('stride.id')::uuid;
update stride_private.team_legs set day=day-4 where relay=current_setting('stride.id')::uuid;
set local role authenticated;
do $legacy$
declare
 id uuid:=current_setting('stride.id')::uuid;
 item jsonb:=public.team_relay('list',id,null,null,current_date)->0;
 legs jsonb;
 finished boolean;
 batch date[];
begin
 select t->'legs' into legs from jsonb_array_elements(item->'team') t where t->>'member'=auth.uid()::text;
 -- Reproduce the shipped client's sorted().take(remaining) using only legacy fields.
 select array(select d from (select current_date-i as d from generate_series(0,6) i) dates
   where d >= (item->>'starts')::date and d < (item->>'starts')::date+(item->>'days')::int
    and not (legs ? d::text)
   order by d limit (item->>'days')::int-(item->>'rest')::int-jsonb_array_length(legs)) into batch;
 insert into stride_test_results select is(batch,array[current_date-3,current_date-2,current_date-1,current_date],'Old app sends days 4 through 7');
 perform public.team_relay('run',id,null,batch[1:3],current_date);
 select (t->>'finished')::boolean into finished from jsonb_array_elements(public.team_relay('list',id,null,null,current_date)->0->'team') t where t->>'member'=auth.uid()::text;
 insert into stride_test_results select is(finished,false,'Four runs do not finish the relay');
 perform public.team_relay('run',id,null,batch,current_date);
 perform public.team_relay('run',id,null,batch,current_date);
end $legacy$;
reset role;
insert into stride_test_results select is((select array_agg(day order by day) from stride_private.team_legs where relay=current_setting('stride.id')::uuid),
 array[current_date-4,current_date-3,current_date-2,current_date-1,current_date],'Exactly days 3 through 7 count');
insert into stride_test_results select is((select finished_at is not null from stride_private.team_runners where relay=current_setting('stride.id')::uuid and member=auth.uid()),true,'Finished on day 7');
insert into stride_test_results select is((select sum(amount) from stride_private.challenge_done where member=auth.uid() and metric='team_relay'),50::bigint,'One award after replay');
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
