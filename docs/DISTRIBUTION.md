# STRIDE direct releases

## 0.45.1-github (49)

21 December 2026 · 0.45.1-github (49) released as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.45.1-49. Stronger dot glyphs and matching decimal and thousands separators. Scaled-down unit labels for points, hours and minutes. Friends and short banner headings use the display type. Longer titles have more room. Update overview now separates version, header and body, with compact text. No changes to privacy, data or scoring.

144 tests passed including six host UI tests. Debug lint 0 errors, 47 warnings and 2 hints. Reviewed native preview renders. Installed 0.45.0 then 0.45.1 over 0.41.0 on A001T, confirmed launch, retained first install timestamp and matched installed APK hash. No live Google sync or two-account validation. Both signing certificates, package, versions and client settings verified. Draft digests and both public downloads verified. SHA256 STRIDE.apk 7AACC4C2A0162F06FFDB42B309568828950F3EC515B88302D5158FCB324BAFF7, STRIDE-legacy.apk 9750F4E6CB1B5F97B1E05E5CFF636F942A0DDE824236328F061E01E9C7EE16BB. Overview STRIDE-0.45.1-overview.html.

## 0.41.0-github (44) | 19 December 2026 | LIVE

19 December 2026 · STRIDE 0.41.0-github (44) published as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.41.0-44 via the GitHub Releases API after local signing and draft digest checks. Both public files downloaded and verified. SHA256 STRIDE.apk e77b3a6a66450e2ae5c4e86da56d3494448a0867fd9359f6cc5df6aeb7807b9d, STRIDE-legacy.apk 79500cef895b7383fa1fe44ee80a3d3faf9820db44b601617c5878c78ca32e95. No workflow changes. Source on feature/spatial-android-43. Compare starts on Load with named bars, plus steps, sleep and XP shortcuts. Today has a seven-complete-day cardio load card, coverage, missing states, access shortcut and group comparison. Uses heart rate in Health Connect. Manual load sharing remains available in Details even with general auto-sharing on. No expanded sharing consent, new permissions, database or XP changes. 134 unit tests passed, lint 0 errors, 46 warnings, 2 hints. Regenerated preview references and inspected sample layouts. Verified legacy and release package IDs, versions, certificates, non-debuggable builds and client configuration. Installed over build 43 on A001T, hash and original install time verified. Phone locked at launch. Live two-account results and the device walkthrough remain unverified. Local overview STRIDE-0.41.0-overview.html in the original preparation folder.

## 0.39.0-github (42) | 17 December 2026 | PREVIOUS RELEASE

The privacy notice and home page on STRIDE-updates already describe it (8e340e1). Remaining steps, for the owner of the Google Cloud project and both signing keys:

1. In the STRIDE project, open https://console.cloud.google.com/auth/scopes, choose Add or remove scopes, and add `https://www.googleapis.com/auth/googlehealth.health_metrics_and_measurements.readonly`. Keep the activity and sleep scopes. Save.
2. Run `gradle test lint :app:assembleLegacy :app:assembleRelease -PstrideGithub=true`, then sign with `tools/sign-github.ps1`.
3. Install over 0.38.0 on one device, connect Google Health and compare several values with the Google Health app before publishing.
4. Push both APKs to a new android-v42 branch of STRIDE-updates, then set the tag, branch, title, notes and both SHA-256 values in publish.yml on main.

## 0.38.0-github (41) | 16 December 2026 | NOT RELEASED

Prepared on branch feature/at-a-glance. Release notes and the privacy wording wait on branch release/0.38.0 of STRIDE-updates. To publish, on the machine that holds both signing keys:

1. Merge this branch, then run `gradle test lint :app:assembleLegacy :app:assembleRelease -PstrideGithub=true`.
2. Sign with `tools/sign-github.ps1`, then check that 0.37.0 upgrades in place.
3. Push both APKs to the android-v41 branch of STRIDE-updates.
4. On release/0.38.0 set the tag, APK branch and both SHA-256 values in publish.yml, then merge it to main.

Do not sign with any other key. Android refuses the update on existing phones.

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

## Previous release

Version 0.32.0, code 35. Signed, checked and installed locally. Public release verified. Google OAuth audience in production. Google Health API enabled, live user authorization and public verification pending.

Use the private source checkout to build with Gradle test lint :app:assembleLegacy :app:assembleRelease -PstrideGithub=true. Run tools/sign-github.ps1 -Destination ../STRIDE-VERSION under the signing Windows user with JAVA_HOME set to the Android Studio JBR. Keep both the original Android preview keystore and the production upload identity backed up privately. The legacy APK uses the original developer preview certificate for existing testers only.

Publish only STRIDE.apk and STRIDE-legacy.apk as GitHub release assets in gmanideepreddy07-code/STRIDE-updates. Use a stable tag in the format v0.32.0-35, with the final integer matching the APK version code. Attach both assets before publishing. Check the public latest release endpoint for matching GitHub SHA-256 digests. The app does not install silently. Do not include source, local settings, credentials, or health records. Do not build a Play bundle with the GitHub property.

Release overview · 14 December 2026

https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.32.0-35 is live. Both latest-release asset digests matched the locally signed APKs. The approved GitHub workflow uses curl for binary downloads after gh api failed, then checks SHA-256 before publication. Update branch, tag, notes and hashes for each future version. New installations use STRIDE.apk. Previous preview users need STRIDE-legacy.apk once. Test an actual upgrade from code 35 when a newer build exists. Android requires confirmation.
Google OAuth is in production. The owner authorized acceptance of the Google Health API developer terms. Verification of restricted scopes and live cloud testing remain outstanding. Homepage and privacy notice are live at https://gmanideepreddy07-code.github.io/STRIDE-updates/ and privacy.html. This deployment follow-up changed no app screens.

Before releasing 0.39.0, also add the daily face-off, step calls and reminder to the public privacy page (see docs/PRIVACY_DRAFT.md), and play one face-off between two real accounts.
