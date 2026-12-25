-- Reactions are short-lived, private to each pair, and carry no free text or XP.
create table stride_private.friend_reactions (
 sender uuid not null references public.profiles(id) on delete cascade,
 recipient uuid not null references public.profiles(id) on delete cascade,
 friendship uuid references public.friendships(id) on delete set null,
 preset text not null check (preset in ('fire','clap','turn')),
 sent_at timestamptz not null default now(),
 check(sender<>recipient)
);
create index reactions_by_sender on stride_private.friend_reactions(sender,sent_at);
create index reactions_inbox on stride_private.friend_reactions(recipient,sent_at);
create index reactions_expiry on stride_private.friend_reactions(sent_at);
create table stride_private.reaction_mutes (
 owner_id uuid not null references public.profiles(id) on delete cascade,
 peer_id uuid not null references public.profiles(id) on delete cascade,
 primary key(owner_id,peer_id),check(owner_id<>peer_id)
);
alter table stride_private.friend_reactions enable row level security;
alter table stride_private.reaction_mutes enable row level security;
revoke all on stride_private.friend_reactions,stride_private.reaction_mutes from public,anon,authenticated;

create function public.friend_reactions(op text,peer uuid default null,reaction text default null)
returns jsonb language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); link uuid;
begin
 if me is null then raise exception 'Sign in required'; end if;
 if op is null or op not in ('list','mute','unmute','send') then raise exception 'Unknown action'; end if;
 if op<>'list' then
  select f.id into link from public.friendships f
   where f.user_a_id=least(me,peer) and f.user_b_id=greatest(me,peer) for update;
  if link is null or exists(select 1 from public.blocked_users b where
    (b.blocker_id=me and b.blocked_id=peer) or (b.blocker_id=peer and b.blocked_id=me))
    then raise exception 'Friends only'; end if;
  if op='mute' then
   insert into stride_private.reaction_mutes values(me,peer) on conflict do nothing;
   update stride_private.friend_reactions set friendship=null where sender=peer and recipient=me;
  elsif op='unmute' then
   delete from stride_private.reaction_mutes where owner_id=me and peer_id=peer;
  else
   if reaction is null or reaction not in ('fire','clap','turn') then raise exception 'Unknown reaction'; end if;
   perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended(me::text,54));
   delete from stride_private.friend_reactions where sent_at<=now()-interval '24 hours';
   if exists(select 1 from stride_private.friend_reactions where sender=me and recipient=peer and sent_at>now()-interval '10 minutes')
     or (select count(*) from stride_private.friend_reactions where sender=me)>=12 then
     raise exception 'Reaction limit reached';
   end if;
   -- Keep throttling across mutes and new friendships. Never tell the sender who muted them.
   if exists(select 1 from stride_private.reaction_mutes where owner_id=peer and peer_id=me) then link:=null; end if;
   insert into stride_private.friend_reactions(sender,recipient,friendship,preset) values(me,peer,link,reaction);
  end if;
 end if;
 return (select coalesce(jsonb_agg(jsonb_build_object('peer',p.id,'muted',m.owner_id is not null,
    'preset',case when m.owner_id is null then
       (select r.preset from stride_private.friend_reactions r where r.friendship=f.id and r.recipient=me
         and r.sent_at>now()-interval '24 hours' order by r.sent_at desc limit 1) end)),'[]'::jsonb)
  from public.friendships f
  cross join lateral (select case when f.user_a_id=me then f.user_b_id else f.user_a_id end id) p
  left join stride_private.reaction_mutes m on m.owner_id=me and m.peer_id=p.id
  where me in (f.user_a_id,f.user_b_id) and not exists(select 1 from public.blocked_users b
   where (b.blocker_id=me and b.blocked_id=p.id) or (b.blocker_id=p.id and b.blocked_id=me)));
end $$;
revoke all on function public.friend_reactions(text,uuid,text) from public,anon;
grant execute on function public.friend_reactions(text,uuid,text) to authenticated;
