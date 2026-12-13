create policy deny_direct_days on stride_private.duel_days for all to anon,authenticated using(false) with check(false);
alter table public.profiles add column share_xp boolean not null default false;
grant update(share_xp) on public.profiles to authenticated;
create function stride_private.friend_board() returns table(member uuid,points bigint) language sql stable security definer set search_path='' as $$
 select p.id,coalesce(sum(x.amount),0) from public.profiles p left join public.xp_history x on p.id=x.member_id
 where p.id=auth.uid() or (p.share_xp and exists(select 1 from public.friendships f where f.user_a_id=least(p.id,auth.uid()) and f.user_b_id=greatest(p.id,auth.uid())))
 group by p.id order by 2 desc,1 limit 200
$$;
create function public.friend_board() returns table(member uuid,points bigint) language sql stable security invoker set search_path='' as $$select * from stride_private.friend_board()$$;
create table stride_private.rooms(id uuid primary key default gen_random_uuid(),owner_id uuid references public.profiles on delete cascade,name text not null check(length(btrim(name)) between 1 and 40),created_at timestamptz default now());
create index room_owner on stride_private.rooms(owner_id,created_at);
create table stride_private.members(room uuid references stride_private.rooms on delete cascade,person uuid references public.profiles on delete cascade,joined boolean not null,primary key(room,person));
create index room_person on stride_private.members(person);
create table stride_private.chat(id uuid primary key,room uuid not null references stride_private.rooms on delete cascade,author uuid not null references public.profiles on delete cascade,body text not null check(length(btrim(body)) between 1 and 1000),sent timestamptz default now());
create index chat_room on stride_private.chat(room,sent);
create index chat_author on stride_private.chat(author,sent);
create table stride_private.reports(reporter uuid references public.profiles on delete cascade,message uuid,created_at timestamptz default now(),primary key(reporter,message));
alter table stride_private.rooms enable row level security;
alter table stride_private.members enable row level security;
alter table stride_private.chat enable row level security;
alter table stride_private.reports enable row level security;
revoke all on stride_private.rooms,stride_private.members,stride_private.chat,stride_private.reports from public,anon,authenticated;
create policy deny_rooms on stride_private.rooms for all to public using(false) with check(false);
create policy deny_members on stride_private.members for all to public using(false) with check(false);
create policy deny_chat on stride_private.chat for all to public using(false) with check(false);
create policy deny_reports on stride_private.reports for all to public using(false) with check(false);
create function stride_private.close_shared_rooms() returns trigger language plpgsql security definer set search_path='' as $$
begin
 delete from stride_private.members m using stride_private.rooms r where m.room=r.id and m.person in(old.user_a_id,old.user_b_id) and m.person<>r.owner_id and exists(select 1 from stride_private.members a join stride_private.members b using(room) where a.room=r.id and a.person=old.user_a_id and b.person=old.user_b_id);
 return old;
end $$;
revoke all on function stride_private.close_shared_rooms() from public,anon,authenticated;
create trigger close_friend_rooms before delete on public.friendships for each row execute function stride_private.close_shared_rooms();
create function stride_private.circle(op text,rid uuid,body_text text,people uuid[],mid uuid) returns jsonb language plpgsql security definer set search_path='' as $$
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
 select coalesce(jsonb_agg(q order by q.sent,q.id),'[]') into result from (select c.id,c.author,p.username,c.body,c.sent from stride_private.chat c join public.profiles p on p.id=c.author where c.room=rid order by c.sent desc,c.id desc limit 50) q;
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
create function public.circle(op text,rid uuid,body_text text,people uuid[],mid uuid) returns jsonb language sql security invoker set search_path='' as $$select stride_private.circle(op,rid,body_text,people,mid)$$;
revoke all on function public.circle(text,uuid,text,uuid[],uuid),stride_private.circle(text,uuid,text,uuid[],uuid),public.friend_board(),stride_private.friend_board() from public,anon;
grant execute on function public.circle(text,uuid,text,uuid[],uuid),stride_private.circle(text,uuid,text,uuid[],uuid),public.friend_board(),stride_private.friend_board() to authenticated;
