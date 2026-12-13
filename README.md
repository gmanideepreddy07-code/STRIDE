# STRIDE

Move together. Grow together.

Native Android foundation for a private social wellness app. **This is an M0 development preview, not the complete product.** All displayed profiles and measurements are synthetic. No real account or health connection exists. The APK requests no health, internet, location or contacts permissions.

## Open and build on Windows

Open this directory in Android Studio. Set Gradle JDK to Studio's bundled JBR (or supported JDK 21+). Install Android SDK platform 37 and build tools 36.0.0. Set `sdk.dir` in untracked `local.properties` to your SDK location.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug
.\gradlew.bat test lint
.\gradlew.bat assembleRelease
```

Release builds are unsigned until a separately managed signing identity is configured. Never distribute an unsigned build as a signed release. Debug builds use Android's development signing only.

On a test phone running Android 10 or later, use `adb install -r app/build/outputs/apk/debug/app-debug.apk`, or transfer the debug APK and permit installation from that source. Installation/runtime compatibility remains unverified until tested on a device.

## Foundation interactions

Enter the offline demo; switch among Home, Analytics, Squads, Compete and Profile. Join sample quests without earning XP; rewards await imported data, cheer the sample post, select one of six theme palettes, and reset the demo with confirmation. Choices persist locally. Activity/sleep charts are fixed illustrative samples, not provider records. Recovery scores remain unavailable.

## Continue development

Read AGENTS.md, PROJECT_STATUS.md, FEATURE_MATRIX.md and DECISIONS.md. M1 must include actual emulator renders and visual review before M2. Do not confuse the early shell with a complete offline demo. The original request is preserved in docs/MASTER_SPECIFICATION.md. No GitHub repository has been created or pushed.

## XP correction — 2026-12-08

The owner requires earned XP to come from imported Google Health statistics, not from tapping Join. Joining now only enrolls; existing click-based completions become enrollments with no reward. Removed the prefilled 1,250 XP. Current balance remains zero because no production health adapter exists. The UI keeps the existing layout/themes and identifies rewards as awaiting import. This correction does not implement or claim working Google Health integration.

Future scoring must use consented, eligible imports, capped rewards, deduplicated records and server-authoritative transactions. No highest-score rankings, exercise-volume escalation or rest penalties. Recovery scoring and exact stat-to-XP rules remain pending; do not invent a clinical score or use sensitive measurements competitively. Historical references above describe the initial M0 checkpoint and are superseded by this correction.

## M1 motion and chart preview

Activity has a selectable weekly curve. Sleep has a stage-composition ring with exact durations. Recovery remains an honest missing-data view. Navigation, chart entrances and expandable notes animate briefly. Disable motion in Profile; system animation disabling is respected. All health numbers remain fictional and XP remains zero.

Optional native preview renders (host-side, not an emulator):

```powershell
.\gradlew.bat :app:updateDebugScreenshotTest -PstrideScreenshots=true
```

Inspect generated references under app/src/screenshotTestDebug/reference before accepting a baseline. Device/emulator testing remains required for gestures, animation behavior and final M1 acceptance.


## Offline and health preview — 2026-12-09

Version 0.4.0 adds Room-backed offline posts, enrollment and fictional daily history. Share a demo moment from Home; posts remain on this phone. Profile → Health connections opens optional Android Health Connect access for steps/sleep and an explicit foreground summary read. Google Health cloud access and XP scoring are not implemented. See PROJECT_STATUS.md for current verification limits and docs/HEALTH_CONNECT_SETUP.md for consent details.


## Health history checkpoint — 2026-12-10

Version 0.5.0 extends Profile → Health connections with 7/30-day foreground reads, progress and daily details. Only granted steps/sleep categories are queried. History clears on leaving/backgrounding and is separate from the demo. Eleven domain tests and build/lint pass; real provider permission tests require the phone. Latest downloadable artifact is ../STRIDE-0.5.0-debug.apk.
