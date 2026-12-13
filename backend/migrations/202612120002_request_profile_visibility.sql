-- Request participants can identify each other while deciding; outsiders cannot browse.
create policy pending_request_profile on public.profiles for select to authenticated using (
 exists(select 1 from public.friend_requests r where r.status='pending' and
 ((r.sender_id=(select auth.uid()) and r.receiver_id=profiles.id) or
  (r.receiver_id=(select auth.uid()) and r.sender_id=profiles.id)))
);
