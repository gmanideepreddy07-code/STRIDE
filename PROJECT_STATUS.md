# Project status

## 0.20.0-compare-preview (21) — 2026-12-13

Compete now compares one accepted friend at a time. Select Day (yesterday), Week (seven days) or Month (30 days), all ending yesterday in local time. Read a private preview and confirm before sharing a specific metric and time window. The other friend shares independently. The glass-style panel uses a layered photograph, gradient and animated bars, with a reduced motion option. It compares only matching dates and spans. Swipe the metric row for XP. Refresh manually. Remove all your summaries for that friend with Stop sharing.

Sleep minutes, exercise session minutes and resting heart rate use daily Health Connect aggregates. Missing days are excluded. Native provider Cardio Load and Recovery scores are unavailable, so exercise and resting HR are labeled separately. Only XP has a leader. Saved private XP counts 50 once per eligible local date imported and saved via Health, with no volume bonus. No automatic background award. Totals are self-reported and do not change verified XP. On-device sign-in, health reads and two-friend acceptance still need owner testing.

Supabase migration 20261213105419 applied. Public compare_friend delegates to a guarded function with private tables and no direct client writes. Each friendship has at most one summary per sender, metric and span. The value, observed day count, end date and span persist until replaced, removed or friendship deletion. Revoking Android permissions, resetting private XP or clearing a local snapshot does not erase a shared summary. No automatic sharing or raw session uploads. All 70 pgTAP checks passed with rollback. The advisor flagged disabled leaked-password protection. No setting changes made.

Kept the sports design. Authentication now distinguishes invalid credentials, unconfirmed email, delivery restrictions, validation, disabled signups and rate limits. Unknown server text stays hidden. Registration switches to Sign in if email confirmation is needed. Confirmation links still require a return to Friends. Signup responses containing a valid session follow the existing secure session path. Email and password keyboards, overview, unit tests, README and handoff updated.

Private GitHub repository https://github.com/gmanideepreddy07-code/STRIDE uses remote main. Local master retains full history. Local github-main publishes a snapshot and follow-up commits with the workflow saved at docs/android.yml.example because the Git credential cannot publish active workflows. Never force-push master over main. Keep local stride.properties private. Backend credentials and signing keys excluded.

Production work still open includes external email delivery setup and owner login testing, real two-device acceptance, trusted provider verification for competitive XP, background sync, full social feed and squads, seasons, remaining tournament formats, release signing and QA.

Build, JVM tests, lint and screenshot generation passed in 2m48s. 56 JVM tests passed, 0 lint errors and 14 warnings. 70 pgTAP tests passed with rollback. Signature verified. Installed preserving data on A001T, Android confirmed 0.20.0-compare-preview (21) and cold launch OK in 950 ms. 0.19 was built but superseded before installation. No live sign-in or two-phone sharing test.

## Previous checkpoint 0.18.0

## 0.18.0-track-preview (19) — 2026-12-13

The Home ring was replaced with an edge-to-edge running cover, rank, saved private XP and a seven-date strip. The strip includes today in local time, dots for dates with saved XP and a subtotal if a ledger exists. Zero XP and level one are the starting display without saved progress. Import steps & sleep opens Health. Unsaved imports remain temporary and no server scores are included.

Original generated sprint and track artwork is bundled in app/src/main/res/drawable-nodpi for offline display. Friends, Compete, Profile, Welcome and the release overview use sports covers. Health has a decorative animated waveform unrelated to readings. Midnight now uses orange and charcoal. Updated headings, selection colors and controls across themes. No changes to scoring, permissions or backend. The simplified navigation from 0.17 remains in place.

Latest owner preference is to keep the sports design. The email confirmation flow requires returning to Friends and choosing Sign in after verification. The Android client does not consume the browser confirmation session. A password grant after confirmation still needs owner testing. Do not request credentials. Other production gaps from 0.17 remain open.

Build, test, lint and host screenshot generation succeeded in 3m08s. 50 JVM tests passed. Lint had zero errors and 14 warnings. APK v2 verified. Installed preserving data on A001T, confirmed 0.18.0-track-preview (19) and cold launch OK in 1230 ms. No live password submission, real import or two-device test performed.

## Previous checkpoint 0.17.0

## 0.17.0-focus-preview (18) — 2026-12-13

Home now shows a single animated contour ring, date, starting level or saved private XP, and one Health action. A shorter ring fits compact phones. The custom wordmark, rounded navigation and settings rows retain theme and reduced-motion choices. The main tabs no longer display sample content. Find fictional examples under Profile → Sample screens → Browse demos. The draft builder remains local in Compete.

Health shows connection status, quick access or import depending on permissions. Permissions, saved history, daily details, category counts, disconnect and privacy options expand on demand. Import history replaces Read my history. Friends separates sign-in from registration and people from rooms and duels. Profile → Account opens editing directly. Compete links to Friends and a protected duels page when signed in with a profile. Appearance contains theme and motion settings. What’s New shows a short summary with all release details and history available on demand. No change to scoring, Android permissions, storage formats or server data.

Remaining work includes trusted provider verification, real email and two-device acceptance, background sync, live social content, full tournament and seasonal systems and release QA. See the previous checkpoint for private XP behavior.

Build, unit tests, lint and host rendering succeeded in 3m24s. 50 JVM tests passed. Lint reported zero errors and 15 warnings including use of configuration height for the compact ring. APK v2 signature verified. Installed in place on A001T. Package manager confirmed 0.17.0-focus-preview (18). Cold launch returned OK in 806 ms. No real sign-in, provider import, TalkBack or multiplayer interaction tests performed in this pass.

## Previous checkpoint 0.16.0

## 0.16.0-journey-preview (17) — 2026-12-13

Today now opens with a custom animated sunrise and contour landscape, saved personal progress when enabled, and direct paths to Health, Friends and Compete. The illustration follows the theme and motion preference. Health and Friends replace Analytics and Squads labels while preserving navigation IDs and saved order. The former feed, charts, squad, collection and quest samples are behind explicit demo controls. Compete links to live Friends and the local draft builder. Profile groups settings and shows paired theme swatches. Welcome, tabs, privacy text, overview and back labels were revised.

Health → Connect steps and sleep → choose Android permissions → Read my history. Manage all permissions opens the full picker. Private XP appears before charts and the overview. A date with positive allowed steps or sleep minutes earns 50 private XP once, regardless of volume. A missing day or zero adds nothing. The calculation uses Health Connect local dates within 30 days of import. A monthly subtotal, level, rank, progress bar and dated awards are available. New imports compute temporary totals automatically. Keep my private XP opts into an encrypted union of dates that survives new imports and can be shown on Home. Saved history alone cannot grant XP. Reset private XP and in-app Disconnect remove the ledger. The ledger is independent of the optional expiring snapshot.

Private XP is device-wide, independent of online accounts and unsuitable for competitive verification. It does not validate provenance or exclude manually entered provider records. Timezone changes can alter date boundaries. No date or XP submission to the backend. Existing server XP remains separate. No new database migration.

Updated onboarding, inline import feedback, sign-in form order, What’s New, consent and reset copy. Remaining work includes external email delivery, real multi-account acceptance, Google Health/Fitbit cloud verification, competitive XP, background sync, account management, full social feed, squads, seasonal and tournament formats and release QA.

Final build, tests, lint and screenshot update succeeded in 3m02s. 50 JVM tests passed including five private XP tests. Lint reported zero errors and 14 warnings. APK v2 signature verified. Installed preserving data on A001T. Android confirmed version 0.16.0-journey-preview (17) and a successful cold launch in 1052 ms. No actual personal health import or two-phone interaction test. Previous 64 SQL tests were not rerun for this client-only update.

## Previous checkpoint 0.15.0

## 0.15.0-cups-preview (16) — 2026-12-13

Compete now links to Account & friends. Open a joined room and choose Room tournaments. Hosts open Activity or Sleep registration and start a shared seven-day event after two or more players opt in. The owner can cancel registration. Players can withdraw while open or active. All joined room members see standings, shared ranks, optional pair comparisons, local finish times and up to 12 recent cups. Every pair compares the same totals over one simultaneous window. Refresh standings manually.

Analytics links to Health connections. Import steps or sleep to see scrollable animated bars, day selection, accessible day labels and separate zero and missing values. A 30-day import enables average comparisons over two consecutive seven-day windows before the import date. Each requires at least four observed dates. Averages exclude missing dates and include recorded zeroes. Charts stay on the device.

Cup sync is manual and requires confirmation. A positive step or sleep total in a 24-hour window qualifies once. The server receives a day index and event identifiers. Room membership removal deletes that entry and its points even for past cups. Scores are device-reported participation only. Verified XP still requires trusted provider evidence.

Still outstanding for production are external signup email delivery, two-account phone testing, Google Health/Fitbit provider verification and automatic XP, background sync, account lifecycle and moderation, live feed and squad replacement of sample content, full tournament formats, season and progression systems, wider analytics and release QA. See FEATURE_MATRIX.md for scope.

Build, JVM tests, lint and Android host screenshot generation passed in 3m40s. 45 JVM tests passed including new weekly coverage, missing dates, zero handling, local timezone, permission and incomplete-day cases. Lint had 0 errors and 14 warnings. All 64 database tests passed with rollback after applying migration 20261213053705. Supabase security advisor reported no findings. APK v2 signature verified. Installed with adb install -r preserving app data on A001T. Android confirmed 0.15.0-cups-preview (16) and cold launch returned OK in 1202 ms. No real health records, real invitations or two-user interaction tests were used.

## Previous checkpoint 0.14.0

## 0.14.0-scorecards-preview (15) — 2026-12-13

Profile → Account & friends now includes encrypted refresh-token persistence, retry/forget and renewal, a verified-XP board with opt-in friend visibility and tied ranks, private XP history, mutually accepted friend rooms, and shared weekly scorecards. The Home profile, feed and Squads tab remain the fictional demo. The online features are separate.

Chat supports 2–8 mutual friends, up to five rooms per owner, explicit join/decline, latest 50 messages, 15-second polling while open, owner room deletion, leaving, author-only message deletion and report recording. Block or unfriend removes shared room access for nonowners in the affected pair. Historical messages can remain. Reports require human review. No push notifications or staffed moderation service.

Activity and Sleep use explicit Health Connect import or opt-in foreground sync while Account & friends is open. The server sees the duel and qualifying 24-hour slot index, never step totals or sleep minutes. Both participants see totals. Accepted events allow one point per elapsed or current slot, up to seven. Missed windows have no penalty. Recovery is unscored. A modified client could falsely report participation. Treat points as unverified. The server-only 50 XP operation needs independently verified import evidence before invocation. No production verifier is connected, no client can award XP. The leaderboard shows verified awards only. Removing a friendship cascades to duels and day markers. Disconnecting Health Connect stops new reads but does not remove shared points.

Applied Supabase migrations 20261213052055 and 20261213052452. All 55 pgTAP checks passed in a rolled-back transaction and the final security advisor had no findings. No personal health history, real invitations, emails or user chat messages were used in testing.

Final build/test/lint/host render passed in 2m48s. 41 JVM tests passed. Lint reported zero errors and 14 warnings. Signed debug APK verified and installed preserving data on A001T. Installed version 0.14.0-scorecards-preview (15) confirmed via package manager. Device interactions, signup, email delivery, real imports and two-phone flows still need verification.

Remaining priorities include SMTP for external addresses, real signup and two-phone acceptance, trusted provider integration, background sync, recovery eligibility, chat pagination/moderation, account recovery/export/deletion, team events, analytics and release QA. No claim of complete M2–M9 acceptance.

## Previous checkpoint 0.13.0

## 0.13.0-duels-preview (14) — 2026-12-13

Profile → Account & friends now supports shared seven-day Activity, Sleep or Recovery invitations for accepted friends. The recipient can accept or decline. The host may withdraw a pending invitation. Either participant can end an accepted week. Refresh manually to see replies. History shows the latest 100 with local deadlines. Removing/blocking a friend clears shared challenges. One open week or invite per pair, one new invitation per sender per friendship per 24 hours. Week starts on server acceptance. No scores, XP, health uploads or automatic updates. Compete drafts remain local.

The Supabase migration 20261213051309 was applied. All 33 transactional pgTAP checks passed, including invite deduplication, stranger denial, privacy, acceptance, leaving, cooldown, withdrawal, decline and blocking. No security findings from Supabase. Test accounts rolled back. No real invites sent.

Android build, lint, JVM tests and screenshot generation passed in 3m06s. 39 JVM tests passed and Supabase passed 33 transactional checks. Signature verified. Installed with adb install -r on A001T and confirmed versionCode 14. Two-device UI/real sign-in and scoring remain unverified. APK SHA-256 377ebabe4f6b59e21541330feb2b3e1237626dd51a82491536ae09573551af2a.

Next: verify email delivery and two signed-in phones, confirm Android Keystore and health lifecycle with owner consent, add persistent sessions, implement trustworthy import verification before awarding XP. Online team events, realtime messaging, full Google Health cloud integration, analytics and release QA remain open.

## Previous checkpoint 0.12.0

## 0.12.0-connected-preview (13) — 2026-12-12

Installed on A001T preserving data. Account & friends uses Supabase email auth, profile editing, opt-in requests, accept/decline/cancel, remove and block. Sessions stay in memory. Added optional Android Keystore encrypted steps/sleep snapshots, all six draft choices and unsaved tab guard. See backend/README.md for configuration, SMTP restriction and remaining work.

Build/test/lint/renders passed in 3m02s. 39 JVM, 9 SQLite and 18 rolled-back pgTAP checks passed. Lint had 14 warnings and no errors. Verified APK signature, upgrade overview, account form, Compete and discard prompt on device. Keep editing verification interrupted by approval usage limit. No actual private history or signup tested. SHA-256 ef1d6da2b3b68420d24b0b7a2e1323a9cb4e543c939b0543b7318ed2661a9073.

## Previous checkpoint 0.11.0

Current checkpoint: 0.11.0-challenge-builder-preview (versionCode 12), 2026-12-12.

- Added local solo, friend-versus-friend and team-versus-team challenge drafts from Compete.
- Name, description, category, three original banners, participant placeholders, team assignments, dates and proposed daily participation cap; validation, review, save/edit and confirmed delete.
- Room schema v3 migration preserves existing data; stable IDs update drafts without duplicates. Nested builder keeps Compete selected. Builder/system Back warns about unsaved edits; main-tab switching is a known gap.
- Updated in-app release overview, Compete wording, screenshot fixtures, validation/storage tests and both complete plain-text handoffs.
- These are local plans, not live competitions. No invitations, connected friend identities, points, XP or result computation are added.

Validation: Build assembleDebug/test/lint/updateDebugScreenshotTest succeeded (final cached verification: 2m 10s). 32 JVM tests and nine isolated SQLite migration/storage checks pass. Lint: zero errors, 14 existing dependency/catalog warnings. Builder and team review host previews inspected at 360dp/1.3x font. APK signature verified. Authorized ADB check returned no connected devices; 0.11.0 installation and phone create/save/relaunch/edit/delete acceptance remain pending. No real health records accessed.

Artifacts: ../STRIDE-0.11.0-debug.apk, checksum and source ZIP. SHA-256: a49462b4d67eb0e6b698e99a8464d9ca7a1b62f1ab67cd585de5b79356d21283

Next: install and exercise draft lifecycle on the reconnected phone; finish offline challenge formats and acceptance, protected health persistence/diagnostics, then account/backend and live friend competition. M2/M3 and the full app remain incomplete.

## Previous checkpoint: 0.10.0

Current checkpoint: 0.10.0-update-preview (versionCode 11), 2026-12-12.

- Implemented the owner's What's New request: full-page overview after onboarding/upgrades, Continue/Android Back acknowledgement, versioned history from Profile and expandable older entries.
- Bundled offline notes cover features, visual/text changes, fixes and unfinished work, from 0.1.0 through 0.10.0. No automatic APK download service is claimed.
- Version acknowledgement uses separate preferences so demo reset does not clear it. No XP or health side effects. New ReleaseVersionTest requires installed version metadata to match the latest catalogue entry.
- Added Profile button, accessible section headings, top/bottom exit controls and a large-font render. Updated the full cross-model text handoff and maintenance instructions.

Validation: assembleDebug/test/lint/host renders passed in 2m 48s. 27 JVM tests pass; lint zero errors and 14 existing dependency/catalog warnings. Host preview inspected at 360dp/1.3x font. APK signature verified. Installed on A001T preserving data: overview appears after upgrade; restart before dismissal shows it again; Continue reaches original Profile deep link; restart after acknowledgement goes straight to Profile; What's New link reopens history; 0.9.0 entry expands; hardware Back from history returns to Profile. Existing Orbit, Mono theme, tab order and zero XP retained. Real health data untouched. Reset/new-install/automatic-Back behavior is not device-tested.

Artifacts: ../STRIDE-0.10.0-debug.apk, checksum, source ZIP, ../STRIDE-0.10.0-device-checks/release-history.png. SHA-256: 67f0f3a225b4d91df17729676053696fd6dcf2a784eb22be2fe726640810b868.

Next: custom challenge configuration and broader offline acceptance, then protected real-health imports/diagnostics and backend/live social/multiplayer per the master specification. M2/M3 and production features remain incomplete. Keep the release catalogue and both handoff copies current on every change.

## Previous checkpoint: 0.9.0

Current checkpoint: 0.9.0-collection-preview (versionCode 10), 2026-12-11.

- Profile → Achievements & inventory: six original vector badge previews with rarity/category labels and filtering. All achievements remain locked; criteria are provisional.
- Three explicitly free starter frames: Orbit, Signal, Ripple. Preview separately from equip; equipped frame persists and appears on Profile. Future seasonal item has no equip control.
- Domain allow-list rejects locked/unknown frame IDs and safely restores stale preferences. Demo reset restores Orbit. No achievements, XP or seasonal ownership are fabricated.

Validation: full build/test/lint/host renders passed in 3m 15s. 23 JVM tests pass; lint has zero errors and 14 existing dependency/catalog warnings. Collection host render inspected at 360dp/1.3x font. Installed and checked on A001T: Profile → collection → inventory; Signal preview does not equip, equip updates Profile, force-stop/relaunch preserves Signal. Restored Orbit, checked locked Constellation has no equip control, and hardware Back returns to Profile. XP remains zero; no health records accessed. Inventory device screenshot inspected.

Artifacts: ../STRIDE-0.9.0-debug.apk, checksum, source ZIP and ../STRIDE-0.9.0-device-checks/inventory.png. SHA-256: 1ae81eb7eac21ed80c545946d0e9c6ee5869db065582770b3be7ac78f14516f1.

Next: custom challenge configuration, broader M2 device/accessibility acceptance, protected health imports and diagnostics, then backend/live social/multiplayer in milestone order. Earned unlocks, showcase/history, seasonal entitlements and unlock animations remain open. No claim of full M2/M3 completion.

## Previous checkpoint: 0.8.0

Current checkpoint: 0.8.0-challenge-preview (versionCode 9), 2026-12-11. Continuing M2 functional offline features in specification order.

- Compete now has Activity/Sleep/Recovery filters, a joined-only view and explicit empty states.
- Nested quest detail screens explain participation, rest-friendly rules, pending data verification and pending rewards without invented percentages, results or eligibility thresholds.
- Local join, confirmed leave and rejoin persist through Room. Leaving affects only the chosen enrollment; no health permissions or XP change.
- Existing health access and offline chat are retained. This is not the full custom-challenge/multiplayer engine.

Validation: full build, 21 JVM tests, seven SQLite checks and host rendering passed. Lint has zero errors. Detail render inspected at 360dp/1.3x font. APK ../STRIDE-0.8.0-debug.apk signature verified. See docs/TESTING_REPORT.md. Phone was disconnected during this checkpoint; no installation or device interaction verification claimed.

Next unfinished work: offline achievements/inventory and custom challenge configuration, full device/accessibility acceptance, protected health imports and diagnostics, backend/account setup, live social and multiplayer. XP remains zero until eligible real imports and server-verified deduplicated rewards exist. Track partial scope honestly in FEATURE_MATRIX.md.

## Previous checkpoint: 0.7.0

Current checkpoint: 0.7.0-social-preview (versionCode 8), 2026-12-10. Continuing M2 functional offline social experience in master-spec order, after the owner's health-access expansion.

Implemented:
- Squads → Open squad conversation, with back navigation and existing motion preferences.
- Room-persisted local squad messages, replies, heart reactions, owner-only deletion with tombstones, and 50-message history increments.
- Clear local-only labels: no simulated delivery, automated replies, read receipts, moderation or XP.
- Composer trims/validates text (1–1000 characters), retains drafts on storage errors, and clears only after the exact message ID appears in the saved snapshot. Stable draft IDs prevent duplicate retries.
- Room schema v2 adds demo_messages through generated automatic migration from v1. Existing tables are preserved; reset also clears/reseeds chat. Real health records remain separate and unpersisted.

Verified: full build/test/lint/host rendering succeeded in 2m 32s. 21 JVM tests and six isolated SQLite checks passed. Lint: zero errors, 14 existing dependency/catalog warnings. 360dp/1.3x-font chat render inspected. APK signature verified; upgrade installation on A001T succeeded. App not visible to filtered UI checker; keyboard, navigation and Room lifecycle on the phone remain unverified. No health records read.

Deliverables: ../STRIDE-0.7.0-debug.apk, hash file, source archive. APK SHA-256: 4e5ddab269a9676c9f9c80a9a2a106e66deca7e9ccd31a6e51875325350848cf.

Next: unlocked-device verification of squad conversation, reply/delete/relaunch and health permission screen; continue offline challenge details, achievements/inventory, then protected health import persistence and diagnostics. Full M2/M3 acceptance, backend, live social delivery, multiplayer, release signing and final QA remain open. Keep XP at zero until real eligible imports and server-authoritative deduplicated scoring exist.

## Previous checkpoint: 0.6.0

Current checkpoint: 0.6.0-health-preview (versionCode 7), 2026-12-10. Expanded foreground Health Connect access at the owner's request.

- 41 health/fitness record classes from SDK 1.1.0, with 38 distinct read permissions.
- Explicit Select all supported data, grouped categories and individual permission controls. Nothing starts selected; Android consent is always required.
- Optional planned-exercise, skin-temperature and mindfulness types are feature-gated. Shared permissions use one control.
- Private 7/30-day paginated overview counts source records for every allowed type; up to 10,000 per type with a visible + if truncated. Counts are not physiological measurements or deduplicated totals.
- Existing steps/sleep daily aggregates remain. Read checks access around every page and before publishing, clears results on leaving/backgrounding, and protects displayed summaries from screenshots. No raw records are persisted or logged.
- No real health access or XP is simulated. XP remains zero pending eligible real imports and server-authoritative deduplicated scoring.

Validation: assembleDebug, test, lint and screenshot rendering passed in 1m 50s. All 17 unit tests pass; lint has zero errors and 14 existing dependency/catalog warnings. Enlarged-text access preview inspected. Signed debug APK installed successfully on the authorized A001T phone; STRIDE was not visible to the UI checker, so permission acceptance and real reads remain unverified. See docs/TESTING_REPORT.md. Full medical documents, exercise routes, newer SDK types, protected persistent imports, background sync and Google cloud OAuth are outside this checkpoint.

Previous checkpoint details (0.5.0):

Current checkpoint: 0.5.0-health-preview (versionCode 6), 2026-12-10. M2 offline foundation plus an initial, separate M3 Health Connect permission/foreground-reader slice. The owner explicitly directed further app/health work after the initial M1 device inspection. M1 accessibility and complete visual-matrix acceptance remain open; do not claim all milestones complete.

Implemented in this checkpoint:
- core:data Room 2.8.5 module with exported schema v1: fictional profiles, posts, enrollments, daily steps/sleep, seed marker.
- Transactional deterministic seeding, legacy enrollment/cheer migration, serialized IO operations, and reset/reseed.
- Local post composer (280 characters), cheer toggles, owner-only delete, loading and retry states.
- Main Analytics gets fictional daily history from Room. Appearance/tab preferences remain in SharedPreferences.
- Profile → Health connections: availability detection, separate unchecked steps/sleep choices, Android permission launcher, rationale activity, permission status, disconnect, and an explicit 7/30-day daily aggregate read action with progress.
- Real health summary state is separate from the demo database, cleared on leaving/backgrounding, and screenshot protection is enabled while a real summary is displayed. No automatic reads or uploads.

XP correction remains: no tap rewards or fabricated imported XP. XP stays zero until eligible real imports and server-authoritative, deduplicated scoring are implemented. Local Health Connect permission is not Google Health cloud authorization.

Validation:
- assembleDebug test lint :app:updateDebugScreenshotTest -PstrideScreenshots=true succeeded in 2m 17s. Eleven domain tests pass: five progression tests plus six history tests for missing/zero, DST windows, scope/idempotence, revocation, cancellation and progress/range limits. No database instrumentation tests yet.
- Signature verified with apksigner. APK ../STRIDE-0.5.0-debug.apk.
- SHA-256: 5b9fc52789a6894ea884bbd739f8dc73d2dd963110cd536e3663625f1d2dce57.
- Fresh lint completed: zero errors; ten app warnings and four core:data warnings for dependency versions/catalog use. No checks suppressed.
- Two native host health-history renders inspected at 400dp and 360dp/1.5x font. These use explicitly synthetic fixtures, not real records. No new device screenshots or runtime permission acceptance.
- Phone remains disconnected; 0.4.0/0.5.0 have not been installed on the test phone. Installation, Room persistence, posting, permissions, reads and revocation are not device-verified for this version yet. 0.3.0 had verified five tabs, Sleep selection, Back, tab ordering and persistence.

Next: reconnect the authorized phone, install 0.6.0, verify offline persistence and the consent screen. Health data choices belong to the phone owner; never automatically grant permissions or bypass eligibility. Then implement protected persistent imports, metric registry/cursors, diagnostics and the separately authorized Google Health OAuth adapter.

Remaining feature milestones: full offline messages/challenges/achievements/inventory, M3 historical/background synchronization and integration tests, M4 backend, M5 social, M6 multiplayer, M7 analytics, M8 refinement, M9 release. Supabase, Google Cloud OAuth, Firebase and release signing are not configured. No public push or paid service.

Environment: Android Studio JBR 25 (do not use PATH Java 8), SDK 37.0, build-tools 36.0.0, Gradle 9.6.0, work/gradle-home. Network/local-socket access is required for Gradle/ADB. See docs/OFFLINE_DATABASE.md and docs/HEALTH_CONNECT_SETUP.md for scope and setup.

Navigation correction from device inspection: nested collection/settings, squad chat and quest details now retain Profile, Squads and Compete tab selection respectively. Rebuilt after the correction.
