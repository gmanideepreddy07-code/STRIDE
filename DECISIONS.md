# Decisions

Security hardening · Clear device health and account-specific caches on sign-out and account changes, invalidate recap exports, protect private notifications and screen capture, and preserve relay privacy, share limits and blocked-author filtering in the final migration. Enable R8 and resource shrinking in release builds, retaining required ViewModel and Room classes.

Legacy server compatibility · Never start a relay as a capability probe. Both APIs can return an empty list, and the older server silently ignores the route. Require explicit recognized route values before offering alternatives. Recheck on every relay response. A successful reactions request is independent of route support. Never queue deletion after a 404.

Development · Compare now shows preset reactions and Your turn for a selected friend and the latest received reaction per friend over 24 hours on refresh. No free text or push. New migration 20261225100000_friend_reactions.sql checks friendships and blocks, keeps mutes private, and limits each sender to one per friend per 10 minutes and 12 total per rolling day. Daily expiry is enforced on read and old rows are pruned on send. Profile deletion cascades. Gradle test, lint and assembleDebug passed with 196 tests, 56 warnings and 2 hints. One screenshot validated and 187 isolated pgTAP checks passed. Live clients, notification delivery and concurrent requests untested.

Development · Route selection now follows the plan through invitations, progress and destination-specific postcards. New migration 20261225090000_relay_routes.sql preserves the RPC and defaults old plans to Goa. Older clients display Goa regardless of route. Deploy before enabling new routes. Local Gradle test, lint and assembleDebug passed with 196 tests, 56 warnings and 2 hints. One screenshot validated and 177 isolated pgTAP checks passed. Live upgrades and physical-device sync untested.

Development · Home screen widget with a timestamp and tap to open Today. Uses existing foreground data when signed in, shows tied ranks only when sharing XP and hides yesterday’s values on the next widget refresh. Clears on session removal, account deletion and final widget removal. Local Gradle test, lint and assembleDebug passed with 197 tests, 56 warnings and 2 hints. Rendered and inspected the RemoteViews screenshot with synthetic data. All 172 isolated pgTAP checks passed. Launcher sizing, live sign-out and physical tablet delivery remain untested.

Workout streaks — Count workout session dates once across Google Health and Health Connect using the recorded local start date where available. Do not infer rest from missing records. A late workout supersedes manual rest. Reuse Android Keystore and non-backed-up storage with separate streak keys. Preserve known dates across empty reads and source deletions until reset. Only today and 30 earlier days can be refreshed. No raw sessions or XP in the streak history.

Planning · docs/FCM_PLAN.md covers opt-in for social invitations, owner setup, data handling, costs, staging and polling fallback. No implementation or Firebase configuration. Implementation awaits approval. Local test, assembleDebug and lint passed on the unchanged app with 194 tests, 56 warnings and 2 hints. All 172 isolated pgTAP checks passed. No push delivery tested.

Weekly recap sharing — Render a new image from the selected aggregates instead of capturing the screen. The preview and PNG use the same bitmap. Reuse FileProvider with a separate recaps cache path and temporary read access. Remove exports older than a day on the next export. Recipient apps may keep their own copies.

0.46.0 (50) source update on top of PR #7. The two-stroke S now appears on Home, welcome, launcher and notifications. Includes round and Android themed icons and a What's New entry. Kept the newer Everyone comparison and challenges. Original 0.45.2 Compare work is separate on feature/compare-logo-0452. Debug assembly and Gradle test passed. No device check or APK release. The challenges migration still needs verification before release.

### 0.45.1 · Type scale

Keep numbers prominent by reducing unit size and retaining full-size Inter for larger text. Release both existing signing variants together.

### 0.45.0 · Display typography

Use a bundled, original dot font only in prominent display text. Keep normal text semantics and large-text fallback.

### 0.44.0 · Visual hierarchy

Adapt the grouping, dotted graphics and colour contrast in Illia Aristov’s Kolo case study to STRIDE’s existing metrics. No borrowed assets or synthetic recovery score. Use gradients and a translated selection lens without live blur. Test real Compose callbacks locally with synthetic data using opt-in host test dependencies only.

### Favourites and recency · 0.43.0

Use Compare’s account-specific favourite on Home. Reorder display indices only. Keep the Home period separate from Compare preferences. The check time refers to a successful group fetch, never to a watch sync. Home refresh only lists summaries.

### Home metric scope · 0.42.0

Keep Home limited to cardio load, sleep and steps. Use the same summaries as Compare and show exact differences only when both records cover every selected day. Editing visibility never changes sharing. Full stats and other periods remain available in Compare.

0.37.0 uses the existing read window and at least three earlier readings. Daily values stay local. Averages exclude incomplete friend windows. Google login restores social access separately from health access.

0.36.0 preserves points and standings for interested users while presenting direct routes to comparisons first. No sharing preference or data change.

0.35.0 keeps the goal on this phone and favourite scoped by account. Past weeks use the current goal. Charts reuse private daily samples. No new sharing, bonus XP or permissions.

0.32.0 separates direct APK updates from Play builds and keeps preview certificates compatible. Google Health scopes are requested separately from basic sign-in. Cloud records stay in memory with optional encrypted XP dates.

0.31.1 shares a freshly loaded comparison only for user actions with account-specific opt-in. Avoid another prompt per metric. Never send on background restore. Use a dedicated Windows-protected upload identity separate from phone preview signing.

0.30.0 uses random aliases independent of Google identity. Insert only when missing and reread on conflicts to preserve existing profiles. Device health access stays separate.

0.29.0 keeps persisted theme identifiers stable. Each theme supplies four chart colors. The overview, metric details, theme previews and demo plots use the same series. Apple Glass is optional and uses translucent fills without a runtime blur dependency.

0.28.0 uses XP rings scaled to qualifying dates and a shared person selector. Keep chart scales local to the visible group. Never compare unlike units or rank physiological measures.

0.27.0 restores five tabs and sports photographs on the latest codebase. Shared typography, theme surfaces, rounded navigation, reduced-motion handling and grouped lists apply across destinations. A single period drives a shared comparison matrix. Health access and browser-based Google authentication remain independent.

2026-12-13 · 0.24.0 keeps comparison, friends and profile in the primary navigation. Only XP is ranked. Automatic reads are opt-in and limited to the selected measurement on screen. Publishing requires a separate confirmation.

2026-12-08 — Start M0 from an empty directory. Preserve the full specification and create a requirement checklist immediately.

Use AGP 9.4.1, Gradle 9.6.0, compile/target SDK 37 and minimum SDK 29, matching the installed SDK/tooling. AGP uses built-in Kotlin; Compose compiler plugin is aligned with Kotlin 2.2.10. Pin dependencies through a version catalog. Build success, not documentation alone, determines compatibility.

Begin with three meaningful modules. Full feature extraction, Hilt, Room and networking belong to subsequent milestones. SharedPreferences is a temporary synthetic-only store, not the planned production persistence solution.

M0 shell has five destinations with local state navigation; Navigation Compose and deep links remain M1 work. Six palettes are selectable, but theme accessibility and visual acceptance are unverified. Use system fonts until licensed font assets are packaged in M1. No animation is added before reduced-motion behavior is designed.

8,250 XP remains a named proposed milestone. It does not alter level thresholds or season requirements. Rewards never depend on physiological inputs or exercise volume.

No backend, production API or device compatibility claims. Fitbit Air and Edge appear only as requested fictional labels. Verify their availability and supported APIs in M3.

Official references checked 2026-12-08:
- https://developer.android.com/build/releases/agp-9-4-0-release-notes
- https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler
- https://developer.android.com/jetpack/androidx/releases/activity
- https://developer.android.com/jetpack/androidx/releases/lifecycle

Compatibility correction: December 2026 Compose BOM requires SDK 37.1, which is not installed. Pin stable Compose BOM 2025.08.01 for the M0 build against SDK 37.0; reassess the latest compatible BOM in M1. Do not suppress dependency SDK validation.

## XP correction — 2026-12-08

The owner requires earned XP to come from imported Google Health statistics, not from tapping Join. Joining now only enrolls; existing click-based completions become enrollments with no reward. Removed the prefilled 1,250 XP. Current balance remains zero because no production health adapter exists. The UI keeps the existing layout/themes and identifies rewards as awaiting import. This correction does not implement or claim working Google Health integration.

Future scoring must use consented, eligible imports, capped rewards, deduplicated records and server-authoritative transactions. No highest-score rankings, exercise-volume escalation or rest penalties. Recovery scoring and exact stat-to-XP rules remain pending; do not invent a clinical score or use sensitive measurements competitively. Historical references above describe the initial M0 checkpoint and are superseded by this correction.

2026-12-09 — Native Canvas charts and custom navigation icons avoid adding a chart runtime dependency. Bundle requested OFL fonts from https://github.com/google/fonts (source paths ofl/spacegrotesk, ofl/inter, ofl/jetbrainsmono). No cloud font loading.

Host screenshot rendering is opt-in with -PstrideScreenshots=true. The standalone 0.0.1-alpha16 screenshot plugin supports the pinned AGP 9.4, but is no longer maintained; it is test tooling only. Migrate to AGP 9.5+ test suites when upgrading the build system. Followed https://developer.android.com/studio/preview/compose-screenshot-testing for configuration. No production APK dependency on screenshot-validation-api/ui-tooling. Static renders are supplementary evidence, not animation or device-test results.


## Navigation preview — 2026-12-09

Use Navigation Compose 2.9.7 for independent main-tab state and nested settings. Keep order preferences synthetic-only until Room migration. Main routes expose stride://app/<route> deep links; no health payloads are accepted. DemoController separates preview fixtures from the Android ViewModel. Wide screens use a side rail; compact screens retain bottom navigation.


## Offline and health preview — 2026-12-09

After initial real-phone M1 inspection, the owner explicitly requested continuing app development and health permissions in specification order. Implemented the M2 Room foundation first, then a separate M3 foreground permission/reader slice. M1 regressions and broad accessibility coverage remain open. Room 2.8.5 uses Java annotation processing with Kotlin repository/coroutines; no KSP toolchain change. Real summaries never enter the synthetic database. Health Connect 1.1.0 is pinned stable. Google Health requires its separate OAuth setup; no connected-state simulation. Demo XP progression is intentionally excluded because the owner requires real imported statistics.


## Daily health history — 2026-12-10

Extracted a provider-neutral domain history importer and a Health Connect adapter. Reads are bounded to 7/30 local calendar days, use aggregate queries, preserve missing versus recorded zero, and never return partial history after revocation. UI shows provenance, record coverage and daily detail; imports remain in memory only. No background reads, encrypted persistent import store, cloud OAuth, or XP transaction ledger are claimed.


## Expanded health access - 2026-12-10

Owner requested all health data. Expose all 41 fitness/health record types available in the pinned 1.1.0 SDK with grouped granular read permissions and explicit select-all. Feature-gate optional provider APIs. Do not broaden to writes, background access, medical-resource APIs or cloud authorization. Provide bounded paginated record availability for all allowed types; keep steps/sleep daily aggregation separate. Counts do not represent measurements and never award XP. Full metric values, newer SDK types and protected persistence remain future work.


## Offline squad conversation - 2026-12-10

Continue the unfinished M2 interactive social experience before full backend work. Add one local squad thread with seeded fictional members; never simulate remote delivery or awards. Use schema v2 automatic migration to preserve existing offline records. Replies retain IDs and display deletion tombstones rather than copied deleted text. A stable composer UUID deduplicates retries; clear the draft only on exact-ID acknowledgement. Six isolated SQLite checks execute generated migration and DAO SQL; Android lifecycle verification remains separate.


## Challenge participation preview — 2026-12-11

Continue M2 by replacing the static Compete list with category filters, joined-only browsing and nested quest details. Explain pending verification without fabricated progress, eligibility thresholds, results or reward transactions. Enrollment removal is scoped to one quest and has no XP/health-permission side effects. No custom-challenge or multiplayer completion is claimed.


## Collection preview — 2026-12-11

M2 adds a proposed achievement catalogue with original Compose vector artwork and category filtering. All achievement rewards remain locked pending verified scoring. Three profile frames are explicitly free starter cosmetics, not achievements or XP rewards. Equipped starter frame is an appearance preference, persists locally and resets with the demo. Domain allow-list rejects unknown/locked frames, including stale saved values.


## Update overview — 2026-12-12

Owner requested a visible overview for every update, including minute visual/text changes. Implement a bundled offline release catalogue and full-page overview before the main app after onboarding/upgrades. Continue or Android Back acknowledges the installed version; process recreation without acknowledgement still shows it. Keep acknowledgement preferences separate from resettable demo preferences. Manual Profile history never changes progression. Version-match test requires new releases to include a catalogue entry. Retrospective entries describe recorded preview scope and explicitly separate limitations from completed work.


## Friendly competition drafts — 2026-12-12

Owner explicitly wants competition among friends. Add local planning for solo, one-versus-one and team-versus-team without pretending there are connected friends or live results. Fixed category-specific participation rules cannot be replaced with physiological/volume rankings. Daily cap is a proposed 1–10 game-point maximum, not an exercise target or implemented scoring policy. No XP rewards are configurable yet. Dates are planning dates, inclusive 1–90 days; past dates remain editable because these are unscheduled drafts. Team participants have explicit A/B assignments. Full cooperative/seasonal/custom formats, invitations, aggregation/ties and server scoring remain later work.


## 0.12.0 checkpoint — 2026-12-12

0.12.0: owner connected Supabase; inspected and used the empty active project in STRIDE organization. No new paid infrastructure. Only publishable configuration enters the client. Online account/friend data is explicitly separate from demo people/feed/chat/challenges. Local health saving is explicit, encrypted AES-256-GCM using AndroidKeyStore, at most one daily aggregate snapshot, no backup or upload. Main-tab exit now passes through the draft discard guard. Draft enum keeps stored Teams value for compatibility, with Squad vs squad label and three new formats.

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

Use one shared scoring window for all room matchups to avoid extra data disclosure and activity incentives. Prioritize removal on membership loss over immutable historical standings. Require at least four recorded days per week for descriptive comparisons. This is a display threshold only.

## 0.16.0 — 2026-12-13

Use 50 XP once per qualifying date as a provisional personal participation rule. Keep the device ledger separate from server rewards, protected with its own Android Keystore key. No ranking by volume. Keep historical route IDs for compatibility. Separate demo entry points from the main tabs.

## 0.17.0 — 2026-12-13

Use one primary action on Home and the bottom bar for all other destinations. Keep navigation IDs stable. Move offline samples to Profile and separate account settings from online interactions. Make the full release notes accessible from a compact overview. Use the real account composable for the signed-out Friends screenshot. Health Connect remains unavailable in the host renderer.

## 0.18.0 — 2026-12-13

Use local original campaign art with native selectable controls and text drawn separately. No photos of actual users or remote image requests. Seven days use the same date ledger as the personal XP view. The Health graphic is decorative and conveys no physiological score.

## 0.19.0 — 2026-12-13

Kept the sports design. Authentication now distinguishes invalid credentials, unconfirmed email, delivery restrictions, validation, disabled signups and rate limits. Unknown server text stays hidden. Registration switches to Sign in if email confirmation is needed. Confirmation links still require a return to Friends. Signup responses containing a valid session follow the existing secure session path. Email and password keyboards, overview, unit tests, README and handoff updated.

Private GitHub repository https://github.com/gmanideepreddy07-code/STRIDE uses remote main. Local master retains full history. Local github-main publishes a snapshot and follow-up commits with the workflow saved at docs/android.yml.example because the Git credential cannot publish active workflows. Never force-push master over main. Keep local stride.properties private. Backend credentials and signing keys excluded.

Production work still open includes external email delivery setup and owner login testing, real two-device acceptance, trusted provider verification for competitive XP, background sync, full social feed and squads, seasons, remaining tournament formats, release signing and QA.

## 0.20.0

Use averages across recorded dates only. Compare XP totals independently. Do not infer proprietary readiness or cardio load from other measurements. Share one selected summary through the accepted friendship with explicit confirmation.

## 0.21.0 — 2026-12-13

Combine first-launch setup and release detail. Keep Android consent user-initiated. Read only XP categories by default for routine imports when available. Compute a receipt against the saved date ledger, preserve existing reward rules, and keep shared summaries distinct from local reset.

## 0.22.0 and 0.22.1 · 2026-12-13

Return to the root on tab selection. Preserve custom order. Use a shared accessible selector for sections and authentication. Keep search local and match old terms. No cloud, permission or scoring changes.

## 0.23.0 · 2026-12-13

Make Compare the launch destination while preserving tab order. Aggregate friendship-scoped reads locally. Explicit selection and one confirmation fan out to independent recipients. Never forward another member’s results.

2026-12-16 — Face to face comparison: show you against one friend or the friend average instead of every friend in every chart. Health results are never ranked. Only XP has places. Home may read pinned stats but never shares or marks updates as seen.

2026-12-16 — At a glance redesign, approved by the collaborator from a clickable prototype. Three tabs, because most tasks crossed two of the old five. One line design for every stat so it is learned once. Two person colours only, because more did not stay distinct for colour-blind readers. The usual range is the middle half of recorded days, so a single unusual day does not move it. This replaces the six-theme and AMOLED editorial direction in AGENTS.md and the master specification. The owner should confirm and update those rules.

0.39.0 reads Google Health on the phone, without a server, so no raw health data reaches the backend. Google Health takes precedence per day and metric over Health Connect; sources are never summed. A night is attributed to its wake date for both sources. Below 100 users no Google verification is required; above that, restricted-scope verification and a yearly assessment apply.

2026-12-16 — Daily face-off: the owner asked for more competitive, daily features. This narrows the earlier rule that health results are never ranked. Two friends may now win or lose a day on steps and sleep, but each is scored only against their own 30-day average. Raw numbers are never compared, steps above the average add nothing, a rest day keeps half the points, no XP is awarded and there is no ranked list across friends. Playing is a tap each time, never automatic. Week runs and badges count saved days, where sleep alone is enough. The reminder is opt-in and never mentions runs or losing anything.

2026-12-17 — All stats on Today, requested by the owner, so comparing no longer needs the Friends tab. Friends are shown side by side without places or winners. Sharing is automatic after one clear question per account, because results sent one at a time left comparisons empty. Nothing is sent before a yes.

2026-12-17 — The weekly recap states changes without praise, so a rest week never reads as a loss. No home-screen widget yet: it would show health numbers outside the app.

0.46.0: Groups are removed from the client only, so no stored data is deleted. Challenge XP is a server ledger, 50 once per member, stat and day, whatever the target, so harder targets are never worth more. Targets are fixed presets. Only challenge XP and saved-day XP are ranked; health readings are never ranked. A friend's result up to seven days old is shown with its date, and differences are calculated only for identical dates. Notifications poll instead of using a push service, so there is no paid infrastructure and no device token on the server; each person opts in. Home is for people, Today is for your own day.

0.47.0: The Relay needs no group object: each person's relay is their own legs plus their friends' legs, so removing Groups stays final and only direct friends are visible. A leg compares someone only with their own usual, is capped at one a day and never removed for a missed day, so there is no reward for overdoing it and no penalty for rest. The week's length is fixed when it starts. The server counts legs and pays 50 XP once a week through the existing challenge ledger; whether a usual day was reached is decided on the phone, so legs are device-reported. Passing the baton is a button, so nothing is sent without a tap.

0.48.0: The owner asked for a configurable relay, so it is now an explicit object with invitations instead of a weekly one made of all friends. Settings have no edit action on the server. Each person finishes their own runs, so nobody loses a reward because a teammate stopped. At least one rest day per full week is required, extra runs earn nothing, and the reward is the same for every length and distance, so there is no reason to overdo it. The phone checks the distance and sends only the days, so distance stays private; a modified app could still cheat.
