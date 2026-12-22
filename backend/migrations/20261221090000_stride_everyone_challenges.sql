-- One person picks a preset and every friend gets it. Finishing earns 50 XP once per stat and day.
create table stride_private.challenges (
 id uuid primary key default gen_random_uuid(),
 creator uuid not null references public.profiles(id) on delete cascade,
 metric text not null,
 target integer not null,
 day date not null,
 created_at timestamptz not null default now(),
 unique(creator,metric,day),
 check((metric='steps' and target in (5000,8000,10000)) or (metric='distance' and target in (2000,3000,5000)) or (metric='sleep' and target in (420,450,480)))
);
-- The key caps XP: the same stat on the same day pays once, however many friends sent it.
create table stride_private.challenge_done (
 member uuid not null references public.profiles(id) on delete cascade,
 metric text not null,
 day date not null,
 target integer not null,
 amount integer not null default 50 check(amount=50),
 awarded_at timestamptz not null default now(),
 primary key(member,metric,day)
);
alter table stride_private.challenges enable row level security;
alter table stride_private.challenge_done enable row level security;
revoke all on stride_private.challenges,stride_private.challenge_done from public,anon,authenticated;
create policy deny_challenges on stride_private.challenges for all to public using(false) with check(false);
create policy deny_challenge_done on stride_private.challenge_done for all to public using(false) with check(false);

create function stride_private.everyone_challenge(op text,challenge_id uuid,metric_key text,goal integer,on_day date) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); circle uuid[]; item stride_private.challenges; saved integer;
begin
 if me is null then raise exception 'Sign in required'; end if;
 select array_append(coalesce(array_agg(case when user_a_id=me then user_b_id else user_a_id end),'{}'),me) into circle
 from public.friendships where me in (user_a_id,user_b_id);
 if op='create' then
  -- Phones can be a day either side of the server, and sleep is for the next morning.
  if on_day is null or on_day not between current_date-1 and current_date+2 then raise exception 'Invalid day'; end if;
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
  on conflict(member,metric,day) do update set target=greatest(stride_private.challenge_done.target,excluded.target);
 elsif op is distinct from 'list' then raise exception 'Unknown action'; end if;
 return jsonb_build_object(
  'items',(select coalesce(jsonb_agg(jsonb_build_object('id',c.id,'creator',c.creator,'metric',c.metric,'target',c.target,'day',c.day,
    'finished',(select coalesce(jsonb_agg(d.member order by d.awarded_at),'[]') from stride_private.challenge_done d
     where d.metric=c.metric and d.day=c.day and d.target>=c.target and d.member=any(circle))) order by c.day desc,c.created_at desc),'[]')
   from (select * from stride_private.challenges where creator=any(circle) and day>=current_date-7 order by day desc,created_at desc limit 60) c),
  'board',(select coalesce(jsonb_agg(jsonb_build_object('member',b.id,'xp',b.xp) order by b.xp desc,b.id),'[]')
   from (select u.id,coalesce(sum(d.amount),0) as xp from unnest(circle) u(id) left join stride_private.challenge_done d on d.member=u.id group by u.id) b));
end $$;
create function public.everyone_challenge(op text,challenge_id uuid,metric_key text,goal integer,on_day date) returns jsonb
language sql security invoker set search_path='' as $$ select stride_private.everyone_challenge(op,challenge_id,metric_key,goal,on_day) $$;
revoke all on function public.everyone_challenge(text,uuid,text,integer,date),stride_private.everyone_challenge(text,uuid,text,integer,date) from public,anon;
grant execute on function public.everyone_challenge(text,uuid,text,integer,date),stride_private.everyone_challenge(text,uuid,text,integer,date) to authenticated;
