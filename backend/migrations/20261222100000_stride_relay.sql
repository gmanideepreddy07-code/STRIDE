-- The Relay: you and your friends carry one baton a week. Needs 20261221090000_stride_everyone_challenges.sql first.
-- Each person has their own relay, made of their own legs and their friends' legs, so no group has to be managed.
create table stride_private.relay_legs (
 member uuid not null references public.profiles(id) on delete cascade,
 day date not null,
 created_at timestamptz not null default clock_timestamp(),
 primary key(member,day)
);
-- The length is fixed when the week starts, so a new friend never moves the baton back.
create table stride_private.relay_weeks (
 member uuid not null references public.profiles(id) on delete cascade,
 week date not null check(extract(isodow from week)=1),
 goal integer not null check(goal between 6 and 15),
 primary key(member,week)
);
alter table stride_private.relay_legs enable row level security;
alter table stride_private.relay_weeks enable row level security;
revoke all on stride_private.relay_legs,stride_private.relay_weeks from public,anon,authenticated;
create policy deny_relay_legs on stride_private.relay_legs for all to public using(false) with check(false);
create policy deny_relay_weeks on stride_private.relay_weeks for all to public using(false) with check(false);

create function stride_private.relay(op text,on_day date) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); circle uuid[]; this_week date;
begin
 if me is null then raise exception 'Sign in required'; end if;
 if op is null or op not in ('list','leg') then raise exception 'Unknown action'; end if;
 -- A day opens with the first time zone and closes a day after the last one, for late watch syncs.
 if on_day is null or now()<on_day::timestamp at time zone 'UTC'-interval '14 hours' or now()>=(on_day+2)::timestamp at time zone 'UTC'+interval '12 hours' then raise exception 'Invalid day'; end if;
 select array_append(coalesce(array_agg(case when user_a_id=me then user_b_id else user_a_id end),'{}'),me) into circle
 from public.friendships where me in (user_a_id,user_b_id);
 this_week:=on_day-(extract(isodow from on_day)::integer-1);
 if cardinality(circle)>1 then
  -- Three legs each for up to five people: everyone can rest most of the week.
  insert into stride_private.relay_weeks(member,week,goal) values(me,this_week,3*least(cardinality(circle),5)) on conflict do nothing;
 end if;
 if op='leg' then
  if cardinality(circle)<2 then raise exception 'Add a friend first'; end if;
  insert into stride_private.relay_legs(member,day) values(me,on_day) on conflict do nothing;
 end if;
 -- Reaching the finish pays 50 XP once a week to anyone who ran a leg, also when a friend ran the last one.
 insert into stride_private.challenge_done(member,metric,day,target)
 select me,'relay',w.week,w.goal from stride_private.relay_weeks w
 where w.member=me and w.week>=this_week-21
  and exists(select 1 from stride_private.relay_legs l where l.member=me and l.day between w.week and w.week+6)
  and (select count(*) from stride_private.relay_legs l where l.member=any(circle) and l.day between w.week and w.week+6)>=w.goal
 on conflict do nothing;
 return jsonb_build_object(
  'goal',(select w.goal from stride_private.relay_weeks w where w.member=me and w.week=this_week),
  'legs',(select coalesce(jsonb_agg(jsonb_build_object('member',l.member,'day',l.day) order by l.created_at),'[]') from stride_private.relay_legs l
   where l.member=any(circle) and l.day between this_week and this_week+6),
  -- Yesterday can belong to last week.
  'mine',(select coalesce(jsonb_agg(l.day order by l.day),'[]') from stride_private.relay_legs l where l.member=me and l.day>=on_day-1),
  'postcards',(select coalesce(jsonb_agg(jsonb_build_object('week',d.day,'runners',(select coalesce(jsonb_agg(distinct l.member),'[]') from stride_private.relay_legs l
    where l.member=any(circle) and l.day between d.day and d.day+6)) order by d.day desc),'[]')
   from (select day from stride_private.challenge_done where member=me and metric='relay' order by day desc limit 52) d));
end $$;
create function public.relay(op text,on_day date) returns jsonb
language sql security invoker set search_path='' as $$ select stride_private.relay(op,on_day) $$;
revoke all on function public.relay(text,date),stride_private.relay(text,date) from public,anon;
grant execute on function public.relay(text,date),stride_private.relay(text,date) to authenticated;
