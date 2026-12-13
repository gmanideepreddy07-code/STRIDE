create table stride_private.comparison (
 link uuid references public.friendships(id) on delete cascade,
 sender uuid references public.profiles(id) on delete cascade,
 metric text not null check(metric in ('sleep','exercise','pulse','xp')),
 span integer not null check(span in (1,7,30)),
 through_date date not null,
 amount integer not null check(amount between 0 and 1500),
 samples integer not null check(samples between 1 and span),
 primary key(link,sender,metric,span)
);
alter table stride_private.comparison enable row level security;
create policy comparison_no_direct on stride_private.comparison for all to public using(false) with check(false);
revoke all on stride_private.comparison from public,anon,authenticated;
create index comparison_sender_idx on stride_private.comparison(sender);
create function stride_private.compare_friend(op text,peer uuid,metric_key text,days_count integer,last_day date,val integer,n integer) returns jsonb
language plpgsql security definer set search_path='' as $$
declare me uuid:=auth.uid(); f uuid; result jsonb;
begin
 select id into f from public.friendships where user_a_id=least(me,peer) and user_b_id=greatest(me,peer) for key share;
 if me is null or f is null then raise exception 'Friends only'; end if;
 if op='share' then
   if last_day not between current_date-2 and current_date+1 or (metric_key='xp' and (val%50<>0 or val>50*days_count)) then raise exception 'Invalid snapshot'; end if;
   insert into stride_private.comparison values(f,me,metric_key,days_count,last_day,val,n)
   on conflict(link,sender,metric,span) do update set amount=excluded.amount,samples=excluded.samples,through_date=excluded.through_date;
 elsif op='remove' then
   delete from stride_private.comparison where link=f and sender=me;
 elsif op is distinct from 'list' then raise exception 'Invalid action'; end if;
 select coalesce(jsonb_agg(jsonb_build_object('self',sender=me,'metric',metric,'days',span,'date',through_date,'value',amount,'samples',samples)),'[]')
 into result from stride_private.comparison where link=f;
 return result;
end $$;
create function public.compare_friend(op text,peer uuid,metric_key text,days_count integer,last_day date,val integer,n integer) returns jsonb language sql security invoker set search_path='' as $$ select stride_private.compare_friend(op,peer,metric_key,days_count,last_day,val,n) $$;
revoke all on function public.compare_friend(text,uuid,text,integer,date,integer,integer),stride_private.compare_friend(text,uuid,text,integer,date,integer,integer) from public,anon;
grant execute on function public.compare_friend(text,uuid,text,integer,date,integer,integer),stride_private.compare_friend(text,uuid,text,integer,date,integer,integer) to authenticated;
