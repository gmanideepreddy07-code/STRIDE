# STRIDE backend foundation — 0.14.0

Connected project: vlahpafdiflnaoxjcsiv in the STRIDE organization. Existing project was ACTIVE_HEALTHY; no paid project or branch was created. Public API: https://vlahpafdiflnaoxjcsiv.supabase.co.

Applied migrations in this directory create profiles, friend requests, friendships and blocks, followed by pending-request profile visibility and a combined profile policy. The project also has pgTAP enabled in extensions for tests. All exposed tables enforce RLS. Anonymous reads/writes are denied. Profile discovery is off by default; requests require an exact opted-in username. Friends and pending request participants can read each other's profile fields. Do not store health values in a profile/bio.

Client mutations of requests/friendships/blocks are RPC-only. Private definer functions pin search_path, require auth.uid, serialize each member pair, and recheck blocks. Friend-request sends also lock the sender, cap at 20 in 24 hours and deduplicate pending retries. Accept/decline are receiver-only; cancel is sender-only. Blocking removes friendship and cancels pending requests. Unblock does not restore friendship. The new XP ledger is private and the client cannot issue awards.

Tests: backend/tests/identity_friends.sql runs 55 pgTAP checks in a transaction and rolls back synthetic auth/profile fixtures. It covers anonymous denial, unrelated profile/request privacy, own-profile scope, no direct friendship insert, opt-in discovery, deduplication, request participant visibility, receiver-only accept, atomic friendship creation, blocking and private block lists. Additional concurrent/load/malicious-input coverage is still needed.

Android configuration: copy stride.properties.example to stride.properties at repo root; fill the project's URL and PUBLISHABLE key from Supabase Connect. The real local file is ignored by Git and excluded from source archives. The compiled APK necessarily includes the publishable key, which is a public client credential, protected by RLS. NEVER use a secret or service-role key in the Android app. No privileged key was retrieved.

Profile → Account & friends connects to real Supabase email/password auth and these APIs. Email signup is enabled; email auto-confirm is disabled. Owner completes signup/confirmation on their own device. No test signup email was sent. Password fields clear on submission/background; passwords stay out of storage. Android Keystore protects the rotating refresh credential in noBackupFilesDir. An access token is held in memory and renewed before the next action near expiry. No recovery flow, deletion/export flow, MFA, realtime subscription or OAuth yet. Initial lists are bounded to 100 entries without pagination. Main feed, squads, messages and challenge drafts remain independent fictional local data.

Next: end-to-end owner signup/sign-in/profile/friend acceptance on two devices; account recovery/deletion and session lifecycle testing; live team synchronization; abuse/moderation; server-verified rewards. Do not call this a complete backend or multiplayer engine.

References: https://supabase.com/docs/guides/database/postgres/row-level-security and https://supabase.com/docs/guides/local-development/testing/overview.

Email delivery gate: Supabase default SMTP only delivers to project-team addresses. Custom SMTP is required for ordinary friends to confirm accounts unless already configured; this setting has not been verified through the connector. Never solve this by granting friends project-admin access or disabling confirmation. See https://supabase.com/docs/guides/auth/auth-smtp.

## 0.13.0-duels-preview (14) — 2026-12-13

Profile → Account & friends now supports shared seven-day Activity, Sleep or Recovery invitations for accepted friends. The recipient can accept or decline. The host may withdraw a pending invitation. Either participant can end an accepted week. Refresh manually to see replies. History shows the latest 100 with local deadlines. Removing/blocking a friend clears shared challenges. One open week or invite per pair, one new invitation per sender per friendship per 24 hours. Week starts on server acceptance. No scores, XP, health uploads or automatic updates. Compete drafts remain local.

The Supabase migration 20261213051309 was applied. All 33 transactional pgTAP checks passed, including invite deduplication, stranger denial, privacy, acceptance, leaving, cooldown, withdrawal, decline and blocking. No security findings from Supabase. Test accounts rolled back. No real invites sent.

Next: verify email delivery and two signed-in phones, confirm Android Keystore and health lifecycle with owner consent, add persistent sessions, implement trustworthy import verification before awarding XP. Online team events, realtime messaging, full Google Health cloud integration, analytics and release QA remain open.

## 0.14.0-scorecards-preview (15) — 2026-12-13

Profile → Account & friends now includes encrypted refresh-token persistence, retry/forget and renewal, a verified-XP board with opt-in friend visibility and tied ranks, private XP history, mutually accepted friend rooms, and shared weekly scorecards. The Home profile, feed and Squads tab remain the fictional demo. The online features are separate.

Chat supports 2–8 mutual friends, up to five rooms per owner, explicit join/decline, latest 50 messages, 15-second polling while open, owner room deletion, leaving, author-only message deletion and report recording. Block or unfriend removes shared room access for nonowners in the affected pair. Historical messages can remain. Reports require human review. No push notifications or staffed moderation service.

Activity and Sleep use explicit Health Connect import or opt-in foreground sync while Account & friends is open. The server sees the duel and qualifying 24-hour slot index, never step totals or sleep minutes. Both participants see totals. Accepted events allow one point per elapsed or current slot, up to seven. Missed windows have no penalty. Recovery is unscored. A modified client could falsely report participation. Treat points as unverified. The server-only 50 XP operation needs independently verified import evidence before invocation. No production verifier is connected, no client can award XP. The leaderboard shows verified awards only. Removing a friendship cascades to duels and day markers. Disconnecting Health Connect stops new reads but does not remove shared points.

Applied Supabase migrations 20261213052055 and 20261213052452. All 55 pgTAP checks passed in a rolled-back transaction and the final security advisor had no findings. No personal health history, real invitations, emails or user chat messages were used in testing.

Remaining priorities include SMTP for external addresses, real signup and two-phone acceptance, trusted provider integration, background sync, recovery eligibility, chat pagination/moderation, account recovery/export/deletion, team events, analytics and release QA. No claim of complete M2–M9 acceptance.

## 0.15.0 — 2026-12-13

Migration 20261213053705_stride_room_cups.sql is deployed. Do not reapply. The authenticated room_cup RPC accepts op, room_id, cup_id, category_name and day_index (pass null for unused arguments). Operations are list, create, join, start, cancel, leave and record. The private tables cups, cup_players and cup_days deny direct client access. Server time governs the seven 24-hour slots. A room lock serializes changes. A membership deletion trigger removes entries. History reflects current membership. No XP calls. All 64 pgTAP checks passed with rollback. Supabase security advisor returned zero issues.

## 0.20.0 — 2026-12-13

Compete now compares one accepted friend at a time. Select Day (yesterday), Week (seven days) or Month (30 days), all ending yesterday in local time. Read a private preview and confirm before sharing a specific metric and time window. The other friend shares independently. The glass-style panel uses a layered photograph, gradient and animated bars, with a reduced motion option. It compares only matching dates and spans. Swipe the metric row for XP. Refresh manually. Remove all your summaries for that friend with Stop sharing.

Sleep minutes, exercise session minutes and resting heart rate use daily Health Connect aggregates. Missing days are excluded. Native provider Cardio Load and Recovery scores are unavailable, so exercise and resting HR are labeled separately. Only XP has a leader. Saved private XP counts 50 once per eligible local date imported and saved via Health, with no volume bonus. No automatic background award. Totals are self-reported and do not change verified XP. On-device sign-in, health reads and two-friend acceptance still need owner testing.

Supabase migration 20261213105419 applied. Public compare_friend delegates to a guarded function with private tables and no direct client writes. Each friendship has at most one summary per sender, metric and span. The value, observed day count, end date and span persist until replaced, removed or friendship deletion. Revoking Android permissions, resetting private XP or clearing a local snapshot does not erase a shared summary. No automatic sharing or raw session uploads. All 70 pgTAP checks passed with rollback. The advisor flagged disabled leaked-password protection. No setting changes made.

## Claim audit and rollout · 20261224090000

Run the SQL tests in an isolated database before rollout. Existing RPC names, arguments, response shapes and grants remain compatible.

| Function | Server checks | Remaining trust |
|---|---|---|
| everyone_challenge | Local today within UTC−12 to UTC+14, tomorrow for sleep. Claim window includes the following local day. One award per member, metric and day. A higher preset can improve completion only. | A client can claim its own or a friend's preset without a reading. |
| relay | Legacy today and yesterday window, unique leg per person and day, personal leg required, one award per week. List can settle earned postcards idempotently. | Friends can coordinate false legs and change their circle. |
| team_relay | Five starts per day, two-minute identical start retry protection, membership and join-day floor, one leg per day, capped at required runs. Two days for late sync. One award per start date. | Clients can invent qualifying distances and workout types. Old joins use the earliest plausible local date. |
| record_day and room_cup | Accepted duel or joined cup player, elapsed slots 0–6 in the active 168 hours, unique participant and slot. No XP write. | A device can fill elapsed slots. |
| compare_friend | Friendship, metric bounds, recent dates through UTC today, XP steps of 50 capped by span. Replaces a summary, never credits the ledger. | Summaries and local XP can be fabricated. |
| award_verified_participation | Client execution revoked. Accepted participation required, unique member and event. | No provider verification. Keep unavailable to clients. |
| friend_board and my_scores | Read only. | Reflect stored claims. |

Challenge create/claim, weekly leg and custom relay mutations share a per-account allowance of 60 successful calls per minute. Failed transactions roll back. This bounds committed writes, not network traffic. Calendar windows accommodate global time zones, so adjacent dates may overlap. Separate accounts and collusion remain possible. No change to historical awards.

### Late joins · 20261224110000

This migration depends on 20261224090000. Deploy both together in order after approval. The team_relay response includes each runner’s joined_day (null for pending invitations) and the original starts, days and rest in schedule. The top-level fields describe the caller’s eligible window so older clients skip pre-join days before limiting their upload. A day-three join in a seven-day relay with two rest days leaves five days and zero rest days. All clients keep the same five-run target and end date.
