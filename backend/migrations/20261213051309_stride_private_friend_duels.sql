create table public.friend_duels (
 id uuid primary key default gen_random_uuid(),
 friendship_id uuid not null references public.friendships(id) on delete cascade,
 host_id uuid not null references public.profiles(id) on delete cascade,
 guest_id uuid not null references public.profiles(id) on delete cascade,
 category text not null check(category in ('Activity','Sleep','Recovery')),
 status text not null default 'pending' check(status in ('pending','accepted','declined','cancelled')),
 created_at timestamptz not null default now(),
 accepted_at timestamptz,
 check(host_id<>guest_id)
);
create index duel_host on public.friend_duels(host_id,created_at);
create index duel_guest on public.friend_duels(guest_id,created_at);
create index duel_friendship on public.friend_duels(friendship_id,created_at);
alter table public.friend_duels enable row level security;
revoke all on public.friend_duels from public,anon,authenticated;
grant select on public.friend_duels to authenticated;
create policy participants on public.friend_duels for select to authenticated
 using ((select auth.uid()) in (host_id,guest_id));

create function stride_private.duel_action(action_name text, target uuid, pillar text)
returns uuid language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); fid uuid; item public.friend_duels; result uuid;
begin
 if me is null or target is null then raise exception 'Unavailable'; end if;
 if action_name='invite' then
  perform stride_private.lock_pair(me,target);
  select id into fid from public.friendships where user_a_id=least(me,target) and user_b_id=greatest(me,target) for update;
  if fid is null then raise exception 'Friends only'; end if;
  select * into item from public.friend_duels where friendship_id=fid and
   ((status='pending' and created_at>now()-interval '7 days') or (status='accepted' and accepted_at>now()-interval '7 days')) limit 1;
  if found then
   if item.status='pending' and item.host_id=me and item.category=pillar then return item.id; end if;
   raise exception 'Duel already open';
  end if;
  if exists(select 1 from public.friend_duels where friendship_id=fid and host_id=me and created_at>now()-interval '24 hours') then raise exception 'Try tomorrow'; end if;
  insert into public.friend_duels(friendship_id,host_id,guest_id,category) values(fid,me,target,pillar) returning id into result;
  return result;
 end if;
 select * into item from public.friend_duels where id=target and me in(host_id,guest_id);
 if not found then raise exception 'Unavailable'; end if;
 perform stride_private.lock_pair(item.host_id,item.guest_id);
 select * into item from public.friend_duels where id=target for update;
 if not found then raise exception 'Unavailable'; end if;
 if action_name in ('accepted','declined') and me=item.guest_id and item.status='pending' and item.created_at>now()-interval '7 days' then
  update public.friend_duels set status=action_name, accepted_at=case when action_name='accepted' then now() end where id=target;
 elsif action_name='cancelled' and ((me=item.host_id and item.status='pending' and item.created_at>now()-interval '7 days') or (item.status='accepted' and item.accepted_at>now()-interval '7 days')) then
  update public.friend_duels set status='cancelled' where id=target;
 else raise exception 'Unavailable'; end if;
 return target;
end $$;
create function public.duel_action(action_name text,target uuid,pillar text) returns uuid
language sql security invoker set search_path='' as $$ select stride_private.duel_action(action_name,target,pillar) $$;
revoke all on function public.duel_action(text,uuid,text),stride_private.duel_action(text,uuid,text) from public,anon;
grant execute on function public.duel_action(text,uuid,text),stride_private.duel_action(text,uuid,text) to authenticated;
