-- Only for the disposable CI database. Simulate the Supabase JWT subject.
create role authenticated;
create role anon;
create schema auth;
create table auth.users(id uuid primary key, email text);
create function auth.uid() returns uuid language sql stable as $$
 select nullif(current_setting('request.jwt.claim.sub',true),'')::uuid
$$;
create schema extensions;
grant usage on schema auth,extensions to authenticated,anon;
create extension pgtap with schema extensions;
