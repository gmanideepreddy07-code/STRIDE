// Run from the repository root with @electric-sql/pglite installed alongside this script.
import { PGlite } from '@electric-sql/pglite'
import { readFileSync, readdirSync } from 'node:fs'
import assert from 'node:assert/strict'

const db = new PGlite()
const ids = [1,2,3].map(i => '10000000-0000-4000-8000-00000000000'+i)
const [a,b,c] = ids
const metrics = 'sleep exercise pulse xp deep light rem awake steps distance floors load z1 z2 z3 z4 z5 bpm hrv oxygen resp vo2'.split(' ')
const actor = id => db.query("select set_config('request.jwt.claim.sub',$1,false)", [id])
const compare = async (op,peer,key=null,days=null,value=null) =>
  (await db.query('select public.compare_friend($1,$2,$3,$4,current_date,$5,$4) as result',
    [op,peer,key,days,value])).rows[0].result

try {
  await db.exec(`create role anon; create role authenticated;
    create schema auth; create table auth.users(id uuid primary key);
    create function auth.uid() returns uuid language sql stable as
    $$ select current_setting('request.jwt.claim.sub', true)::uuid $$;
    grant usage on schema auth to authenticated,anon;`)
  for (const name of readdirSync('backend/migrations').filter(n=>n.endsWith('.sql')).sort())
    await db.exec(readFileSync('backend/migrations/'+name,'utf8'))
  for (const id of ids) await db.query('insert into auth.users values ($1)',[id])
  await db.exec('set role authenticated')
  for (const [index,id] of ids.entries()) {
    await actor(id)
    await db.query('insert into public.profiles(id,username,display_name,discoverable) values ($1,$2,$2,true)',[id,'runner_'+index])
  }
  for (const peer of [b,c]) {
    await actor(a)
    await db.query('select public.send_friend_request($1)', ['runner_'+ids.indexOf(peer)])
    await actor(peer)
    await db.exec("select public.resolve_friend_request((select id from public.friend_requests where status='pending' limit 1),'accepted')")
  }
  await actor(a)
  for(const key of metrics) for(const days of [1,7,30]) await compare('share',b,key,days,50)
  await compare('share',b,'deep',7,61)
  await actor(b)
  const board=await compare('list',a)
  assert.equal(board.length,66)
  assert.equal(board.find(x=>x.metric==='deep' && x.days===7 && !x.self).value,61)
  await compare('share',a,'load',7,75)
  await actor(c)
  assert.deepEqual(await compare('list',a),[])
  await compare('share',a,'load',7,100)
  await actor(a)
  assert.equal((await compare('list',b)).find(x=>!x.self).value,75)
  assert.equal((await compare('list',c))[0].value,100)
  assert.equal((await compare('remove',b)).length,1)
  await actor(b)
  assert.ok((await compare('list',a)).every(x=>x.self))
  console.log('PASS: three synthetic profiles, two friendships, 22 metrics x 3 periods, replacement, independent results and unsharing')
} catch (error) {
  console.error(error.message, error.detail ?? '', error.where ?? '')
  process.exitCode=1
} finally { await db.close() }
