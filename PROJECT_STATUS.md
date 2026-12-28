# Project status

Development · Security & data-leak hardening (25 December 2026). OnlineAccount now clears in-memory health caches (HealthGlance, GoogleHealth, PhoneStats), PrivateHealthStore snapshots and personal XP, widget state (StrideWidget), cached recap PNG exports and URI grants (RecapShare.clearRecapExports), ChallengeAlerts job/notifications/seen state, Google PKCE state and per-account comparison/face-off preferences on sign-out and cross-account sign-in; PKCE verifiers are always cleared on cancelled, expired or failed callbacks, and offline logout errors no longer overwrite local sign-out status. ChallengeAlerts sets Notification.VISIBILITY_PRIVATE and adds clearOnSignOut. EveryoneChallenges calls SecureScreen unconditionally, and SecureScreen tracks FLAG_SECURE per Window via WeakHashMap. Release builds enable R8 minification and resource shrinking with ViewModel and Room keep rules in app/proguard-rules.pro. Added backend/migrations/20261225120000_security_hardening.sql (preserving relay route support from 20261225090000_relay_routes.sql) to hide non-friends and withhold teammates' legs, joined_day and finished flags from unjoined invitees in team_relay, prune unfriended guests from unfinished relays via a friendships delete trigger, rate-limit compare_friend('share') at 300 calls/min via stride_private.share_windows, and hide blocked authors' messages in circle('read'). Added lock-screen visibility and sign-out cleanup assertions in ChallengeAlertsTest and 11 pgTAP checks in backend/tests/security_hardening.sql. Verification: Gradle test -PstrideUiTests=true assembleDebug assembleRelease lintDebug passed (226 tests: 225 passed, one Windows FileProvider skip, zero failures/errors; lint 0 errors, 59 warnings, 2 hints). Both debug and minified, resource-shrunk unsigned release APKs built successfully. Repeat Gradle verification succeeded in 9 seconds with results up to date from the full local run. Isolated PGlite/pgTAP: all 10 suites, 203 assertions passed including 11 security hardening checks. Native PostgreSQL unavailable. Samsung Galaxy Tab A7 Lite was connected and authorized; minified release not device-tested because the installed production certificate differs from the local debug/legacy key and the release APK is unsigned. Pending: explicit approval and deployment of all six December 24–25 migrations, matching-signed minified release smoke test, real multi-account sign-out/switch verification, and versionCode/versionName and ReleaseNotes.kt update before the next distribution.

Documentation · README distinguishes public 0.48.0 from development features, covers all six pending migrations, updates Windows verification and signing guidance, and fixes the Today screenshot. Local links and image paths verified.

Development · Legacy server compatibility (25 December 2026). All five December 24–25 migrations are pending per owner. Relay setup shows Hyderabad to Goa alone and omits route until a nonempty response has recognized route values. Empty lists cannot distinguish versions. Block stale alternate selections. The guide and late invitations explain which days may count, including pre-join dates on older servers. Keep top-level schedule fallback and cap remaining submissions at zero when full. Missing deletion leaves the user signed in and data intact. Optional 404s clear unavailable reactions, challenges, XP board or relays independently. Refresh detects returning features. Check challenge completion and avoid promising duplicate relay XP. Clarify rate-limit and join errors. Updated known issues, relay screenshots and tests with simulated server responses.

Verification · 224 tests passed, one Windows FileProvider skip, debug build passed, lint 0 errors / 56 warnings / 2 hints. Five screenshot checks passed after reviewing and updating the guide and stale setup references, plus a Goa-only reference. Galaxy Tab A7 Lite component fixture with synthetic data rendered widget RemoteViews, streak and recap, generated a PNG and opened the chooser without sending. Launcher lifecycle, live accounts, late sync and production rollout remain unverified. No backend changes.

Development · Compare now shows preset reactions and Your turn for a selected friend and the latest received reaction per friend over 24 hours on refresh. No free text or push. New migration 20261225100000_friend_reactions.sql checks friendships and blocks, keeps mutes private, and limits each sender to one per friend per 10 minutes and 12 total per rolling day. Daily expiry is enforced on read and old rows are pruned on send. Profile deletion cascades. Gradle test, lint and assembleDebug passed with 196 tests, 56 warnings and 2 hints. One screenshot validated and 187 isolated pgTAP checks passed. Live clients, notification delivery and concurrent requests untested.

Development · Route selection now follows the plan through invitations, progress and destination-specific postcards. New migration 20261225090000_relay_routes.sql preserves the RPC and defaults old plans to Goa. Older clients display Goa regardless of route. Deploy before enabling new routes. Local Gradle test, lint and assembleDebug passed with 196 tests, 56 warnings and 2 hints. One screenshot validated and 177 isolated pgTAP checks passed. Live upgrades and physical-device sync untested.

Development · Home screen widget with a timestamp and tap to open Today. Uses existing foreground data when signed in, shows tied ranks only when sharing XP and hides yesterday’s values on the next widget refresh. Clears on session removal, account deletion and final widget removal. Local Gradle test, lint and assembleDebug passed with 197 tests, 56 warnings and 2 hints. Rendered and inspected the RemoteViews screenshot with synthetic data. All 172 isolated pgTAP checks passed. Launcher sizing, live sign-out and physical tablet delivery remain untested.

Development — Private workout streaks on feature/rest-day-streaks. Today counts synced workouts by local start day, including late arrivals. Missing days stay No data and other active days count. Review the last 31 days, mark or undo past rest days and reset with confirmation. Two rests per Monday–Sunday week preserve a streak. The third or later starts a new run. Dates persist beyond the read window encrypted on-device by account, with a separate signed-out history. Reset excludes dates through today. Added search terms, privacy text, tests and dark and large-text screenshot references. No new health permissions, backend changes, XP, sharing or release. Local Gradle test, assembleDebug and lint passed. 205 tests, 0 skipped, 56 lint warnings and two hints. Both screenshot checks and all 172 isolated PGlite checks passed. Not tested on a physical device with real providers, watch sync or Android Keystore.

Planning · docs/FCM_PLAN.md covers opt-in for social invitations, owner setup, data handling, costs, staging and polling fallback. No implementation or Firebase configuration. Implementation awaits approval. Local test, assembleDebug and lint passed on the unchanged app with 194 tests, 56 warnings and 2 hints. All 172 isolated pgTAP checks passed. No push delivery tested.

Development — Weekly recap sharing on feature/share-weekly-recap. Today → Last week → Share opens a protected image preview. Days saved starts selected. Sleep and step averages and face-off totals are opt-in each time. No friend names, previous-week details, uploads or new permissions. Android receives a read-only PNG from the private recap cache only after Share image. Added Compose and export tests and two screenshot references. No version bump or release. Local test, assembleDebug and lint succeeded with 197 passed, one Windows FileProvider skip, 56 warnings and two hints. Both recap screenshot checks and all 172 isolated PGlite checks passed. Linux CI covers FileProvider. Physical sharing to another app untested.

STRIDE 0.50.0-github (54) release candidate. Combines Home, inline comparisons and optional alerts. Updated version and release notes. Live migration verification, both signing variants, device checks and publication pending.

Development — Added independent opt-in Profile switches, notification channels and a periodic Android job for new GitHub app versions and missing data connections. Alerts open Profile or Data and permissions. One reminder per disconnection, cleared on reconnect. No health readings or uploads required. Gradle test with strideUiTests, assembleDebug and lintDebug succeeded including five alert tests. Real background scheduling, real provider permissions and update installation on tablet remain untested.

Development — Home / Friends shows comparisons inline for everyone or a selected friend, replacing both All stats buttons. Reuses the period, visibility settings and heart samples for zone calculations. Compare retains detail and sharing controls. Local debug build and lintDebug succeeded. 189 test results, zero skipped or failed. Physical tablet scrolling and real-account health readings remain untested.

Development — Home now groups Friends (default) and Today with a section switch. Four main tabs on phone and tablet. Existing Today links and reminder destinations retained. Added Compose coverage for switching and Save today visibility. Gradle test with strideUiTests and assembleDebug succeeded. Device navigation and notification launch remain untested. Separate from the signed 0.49.0 candidate.

STRIDE 0.49.0-github (53) release candidate. Includes PRs 11–14 for health permissions, claim limits and late joins, confirmed account deletion and CI. Updated version and What’s New. 188 local Android tests and 172 isolated pgTAP checks passed. Public version 0.48.0 (52) at preparation time. Pending live migration verification, signed package checks and publication.

22 December 2026 · STRIDE 0.48.0-github (52) RELEASED as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.48.0-52 with the owner's approval. The custom relay migration is live. STRIDE.apk (certificate b7e363fc...) SHA256 853564c6f97ea105ddfc036a8ee2ee75e67b71f108d2c95955c51e1cf791da09. STRIDE-legacy.apk (certificate 1e39edb2...) SHA256 d9ebb1854f6e3bb515b24955e7168b8e213296920919747c04f93f4dbbc0886a. Installed over 0.47.0 on the owner's SM-T225 with data kept. Checked signed in: Relay tab, tutorial, every setting, friend choice, real distance readable, no relay on other pages, no crashes. Not checked: starting, joining, counting or finishing a relay on a device, two accounts, runs only with a real workout, the in-app update, the legacy file on a device.

22 December 2026 · Branch feature/relay-together-48, 0.48.0-github (52), merged in PR 9 before release. The Relay has its own tab and is gone from Home, Today, Compare and Health. The owner chooses 7 to 30 days, rest days (at least one per full week, at most half), 1 to 21 km per run day, walks and runs or running workouts only, and which friends to invite. A started relay is locked: cancel, leave or start a new one. Runs count from real distance in Health Connect or Google Health, added when the Relay tab opens, for any day since the start. Friends see run days, never distance. Finishing your own runs gives a postcard and 50 XP. Needs backend/migrations/20261223090000_stride_custom_relay.sql, NOT RUN on the live project; until then the tab says it is waiting. The weekly relay() RPC stays for 0.47.0 phones. Includes the two-stroke S icons from main and an hourly update check. 180 tests passed, lint 0 errors, relay SQL 29/29 in PGlite with shims. Previews inspected in light, dark and double text size. Not checked: signed in on a device, real running workouts, two accounts.

22 December 2026 · STRIDE 0.47.0-github (51) RELEASED as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.47.0-51 with the owner's approval. It includes everything from 0.46.0 (50), which was never released on its own. Both server migrations (everyone challenges, relay) are live. STRIDE.apk (certificate b7e363fc..., stride-upload.p12) SHA256 424db507e8ece086f19c2784a71a3dceca338a349c1e0216ef9dbf68d22617ef. STRIDE-legacy.apk (certificate 1e39edb2..., debug.keystore) SHA256 252f6e9dd7d3c27f44d529f0557f7c5d5ad403d8f59af473f439b81cf258cd72. Public downloads verified. Installed over 0.45.1 on the owner's SM-T225, sign-in and saved days kept. Checked signed in: Home, Today, Compare for everyone and one friend, Challenges, leaderboard, requests, 1-on-1 weeks, The Relay card, its tutorial and question mark, no crashes. A first local build had the example server address; packaging now refuses it. Not checked: actually passing the baton or sending and claiming a challenge between two accounts, a real notification, the in-app update itself, and the legacy file on a device.

22 December 2026 · Branch feature/relay-47 (from feature/everyone-challenges-46 at e0f605e), 0.47.0-github (51), pushed with the owner's approval, NOT RELEASED. The Relay on Home: you and your friends carry one baton from Hyderabad to Goa each week. One leg per person a day for reaching the low end of their own usual steps or sleep (any reading until seven days are known), today or yesterday. The route is three legs per person for up to five people, fixed for the week. Finishing gives everyone who ran a postcard and 50 XP. Each person's relay is their own legs plus their friends', so friends can see different batons. One route so far. Optional notification when a friend passes the baton. Search, leaderboard text and notification wording updated. A four-step tutorial opens the first time the card appears, after the sharing question is answered; a question mark on the card opens it again.

Before release: apply backend/migrations/20261222100000_stride_relay.sql after 20261221090000_stride_everyone_challenges.sql. Without it the card is hidden. 176 tests passed including 26 host tests, debug lint 0 errors, relay SQL 19/19 in PGlite with shims (not the live project). Card and postcard previews inspected in light, dark and double text size. A signed-out copy opened, searched and followed the notification route on the SM-T225 tablet without crashes, then removed. A debug.keystore supplied by the owner on 22 December (certificate SHA-256 1e39edb2...) does not match the installed copy either, so it was not used. Not checked: the card or tutorial on a device, a real account, two accounts, or a real baton notification.

0.46.0 (50) source update on top of PR #7. The two-stroke S now appears on Home, welcome, launcher and notifications. Includes round and Android themed icons and a What's New entry. Kept the newer Everyone comparison and challenges. Original 0.45.2 Compare work is separate on feature/compare-logo-0452. Debug assembly and Gradle test passed. No device check or APK release. The challenges migration still needs verification before release.

21 December 2026 · Branch feature/everyone-challenges-46, 0.46.0-github (50), NOT RELEASED, NOT INSTALLED over the owner's copy. The branch was pushed to GitHub with the owner's approval at ffc90dc; the repository is public. Seven bug fixes followed on 22 December and were pushed with approval at e0f605e. Merges public 0.45.1 (49) with release/0.42.0-45 (Health Connect stats, invitations, last week summary) and new work. Groups, group chats and group challenges removed from the app; their server tables and rows are untouched. Challenge everyone: preset steps, kilometres or sleep, claim 50 XP, overall XP leaderboard. Compare opens on Everyone with all stats, then yesterday, 7 or 30 days, or one friend beside you. Home and Compare accept a friend's result up to a week old and show its date. 1-on-1 weeks simplified. Signed-out Challenges explains itself; Home without readings has one Connect your health data button; search and hints use the current tab names. Home's old All your stats grid and stat chooser from the 0.42.0 branch were dropped in favour of the 0.45.1 Home. New Today tab: steps, sleep, today's challenges, weekly goal, last week and face-off. Home keeps the circle, friends and everything waiting for an answer. Optional Challenge notifications check about every 30 minutes with JobScheduler (off by default, no push service, no health values), reusing the encrypted refresh credential under a shared lock. Demo tools folded in Profile.

Before release: apply backend/migrations/20261221090000_stride_everyone_challenges.sql to Supabase, or Challenges shows as unavailable. Sign with the key that matches the installed copy (certificate SHA-256 b7e363fc...); this machine's debug key (d590a565...) cannot update it in place. Notifications can be delayed by Android battery limits. Results are device-reported.

22 December fixes: a second target for the same stat and day no longer promises XP; friend, challenge and invitation data refreshes on every return to the app; stats are read again on return in Challenges and Compare; Save today problems show under the button; Home no longer tells connected people without readings to connect; upcoming steps and distance challenges no longer mention waking up; notifications are not repeated and each server refusal has its own message.

163 tests passed including 18 host tests. Debug lint 0 errors. Migration tested in PGlite with shims (everyone_challenges 18/18, identity_friends 70/70), not on the live project. Challenges, Compare and Home previews inspected. A separate signed-out copy (app.stride.demo.preview) was walked through on the owner's SM-T225 tablet in portrait and landscape without crashes, then removed. Notification settings, the permission prompt and opening a page from a notification were checked on the tablet too. The Today tab, notification pages and repeated leaving and returning were checked signed out on the tablet on 22 December without crashes. Not checked: the refresh on return with a signed-in account, signed-in use on a device, a background check with a real account, or challenges between two real accounts. On installed 0.45.1, Compare opened on cardio load, which no friend shares, so only the owner's result showed.

21 December 2026 · 0.45.1-github (49) released as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.45.1-49. Stronger dot glyphs and matching decimal and thousands separators. Scaled-down unit labels for points, hours and minutes. Friends and short banner headings use the display type. Longer titles have more room. Update overview now separates version, header and body, with compact text. No changes to privacy, data or scoring.

144 tests passed including six host UI tests. Debug lint 0 errors, 47 warnings and 2 hints. Reviewed native preview renders. Installed 0.45.0 then 0.45.1 over 0.41.0 on A001T, confirmed launch, retained first install timestamp and matched installed APK hash. No live Google sync or two-account validation. Both signing certificates, package, versions and client settings verified. Draft digests and both public downloads verified. SHA256 STRIDE.apk 7AACC4C2A0162F06FFDB42B309568828950F3EC515B88302D5158FCB324BAFF7, STRIDE-legacy.apk 9750F4E6CB1B5F97B1E05E5CFF636F942A0DDE824236328F061E01E9C7EE16BB. Overview STRIDE-0.45.1-overview.html.

21 December 2026 · Local STRIDE 0.45.0-github (48). Added the original 5×7 Stride Matrix typeface for the wordmark, main headings, primary Home and dashboard readings, personal Compare totals and Health chart values. Numeric spans leave labels, separators, other scripts and units in Inter. Above 115% font scaling Inter is used throughout. Standard Compose Text remains selectable by accessibility services. No data, XP, permission or sharing changes.

144 tests passed including 6 Robolectric UI tests. Debug lint reported 0 errors, 47 warnings and 2 hints. Reviewed completed Home, Compare and Health renders and confirmed the double-text fallback. Host test dependencies opt in with -PstrideUiTests=true (Robolectric 4.16 from Maven Central and AndroidX Compose UI Test from Google Maven). Tests use synthetic data and Android API 35. Local overview STRIDE-0.45.0-overview.html, composite STRIDE-0.45.0-preview.png and signed legacy STRIDE-0.45.0-48-legacy.apk SHA256 3F025A3AD770C178E47FC7A75A113B7B0DEC9670A190F04B2BEFA02ADC7093E0 in preparation folder. No device install, live login, real friend exchange, hardware frame measurement, push or publication.

21 December 2026 · Local STRIDE 0.44.0-github (47) visual overhaul. First pass retained on checkpoint/stride-0.44-first-pass (4e48944). Shared shell now uses a neutral ambient background, aligned numerals, a moving tab highlight and separated panels instead of the track photo, runner banner and full-page glass frame. Real Home readings lead with a berry cardio load dot chart, lavender sleep and citrus steps cards. Friend rows, favourites, missing data and period selection remain. Compare separates the owner reading from friend bars, with reference ticks outside the XP ranking. Health uses coordinated accent lines and a scrubbable halo, controls before the chart, grouped summary and connections. Welcome, accounts, profile, privacy and update views use new banners, group headings and revised wording. Reduced motion snaps selection; no live blur. No backend, data model, XP or permission changes.

144 tests passed, including 6 Robolectric UI tests covering friend and group shortcuts, refreshing and favouriting, finding friends, chart scrubbing, restoring hidden readings, opening the app from release notes, and reaching Groups at double font size. Debug lint had 0 errors, 47 warnings and 2 hints. Reviewed final phone, large-text and tablet Compose renders. Checked 13 foreground/background colour pairs (minimum 6.07:1). Verified app.stride.demo version 47, non-debuggable with the expected legacy certificate. Host test dependencies opt in with -PstrideUiTests=true (Robolectric 4.16 from Maven Central and AndroidX Compose UI Test from Google Maven). Tests use synthetic data and Android API 35. Local overview STRIDE-0.44.0-overview.html, composite STRIDE-0.44.0-preview.png and signed legacy STRIDE-0.44.0-47-legacy.apk SHA256 C95BD192C13D7DFBB24F3F17DA020B486DB05E27908FA87789635281AA33EC48 in preparation folder. No device install, live login, real friend exchange, hardware frame measurement, push or publication.

21 December 2026 · Local STRIDE 0.43.0-github (46). Home still compares only cardio load, sleep and steps. The starred favourite from Compare now appears first, without changing account or reading indices. Expand a friend to set or remove that favourite or open All stats for that person. The group shortcut still opens everyone. Both use the selected period. Home remembers a supported range on this device. The focus hint now sits beside You at standard text size. The Friends header shows the last successful read time, or a partial-load message, alongside read-only Refresh. Re-entering Home after midnight checks for a new day. Compare sharing settings, XP, backend and permissions unchanged.

138 unit tests passed. Debug lint 0 errors, 43 warnings, 2 hints. Regenerated screenshot references and visually checked phone, 2x text and tablet Home previews using fictional data. Verified the non-debuggable APK, package, version and existing legacy certificate. STRIDE-0.43.0-46-legacy.apk SHA256 2F6933F4F23365EECEC4DA30363455D6177162938FC5FE65943B02B8C1D5DE49. Local overview STRIDE-0.43.0-overview.html. No device install, live account test, Git push or publication in this session.

19 December 2026 · Local STRIDE 0.42.0-github (45). Home now opens first. Your circle shows only cardio load, sleep and steps for you and each friend, with an expandable list, daily averages for 7 or 30 completed days or yesterday, matching dates, coverage and missing states. Select a tile for focus and personal history, a friend for full-period differences, or Edit to hide individual columns locally. Named rows, mini trends, personal reference ticks, reduced motion, stacked large text and compact date labels. Compare all stats opens the full group with the same period. Find friends leads to account management with a neutral Back label. Personal dashboard below, daily face-off collapsed. No changes to sharing choices, server, permissions or XP. Public version remains 0.41.0 (44).

135 unit tests passed. Debug lint had zero errors, 47 warnings and 2 hints. Regenerated Compose previews and reviewed Home at phone, 2x text and tablet sizes using fictional data. Verified legacy certificate, app ID, version and non-debuggable flag. A001T disconnected during build. Verified local STRIDE-Home-45.apk (SHA256 8F0A199FCC626B4C2654A60A0E1A2AC74B7A8067DEC5BC3098224708AAD85955). In-place install pending. Live two-account comparisons remain unverified. Local overview STRIDE-0.42.0-overview.html in preparation folder. No public release or Git push.

19 December 2026 · STRIDE 0.41.0-github (44) published as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.41.0-44 via the GitHub Releases API after local signing and draft digest checks. Both public files downloaded and verified. SHA256 STRIDE.apk e77b3a6a66450e2ae5c4e86da56d3494448a0867fd9359f6cc5df6aeb7807b9d, STRIDE-legacy.apk 79500cef895b7383fa1fe44ee80a3d3faf9820db44b601617c5878c78ca32e95. No workflow changes. Source on feature/spatial-android-43. Compare starts on Load with named bars, plus steps, sleep and XP shortcuts. Today has a seven-complete-day cardio load card, coverage, missing states, access shortcut and group comparison. Uses heart rate in Health Connect. Manual load sharing remains available in Details even with general auto-sharing on. No expanded sharing consent, new permissions, database or XP changes. 134 unit tests passed, lint 0 errors, 46 warnings, 2 hints. Regenerated preview references and inspected sample layouts. Verified legacy and release package IDs, versions, certificates, non-debuggable builds and client configuration. Installed over build 43 on A001T, hash and original install time verified. Phone locked at launch. Live two-account results and the device walkthrough remain unverified. Local overview STRIDE-0.41.0-overview.html in the original preparation folder.

19 December 2026 · 0.40.0 (44), NOT RELEASED. The face-off question and Data and permissions now say Compare, Settings, Sharing, matching the renamed button. Wording only. Tests, lint (0 errors) and preview checks passed.

19 December 2026 · Documentation only. README in both repositories refreshed: 0.39.0 released, 0.40.0 awaiting release, new screenshots, Google Health setup, automatic sharing and Sharing check. STRIDE-updates README gained its missing 0.39.0 notes. Update the waiting wording in both when 0.40.0 is published. No app change.

18 December 2026 · Branch release/0.40.0-44, 0.40.0 (44), NOT RELEASED. Merges feature/spatial-android-43 (redesign and sharing patch) into main at 986773f (Health Connect stats, invites, weekly recap, stat choice). The new heart card on Today now reads Health Connect as well as Google Health. Build number is 44 because private 43 builds are already installed and would not be offered another 43. Why phones saw no update: the newest public release is still v0.39.0-42. Run 50289581275 was build-only, and the signing workflow has no STRIDE_* secrets yet, so it cannot sign or publish. 137 JVM tests passed, lint 0 errors, 47 warnings, 2 hints, release build passed, previews regenerated. Walked Welcome, Today, step goal, Health, You and Sharing check signed out on an API 34 emulator without a crash. Not checked: signed-in sharing between two accounts, the Compare page signed in, landscape on a device, TalkBack.

18 December 2026 · Compare first, local 0.40.0 (43) on the original track background. Compare is the launch screen and central tab. Stats, Challenges and Groups are separate. The profile and update shortcut sits beside friend requests. Named animated bars compare everyone or a selected friend over yesterday, 7 or 30 days. Steps, Sleep and XP are shortcuts. More lists 22 stats. XP alone sorts by score. Partial data, zero and unavailable readings are distinct. Existing details, pinning and sharing choices remain. Updated onboarding, navigation labels, profile version check and What’s New. Android checks GitHub releases, not branch commits. Live feed v0.39.0-42 was behind local 43. Tested 133 JVM cases. Build passed, debug lint 0 errors, 46 warnings and 2 hints. Regenerated previews and inspected group, single, missing and large text examples. No live two-account test or public release. A001T disconnected before installation. Local artifacts STRIDE-Compare.html and STRIDE-Compare-43.apk are in the original preparation folder.

18 December 2026 · Local 0.40.0 (43) spatial follow-up. The native app now uses one stationary room image, translucent windows, updated light and dark colors, rounded buttons, mint selection pills, landscape rail, icon tiles, comparison cards and chart panels across Today, Friends, Health, setup, profile and detail routes. Updated release copy and ../STRIDE-Spatial-Android.html. No new data access. Verified legacy signature, package and non-debuggable build. 131 tests passed. Debug lint had 0 errors, 46 warnings and 2 hints. Regenerated screenshot references and reviewed examples including large type. Installed the full spatial update on A001T in place. Verified original install time, APK hash and foreground activity app.stride.MainActivity. Full navigation on this build still needs a device walkthrough. Source branch feature/spatial-android-43. No APK publication.

18 December 2026 · Local Android spatial dashboard on local/spatial-android-43, based on the phone-tested sharing patch, version 0.40.0 (43). Native Compose Today with a static room background, runner header, Save today, goal editor and animated steps ring, seven-day sleep and pulse or saved-day cards, XP comparison, updated phone navigation and empty-history guard. Default 10,000-step goal is local only and does not change XP. No web demo records, new permissions or server changes. Asset sources are the supplied HAVEN poster and https://images.unsplash.com/photo-1502224562085-639556652f33 . Installed the matching signed legacy APK in place, verified hash and install timestamp, checked dashboard controls, canceled goal editor, opened step chart and returned to Today. 131 JVM tests and 55 preview render cases, lint report 0 errors, 46 warnings, 2 hints. Preview images regenerated, not an independent screenshot validation. No GitHub push or public release. Outstanding two-account sharing test. See ../STRIDE-Spatial-Android.html.


## Sharing check patch · phone tested

18 December 2026 · Branch fix/sharing-check-43 patch for unreleased 0.40.0 (43). Based on b89cee4. Does not include the separate changes on main at 986773f. Original signed build on A001T showed Fix this for unanswered consent and missing outgoing data. Incoming results were older. Dismissing the prompt could prevent the switch reopening it. The patch reopens consent from Today or Review sharing without changing stored permission. Off/Optional and Waiting distinguish preferences and missing or stale data from errors. Updated hint, switch text, check time, account-specific failure state, final read handling, release notes and three previews. No server changes. 130 JVM tests, 55 preview validations passed, lint 0 errors, 45 warnings, 2 hints. Both patch APKs signed with existing identities and embedded configuration verified. See ../STRIDE-0.40.0-sharing-overview.html. Installed the legacy patch in place on A001T and verified its hash, original install date, sign-in and progress. Back followed by Review sharing reopened the consent prompt. Missing results showed Waiting. No sharing choice made. Large-text scrolling still needs a device check. APK release pending. Verify two-way results before requesting publication. Do not publish the patch as the unmodified 1f8238d build.
STRIDE-legacy.apk b7bfeaec26979cbd8b622330ff113488607c11b37231657568afbe5075ba14e1
STRIDE.apk 98da36ea17e66ab363834ccbf77f4670951f11ba6b6ad6621b71ed2627f4e1d0

## 0.40.0-github (43) | 17 December 2026 | NOT RELEASED

Today lists every stat (HomeStats.kt): Google Health values plus steps and sleep, over 1, 7 or 30 full days, next to matching friend summaries. Reading sends nothing. Automatic sharing (StatSharing.kt, OnlineAccount.keepShared) asks once per account, then sends every shareable stat and XP for 1, 7 and 30 full days to all accepted friends on open, on pull and every 15 minutes while open. It only sends what changed. Off stops the older per-stat and pinned sharing too, and Remove turns it off. PhoneStats.kt reads allowed Health Connect stats in bulk for phones without Google Health, so Today, Health, usual ranges and automatic sharing cover them. One source per stat: Google first, never mixed. TodayExtras.kt adds waiting invitations, a Monday to Wednesday recap (WeekRecap) and hiding stats on Today. Checked on an emulator with made-up Health Connect records: pulse, HRV, oxygen, VO₂ max and sleep stages matched the Compare reader. Exercise and distance could not be checked there, because Health Connect totals only count apps on its priority list. Sharing check (SharingCheck.kt, under You) shows account, health access, sending and each friend's results as dates and counts, never values. Cause of the empty comparisons: sharing used to send one stat for one period only when that stat was opened. The server is unchanged. Own cardio load and zones are not read on Today because they need extra Health Connect reads.

Tablet layout: bottom bar of 48 dp in portrait, 64 dp side bar only when the window is wider than tall. Today uses up to 1200 dp and two columns from 760 dp.

Tablet check of released 0.39.0 (Galaxy Tab A7 Lite, portrait): real Google Health data reads in all sections, all main pages open, no crash. Nothing was shared, accepted or changed. Not checked: automatic sharing between two real accounts, the consent dialog on a signed-in device, TalkBack.

## 0.39.0-github (42) | 16 December 2026 | RELEASED as v0.39.0-42 on 17 December

Google Health steps and sleep now feed Today, Health, Compare (steps and sleep only), Save today, XP and sync on open through readDays. GoogleHealth keeps 31 days in memory, refreshes after five minutes, clears when the app leaves the screen and stores only the connected choice. Google comes first; Health Connect fills missing days; never summed. Authorization is silent after consent. Connect card on Health and Data and permissions, with Refresh and Disconnect. The seven-day preview and its XP button are removed.

Health Connect sleep and stages now belong to the wake day instead of being clipped at midnight. This also changes which 24-hour slot a night matches in friend challenges. Challenges and the manual Health Connect import do not use Google Health.

Health access button: when every selected permission is already allowed, it opens Health Connect instead of doing nothing. If Android has stopped asking after repeated denials, the request can still return without a screen.

Tablet pass on 0.38.0 (Galaxy Tab A7 Lite, portrait, dark, no friends) found six smaller problems, fixed here: Access ticks mirror granted permissions and labels align left; all FilterChips share chipColors; What's new Back is at the top; system Back closes an open demo sample first; the draft builder says Back; singular step and floor, and the Find label matches Theme and motion.

Tested: 125 JVM tests, 0 failed. Lint 0 errors, 41 warnings. Landscape at 1340x800 was walked on the emulator (0.39.0) and the owner's tablet (0.38.0, three tabs) with no layout faults. Compose previews were refreshed for 17 intended changes. On an API 37 emulator, a synthetic 22:30 to 07:30 Health Connect night read 450 minutes the old way and 540 now. The connect card, Google sign-in launch and cancel, Access, What's new and demo Back were walked at tablet size.

Google Health categories: GoogleStats.kt maps 23 API types to stat codes; names were checked against Google's public v4 discovery file on 2026-12-16. Health lists the latest value of each with a chart. Compare uses Google for the codes it already had; the new codes are Health-only because the server check on comparison metrics rejects them. The Google Cloud project should list the health_metrics_and_measurements.readonly scope. Nutrition is not requested because the discovery file lists no nutrition read scope. Not yet tested with a real Google account.

Daily play (2026-12-16): DailyPlay.kt adds a daily face-off, step calls and a win record; WeeklyGoal shows week runs and badges; DailyReminder.kt is an opt-in local notification using AlarmManager. Face-offs reuse the existing comparison summaries (steps and sleep, 1 and 30 days), so the server is unchanged. Scores are worked out on each phone, give no XP and are not server verified. Only outcomes and calls are stored, in preferences.

Pull-down refresh on Today, Friends and Health rereads Google Health, Health Connect and friend data. It keeps the old values on screen and reuses health reads under 15 seconds old. On Compare it follows the existing share-on-refresh choice.

Checked on the emulator, signed out and without health data: reminder refused, allowed, delivered and rescheduled; pull-down refresh on all three tabs; no crash. Not checked: a real face-off between two accounts, a settled call on a device, refresh with real records, a reboot, TalkBack.

The privacy notice and home page were updated and published on 2026-12-16 (STRIDE-updates 8e340e1). Remaining release steps are in docs/DISTRIBUTION.md: add the measurements scope, then build and sign on the machine with the keys. Live Google data in these screens is untested here: this PC's debug key is not registered with Google.

## 0.38.0-github (41) | 16 December 2026 | RELEASED as v0.38.0-41

Branch feature/at-a-glance, built on feature/face-to-face. No signed APKs exist for 41. The machine that built this has neither upload key nor the original preview key, so the owner must build, sign and publish. See docs/DISTRIBUTION.md.

Three tabs: Today, Friends (Compare, Challenges, Groups) and Health. Profile and Find anything open from Today. Today shows a lane per person with one mark per saved day, a one-tap save, and sleep and steps against your usual range. Compare uses one line per stat: orange is you, blue is the person or average, grey dots are other friends, the grey band is your usual range. Health opens on day-by-day history. Import, saved copy, access and deletion moved to Data and permissions. Light, Dark and Same as phone replace seven themes. Removed tab reordering, the stock photos and two unused fonts.

Usual range is the middle half of your recorded days over the last four weeks, excluding today, and needs at least seven. Today, Health and Compare now read allowed steps and sleep while open, up to 30 days. This is held in memory, cleared when the app leaves the screen and never sent by reading. Sharing rules, permissions, XP and the backend are unchanged: no file under backend/ changed.

Tested: 115 JVM tests passed, 0 failed. 49 Compose previews match their references. Android lint: 0 errors, 33 warnings and 2 hints. Walked through on an API 37 emulator with fictional friends from a local stand-in server and sample Health Connect records, in light, dark and landscape. Opening screens and saving a day sent no results to that server.

Not tested: the live server, Google sign-in, upgrade from 0.37.0, TalkBack, a physical phone, or two real accounts.

## Unreleased, branch feature/face-to-face | 16 December 2026

Home and Compare use the Face to face layout. Home opens with friends, then you against your favourite (or first) friend, the shared milestone and your week. With no friends it shows one clear first step. Compare always has two sides: one friend, or everyone as your XP place and the average of friends with complete periods. Friends scroll sideways and keep one colour, replacing pages of three. XP standings are a list instead of rings. Refresh, Choose stats and Sharing sit under Options, with sharing status always visible. Challenge a friend directly from Compare.

Home now fetches the same friend summaries as Compare, once per visit if not already loaded. It sends nothing. Your steps, sleep or other stats are read on Home only if pinned. Home does not mark new results as seen. Screenshot blocking now uses one shared holder, because overlapping screens could clear it for each other.

No version bump or What's New entry: add both when this is released. Navigation was checked on an API 37 emulator against a local stand-in server with fictional friends. Not tested with live accounts, real Health Connect data, TalkBack or a physical phone.

## 0.37.0-github (40) | 15 December 2026

Live at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.37.0-40. GitHub Actions 49537624007 succeeded. Both public digests matched local signed files. The owner chose the in-app updater later for A001T. No USB install for 40. Last confirmed phone version 38. Owner uses STRIDE-legacy.apk.

Compare offers a steps and sleep preset with no pins, and direct pin toggles in the detail view. Pinned 7 and 30 day summaries reuse daily results to put yesterday in context. Private charts also compare the selected complete day against 3–7 earlier recorded days in the selected range. Everyone shows signed differences from complete matching friend averages across pages. Selected friend mode retains direct gaps. No new sharing fields or permission changes. Pin edits pause automatic pinned sharing. Google login explanation now names social features. Updated comparison documentation, overview, test fixtures and prompt.

106 JVM tests passed including six for dates, real zero, partial and missing coverage, XP exclusion and multiple friends. Android lint passed with 0 errors, 27 warnings and 2 hints. Refreshed 52 Compose previews and visually checked selected fixtures. See ../STRIDE-0.37.0-overview.html. No real health imports or friend messages during this pass. Pending real two-way testing, hands-on TalkBack, server verified XP and Google Health cloud verification.

## 0.36.0-github (39) | 14 December 2026

Live at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.36.0-39 via Actions 49359742755. Both published SHA-256 digests matched the verified local APKs. A001T disconnected during build and absent on both installation attempts. Use the legacy APK for this phone. Previous 0.35.0 (38) confirmed on A001T via in-place update and successful launch after initial missed checks.

Home has a shorter date cover and direct Compare and Health actions. The weekly goal stays visible with clearer one-day and import instructions. Level, calendar and points share a disclosure. Compare has Everyone and individual filters, separate favourite controls, optional XP standings (pinned XP still expands), four frequent shortcuts, topic groups and fewer repeated hints. Cardio load names the estimate. No new data use or XP changes. Updated notes, audit, prompt and comparison guide. See ../STRIDE-0.36.0-overview.html.

100 JVM tests passed. Checked stat grouping against 47 availability patterns in a separate script. Rendered 52 native fixtures, visually inspected selected layouts including compact and double text, and verified all image links. Android lint passed with 0 errors, 32 warnings and 2 hints. Still pending live two-account acceptance, hands-on TalkBack, verified server XP, longitudinal friend history and Google Health verification.

## 0.35.0-github (38) | 14 December 2026

Live at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.35.0-38. GitHub Actions 49354602058 succeeded. Both public SHA-256 digests matched local signed APKs. New installs use STRIDE.apk. A001T uses STRIDE-legacy.apk and was last confirmed installed and launched on 0.34.0 (37), superseding the previous installation note. No device at either 38 installation check.

Home adds recurring weekly goals, six selectable weeks and XP refresh. Compare remembers a favourite, shows complete-window gaps, segmented steps and sleep endpoints. Multi-day daily charts reuse private data, support paging, selection and recorded-day means. Daily details holds totals. Updated in-app overview, public notes, privacy notice, comparison guide, matrix, decisions and reusable prompt. See ../STRIDE-0.35.0-overview.html and ../STRIDE-PROMPT.txt.

100 JVM tests and 9 chat checks passed. Serial builds and lint passed with 0 errors, 32 warnings and 2 hints. Rendered 50 native previews and checked selected layouts and all 50 image links. These are refreshed fixtures. Pending device upgrade, TalkBack, live multi-account testing, Google Health verification and cloud import validation, server-verified XP and longitudinal friend history.

## 0.34.0-github (37) | 14 December 2026

Live at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.34.0-37. GitHub Actions 49299060570 succeeded. Both public asset hashes matched the signed local files and the updated privacy notice is live. Owner uses STRIDE-legacy.apk. ADB found no connected phone. Last confirmed installed build 35.

Compare highlights new results by period using account-specific keyed fingerprints on this phone. Opening an update follows the existing sharing choices. Rolling seven-day milestones count combined saved days without bonus XP. Named bars show exact values, partial coverage and absence. Friend IDs distinguish duplicate names across pages. Compact shortcuts replace empty charts. Compare uses one toolbar. Home now wraps all seven days and large text wraps activity, challenge and collection controls. Fixed missing Android package info handling and the lifecycle-dependent blank sign-in preview. Added four native previews including a mixed group and double text. In-app What's New and public notes updated. See ../STRIDE-0.34.0-overview.html.

96 JVM checks and nine chat-storage tests passed. Rendered 48 Compose previews including all five tabs and seven themes. Inspected contact sheets and rechecked fixes. Baselines refreshed, not a device interaction pass. An initial combined lint run hit an Android tooling error. Serial release builds and lint passed, zero errors, 30 warnings, two hints. Both APKs passed signing and identity checks. Pending live phone installation, TalkBack, two-way friend testing, Google Health verification and live imports, server-verified daily XP and longitudinal group history.

## 0.33.0-github (36) | 14 December 2026

Live release https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.33.0-36. GitHub Actions run 49292433404 succeeded. Latest release API returned both exact local SHA-256 digests. New installations use STRIDE.apk. A001T needs STRIDE-legacy.apk to preserve its preview data. Android debugging was connected during development but unavailable at install and retry. Last confirmed installed version 35.

Compare now accepts invitation links and IDs, prioritizes incoming requests and collapses examples. The homepage opens an invitation via the app and provides an install fallback. Published updated privacy notice. Local landing-page tests passed for valid, absent and invalid fragments. No invitations or readings sent in testing. Both pages verified live.
Pin up to six stats per account and refresh them on Compare entry, period/date changes or Refresh all. Separate opt-in bulk sharing stops on pin edits. Sharing settings includes pause and removal. Cards show coverage, missing data reasons, precise dates, screen reader descriptions and friend fetch time. Empty charts are hidden. XP reads saved days, excludes new missing scores and shows place, ties, gap and previous week change. Expandable controls keep their state during selection. Updated in-app overview and public notes.
91 JVM tests passed (79 domain and 12 app), including invite parsing, XP date bounds and ties. Lint 0 errors, 29 warnings and 2 hints. Both signed builds verified. No live device upgrade or visual acceptance yet. Google Health verification and live import, real multi-phone sessions, server-verified XP and friend history remain open. See docs/FRIEND_COMPARISON.md and docs/PRODUCT_AUDIT.md.

Release overview · 14 December 2026

https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.32.0-35 is live. Both latest-release asset digests matched the locally signed APKs. The approved GitHub workflow uses curl for binary downloads after gh api failed, then checks SHA-256 before publication. Update branch, tag, notes and hashes for each future version. New installations use STRIDE.apk. Previous preview users need STRIDE-legacy.apk once. Test an actual upgrade from code 35 when a newer build exists. Android requires confirmation.
Google OAuth is in production. The owner authorized acceptance of the Google Health API developer terms. Verification of restricted scopes and live cloud testing remain outstanding. Homepage and privacy notice are live at https://gmanideepreddy07-code.github.io/STRIDE-updates/ and privacy.html. This deployment follow-up changed no app screens.

## 0.32.0-github (35) | 14 December 2026

New GitHub updater checks on foreground with a six-hour interval after success, manual check in Profile, release notes, dismiss and update controls, source permission settings and Android installer. Downloads from the fixed GitHub repo and validates release tag, asset URL, size, SHA-256, package ID, version and exact installed signing certificate. Release APK and non-debuggable legacy APK support distinct signing identities. Standard release manifest omits REQUEST_INSTALL_PACKAGES unless built with -PstrideGithub=true.

Registered Android OAuth clients for both signing certificates and enabled Google Health API with owner approval. Added optional seven-day read-only steps and sleep imports using Android Google authorization, private charts and explicit local XP saving. Cloud data does not populate the Compare board directly. Updated source labels and What’s New. Google account eligibility, consent and API verification still apply. Cloud end-to-end testing pending.

88 JVM tests passed including new cloud parsing, release tags, update frequency and host checks. Lint 0 errors, 27 warnings, 2 hints. Both APK signatures verified. Compatible legacy build installed on A001T with data preserved and overview verified. No Play Store upload. Public release and branding status tracked in docs/DISTRIBUTION.md.

## 0.31.1-compare (34) and 0.31.0-compare (33) | 14 December 2026

33 added direct metric chart entry and fresh device reads for an opened stat. Back restores board position. The period selector moved below the chart. Removed the stat dropdown and unnecessary non-XP auto-refresh controls. New account-specific Auto-share switch sends an opened result to accepted friends, including new ones, on explicit card, period or refresh actions. Enabling from a loaded chart can send it immediately. Missing and identical summaries are skipped. Manual selection remains when off. Removing shares disables automatic sending. Updated XP and privacy wording. No preference was enabled on behalf of the user.

34 moved Manage sharing onto the overview too, removed the indirect Sharing button, checked foreground state before automatic sends, and replaced the old theme tip and collapsed current changes with a version-driven overview. Earlier updates remain available. Updated Google setup, privacy and release docs. Added a local PGlite comparison check and Windows signing helper.

Owner reported Google sign-in. Confirmed the signed-in board restored on A001T after 33. Steps and Sleep permission status connected. One authorized import was tapped, but the receipt could not be verified before STRIDE left the foreground. No further import run. Do not infer health values. Private test passed with three synthetic profiles, two friendships, 22 metrics and 3 periods including updates and removals. No live health shares tested. No direct cloud health integration.

84 JVM checks and 9 chat storage tests passed. Gradle test, lint, assembleDebug and bundleRelease succeeded. App lint 0 errors, 16 warnings, 2 hints. Both debug builds installed with data preserved. Verified 34 installed and new overview visible. Signed both release bundles locally using a new dedicated Windows-protected upload key. Strict signature verification passed. See docs/INTEGRATION_GATES.md for repeat signing. Keep key material outside Git. No store upload. Google remains in testing mode.

## 0.30.0-login-preview (32) | 13 December 2026

Google is enabled in Supabase. Compare now offers Google directly. Friends and Account prioritize Google and collapse email options. New Google and email accounts and restored sessions missing a profile automatically get a random editable friend ID and nickname. Existing profiles are preserved. Insert conflicts trigger a reread and bounded retry. A failed setup offers a retry button.

Friends, Account and first-friend Compare show the ID with a request switch and Android sharing when enabled. New profiles start with requests off. Profile edits are collapsed. Health Connect wording explains device permissions and separate Google login. No direct Google Health cloud sync. See the in-app release overview.

82 JVM tests and 9 chat storage checks passed. APK signature verified and installed on A001T with version 32 confirmed. Pending interactive Google sign-in, real friend comparison, health import checks and production signing.

## Google sign-in update | 13 December 2026

Created STRIDE Login as an external Google web client in testing mode. Enabled Google in Supabase with nonce checks on and email required. Added the exact Android redirect app.stride.demo://login/google. No APK or UI changes.

Verified the live auth settings report Google enabled and A001T resolves the redirect to STRIDE MainActivity. Pending an interactive Google sign-in and session check. Public release and health data access are separate.

## 0.29.0-themes-preview (31)

Apple Glass is a separate optional theme. The five refreshed color themes preserve the old internal preference keys. Nothing Mono keeps its neutral base. Photos are desaturated in Mono and numeric XP labels use the main text color. Ring tracks, stat charts, detail bars, decorative effects, sample plots and theme swatches derive their colors from the active theme. Seven fictional comparison previews and Apple Profile are saved. See docs/VISUAL_REVIEW.md.

78 unit tests passed. Debug APK v2 verified. Release bundle unsigned. A001T disconnected at first install attempt. Google sign-in testing, live health and social testing and signing remain open.

## Previous checkpoint 0.28.0

## 0.28.0-rings-preview (30)

XP rings, name selection, paged groups, 21 responsive chart cards, automatic fictional example for empty accounts, updated release overview and Google setup guide. 78 tests passed. Lint has 25 warnings and zero errors. Release bundle unsigned. A001T installed and launched. Google provider checked again and still disabled. See docs/GOOGLE_SETUP.md. Live multi-account, provider and accessibility testing remains open.

## Previous checkpoint 0.27.0

## 0.27.0-five-tabs-preview (29) · 13 December 2026

Restores all five destinations and the saved order. Compare remains first on launch. The new visual design uses Inter headings, sports photographs, blue Midnight and Light accents, rounded selected tabs, grouped settings and measurement choices, motion-aware expansion and improved photo contrast. All 22 stats share one overview and one date control. Horizontal scrolling keeps the metric labels in place. Tap a row for details, coverage, locally permitted readings and sharing. Only XP gets a place. The sample is fictional.

Includes 0.26.0 Google changes. Browser sign-in with PKCE requires Google OAuth configuration and a Supabase redirect allowlist. Google was disabled at last check. See docs/GOOGLE_SETUP.md. Optional Health Connect sync runs on foreground entry for seven days of permitted steps and sleep, throttled for 15 minutes after success. No automatic publishing or direct cloud health access.

78 JVM tests passed. Lint has 25 warnings and zero errors. Debug APK verified and installed on A001T, code 29 confirmed. Release bundle unsigned. No publication. Live group comparison, provider reads, Google login, assistive technology checks and production signing remain open. Cardio load is a STRIDE estimate.

## Previous checkpoint 0.25.0

## 0.25.0-metrics-preview (27)

22 selectable measurements. Migration 20261213120759 applied on Supabase. Temporary constraint test accepted 22 keys, rejected oxygen 101 and confirmed no direct authenticated reads and the friendship guard. Real provider and group delivery still need validation. Production signing and Play submission pending.

## Previous checkpoint 0.24.0

## 0.24.0-weekly-preview (26) · 2026-12-13

Friends, Compare and Profile retain their relative order. Profile contains Health and My week. Compare remembers the account's selection and ranks XP only with ties. Optional foreground refresh per measurement. XP refresh imports permitted qualifying dates to encrypted local progress. Clearing private progress resets opt-ins. No automatic sharing. See docs/FRIEND_COMPARISON.md.

73 tests passed. Build, lint and screenshot generation succeeded with 19 warnings. Installed on A001T and checked the update overview and empty board. Live group sharing, real health sync, background automation, verified weekly awards, provider Cardio Load and Recovery and production gates remain open.

## Previous checkpoint 0.23.0

## 0.23.0-friends-preview (25) · 2026-12-13

Owner prioritizes comparing friends over personal tracking. Android opens on Compare after the update overview. Welcome, Find, Health privacy wording and overview reflect that priority. Compare combines matching summaries across the loaded friend list with animated bars, aligned values, day coverage, stale and unavailable states. Compact layouts use two menus. Challenges is a header action. The empty board supports first requests, the inbox and a collapsed sample. Select recipients individually and confirm once. Manage sharing removes per friend. No automatic sharing, new permissions or server changes. See docs/FRIEND_COMPARISON.md for limits and the live test plan.

Live multi-account end-to-end sharing, real imports, email delivery, TalkBack, hardware keyboard, provider Cardio Load and Recovery, background sync, competitive XP verification, remaining social and seasonal work and production signing are pending. Existing friend list limit is 100. Summary calls use four concurrent requests at most. Partial writes are possible. No publication in this checkpoint.

Gradle assembleDebug test lint and screenshot generation passed in 2m33s. 71 tests including five FriendBoard cases passed. Zero lint errors, 14 warnings. Verified APK v2 signature, installed with adb install -r on A001T, confirmed code 25 and 861 ms cold launch. Opened the update overview and verified Compare, Challenges, Send friend request, View requests and sample fold in the empty state. No social writes or health reads. Three-account delivery remains untested. No backend changes or SQL tests in this checkpoint.

## Previous checkpoint 0.22.1

## 0.22.1-navigation-preview (24) and 0.22.0 (23) — 2026-12-13

Read docs/NAVIGATION_REVIEW.md for the task rubric, screenshots reviewed, live route evidence and limitations. 0.22.0 restores main destinations on tab selection and retains personal tab order. Compare replaces Compete and Settings replaces Profile. Find provides 14 action shortcuts with partial and legacy search. Health divides Import, Saved and Access. Friends divides My friends, Groups and Requests. Compare divides Stats and Challenges. Account holds verified XP. Demos and drafts are isolated. The overview lists the detailed wording and icon changes. 0.22.1 replaces sign-in chips with an adaptive selector and fixes password clearing when the active mode is tapped again.

Still pending are external email delivery and sign-in testing, two-account sharing, real provider imports, hardware keyboard, full theme contrast and TalkBack checks, background sync, server verification of competitive XP, provider cardio load and recovery if available, remaining social and seasonal work and production signing. Private saved XP is local. No schema or permission changes. No publication in this checkpoint.

0.21.0 on A001T opened FRIENDS under Compete and stayed there after a second tap. Updated with adb install -r to 0.22.0, verified code 23 and launched in 954 ms. Used filtered UI labels to check Find to Friend requests, Settings to Health permissions, Health root, Friends, Compare to Challenges to Group challenges, switching through Settings back to Compare, repeating Compare inside Group challenges, and Home. No credentials, permissions or live sharing used. Existing tab order survived.

Both debug builds ran test, lint and Compose screenshot generation. Final 66 tests passed including six task search tests. Lint reported zero errors and 14 warnings across modules. APK v2 signature verified. No backend tests rerun. Signed-out and first-run layouts inspected through fixtures. Updated to 0.22.1 with adb install -r. Verified code 24, 841 ms cold launch and the new overview on A001T.

## Previous checkpoint 0.21.0

## 0.21.0-daily-preview (22) — 2026-12-13

The four-phase audit is in docs/PRODUCT_AUDIT.md. First launch offers Health, Friends or browsing with expandable release notes on the same screen. Existing installations see the dedicated overview. Home shows an empty state before any saved XP, a readable photo edge, selectable dates and a direct Health route. The current week scrolls to its newest date. Private totals remain independent of server rewards.

Health imports prioritize steps and sleep. With other permissions, an explicit option adds category counts. The count-only path remains available when neither XP category is allowed. Owners can cancel during reads, preview a receipt, see new and repeated dates separately and save qualifying dates. Confirmation now precedes disconnect. Email gets syntax feedback and Next/Done handling. Cup navigation opens Rooms. Compare distinguishes sign-in, missing friends and unmatched periods, refreshes on entry and lists existing shares with confirmation before removal. Small widths and large type get additional navigation space. No database, permission or scoring changes.

Open work includes live two-account and provider tests, hardware keyboard and TalkBack checks, external email delivery, full remote verification of competitive XP, background sync, native cardio load and recovery access if available, full social and seasonal features and production signing. Supabase leaked password protection was last reported disabled. No change to that setting.

Final debug build, tests, lint and screenshot generation passed in 3m26s. 60 JVM tests passed including four receipt cases. Lint reported zero errors and 14 warnings. APK v2 signature verified. Installed preserving data on A001T. Package manager confirmed 0.21.0-daily-preview (22) and Android reported a 1123 ms cold launch and foreground activity. The filtered accessibility dump did not return expected control labels. First-run interaction, TalkBack, real imports and two-phone flows remain unverified. No database changes or SQL rerun.

## Previous checkpoint 0.20.0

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
