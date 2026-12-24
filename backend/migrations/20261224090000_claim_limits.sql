-- A single row per member serializes concurrent mutations, including retries.
create table stride_private.claim_windows(
 member uuid primary key references public.profiles(id) on delete cascade,
 opened timestamptz not null,
 calls integer not null
);
alter table stride_private.claim_windows enable row level security;
revoke all on stride_private.claim_windows from public,anon,authenticated;
create function stride_private.limit_claims(member_id uuid) returns void
language plpgsql set search_path='' as $$
begin
 insert into stride_private.claim_windows as w values(member_id,clock_timestamp(),1)
 on conflict(member) do update set
  calls=case when w.opened <= excluded.opened-interval '1 minute' then 1 else w.calls+1 end,
  opened=case when w.opened <= excluded.opened-interval '1 minute' then excluded.opened else w.opened end
 where w.calls<60 or w.opened <= excluded.opened-interval '1 minute';
 if not found then raise exception 'Try again later'; end if;
end $$;
revoke all on function stride_private.limit_claims(uuid) from public,anon,authenticated;

-- Existing members have no recorded local date. Allow the earliest possible join date.
alter table stride_private.team_runners add column joined_day date;
update stride_private.team_runners set joined_day=(joined_at at time zone 'UTC'-interval '12 hours')::date
 where joined_at is not null;
alter table stride_private.team_relays add column initial_plan bytea;


create or replace function stride_private.everyone_challenge(op text,challenge_id uuid,metric_key text,goal integer,on_day date) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); circle uuid[]; item stride_private.challenges; saved integer;
begin
 if me is null then raise exception 'Sign in required'; end if;
 if op in ('claim','create') then perform stride_private.limit_claims(me); end if;
 select array_append(coalesce(array_agg(case when user_a_id=me then user_b_id else user_a_id end),'{}'),me) into circle
 from public.friendships where me in (user_a_id,user_b_id);
 if op='create' then
  -- Phones can be a day either side of the server, and sleep is for the next morning.
  if on_day is null or on_day not between (now() at time zone 'UTC'-interval '12 hours')::date and (now() at time zone 'UTC'+interval '14 hours')::date + (case when metric_key='sleep' then 1 else 0 end) then raise exception 'Invalid day'; end if;
  if cardinality(circle)<2 then raise exception 'Add a friend first'; end if;
  insert into stride_private.challenges(creator,metric,target,day) values(me,metric_key,goal,on_day) on conflict(creator,metric,day) do nothing;
  select target into saved from stride_private.challenges where creator=me and metric=metric_key and day=on_day;
  if saved is distinct from goal then raise exception 'Already sent'; end if;
 elsif op='claim' then
  select * into item from stride_private.challenges where id=challenge_id and creator=any(circle);
  if not found then raise exception 'Unavailable'; end if;
  -- Opens with the first time zone and closes a day after the last one, for late watch syncs.
  if now()<item.day::timestamp at time zone 'UTC'-interval '14 hours' or now()>=(item.day+2)::timestamp at time zone 'UTC'+interval '12 hours' then raise exception 'Closed'; end if;
  insert into stride_private.challenge_done(member,metric,day,target) values(me,item.metric,item.day,item.target)
  on conflict(member,metric,day) do update set target=greatest(stride_private.challenge_done.target,excluded.target)
  where stride_private.challenge_done.target<excluded.target;
 elsif op is distinct from 'list' then raise exception 'Unknown action'; end if;
 return jsonb_build_object(
  'items',(select coalesce(jsonb_agg(jsonb_build_object('id',c.id,'creator',c.creator,'metric',c.metric,'target',c.target,'day',c.day,
    'finished',(select coalesce(jsonb_agg(d.member order by d.awarded_at),'[]') from stride_private.challenge_done d
     where d.metric=c.metric and d.day=c.day and d.target>=c.target and d.member=any(circle))) order by c.day desc,c.created_at desc),'[]')
   from (select * from stride_private.challenges where creator=any(circle) and day>=current_date-7 order by day desc,created_at desc limit 60) c),
  'board',(select coalesce(jsonb_agg(jsonb_build_object('member',b.id,'xp',b.xp) order by b.xp desc,b.id),'[]')
   from (select u.id,coalesce(sum(d.amount),0) as xp from unnest(circle) u(id) left join stride_private.challenge_done d on d.member=u.id group by u.id) b));
end $$;

create or replace function stride_private.relay(op text,on_day date) returns jsonb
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
  perform stride_private.limit_claims(me);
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

create or replace function stride_private.team_relay(op text,relay_id uuid,plan jsonb,ran date[],on_day date) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); circle uuid[]; item stride_private.team_relays; mine stride_private.team_runners; pals uuid[]; new_id uuid; have integer;
begin
 if me is null then raise exception 'Sign in required'; end if;
 if op is null or op not in ('list','start','join','leave','cancel','run') then raise exception 'Unknown action'; end if;
 if on_day is null or now()<on_day::timestamp at time zone 'UTC'-interval '14 hours' or now()>=(on_day+2)::timestamp at time zone 'UTC'+interval '12 hours' then raise exception 'Invalid day'; end if;
 if op<>'list' then
  perform stride_private.limit_claims(me);
  if on_day<(now() at time zone 'UTC'-interval '12 hours')::date then raise exception 'Invalid day'; end if;
 end if;
 if cardinality(ran)>31 then raise exception 'Too many dates'; end if;
 select coalesce(array_agg(case when user_a_id=me then user_b_id else user_a_id end),'{}') into circle
 from public.friendships where me in (user_a_id,user_b_id);
 -- One change at a time per person, so two taps never leave two relays running.
 if op<>'list' then perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended(me::text,48)); end if;

 -- Old clients have no request ID. Collapse identical retries while the relay is active.
 if op='start' and exists(select 1 from stride_private.team_relays r
    where r.creator=me and r.starts=on_day and r.initial_plan=sha256(convert_to(plan::text,'UTF8')) and r.cancelled_at is null
      and r.created_at>now()-interval '2 minutes') then
  op:='list';
 end if;
 if op='start' then
  if plan is null then raise exception 'Settings required'; end if;
  select coalesce(array_agg(distinct f::uuid),'{}') into pals from pg_catalog.jsonb_array_elements_text(plan->'friends') f;
  if not pals<@circle or cardinality(pals)>9 then raise exception 'Choose up to nine friends'; end if;
  if (select count(*) from stride_private.team_relays r where r.creator=me and r.created_at>now()-interval '1 day')>=5 then raise exception 'Too many new relays today'; end if;
  -- One I already finished keeps going for the friends still running it.
  update stride_private.team_relays r set cancelled_at=now() where r.creator=me and r.cancelled_at is null and r.starts+r.days>on_day
   and not exists(select 1 from stride_private.team_runners t where t.relay=r.id and t.member=me and t.finished_at is not null);
  delete from stride_private.team_runners t using stride_private.team_relays r
   where t.relay=r.id and t.member=me and r.creator<>me and t.joined_at is not null and t.finished_at is null and r.cancelled_at is null and r.starts+r.days>on_day;
  insert into stride_private.team_relays(creator,starts,days,rest,meters,runs_only,initial_plan)
  values(me,on_day,(plan->>'days')::integer,(plan->>'rest')::integer,(plan->>'meters')::integer,(plan->>'runs_only')::boolean,sha256(convert_to(plan::text,'UTF8'))) returning id into new_id;
  insert into stride_private.team_runners(relay,member,joined_at,joined_day) select new_id,me,now(),on_day union all select new_id,p,null,null from unnest(pals) p;
 elsif op<>'list' then
  select r.* into item from stride_private.team_relays r where r.id=relay_id and r.cancelled_at is null for update;
  select t.* into mine from stride_private.team_runners t where t.relay=relay_id and t.member=me;
  if item.id is null or mine.member is null then raise exception 'This relay is no longer running'; end if;
  if op='join' then
   -- Joining late still has to leave enough days for every run.
   if on_day>item.starts+item.rest then raise exception 'It is too late to join this relay'; end if;
   if exists(select 1 from stride_private.team_runners t join stride_private.team_relays r on r.id=t.relay
     where t.member=me and t.joined_at is not null and t.finished_at is null and r.id<>item.id and r.cancelled_at is null and r.starts+r.days>on_day) then raise exception 'Leave your current relay first'; end if;
   update stride_private.team_runners t set joined_at=coalesce(t.joined_at,now()),joined_day=coalesce(t.joined_day,on_day) where t.relay=item.id and t.member=me;
  elsif op='leave' then
   if item.creator=me then raise exception 'Cancel your own relay instead'; end if;
   delete from stride_private.team_runners t where t.relay=item.id and t.member=me;
  elsif op='cancel' then
   if item.creator<>me then raise exception 'Only the person who started it can cancel'; end if;
   update stride_private.team_relays r set cancelled_at=now() where r.id=item.id;
  elsif op='run' then
   if mine.joined_at is null then raise exception 'Join first'; end if;
   -- Two days of grace after the end, for late watch syncs.
   if on_day>item.starts+item.days+1 then raise exception 'This relay is no longer running'; end if;
   select count(*) into have from stride_private.team_legs l where l.relay=item.id and l.member=me;
   -- Never more than the relay asks for, so running on rest days earns nothing.
   insert into stride_private.team_legs(relay,member,day)
   select item.id,me,d from (select distinct d from unnest(ran) d where d between greatest(item.starts,coalesce(mine.joined_day,(mine.joined_at at time zone 'UTC'-interval '12 hours')::date)) and least(item.starts+item.days-1,on_day)
     and not exists(select 1 from stride_private.team_legs l where l.relay=item.id and l.member=me and l.day=d) order by d limit greatest(item.days-item.rest-have,0)) x;
   if mine.finished_at is null and (select count(*) from stride_private.team_legs l where l.relay=item.id and l.member=me)>=item.days-item.rest then
    update stride_private.team_runners t set finished_at=now() where t.relay=item.id and t.member=me;
    insert into stride_private.challenge_done(member,metric,day,target) values(me,'team_relay',item.starts,item.meters) on conflict do nothing;
   end if;
  end if;
 end if;

 -- Teammates see run days only, never a distance. A block hides both people from each other.
 return (select coalesce(jsonb_agg(jsonb_build_object('id',r.id,'creator',r.creator,'starts',r.starts,'days',r.days,'rest',r.rest,'meters',r.meters,'runs_only',r.runs_only,'cancelled',r.cancelled_at is not null,
   'team',(select jsonb_agg(jsonb_build_object('member',t.member,'joined',t.joined_at is not null,'finished',t.finished_at is not null,
      'legs',(select coalesce(jsonb_agg(l.day order by l.day),'[]') from stride_private.team_legs l where l.relay=t.relay and l.member=t.member)) order by t.joined_at nulls last,t.member)
     from stride_private.team_runners t where t.relay=r.id
      and not exists(select 1 from public.blocked_users b where (b.blocker_id=me and b.blocked_id=t.member) or (b.blocker_id=t.member and b.blocked_id=me)))) order by r.created_at desc),'[]')
  from (select r.* from stride_private.team_relays r join stride_private.team_runners t on t.relay=r.id and t.member=me
   where (r.cancelled_at is null or t.finished_at is not null)
    -- Running or just ended, a finished one for its postcard, or an invitation from someone who is still a friend.
    and case when t.joined_at is null then on_day<=r.starts+r.rest and r.creator=any(circle) else t.finished_at is not null or on_day<=r.starts+r.days+6 end
   order by r.created_at desc limit 30) r);
end $$;

create or replace function stride_private.compare_friend(op text,peer uuid,metric_key text,days_count integer,last_day date,val integer,n integer) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); f uuid; result jsonb;
begin
 select id into f from public.friendships where user_a_id=least(me,peer) and user_b_id=greatest(me,peer) for key share;
 if me is null or f is null then raise exception 'Friends only'; end if;
 if op='share' then
   if last_day not between current_date-2 and current_date or (metric_key='xp' and (val%50<>0 or val>50*days_count)) then raise exception 'Invalid snapshot'; end if;
   insert into stride_private.comparison values(f,me,metric_key,days_count,last_day,val,n)
   on conflict(link,sender,metric,span) do update set amount=excluded.amount,samples=excluded.samples,through_date=excluded.through_date;
 elsif op='remove' then
   delete from stride_private.comparison where link=f and sender=me;
 elsif op is distinct from 'list' then raise exception 'Invalid action'; end if;
 select coalesce(jsonb_agg(jsonb_build_object('self',sender=me,'metric',metric,'days',span,'date',through_date,'value',amount,'samples',samples)),'[]')
 into result from stride_private.comparison where link=f;
 return result;
end $$;
