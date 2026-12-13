# Known issues at the M0 checkpoint

- This is a foundation preview, not the complete STRIDE application. M1 through M9 remain open.
- No emulator or physical device is available: installation, navigation interactions, persistence after process death, layout, accessibility and screen-size compatibility are not runtime-verified.
- Bundled fonts, custom navigation icons and reduced-motion configuration are implemented in the M1 preview. Adaptive tablets, Navigation Compose and full accessibility testing remain M1 work.
- Sample charts contain fixed synthetic values; day selection changes the displayed values, but these are not production analytics. Recovery measurements and provider scores are unavailable.
- Demo preferences are synthetic-only; Room, encryption, Hilt and StateFlow repositories remain pending.
- No actual accounts, health permissions, sync, networking, friends, chat, backend, tournaments, seasons, notifications or widgets exist yet.
- No signed production release. The debug APK is development-signed only.
- Newer dependency versions exist. Pins were chosen for installed SDK compatibility; update deliberately with build and UI regression checks.
- Gradle reported that libandroidx.graphics.path.so could not be stripped and packaged it unchanged. No release size optimization has been performed.
- Performance, real-device wearable compatibility and provider eligibility are unverified.


## Health history checkpoint — 2026-12-10

0.5.0 limitations: no connected test phone for Room/permission runtime acceptance; no protected persistent real-health store or background sync; no Google Health OAuth credentials/backend; no XP reward ledger. Only the 7/30-day in-memory Health Connect foreground reader is implemented. M1 full theme/accessibility acceptance and later feature milestones remain open.


0.6.0 expanded health access: detailed measurements/charts still cover steps and sleep only; other categories show bounded source-record counts. Newer SDK types, medical documents and exercise route maps are not supported. Mindfulness is experimental in the pinned SDK and feature-gated. Real-device permission/record/revocation checks remain pending; no health records were collected during development.


0.7.0: conversation is a single local demo squad thread. Real messaging, direct messages, block/report/moderation, delivery/read receipts, attachments and notifications remain unimplemented. History uses 50-message increments rather than a production paging source. Device UI/keyboard and Android database migration checks remain pending; host SQL tests are isolated fixtures.


0.8.0 challenge details remain an offline participation preview. No verified progress, dates, results, custom builder, multiplayer or scoring is implemented. Phone lifecycle and navigation interaction checks remain separate from host renders and SQL fixture tests.


0.9.0 collection is a design/interaction preview. Achievement criteria are provisional and all achievements remain locked. Only free starter profile frames can be equipped. Seasonal rewards, earned entitlements, unlock animations and live achievement history remain unimplemented.


0.10.0: update overviews are bundled release notes, not an over-the-air update/download service. A new APK still needs to be built and installed. Back/Continue acknowledges the current version; killing the app before acknowledging intentionally shows it again. Historical entries cover recorded changes; runtime upgrade/deep-link/reset checks require a connected phone.


0.11.0: challenge builder is local planning only. Solo/friend duel/two-team drafts supported; names are placeholders. No live events, invites, scoring, tie handling, XP or other three formats. Dates use YYYY-MM-DD text entry. Back confirmation covers builder Back and Android Back; navigating via main tabs may leave an unsaved editor without that confirmation.


## 0.12.0 checkpoint — 2026-12-12

0.12.0 resolves main-tab unsaved challenge exit gap. All six choices are local planning only; rewards/results/invites are still absent from draft engine. Connected friend foundation lacks persistent sessions, refresh/recovery/deletion, realtime, pagination above 100 and two-device acceptance. Health vault has host cryptographic/format tests but real Android keystore/revocation acceptance remains pending; expiry cleanup occurs on next Health connections check, not while app is closed.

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

Room cups compare participation over one simultaneous week. No elimination brackets, team scoring, immutable results, automatic trophy or XP awards. Standings need manual refresh. Timing labels use the device clock and server time controls writes. Real accounts and Health Connect imports on two phones remain untested.

## 0.16.0 — 2026-12-13

Private XP cannot be transferred, recovered after uninstall or used in competitive ranking. Health Connect record origins are not verified. Test saved progress and deletion on hardware before public rollout. Backend sign-up delivery, two-account QA, trusted cloud XP, background sync, live feed and squad features, advanced tournaments, progression and release acceptance remain open.

## 0.17.0 — 2026-12-13

Host previews cannot check provider dialogs or exercise live accounts. Private XP remains local. Real imports, two-device competition, account email delivery, server verification and background sync remain open as in 0.16.0. The Home ring is decorative. Its center shows a starting level when no saved private XP exists.
