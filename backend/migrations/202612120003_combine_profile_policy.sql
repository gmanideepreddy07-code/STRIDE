drop policy pending_request_profile on public.profiles;
alter policy own_or_friend_profile on public.profiles using (
 id=(select auth.uid()) or exists(select 1 from public.friendships f where
 (f.user_a_id=(select auth.uid()) and f.user_b_id=profiles.id) or (f.user_b_id=(select auth.uid()) and f.user_a_id=profiles.id))
 or exists(select 1 from public.friend_requests r where r.status='pending' and
 ((r.sender_id=(select auth.uid()) and r.receiver_id=profiles.id) or
  (r.receiver_id=(select auth.uid()) and r.sender_id=profiles.id)))
);
