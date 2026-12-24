# Privacy and data flow — draft, not deployment approval

## Delete your account

Open Profile → Account → Delete account and confirm permanently. Deletion removes your login, profile, friendships, shared summaries, messages, participation and XP. Your rooms, relays and challenges end for all participants. Friends retain their own XP. STRIDE clears this device’s app storage, reminders and sessions and closes. Clear local copies on other devices separately. Health records in your source apps and provider permissions are managed separately.


## Current behavior in 0.31.1

Google authenticates a STRIDE account through Supabase. Android Health Connect permissions are separate. The phone stores the signed-in session and personal XP locally. The social service stores profiles, accepted relationships, friend requests, challenges, group content and shared summaries. Local imports do not publish results by themselves.

Compare offers manual recipients or an account-specific Auto-share switch. When enabled, opening an actual measurement, changing its date range or refreshing it can send the result to every currently accepted friend, including future friends. Enabling the switch on a loaded chart can send that chart immediately. Each recipient can see the metric, value, period, end date and sample count. No raw sensor history is sent by this feature. Turning the switch off prevents future automatic sends. Use Manage sharing to remove existing summaries per friend. A sign-out does not revoke device-level Health Connect access.

## Earlier implementation notes

This M0 preview uses fictional profiles and fixed sample health values. It stores demo quest IDs, a cheer preference, onboarding state and a theme choice in the application's private storage. Reset clears those values. Android backup is disabled. No internet permission or cloud transmission is present.

Production design: account information and explicitly shared social content may enter Supabase. Raw health histories stay private locally by default with Keystore-backed encryption. Do not log health values or tokens. Establish consent, export, deletion, retention and permission-revocation flows before collecting real data.

Account eligibility, supervised accounts, provider terms and applicable legal requirements require verification before any real-user rollout. No public discoverability or unsolicited messaging for younger users. This draft is not a completed legal review.


## 0.12.0 checkpoint — 2026-12-12

0.12.0 supersedes memory-only history statements: owner may explicitly save a single encrypted daily steps/sleep aggregate snapshot on device. No raw records, other-type counts, health uploads or XP. Local snapshot removed on explicit delete/disconnect or detected revocation/expiry. Connected accounts store email credentials through Supabase Auth; profiles, request identities, friendship and block relationships live in the STRIDE backend. Exact-username discoverability defaults off; profiles are visible to self, friends and pending request counterparts. Sessions currently stay in memory. Main demo stays separate. No contact list upload.

## 0.14.0-scorecards-preview (15) — 2026-12-13

Profile → Account & friends now includes encrypted refresh-token persistence, retry/forget and renewal, a verified-XP board with opt-in friend visibility and tied ranks, private XP history, mutually accepted friend rooms, and shared weekly scorecards. The Home profile, feed and Squads tab remain the fictional demo. The online features are separate.

Chat supports 2–8 mutual friends, up to five rooms per owner, explicit join/decline, latest 50 messages, 15-second polling while open, owner room deletion, leaving, author-only message deletion and report recording. Block or unfriend removes shared room access for nonowners in the affected pair. Historical messages can remain. Reports require human review. No push notifications or staffed moderation service.

Activity and Sleep use explicit Health Connect import or opt-in foreground sync while Account & friends is open. The server sees the duel and qualifying 24-hour slot index, never step totals or sleep minutes. Both participants see totals. Accepted events allow one point per elapsed or current slot, up to seven. Missed windows have no penalty. Recovery is unscored. A modified client could falsely report participation. Treat points as unverified. The server-only 50 XP operation needs independently verified import evidence before invocation. No production verifier is connected, no client can award XP. The leaderboard shows verified awards only. Removing a friendship cascades to duels and day markers. Disconnecting Health Connect stops new reads but does not remove shared points.

Applied Supabase migrations 20261213052055 and 20261213052452. All 55 pgTAP checks passed in a rolled-back transaction and the final security advisor had no findings. No personal health history, real invitations, emails or user chat messages were used in testing.

Remaining priorities include SMTP for external addresses, real signup and two-phone acceptance, trusted provider integration, background sync, recovery eligibility, chat pagination/moderation, account recovery/export/deletion, team events, analytics and release QA. No claim of complete M2–M9 acceptance.

## 0.15.0 — 2026-12-13

People in a room, including members who join later, can see cup categories, usernames, event timing and scores. Syncing shares which 24-hour periods had qualifying records, which may reveal activity or sleep patterns. Raw counts and durations stay local. Revoking permission stops future reads. It does not undo shared points. Withdraw before the finish or leave the room to remove your entries. Room owners can delete the room.

## 0.16.0 — 2026-12-13

Keep my private XP stores qualifying dates in an AES-GCM encrypted file excluded from Android backup. The dates suggest when a person had recorded activity or sleep. Home displays the resulting total and level. The file belongs to this installation and persists across sign-out, snapshot deletion and external permission revocation. Reset private XP or disconnect inside STRIDE to erase it. A new import may count these dates again after reset. Never send this file with support reports.

## 0.18.0 — 2026-12-13

When private XP saving is enabled, the Home tab can reveal which of the last seven dates had eligible imported records. These markers do not show the activity category or measured values. The display is shared by anyone using this installation. Health → Privacy & storage → Reset private XP removes these dates.

## 0.20.0 — 2026-12-13

Compete now compares one accepted friend at a time. Select Day (yesterday), Week (seven days) or Month (30 days), all ending yesterday in local time. Read a private preview and confirm before sharing a specific metric and time window. The other friend shares independently. The glass-style panel uses a layered photograph, gradient and animated bars, with a reduced motion option. It compares only matching dates and spans. Swipe the metric row for XP. Refresh manually. Remove all your summaries for that friend with Stop sharing.

Sleep minutes, exercise session minutes and resting heart rate use daily Health Connect aggregates. Missing days are excluded. Native provider Cardio Load and Recovery scores are unavailable, so exercise and resting HR are labeled separately. Only XP has a leader. Saved private XP counts 50 once per eligible local date imported and saved via Health, with no volume bonus. No automatic background award. Totals are self-reported and do not change verified XP. On-device sign-in, health reads and two-friend acceptance still need owner testing.

Supabase migration 20261213105419 applied. Public compare_friend delegates to a guarded function with private tables and no direct client writes. Each friendship has at most one summary per sender, metric and span. The value, observed day count, end date and span persist until replaced, removed or friendship deletion. Revoking Android permissions, resetting private XP or clearing a local snapshot does not erase a shared summary. No automatic sharing or raw session uploads. All 70 pgTAP checks passed with rollback. The advisor flagged disabled leaked-password protection. No setting changes made.

## 0.21.0 — 2026-12-13

Quick imports read the permitted steps and sleep categories. Other authorized record counts are optional for this path. When only other categories are authorized, the count action scans permitted categories. Removing local XP or disconnecting leaves existing shared summaries intact. Compete now lists your shared summary values per friend before removal.

## 0.23.0 · 2026-12-13

Compare loads summaries explicitly shared across individual friendships. You can select more than one recipient. Each gets a separate copy of your chosen summary and coverage. Remove your shared summaries separately for each friend. No automatic publishing.

## 0.38.0 · 2026-12-16

Today, Health and Compare read up to 30 days of allowed steps and sleep from Health Connect while they are open. Earlier versions read these only on import, for pinned stats or when a stat was opened. The readings stay in memory and are cleared when the app leaves the screen. Reading does not send, save or share anything. Screenshots are blocked while they are shown.

## 0.39.0 daily play · 2026-12-16

Tapping Play sends yesterday’s steps and sleep and the 30-day averages to all accepted friends, after a one-time explanation. Who won each day stays on this phone. Step calls and their results stay on this phone and are deleted with private XP. The optional reminder is local and holds no health values.

## Automatic sharing (0.40.0)

Off until the person agrees once per account. While STRIDE is open it then sends averages and recorded-day counts for yesterday, 7 and 30 full days, plus saved-day totals, to every accepted friend, including future friends. Covers sleep and stages, steps, exercise, distance, floors, heart, oxygen, breathing and VO₂ max. Never sends weight, body fat, temperature, glucose, calories or other Health-only stats. Turning it off stops all automatic sharing; results already sent stay until replaced, removed or unfriended. The public privacy page must say this before 0.40.0 is published.

## Current development build

Health Connect requests 11 optional reads for steps, sleep, distance, exercise, floors, VO₂ max, heart rate, resting pulse, heart rate variability, oxygen and breathing. Google Health uses read-only activity, sleep and measurements scopes. Google groups several measurements together. STRIDE queries only heart rate, resting pulse, heart rate variability, oxygen and breathing within that scope. Review existing grants in Android or Google account settings.
