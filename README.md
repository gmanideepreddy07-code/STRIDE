# STRIDE

**Compare sleep, steps and activity with your friends on Android.** STRIDE puts the results your group shares on one screen. Check yesterday against your own recent average, see how your week compares with the group, or tap a friend's name to see the difference between you.

[Download the latest Android release](https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/latest) · [Privacy notice](https://gmanideepreddy07-code.github.io/STRIDE-updates/privacy.html) · [Comparison guide](docs/FRIEND_COMPARISON.md)

**Android 10+** · 0.38.0 in review, 0.37.0 released · Kotlin · Jetpack Compose · Health Connect · Supabase

| Your day | Compare with friends | Explore your history |
|:---:|:---:|:---:|
| <img src="app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/TodayLight_9425b525_0.png" width="240" alt="Saved days as running lanes, weekly goal, and today's sleep and steps"> | <img src="app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteLight_767864aa_0.png" width="240" alt="You and one friend on the same line for each stat"> | <img src="app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/HealthLight_8779b68d_0.png" width="240" alt="Thirty days of sleep against a usual range"> |

*Screenshots use fictional data.*

## Your first comparison

1. **Install STRIDE.** Choose `STRIDE.apk` for a new installation. If you already have the original developer preview, use the in-app updater or `STRIDE-legacy.apk` to keep your data.
2. **Open Health, then Data and permissions.** Choose which Health Connect readings STRIDE can access. Start with steps and sleep. You can explore your own history without signing in.
3. **Add a friend.** Sign in with Google or email. STRIDE creates a private friend ID for you. Exchange an invite link or ID and accept the request.
4. **Open Friends.** Pick **Yesterday**, **7 days** or **30 days**. Tap a stat to open its chart. Each person chooses which summaries to share. Pin steps and sleep together, or choose up to six stats for repeat visits.

## What you can see

- **Today** shows your group's saved days as lanes, and your sleep and steps next to your usual range: the middle half of your recorded days over four weeks. It needs at least seven recorded days.
- **Everyone** compares your result with the average of friends who shared the same complete period, shown as one line per stat. Select a name to focus on one friend while keeping the group visible.
- **22 comparison options** include steps, distance, floors, exercise, sleep duration and stages, resting pulse, heart rate, heart-rate variability, five heart-rate zones, estimated cardio load, blood oxygen, breathing rate, VO₂ max and XP. Availability depends on your data source and permissions. Missing readings stay blank.
- **Weekly goals** count days with saved progress. Choose one to seven days and revisit six weeks on Today. A date with qualifying imported steps or sleep earns 50 XP once. Only XP has standings. Scores are device-reported.
- **Profile** includes light and dark appearance, motion settings, release notes and update checks. Android asks for confirmation before installing an update.

## What stays private

Google sign-in restores your STRIDE profile, friends, requests, groups and challenge results. Health Connect permissions are separate. Signing in does not back up your private health history or grant access to Google Health cloud records.

STRIDE asks once whether to share your stats with friends automatically, and you can turn it off on Today. Daily readings stay on your phone. Friends see the summaries you share. You can share manually or enable automatic sharing separately for opened stats and pinned results. Changing your pins pauses automatic sharing of pinned results. Use **Friends, Options, Sharing** to pause automatic sharing or remove existing results.

## Preview status

Google Health cloud imports for steps and sleep still await verification. Server-verified XP, live two-account checks and hands-on TalkBack testing remain open. See [project status](PROJECT_STATUS.md) for test evidence and release history.

## For developers

For online access, copy `stride.properties.example` to an untracked `stride.properties` file and supply the Supabase project URL and publishable key. Keep privileged keys outside the app. The GitHub snapshot stores the disabled CI workflow in `docs/android.yml.example`.

[Backend](backend/README.md) · [Google setup](docs/GOOGLE_SETUP.md) · [Health Connect setup](docs/HEALTH_CONNECT_SETUP.md) · [Feature tracker](FEATURE_MATRIX.md) · [Product audit](docs/PRODUCT_AUDIT.md) · [Navigation review](docs/NAVIGATION_REVIEW.md) · [Full handoff](STRIDE_HANDOFF.txt)

## Open and build on Windows

Open this directory in Android Studio. Set Gradle JDK to Studio's bundled JBR (or supported JDK 21+). Install Android SDK platform 37 and build tools 36.0.0. Set `sdk.dir` in untracked `local.properties` to your SDK location.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug
.\gradlew.bat test lint
.\gradlew.bat assembleRelease
```

Release builds are unsigned until a separately managed signing identity is configured. Never distribute an unsigned build as a signed release. Debug builds use Android's development signing only.

On a test phone running Android 10 or later, use `adb install -r app/build/outputs/apk/debug/app-debug.apk`, or transfer the debug APK and permit installation from that source. See the testing report for device coverage.

[Historical foundation notes](docs/FOUNDATION_NOTES.md)
