-- No health data, credentials, rewards or demo people belong in these tables.
create schema if not exists stride_private;
revoke all on schema stride_private from public, anon;
grant usage on schema stride_private to authenticated;

create table public.profiles (
 id uuid primary key references auth.users(id) on delete cascade,
 username text not null unique check (username ~ '^[a-z0-9_]{3,24}$'),
 display_name text not null check (length(btrim(display_name)) between 1 and 60),
 bio text not null default '' check (length(bio)<=500),
 discoverable boolean not null default false,
 created_at timestamptz not null default now()
);
create table public.friend_requests (
 id uuid primary key default gen_random_uuid(),
 sender_id uuid not null references public.profiles(id) on delete cascade,
 receiver_id uuid not null references public.profiles(id) on delete cascade,
 status text not null default 'pending' check(status in ('pending','accepted','declined','cancelled')),
 created_at timestamptz not null default now(), resolved_at timestamptz,
 check(sender_id<>receiver_id)
);
create unique index friend_request_pending_pair on public.friend_requests
 (least(sender_id,receiver_id),greatest(sender_id,receiver_id)) where status='pending';
create index friend_requests_sender on public.friend_requests(sender_id,created_at);
create index friend_requests_receiver on public.friend_requests(receiver_id);
create table public.friendships (
 id uuid primary key default gen_random_uuid(),
 user_a_id uuid not null references public.profiles(id) on delete cascade,
 user_b_id uuid not null references public.profiles(id) on delete cascade,
 created_at timestamptz not null default now(),
 unique(user_a_id,user_b_id), check(user_a_id<user_b_id)
);
create index friendships_user_b on public.friendships(user_b_id);
create table public.blocked_users (
 blocker_id uuid not null references public.profiles(id) on delete cascade,
 blocked_id uuid not null references public.profiles(id) on delete cascade,
 created_at timestamptz not null default now(),
 primary key(blocker_id,blocked_id), check(blocker_id<>blocked_id)
);
create index blocked_users_target on public.blocked_users(blocked_id);

alter table public.profiles enable row level security;
alter table public.friend_requests enable row level security;
alter table public.friendships enable row level security;
alter table public.blocked_users enable row level security;
revoke all on public.profiles,public.friend_requests,public.friendships,public.blocked_users from anon,authenticated;
grant select on public.profiles,public.friend_requests,public.friendships,public.blocked_users to authenticated;
grant insert(id,username,display_name,bio,discoverable),update(username,display_name,bio,discoverable) on public.profiles to authenticated;
create policy own_or_friend_profile on public.profiles for select to authenticated using (
 id=(select auth.uid()) or exists(select 1 from public.friendships f where
 (f.user_a_id=(select auth.uid()) and f.user_b_id=profiles.id) or (f.user_b_id=(select auth.uid()) and f.user_a_id=profiles.id))
);
create policy own_profile_insert on public.profiles for insert to authenticated with check(id=(select auth.uid()));
create policy own_profile_update on public.profiles for update to authenticated using(id=(select auth.uid())) with check(id=(select auth.uid()));
create policy own_requests on public.friend_requests for select to authenticated using(sender_id=(select auth.uid()) or receiver_id=(select auth.uid()));
create policy own_friendships on public.friendships for select to authenticated using(user_a_id=(select auth.uid()) or user_b_id=(select auth.uid()));
create policy own_blocks on public.blocked_users for select to authenticated using(blocker_id=(select auth.uid()));

create function stride_private.lock_pair(a uuid,b uuid) returns void language sql set search_path='' as $$
 select pg_advisory_xact_lock(hashtextextended(least(a,b)::text||greatest(a,b)::text,0));
$$;
revoke all on function stride_private.lock_pair(uuid,uuid) from public,anon,authenticated;

create function stride_private.send_friend_request(target_username text) returns uuid
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); target uuid; result uuid;
begin
 if me is null then raise exception 'Sign in required'; end if;
 -- Serialize all sends from one user so the rate cap cannot race.
 perform pg_advisory_xact_lock(hashtextextended('stride/send/'||me::text,0));
 select id into target from public.profiles where username=lower(btrim(target_username)) and discoverable;
 if target is null or target=me or not exists(select 1 from public.profiles where id=me) then raise exception 'Request unavailable'; end if;
 perform stride_private.lock_pair(me,target);
 if exists(select 1 from public.blocked_users where (blocker_id=me and blocked_id=target) or (blocker_id=target and blocked_id=me)) then raise exception 'Request unavailable'; end if;
 if exists(select 1 from public.friendships where user_a_id=least(me,target) and user_b_id=greatest(me,target)) then raise exception 'Already friends'; end if;
 select id into result from public.friend_requests where sender_id=me and receiver_id=target and status='pending';
 if result is not null then return result; end if;
 if exists(select 1 from public.friend_requests where sender_id=target and receiver_id=me and status='pending') then raise exception 'An incoming request is already waiting'; end if;
 if (select count(*) from public.friend_requests where sender_id=me and created_at>now()-interval '1 day')>=20 then raise exception 'Daily request limit reached'; end if;
 insert into public.friend_requests(sender_id,receiver_id) values(me,target) returning id into result;
 return result;
end $$;

create function stride_private.resolve_friend_request(request_id uuid,decision text) returns void
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); item public.friend_requests;
begin
 if me is null then raise exception 'Sign in required'; end if;
 select * into item from public.friend_requests where id=request_id;
 if not found or me not in(item.sender_id,item.receiver_id) then raise exception 'Request unavailable'; end if;
 perform stride_private.lock_pair(item.sender_id,item.receiver_id);
 select * into item from public.friend_requests where id=request_id for update;
 if not ((decision in ('accepted','declined') and me=item.receiver_id) or (decision='cancelled' and me=item.sender_id)) then raise exception 'Not permitted'; end if;
 if item.status=decision then return; end if;
 if item.status<>'pending' then raise exception 'Request already resolved'; end if;
 if decision='accepted' then
  if exists(select 1 from public.blocked_users where (blocker_id=item.sender_id and blocked_id=item.receiver_id) or (blocker_id=item.receiver_id and blocked_id=item.sender_id)) then raise exception 'Request unavailable'; end if;
  insert into public.friendships(user_a_id,user_b_id) values(least(item.sender_id,item.receiver_id),greatest(item.sender_id,item.receiver_id)) on conflict(user_a_id,user_b_id) do nothing;
 end if;
 update public.friend_requests set status=decision,resolved_at=now() where id=request_id;
end $$;

create function stride_private.set_friend_block(target_id uuid,blocked boolean) returns void
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid();
begin
 if me is null or target_id is null or target_id=me then raise exception 'Not permitted'; end if;
 perform stride_private.lock_pair(me,target_id);
 if blocked then
  insert into public.blocked_users(blocker_id,blocked_id) values(me,target_id) on conflict do nothing;
  delete from public.friendships where user_a_id=least(me,target_id) and user_b_id=greatest(me,target_id);
  update public.friend_requests set status='cancelled',resolved_at=now() where status='pending' and ((sender_id=me and receiver_id=target_id) or (sender_id=target_id and receiver_id=me));
 else delete from public.blocked_users where blocker_id=me and blocked_id=target_id;
 end if;
end $$;

create function stride_private.remove_friend(target_id uuid) returns void
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid();
begin
 if me is null then raise exception 'Sign in required'; end if;
 perform stride_private.lock_pair(me,target_id);
 delete from public.friendships where user_a_id=least(me,target_id) and user_b_id=greatest(me,target_id);
end $$;

-- Only authenticated callers can execute guarded mutations. No anonymous profile search.
revoke all on all functions in schema stride_private from public,anon,authenticated;
grant execute on function stride_private.send_friend_request(text),stride_private.resolve_friend_request(uuid,text),stride_private.set_friend_block(uuid,boolean),stride_private.remove_friend(uuid) to authenticated;
create function public.send_friend_request(target_username text) returns uuid language sql security invoker set search_path='' as $$ select stride_private.send_friend_request(target_username); $$;
create function public.resolve_friend_request(request_id uuid,decision text) returns void language sql security invoker set search_path='' as $$ select stride_private.resolve_friend_request(request_id,decision); $$;
create function public.set_friend_block(target_id uuid,blocked boolean) returns void language sql security invoker set search_path='' as $$ select stride_private.set_friend_block(target_id,blocked); $$;
create function public.remove_friend(target_id uuid) returns void language sql security invoker set search_path='' as $$ select stride_private.remove_friend(target_id); $$;
revoke all on function public.send_friend_request(text),public.resolve_friend_request(uuid,text),public.set_friend_block(uuid,boolean),public.remove_friend(uuid) from public,anon;
grant execute on function public.send_friend_request(text),public.resolve_friend_request(uuid,text),public.set_friend_block(uuid,boolean),public.remove_friend(uuid) to authenticated;
