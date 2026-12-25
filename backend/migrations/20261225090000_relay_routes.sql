-- Keep the five-argument RPC and legacy schedule. The creator chooses once.
alter table stride_private.team_relays add column route text not null default 'goa'
    check (route in ('goa','pune','ooty'));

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
  insert into stride_private.team_relays(creator,starts,days,rest,meters,runs_only,route,initial_plan)
  values(me,on_day,(plan->>'days')::integer,(plan->>'rest')::integer,(plan->>'meters')::integer,(plan->>'runs_only')::boolean,coalesce(plan->>'route','goa'),sha256(convert_to(plan::text,'UTF8'))) returning id into new_id;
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
 return (select coalesce(jsonb_agg(jsonb_build_object('id',r.id,'creator',r.creator,'route',r.route,
   'schedule',jsonb_build_object('starts',r.starts,'days',r.days,'rest',r.rest),
   'starts',r.starts+r.elapsed,'days',r.days-r.elapsed,'rest',r.rest-r.elapsed,
   'meters',r.meters,'runs_only',r.runs_only,'cancelled',r.cancelled_at is not null,
   'team',(select jsonb_agg(jsonb_build_object('member',t.member,'joined',t.joined_at is not null,'joined_day',t.joined_day,'finished',t.finished_at is not null,
      'legs',(select coalesce(jsonb_agg(l.day order by l.day),'[]') from stride_private.team_legs l where l.relay=t.relay and l.member=t.member)) order by t.joined_at nulls last,t.member)
     from stride_private.team_runners t where t.relay=r.id
      and not exists(select 1 from public.blocked_users b where (b.blocker_id=me and b.blocked_id=t.member) or (b.blocker_id=t.member and b.blocked_id=me)))) order by r.created_at desc),'[]')
  from (select r.*,greatest(0,t.joined_day-r.starts) as elapsed
        from stride_private.team_relays r join stride_private.team_runners t on t.relay=r.id and t.member=me
   where (r.cancelled_at is null or t.finished_at is not null)
    -- Running or just ended, a finished one for its postcard, or an invitation from someone who is still a friend.
    and case when t.joined_at is null then on_day<=r.starts+r.rest and r.creator=any(circle) else t.finished_at is not null or on_day<=r.starts+r.days+6 end
   order by r.created_at desc limit 30) r);
end $$;
