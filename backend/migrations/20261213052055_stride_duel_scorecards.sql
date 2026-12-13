create table stride_private.duel_days(
 duel_id uuid references public.friend_duels(id) on delete cascade,
 member_id uuid references public.profiles(id) on delete cascade,
 slot integer check(slot between 0 and 6),
 primary key(duel_id,member_id,slot)
);
create index duel_days_member on stride_private.duel_days(member_id);
alter table stride_private.duel_days enable row level security;
revoke all on stride_private.duel_days from public,anon,authenticated;

create function stride_private.record_day(event_id uuid,day_index integer) returns void
language plpgsql security definer set search_path='' as $$
declare d public.friend_duels; me uuid:=auth.uid();
begin
 select * into d from public.friend_duels where id=event_id and me in(host_id,guest_id) and status='accepted' for update;
 if not found or d.category not in ('Activity','Sleep') or day_index is null or day_index not between 0 and 6
 or d.accepted_at is null or now()<d.accepted_at+day_index*interval '24 hours'
 or now()>=d.accepted_at+interval '168 hours' then raise exception 'Ineligible window'; end if;
 insert into stride_private.duel_days values(event_id,me,day_index) on conflict do nothing;
end $$;
create function public.record_day(event_id uuid,day_index integer) returns void language sql security invoker set search_path='' as $$ select stride_private.record_day(event_id,day_index) $$;

create function stride_private.my_scores() returns table(event_id uuid, mine bigint, theirs bigint)
language sql stable security definer set search_path='' as $$
 select d.id,count(s.slot) filter(where s.member_id=auth.uid()),count(s.slot) filter(where s.member_id<>auth.uid())
 from public.friend_duels d left join stride_private.duel_days s on s.duel_id=d.id
 where auth.uid() in(d.host_id,d.guest_id) and d.status='accepted'
 group by d.id,d.created_at order by d.created_at desc limit 100;
$$;
create function public.my_scores() returns table(event_id uuid,mine bigint,theirs bigint)
language sql stable security invoker set search_path='' as $$ select * from stride_private.my_scores() $$;
revoke all on function public.my_scores(),stride_private.my_scores(),public.record_day(uuid,integer),stride_private.record_day(uuid,integer) from public,anon;
grant execute on function public.my_scores(),stride_private.my_scores(),public.record_day(uuid,integer),stride_private.record_day(uuid,integer) to authenticated;

create table public.xp_history(
 member_id uuid references public.profiles(id) on delete cascade,
 source_event uuid not null,
 awarded_at timestamptz not null default now(),
 amount integer not null default 50 check(amount=50),
 primary key(member_id,source_event)
);
alter table public.xp_history enable row level security;
revoke all on public.xp_history from public,anon,authenticated;
grant select on public.xp_history to authenticated;
create policy own_rewards on public.xp_history for select to authenticated using(member_id=(select auth.uid()));
create function stride_private.award_verified_participation(member uuid,event_id uuid) returns void
language plpgsql security invoker set search_path='' as $$
begin
 if not exists(select 1 from stride_private.duel_days s join public.friend_duels d on d.id=s.duel_id
 where s.member_id=member and s.duel_id=event_id and d.status='accepted') then raise exception 'No participation'; end if;
 insert into public.xp_history(member_id,source_event) values(member,event_id) on conflict do nothing;
end $$;
revoke all on function stride_private.award_verified_participation(uuid,uuid) from public,anon,authenticated;
