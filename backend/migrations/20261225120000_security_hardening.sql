-- Security hardening:
-- 1. Hide relay legs and join dates from unjoined invitees and non-friends; prune unfriended guests from unfinished relays.
-- 2. Rate-limit compare_friend('share') with a dedicated per-member window.
-- 3. Exclude blocked authors from legacy circle('read') history.

create table if not exists stride_private.share_windows(
 member uuid primary key references public.profiles(id) on delete cascade,
 opened timestamptz not null,
 calls integer not null
);
alter table stride_private.share_windows enable row level security;
revoke all on stride_private.share_windows from public,anon,authenticated;
create policy deny_share_windows on stride_private.share_windows for all to public using(false) with check(false);

create or replace function stride_private.limit_shares(member_id uuid) returns void
language plpgsql set search_path='' as $$
begin
 insert into stride_private.share_windows as w values(member_id,clock_timestamp(),1)
 on conflict(member) do update set
  calls=case when w.opened <= excluded.opened-interval '1 minute' then 1 else w.calls+1 end,
  opened=case when w.opened <= excluded.opened-interval '1 minute' then excluded.opened else w.opened end
 where w.calls<300 or w.opened <= excluded.opened-interval '1 minute';
 if not found then raise exception 'Try again later'; end if;
end $$;
revoke all on function stride_private.limit_shares(uuid) from public,anon,authenticated;

create or replace function stride_private.leave_unfriended_relays() returns trigger
language plpgsql security definer set search_path='' as $$
begin
 delete from stride_private.team_runners t
 using stride_private.team_relays r
 where t.relay=r.id
  and t.finished_at is null
  and t.member<>r.creator
  and ((r.creator=old.user_a_id and t.member=old.user_b_id)
    or (r.creator=old.user_b_id and t.member=old.user_a_id));
 return old;
end $$;
revoke all on function stride_private.leave_unfriended_relays() from public,anon,authenticated;
drop trigger if exists leave_unfriended_relays on public.friendships;
create trigger leave_unfriended_relays before delete on public.friendships
 for each row execute function stride_private.leave_unfriended_relays();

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

 -- Only current, non-blocked friends (and self) appear in team. Unjoined invitees never see teammates' activity dates.
 return (select coalesce(jsonb_agg(jsonb_build_object('id',r.id,'creator',r.creator,'route',r.route,
   'schedule',jsonb_build_object('starts',r.starts,'days',r.days,'rest',r.rest),
   'starts',r.starts+r.elapsed,'days',r.days-r.elapsed,'rest',r.rest-r.elapsed,
   'meters',r.meters,'runs_only',r.runs_only,'cancelled',r.cancelled_at is not null,
   'team',(select jsonb_agg(jsonb_build_object('member',t.member,'joined',t.joined_at is not null,
      'joined_day',case when r.my_joined_at is not null or t.member=me then t.joined_day else null end,
      'finished',case when r.my_joined_at is not null or t.member=me then t.finished_at is not null else false end,
      'legs',case when r.my_joined_at is not null or t.member=me then
        (select coalesce(jsonb_agg(l.day order by l.day),'[]') from stride_private.team_legs l where l.relay=t.relay and l.member=t.member)
       else '[]'::jsonb end) order by t.joined_at nulls last,t.member)
     from stride_private.team_runners t where t.relay=r.id
      and (t.member=me or t.member=any(circle))
      and not exists(select 1 from public.blocked_users b where (b.blocker_id=me and b.blocked_id=t.member) or (b.blocker_id=t.member and b.blocked_id=me)))) order by r.created_at desc),'[]')
  from (select r.*,t.joined_at as my_joined_at,greatest(0,t.joined_day-r.starts) as elapsed
        from stride_private.team_relays r join stride_private.team_runners t on t.relay=r.id and t.member=me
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
   perform stride_private.limit_shares(me);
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

create or replace function stride_private.circle(op text,rid uuid,body_text text,people uuid[],mid uuid) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); ids uuid[]; owner_user uuid; active boolean; result jsonb; pair record;
begin
 if me is null then raise exception 'Sign in required'; end if;
 if op='list' then
 select coalesce(jsonb_agg(jsonb_build_object('id',r.id,'name',r.name,'joined',m.joined,'owner',r.owner_id,'members',(select jsonb_agg(p.username order by p.username) from stride_private.members z join public.profiles p on p.id=z.person where z.room=r.id)) order by r.created_at desc),'[]') into result from stride_private.rooms r join stride_private.members m on m.room=r.id where m.person=me;
 return result;
 end if;
 if op='create' then
 perform pg_advisory_xact_lock(hashtextextended('room/'||me::text,0));
 if (select count(*) from stride_private.rooms where owner_id=me)>=5 then raise exception 'Room limit'; end if;
 if cardinality(people) not between 1 and 7 or people is null or me=any(people) or array_position(people,null) is not null then raise exception 'Choose friends'; end if;
 ids:=array_append(people,me);
 if (select count(distinct u) from unnest(ids) u)<>cardinality(ids) then raise exception 'Duplicate'; end if;
 for pair in select a,b from unnest(ids) a cross join unnest(ids) b where a<b order by a,b loop
 perform 1 from public.friendships where user_a_id=pair.a and user_b_id=pair.b for key share;
 if not found then raise exception 'Mutual friends required'; end if;
 end loop;
 insert into stride_private.rooms(owner_id,name) values(me,btrim(body_text)) returning id into rid;
 insert into stride_private.members select rid,u,u=me from unnest(ids) u;
 return to_jsonb(rid);
 end if;
 select r.owner_id,m.joined into owner_user,active from stride_private.rooms r join stride_private.members m on r.id=m.room where r.id=rid and m.person=me for update of m;
 if not found then raise exception 'Unavailable'; end if;
 if op='join' then update stride_private.members set joined=true where room=rid and person=me;
 elsif op='leave' then
 if owner_user=me then delete from stride_private.rooms where id=rid;
 else delete from stride_private.members where room=rid and person=me; end if;
 elsif not active then raise exception 'Join first';
 elsif op='read' then
 select coalesce(jsonb_agg(q order by q.sent,q.id),'[]') into result from (
  select c.id,c.author,p.username,c.body,c.sent from stride_private.chat c join public.profiles p on p.id=c.author
  where c.room=rid
   and not exists(select 1 from public.blocked_users b where (b.blocker_id=me and b.blocked_id=c.author) or (b.blocker_id=c.author and b.blocked_id=me))
  order by c.sent desc,c.id desc limit 50
 ) q;
 return result;
 elsif op='send' then
 perform pg_advisory_xact_lock(hashtextextended('chat/'||me::text,0));
 if (select count(*) from stride_private.chat where author=me and sent>now()-interval '1 minute')>=20 then raise exception 'Slow down'; end if;
 insert into stride_private.chat(id,room,author,body) values(mid,rid,me,btrim(body_text)) on conflict(id) do nothing;
 elsif op='delete' then delete from stride_private.chat where id=mid and room=rid and author=me;
 elsif op='report' then insert into stride_private.reports select me,id,now() from stride_private.chat where room=rid and id=mid and author<>me on conflict do nothing;
 else raise exception 'Unknown action'; end if;
 return 'true'::jsonb;
end $$;
