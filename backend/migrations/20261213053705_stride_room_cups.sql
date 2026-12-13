create table stride_private.cups (
 id uuid primary key default gen_random_uuid(), room uuid not null references stride_private.rooms on delete cascade,
 category text not null check(category in ('Activity','Sleep')), created timestamptz not null default now(), started timestamptz
);
create index cup_room on stride_private.cups(room,created desc);
create table stride_private.cup_players (
 cup uuid references stride_private.cups on delete cascade, person uuid references public.profiles on delete cascade,
 primary key(cup,person)
);
create index cup_person on stride_private.cup_players(person);
create table stride_private.cup_days (
 cup uuid, person uuid, slot integer check(slot between 0 and 6),
 primary key(cup,person,slot), foreign key(cup,person) references stride_private.cup_players on delete cascade
);
alter table stride_private.cups enable row level security;
alter table stride_private.cup_players enable row level security;
alter table stride_private.cup_days enable row level security;
revoke all on stride_private.cups,stride_private.cup_players,stride_private.cup_days from public,anon,authenticated;
create policy deny_cups on stride_private.cups for all to public using(false) with check(false);
create policy deny_players on stride_private.cup_players for all to public using(false) with check(false);
create policy deny_slots on stride_private.cup_days for all to public using(false) with check(false);
create function stride_private.drop_cup_seat() returns trigger language plpgsql security definer set search_path='' as $$
begin
 delete from stride_private.cup_players p using stride_private.cups c where c.room=old.room and p.cup=c.id and p.person=old.person;
 return old;
end $$;
revoke all on function stride_private.drop_cup_seat() from public,anon,authenticated;
create trigger drop_cup_seat after delete on stride_private.members for each row execute function stride_private.drop_cup_seat();

create function stride_private.room_cup(op text,room_id uuid,cup_id uuid,category_name text,day_index integer) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); host uuid; event stride_private.cups; result jsonb;
begin
 select r.owner_id into host from stride_private.rooms r join stride_private.members m on r.id=m.room
 where r.id=room_id and m.person=me and m.joined for update of r,m;
 if not found then raise exception 'Members only'; end if;
 if op='create' then
  if host<>me or exists(select 1 from stride_private.cups where room=room_id and (started is null or started>now()-interval '168 hours')) then raise exception 'Unavailable'; end if;
  insert into stride_private.cups(room,category) values(room_id,category_name);
 elsif op<>'list' then
  select * into event from stride_private.cups where id=cup_id and room=room_id for update;
  if not found then raise exception 'Unavailable'; end if;
  if op='join' and event.started is null then
   insert into stride_private.cup_players values(cup_id,me) on conflict do nothing;
  elsif op='leave' and (event.started is null or event.started>now()-interval '168 hours') then
   delete from stride_private.cup_players where cup=cup_id and person=me;
  elsif op='cancel' and event.started is null and me=host then
   delete from stride_private.cups where id=cup_id;
  elsif op='start' and event.started is null and me=host then
   if (select count(*) from stride_private.cup_players where cup=cup_id)<2 then raise exception 'Two players required'; end if;
   update stride_private.cups set started=now() where id=cup_id;
  elsif op='record' and event.started is not null and day_index between 0 and 6 and now()>=event.started+day_index*interval '24 hours' and now()<event.started+interval '168 hours' then
   if not exists(select 1 from stride_private.cup_players where cup=cup_id and person=me) then raise exception 'Players only'; end if;
   insert into stride_private.cup_days values(cup_id,me,day_index) on conflict do nothing;
  else raise exception 'Unavailable'; end if;
 end if;
 select coalesce(jsonb_agg(jsonb_build_object('id',c.id,'category',c.category,'started',c.started,
 'players',(select coalesce(jsonb_agg(q order by q.score desc,q.username),'[]') from
 (select p.username,p.id=me as self,count(d.slot) as score from stride_private.cup_players cp join public.profiles p on p.id=cp.person
 left join stride_private.cup_days d on d.cup=cp.cup and d.person=cp.person where cp.cup=c.id group by p.id) q)) order by c.created desc),'[]') into result
 from (select * from stride_private.cups where room=room_id order by created desc limit 12) c;
 return result;
end $$;
create function public.room_cup(op text,room_id uuid,cup_id uuid,category_name text,day_index integer) returns jsonb language sql security invoker set search_path='' as $$select stride_private.room_cup(op,room_id,cup_id,category_name,day_index)$$;
revoke all on function public.room_cup(text,uuid,uuid,text,integer),stride_private.room_cup(text,uuid,uuid,text,integer) from public,anon;
grant execute on function public.room_cup(text,uuid,uuid,text,integer),stride_private.room_cup(text,uuid,uuid,text,integer) to authenticated;
