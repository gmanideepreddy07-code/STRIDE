begin;
set local search_path=public,extensions;
create temporary table stride_test_results(line text);
grant all on stride_test_results to anon,authenticated;
insert into stride_test_results select plan(15);
insert into auth.users(id,email) values
 ('10000000-0000-4000-8000-000000000001','stride-test-a@example.invalid'),
 ('10000000-0000-4000-8000-000000000002','stride-test-b@example.invalid'),
 ('10000000-0000-4000-8000-000000000003','stride-test-c@example.invalid');
insert into public.profiles(id,username,display_name,discoverable) values
 ('10000000-0000-4000-8000-000000000001','stride_test_a','Test A',true),
 ('10000000-0000-4000-8000-000000000002','stride_test_b','Test B',true),
 ('10000000-0000-4000-8000-000000000003','stride_test_c','Test C',true);
insert into public.friendships(user_a_id,user_b_id) values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');

set local role anon;
insert into stride_test_results select throws_ok($$select public.friend_reactions('list')$$,'42501',null,'anonymous denied');
set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000003','turn')$$,'P0001','Friends only','stranger');
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000001','turn')$$,'P0001','Friends only','self');
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000002','hello')$$,'P0001','Unknown reaction','reject text');
insert into stride_test_results select lives_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000002','fire')$$,'send fire');
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000002','turn')$$,'P0001','Reaction limit reached','pair cooldown');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
insert into stride_test_results select is(public.friend_reactions('list')->0->>'preset','fire','recipient sees fire');
select public.friend_reactions('mute','10000000-0000-4000-8000-000000000001');
insert into stride_test_results select is(public.friend_reactions('list')->0->>'muted','true','mute saved');
reset role;update stride_private.friend_reactions set sent_at=now()-interval '11 minutes';set local role authenticated;
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select lives_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000002','clap')$$,'mute is private');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000002',true);
select public.friend_reactions('unmute','10000000-0000-4000-8000-000000000001');
insert into stride_test_results select is(public.friend_reactions('list')->0->>'preset',null,'no muted history');
reset role;insert into public.blocked_users values('10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002',now());set local role authenticated;
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000001','turn')$$,'P0001','Friends only','blocked sender');
select set_config('request.jwt.claim.sub','10000000-0000-4000-8000-000000000001',true);
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000002','turn')$$,'P0001','Friends only','blocker');
insert into stride_test_results select is(public.friend_reactions('list'),'[]'::jsonb,'no blocked inbox');
reset role;delete from public.blocked_users;
insert into stride_private.friend_reactions(sender,recipient,preset,sent_at)
 select '10000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002','fire',now()-interval '1 hour' from generate_series(1,10);
update stride_private.friend_reactions set sent_at=now()-interval '1 hour';
set local role authenticated;
insert into stride_test_results select throws_ok($$select public.friend_reactions('send','10000000-0000-4000-8000-000000000002','turn')$$,'P0001','Reaction limit reached','rolling daily limit');
select public.friend_reactions('mute','10000000-0000-4000-8000-000000000002');
select public.delete_my_account(); reset role;
insert into stride_test_results select is((select count(*) from stride_private.friend_reactions)+(select count(*) from stride_private.reaction_mutes),0::bigint,'account deletion cascades');
insert into stride_test_results select * from finish();
select json_agg(line) as test_results from stride_test_results;
rollback;
