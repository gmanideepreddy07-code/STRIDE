-- A relay you set up yourself: how long, how many rest days, how far each run is, and who is in it.
-- Needs 20261221090000_stride_everyone_challenges.sql. The weekly relay() stays for phones still on 0.47.0.
create table stride_private.team_relays (
 id uuid primary key default gen_random_uuid(),
 creator uuid not null references public.profiles(id) on delete cascade,
 starts date not null,
 days integer not null check(days between 7 and 30),
 -- At least one rest day in every full week, and always more running than resting.
 rest integer not null check(rest>=days/7 and rest<=days/2),
 meters integer not null check(meters between 1000 and 21000 and meters%1000=0),
 runs_only boolean not null,
 created_at timestamptz not null default clock_timestamp(),
 cancelled_at timestamptz
);
create index team_relays_creator on stride_private.team_relays(creator,created_at);
-- joined_at is null while the invitation waits for an answer.
create table stride_private.team_runners (
 relay uuid not null references stride_private.team_relays(id) on delete cascade,
 member uuid not null references public.profiles(id) on delete cascade,
 joined_at timestamptz,
 finished_at timestamptz,
 primary key(relay,member)
);
create index team_runners_member on stride_private.team_runners(member);
create table stride_private.team_legs (
 relay uuid not null,
 member uuid not null,
 day date not null,
 primary key(relay,member,day),
 foreign key(relay,member) references stride_private.team_runners(relay,member) on delete cascade
);
alter table stride_private.team_relays enable row level security;
alter table stride_private.team_runners enable row level security;
alter table stride_private.team_legs enable row level security;
revoke all on stride_private.team_relays,stride_private.team_runners,stride_private.team_legs from public,anon,authenticated;
create policy deny_team_relays on stride_private.team_relays for all to public using(false) with check(false);
create policy deny_team_runners on stride_private.team_runners for all to public using(false) with check(false);
create policy deny_team_legs on stride_private.team_legs for all to public using(false) with check(false);

-- There is no way to change a relay's settings: it can only be started, joined, left or cancelled.
create function stride_private.team_relay(op text,relay_id uuid,plan jsonb,ran date[],on_day date) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); circle uuid[]; item stride_private.team_relays; mine stride_private.team_runners; pals uuid[]; new_id uuid; have integer;
begin
 if me is null then raise exception 'Sign in required'; end if;
 if op is null or op not in ('list','start','join','leave','cancel','run') then raise exception 'Unknown action'; end if;
 if on_day is null or now()<on_day::timestamp at time zone 'UTC'-interval '14 hours' or now()>=(on_day+2)::timestamp at time zone 'UTC'+interval '12 hours' then raise exception 'Invalid day'; end if;
 select coalesce(array_agg(case when user_a_id=me then user_b_id else user_a_id end),'{}') into circle
 from public.friendships where me in (user_a_id,user_b_id);
 -- One change at a time per person, so two taps never leave two relays running.
 if op<>'list' then perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended(me::text,48)); end if;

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
  insert into stride_private.team_relays(creator,starts,days,rest,meters,runs_only)
  values(me,on_day,(plan->>'days')::integer,(plan->>'rest')::integer,(plan->>'meters')::integer,(plan->>'runs_only')::boolean) returning id into new_id;
  insert into stride_private.team_runners(relay,member,joined_at) select new_id,me,now() union all select new_id,p,null from unnest(pals) p;
 elsif op<>'list' then
  select r.* into item from stride_private.team_relays r where r.id=relay_id and r.cancelled_at is null for update;
  select t.* into mine from stride_private.team_runners t where t.relay=relay_id and t.member=me;
  if item.id is null or mine.member is null then raise exception 'This relay is no longer running'; end if;
  if op='join' then
   -- Joining late still has to leave enough days for every run.
   if on_day>item.starts+item.rest then raise exception 'It is too late to join this relay'; end if;
   if exists(select 1 from stride_private.team_runners t join stride_private.team_relays r on r.id=t.relay
     where t.member=me and t.joined_at is not null and t.finished_at is null and r.id<>item.id and r.cancelled_at is null and r.starts+r.days>on_day) then raise exception 'Leave your current relay first'; end if;
   update stride_private.team_runners t set joined_at=coalesce(t.joined_at,now()) where t.relay=item.id and t.member=me;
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
   select item.id,me,d from (select distinct d from unnest(ran) d where d between item.starts and least(item.starts+item.days-1,on_day)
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
create function public.team_relay(op text,relay_id uuid,plan jsonb,ran date[],on_day date) returns jsonb
language sql security invoker set search_path='' as $$ select stride_private.team_relay(op,relay_id,plan,ran,on_day) $$;
revoke all on function public.team_relay(text,uuid,jsonb,date[],date),stride_private.team_relay(text,uuid,jsonb,date[],date) from public,anon;
grant execute on function public.team_relay(text,uuid,jsonb,date[],date),stride_private.team_relay(text,uuid,jsonb,date[],date) to authenticated;
