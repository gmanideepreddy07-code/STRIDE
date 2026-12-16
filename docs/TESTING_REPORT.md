## 0.34.0-github (37) | 14 December 2026

Live at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.34.0-37. GitHub Actions 49299060570 succeeded. Both public asset hashes matched the signed local files and the updated privacy notice is live. Owner uses STRIDE-legacy.apk. ADB found no connected phone. Last confirmed installed build 35.

Compare highlights new results by period using account-specific keyed fingerprints on this phone. Opening an update follows the existing sharing choices. Rolling seven-day milestones count combined saved days without bonus XP. Named bars show exact values, partial coverage and absence. Friend IDs distinguish duplicate names across pages. Compact shortcuts replace empty charts. Compare uses one toolbar. Home now wraps all seven days and large text wraps activity, challenge and collection controls. Fixed missing Android package info handling and the lifecycle-dependent blank sign-in preview. Added four native previews including a mixed group and double text. In-app What's New and public notes updated. See ../STRIDE-0.34.0-overview.html.

96 JVM checks and nine chat-storage tests passed. Rendered 48 Compose previews including all five tabs and seven themes. Inspected contact sheets and rechecked fixes. Baselines refreshed, not a device interaction pass. An initial combined lint run hit an Android tooling error. Serial release builds and lint passed, zero errors, 30 warnings, two hints. Both APKs passed signing and identity checks. Pending live phone installation, TalkBack, two-way friend testing, Google Health verification and live imports, server-verified daily XP and longitudinal group history.

# Testing report — 2026-12-09

0.29.0 · Debug assembly, release bundle, unit tests, lint and host screenshot generation succeeded. 78 tests passed, zero lint errors and 25 warnings. APK signature verified. Inspected all seven comparison palettes and Apple Profile. No live social writes or health reads.

0.28.0 · 78 tests passed. Debug and release bundle build succeeded. Lint had zero errors and 25 warnings. A001T installed and confirmed 0.28.0, cold launch 866 ms. No live data or OAuth sign-in tested.

0.27.0 · Debug assembly, release bundle, unit tests, lint and screenshot generation completed. 78 JVM tests passed, including a PKCE challenge vector and expiration handling. No lint errors, 25 warnings. APK v2 signature verified. Installed over existing A001T app and confirmed version 29 and 1066 ms cold launch. No private data read, new permissions granted or login attempts. Live Google settings reported disabled.

0.24.0 · 73 JVM tests passed including tied places and missing XP. Lint had 19 warnings and no errors. APK v2 verified. A001T confirmed code 26, overview and three-tab Compare landing page. No real health reads or sharing tests.

PASS: assembleDebug test lint :app:updateDebugScreenshotTest -PstrideScreenshots=true. Final build completed in 1m 19s. Package app.stride.demo, version 0.2.0-m1-preview, versionCode 3, minimum API 29, target 37.

PASS / up-to-date: five domain JUnit tests (zero failures/errors/skips). Tests cover XP boundaries, zero unearned starting XP, configured pillar reward equality, large integer balances and rejection of negative XP. Domain behavior was unchanged in this UI update.

PASS: lint with zero errors and eight dependency-version notices. No baseline or suppressed lint checks. Optional experimental screenshot tooling emits its documented setup warning.

GENERATED AND INSPECTED: five native host-rendered analytics previews, including light theme and sleep at 1.5x text. Corrections made after visual inspection are described in VISUAL_REVIEW.md. Snapshot comparison validation was not run; this is the initial reference set.

NOT RUN: device installation, Compose interaction/instrumentation tests, animation playback, system motion preference switching, TalkBack, tablet/all-theme/full-destination checks, wearable integration, OAuth, backend/RLS, multiplayer, performance or CI on GitHub.

Debug signing is separate from a production release identity. Production release signing is not configured. No internet/health/location/contacts permissions or real health imports are introduced by this update.


## Navigation preview — 2026-12-09

Version 0.3.0: assembleDebug test lint and updateDebugScreenshotTest succeeded in 3m 40s. Five existing domain tests passed/up-to-date; lint reports zero errors and nine warnings. Debug APK signature verified with apksigner. Twelve additional native host renders inspected. No new instrumentation or screenshot comparison run. ADB lists no phone; user is enabling USB debugging. Device validation remains open.

## Physical phone check — 2026-12-09

Nothing Phone (3a) Lite / A001T authorized over USB. Installed version 0.3.0 successfully and launched app.stride.demo/app.stride.MainActivity (cold start reported 925 ms, single observation, not a benchmark).

Verified through visible UI hierarchy: all five tabs open; Activity-to-Sleep selection changes the chart; navigation settings open; moving Home later changes both the settings list and bottom bar; Android Back returns to Profile; the changed order survives force-stop/relaunch. Restored original tab order and left Home open. Existing Mono theme and quest enrollments were preserved. XP remains zero.

Visually inspected physical-device screenshots of Home, Activity, Sleep and navigation settings. Other captures are evidence only, not a complete visual review. Screenshots are in ../STRIDE-0.3.0-device-checks. No reset, deep-link, TalkBack, full theme matrix, motion timing or performance acceptance performed. M1 remains in progress.


## Offline and health preview — 2026-12-09

0.4.0 final assembleDebug test: BUILD SUCCESSFUL in 57s; existing five domain tests passed/up-to-date. APK signature verified. Initial lint stalled in source-comment UAST scanning and was canceled; fresh run pending. Phone disconnected before updated APK installation, so Room seed/migration/reset/persistence, local posting and Health Connect allow/deny/read/revoke behavior remain unverified on device. No real health records read.


## Health history checkpoint — 2026-12-10

Final 0.5.0 build command: assembleDebug test lint :app:updateDebugScreenshotTest -PstrideScreenshots=true; successful in 2m 17s. Eleven domain tests pass (six HealthHistoryTest, five ProgressionTest). Lint zero errors, ten app warnings plus four core:data warnings. Signature verified. No production health records read. Room runtime and real permission tests still need the phone. Earlier canceled lint has been superseded by this completed run.


## 0.6.0 expanded health access - 2026-12-10

- assembleDebug test lint :app:updateDebugScreenshotTest -PstrideScreenshots=true: passed in 1m 50s.
- 17 unit tests passed: existing 11, five pagination tests (empty tokens, cap, empty records, revocation after page, repeated tokens), one SDK-permission/manifest contract test covering all 41 types and read-only scope.
- Lint: zero errors; app 10 and core:data 4 existing dependency/catalog warnings.
- AllHealthAccessPhone host render inspected at 360dp with font scale 1.3: category controls and wrapped labels readable. This is a synthetic preview, not permission acceptance.
- apksigner verify passed. APK SHA-256: 0e9cdc60359befc0bbfdf4f56d070ebc37a8a5e0be5a7b0472a2922ddc0939a4.
- A001T connected; adb install -r succeeded and explicit Profile deep link returned Status: ok. App not visible in app-filtered UI hierarchy afterward; awaiting owner unlock/open. No permissions granted, no health history read, no real health screenshots taken.
- Permission grants, partial denials, optional feature availability, provider record reads and revoke/disconnect behavior still need device verification.


## 0.7.0 offline squad conversation - 2026-12-10

- assembleDebug test lint :app:updateDebugScreenshotTest -PstrideScreenshots=true: passed in 2m 32s.
- 21 JVM tests pass; new tests cover whitespace rejection, length bounds and multiline preservation.
- Six isolated SQLite fixture tests pass against generated migration and DAO queries. No production or health database copied.
- Lint: zero errors; 10 app and 4 core:data dependency/catalog warnings remain.
- SquadConversationPhone host render inspected at 360dp/1.3x font: composer, fictional/owned messages, reply excerpt and controls readable.
- APK signature verified; adb upgrade installation succeeded on A001T and Squads deep link returned Status: ok. App-filtered UI dump showed no STRIDE nodes; no phone interaction success claimed.
- Pending: unlocked-device draft/save/reply/reaction/delete/back/relaunch, existing-data migration and keyboard tests. No actual health records or remote messages read/sent.


## 0.8.0 challenge participation — 2026-12-11

Full assembleDebug/test/lint/host render build passed in 2m 59s. All 21 JVM tests pass; seven isolated SQLite checks pass, including repeated leave and rejoin while preserving other enrollments and posts. Lint reports zero errors and 14 dependency/catalog warnings. QuestDetailsPhone inspected at 360dp/1.3x font with readable content and controls. APK signature verified. SHA-256: 1fa217899b797e11452cdb4188e978361b31f4b1b33f473e96d5bc04510c3b9a. Phone disconnected: no install or device interaction checks performed.


## 0.9.0 collection preview — 2026-12-11

Full assembleDebug/test/lint/screenshot build passed in 3m 15s; 23 JVM tests pass, including two frame access/fallback tests. Lint zero errors with 14 existing dependency/catalog warnings. CollectionPhone host render inspected at 360dp/1.3x font. Signed APK installed on A001T. Device verified: collection/inventory navigation; preview Signal leaves Orbit equipped; equip Signal; force-stop and relaunch shows Signal on Profile; restore Orbit; locked Constellation shows no equip action; hardware Back returns to Profile. XP remains zero. Inventory screenshot inspected. No real health data accessed. Filtering, all palettes, maximum font size and TalkBack remain outside this device pass.

Navigation correction from device inspection: nested collection/settings, squad chat and quest details now retain Profile, Squads and Compete tab selection respectively. Rebuilt after the correction.

Final navigation-fix build/test/lint passed in 1m 56s and was installed. Final APK SHA-256: 1ae81eb7eac21ed80c545946d0e9c6ee5869db065582770b3be7ac78f14516f1. Collection screen screenshot saved for parent-tab review. Earlier inventory screenshot predates the navigation fix.
Final collection device screenshot confirms Profile remains highlighted on the nested collection screen.


## 0.10.0 update overview — 2026-12-12

- Full assembleDebug/test/lint/updateDebugScreenshotTest build passed in 2m 48s. 27 JVM tests pass (three new release-policy/catalogue tests and one installed-version/catalogue contract).
- Lint zero errors; 10 app plus 4 data dependency/catalog warnings. No new database/schema changes.
- UpdateOverviewPhone host render inspected at 360dp/1.3x font; readable title, numbered changes and exit button.
- APK signature verified; SHA-256 67f0f3a225b4d91df17729676053696fd6dcf2a784eb22be2fe726640810b868.
- Installed on A001T. Automatic overview shown on upgrade; force-stop before acknowledgement restores notice; Continue reaches Profile deep link; force-stop/relaunch after acknowledgement no longer opens notice. Manual What's New link opens history, 0.9.0 expands, and hardware Back returns to Profile. Expanded-history device screenshot inspected; Profile highlighted.
- Preserved theme, tab ordering, Orbit and zero XP. No health access granted/read. Did not reset owner data to test reset behavior. Fresh install and automatic-notice Back path remain device-test gaps; policy covered in unit tests and reset separation inspected in code.


## 0.11.0 challenge builder — 2026-12-12

Build assembleDebug/test/lint/updateDebugScreenshotTest succeeded (final cached verification: 2m 10s). 32 JVM tests and nine isolated SQLite migration/storage checks pass. Lint: zero errors, 14 existing dependency/catalog warnings. Builder and team review host previews inspected at 360dp/1.3x font. APK signature verified. Authorized ADB check returned no connected devices; 0.11.0 installation and phone create/save/relaunch/edit/delete acceptance remain pending. No real health records accessed.

Five new domain checks cover format/participant rules, duplicate names, date bounds, team membership and cap/name limits. Two new SQLite checks cover draft update identity and scoped deletion. SQLite checks execute generated migrations on host SQLite; they are not Android instrumentation tests. Screenshot references are generated previews, not device acceptance. APK SHA-256: a49462b4d67eb0e6b698e99a8464d9ca7a1b62f1ab67cd585de5b79356d21283

## 0.12.0-connected-preview (13) — 2026-12-12

Installed on A001T preserving data. Account & friends uses Supabase email auth, profile editing, opt-in requests, accept/decline/cancel, remove and block. Sessions stay in memory. Added optional Android Keystore encrypted steps/sleep snapshots, all six draft choices and unsaved tab guard. See backend/README.md for configuration, SMTP restriction and remaining work.

Build/test/lint/renders passed in 3m02s. 39 JVM, 9 SQLite and 18 rolled-back pgTAP checks passed. Lint had 14 warnings and no errors. Verified APK signature, upgrade overview, account form, Compete and discard prompt on device. Keep editing verification interrupted by approval usage limit. No actual private history or signup tested. SHA-256 ef1d6da2b3b68420d24b0b7a2e1323a9cb4e543c939b0543b7318ed2661a9073.

## 0.13.0 — 2026-12-13

Android build, lint, JVM tests and screenshot generation passed in 3m06s. 39 JVM tests passed and Supabase passed 33 transactional checks. Signature verified. Installed with adb install -r on A001T and confirmed versionCode 14. Two-device UI/real sign-in and scoring remain unverified. APK SHA-256 377ebabe4f6b59e21541330feb2b3e1237626dd51a82491536ae09573551af2a.

## 0.14.0 — 2026-12-13

Supabase hosted transactional test suite passed 55/55 with synthetic fixtures rolled back. Checks include participant-only totals, duplicate and future slots, denied client XP operations, private reward history, server-only award idempotency, opt-in leaderboard visibility, chat join/read restrictions, message ownership and block behavior. Final Supabase security scan had no findings. The test server award used synthetic data only. No real XP was issued. Enlarged-font DuelScorePhone inspected. Real-device account restoration and two-person scoring/chat, provider permissions and foreground pause/resume need owner acceptance.

Final build/test/lint/host render passed in 2m48s. 41 JVM tests passed. Lint reported zero errors and 14 warnings. Signed debug APK verified and installed preserving data on A001T. Installed version 0.14.0-scorecards-preview (15) confirmed via package manager. Device interactions, signup, email delivery, real imports and two-phone flows still need verification.

## 0.15.0 — 2026-12-13

Build, JVM tests, lint and Android host screenshot generation passed in 3m40s. 45 JVM tests passed including new weekly coverage, missing dates, zero handling, local timezone, permission and incomplete-day cases. Lint had 0 errors and 14 warnings. All 64 database tests passed with rollback after applying migration 20261213053705. Supabase security advisor reported no findings. APK v2 signature verified. Installed with adb install -r preserving app data on A001T. Android confirmed 0.15.0-cups-preview (16) and cold launch returned OK in 1202 ms. No real health records, real invitations or two-user interaction tests were used.

## 0.16.0 — 2026-12-13

Final build, tests, lint and screenshot update succeeded in 3m02s. 50 JVM tests passed including five private XP tests. Lint reported zero errors and 14 warnings. APK v2 signature verified. Installed preserving data on A001T. Android confirmed version 0.16.0-journey-preview (17) and a successful cold launch in 1052 ms. No actual personal health import or two-phone interaction test. Previous 64 SQL tests were not rerun for this client-only update.

## 0.17.0 — 2026-12-13

Build, unit tests, lint and host rendering succeeded in 3m24s. 50 JVM tests passed. Lint reported zero errors and 15 warnings including use of configuration height for the compact ring. APK v2 signature verified. Installed in place on A001T. Package manager confirmed 0.17.0-focus-preview (18). Cold launch returned OK in 806 ms. No real sign-in, provider import, TalkBack or multiplayer interaction tests performed in this pass.

## 0.18.0 — 2026-12-13

Build, test, lint and host screenshot generation succeeded in 3m08s. 50 JVM tests passed. Lint had zero errors and 14 warnings. APK v2 verified. Installed preserving data on A001T, confirmed 0.18.0-track-preview (19) and cold launch OK in 1230 ms. No live password submission, real import or two-device test performed.

## 0.20.0 — 2026-12-13

Build, JVM tests, lint and screenshot generation passed in 2m48s. 56 JVM tests passed, 0 lint errors and 14 warnings. 70 pgTAP tests passed with rollback. Signature verified. Installed preserving data on A001T, Android confirmed 0.20.0-compare-preview (21) and cold launch OK in 950 ms. 0.19 was built but superseded before installation. No live sign-in or two-phone sharing test.

## 0.21.0 validation — 2026-12-13

Final debug build, tests, lint and screenshot generation passed in 3m26s. 60 JVM tests passed including four receipt cases. Lint reported zero errors and 14 warnings. APK v2 signature verified. Installed preserving data on A001T. Package manager confirmed 0.21.0-daily-preview (22) and Android reported a 1123 ms cold launch and foreground activity. The filtered accessibility dump did not return expected control labels. First-run interaction, TalkBack, real imports and two-phone flows remain unverified. No database changes or SQL rerun.

## Navigation preview 0.22.0 and 0.22.1

0.21.0 on A001T opened FRIENDS under Compete and stayed there after a second tap. Updated with adb install -r to 0.22.0, verified code 23 and launched in 954 ms. Used filtered UI labels to check Find to Friend requests, Settings to Health permissions, Health root, Friends, Compare to Challenges to Group challenges, switching through Settings back to Compare, repeating Compare inside Group challenges, and Home. No credentials, permissions or live sharing used. Existing tab order survived.

Both debug builds ran test, lint and Compose screenshot generation. Final 66 tests passed including six task search tests. Lint reported zero errors and 14 warnings across modules. APK v2 signature verified. No backend tests rerun. Signed-out and first-run layouts inspected through fixtures. Updated to 0.22.1 with adb install -r. Verified code 24, 841 ms cold launch and the new overview on A001T.

## 0.23.0 · 2026-12-13

Gradle assembleDebug test lint and screenshot generation passed in 2m33s. 71 tests including five FriendBoard cases passed. Zero lint errors, 14 warnings. Verified APK v2 signature, installed with adb install -r on A001T, confirmed code 25 and 861 ms cold launch. Opened the update overview and verified Compare, Challenges, Send friend request, View requests and sample fold in the empty state. No social writes or health reads. Three-account delivery remains untested. No backend changes or SQL tests in this checkpoint.
