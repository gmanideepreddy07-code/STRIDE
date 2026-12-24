-- The profile FK and its descendants cascade in the same transaction.
create function public.delete_my_account() returns void
language plpgsql security definer set search_path='' as $$
declare
 caller uuid := auth.uid();
begin
 if caller is null then raise exception 'Sign in required'; end if;
 -- Reports store a message ID without a foreign key. Remove orphan references
 -- before either the author or the room disappears.
 delete from stride_private.reports r using stride_private.chat c, stride_private.rooms room
 where r.message=c.id and c.room=room.id and (c.author=caller or room.owner_id=caller);
 delete from auth.users where id=caller;
end $$;
revoke all on function public.delete_my_account() from public,anon;
grant execute on function public.delete_my_account() to authenticated;
