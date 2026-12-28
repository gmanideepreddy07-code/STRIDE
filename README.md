# STRIDE

**Compare sleep, steps and activity with your friends on Android.** STRIDE puts the results your group shares on one screen. Check yesterday against your own recent average, see how your week compares with the group, or tap a friend's name to see the difference between you.

[Download the latest Android release](https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/latest) · [Privacy notice](https://gmanideepreddy07-code.github.io/STRIDE-updates/privacy.html) · [Comparison guide](docs/FRIEND_COMPARISON.md)

**Android 10+** · 0.48.0 released · Kotlin · Jetpack Compose · Health Connect · Google Health · Supabase

The public download is **0.48.0 (52)**. The setup steps below follow that release. See [Development build](#development-build) for changes on main, including features that depend on Supabase.

| Your day | Compare with friends | Explore your history |
|:---:|:---:|:---:|
| <img src="app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/TodayLight_434ff16c_0.png" width="240" alt="Today screen with sample activity and sleep data"> | <img src="app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteLight_767864aa_0.png" width="240" alt="Named bars comparing steps for you and three friends"> | <img src="app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/HealthLight_8779b68d_0.png" width="240" alt="Thirty days of sleep against a usual range"> |

*Screenshots use fictional data. Layouts vary by version.*

## Your first comparison

1. **Install STRIDE.** Choose `STRIDE.apk` for a new installation. If you already have the original developer preview, use the in-app updater or `STRIDE-legacy.apk` to keep your data.
2. **Open Health.** With a Fitbit or Pixel Watch, tap **Connect Google Health**. Otherwise choose **Use Health Connect** and allow the readings you want. Start with steps and sleep. You can explore your own history without signing in.
3. **Add a friend.** Sign in with Google or email. STRIDE creates a friend ID for you. Tap or hold it to copy it, or send an invite link. Your friend has to accept the request.
4. **Open Compare.** Pick **Yesterday**, **7 days** or **30 days**, then everyone or one friend. STRIDE asks once whether to share your stats automatically. Each friend makes that choice on their own phone.

## What you can see in 0.48.0

- **Today** shows a step goal ring, sleep, saved days and every stat STRIDE can read, next to a friend's result or your friends' average when they shared the same days. Invitations waiting for you are at the top. Hide the stats you don't want with **Choose stats**.
- **Your usual range** is the middle half of your recorded days over four weeks. It needs at least seven recorded days.
- **Compare** opens on Everyone with every stat. Choose yesterday, 7 days or 30 days, or one friend to see only their stats beside yours. Cardio load is shared only from its Details.
- **The Relay** is a run from Hyderabad to Goa that you set up yourself, in its own tab. Choose 7 to 30 days, your rest days, the distance for each run day and which friends join. Real kilometres from Health Connect or Google Health move the baton, for everyone at the same time. Settings lock at the start. Finish your runs for a postcard. Relay participants may see qualifying dates, including days before you joined on older servers. STRIDE sends the dates you met the target and keeps the measured distance on your device.
- **Challenges** sends a ready-made steps, kilometres or sleep target to every friend. Finishing earns 50 XP on the overall leaderboard.
- **22 comparison options** include steps, distance, floors, exercise, sleep duration and stages, resting pulse, heart rate, heart-rate variability, five heart-rate zones, estimated cardio load, blood oxygen, breathing rate, VO₂ max and XP. Availability depends on your data source and permissions. Missing readings stay blank.
- **Weekly goals** count days with saved progress. Choose one to seven days and revisit six weeks on Today. A date with qualifying imported steps or sleep earns 50 XP once. Only XP has standings. Scores are device-reported.
- **Daily play** has a face-off on yesterday's steps and sleep, and a guess at tomorrow's steps. Neither gives XP.
- **Profile** includes **Sharing check**, which shows what each friend has from you and what is missing. It also has light and dark appearance, an optional daily reminder, release notes and update checks. Android asks for confirmation before installing an update.

## What stays private

Google sign-in restores your STRIDE profile, friends, requests and challenge results. Health Connect permissions are separate. Signing in does not back up your private health history or give STRIDE access to Google Health. Connecting Google Health is a separate choice in Health.

Automatic sharing is off until you agree. While STRIDE is open, it then sends your averages for yesterday, 7 and 30 days to every accepted friend, including friends you add later. Weight, body fat, temperature, glucose and calories are never sent. Playing a daily face-off also sends yesterday's steps and sleep. STRIDE asks before your first round.

Turn automatic sharing off under **Today, All your stats**. You can then still share single results from a stat's chart. Use **Compare, Settings, Sharing** to remove results you already sent.

## Development build

The four tabs are **Home**, **Compare**, **Relay** and **Health**. Home opens on **Friends** for inline comparisons. Switch to **Today** for your own steps, sleep, goals and weekly recap. Use **Compare** for detailed charts and sharing settings.

### Weekly recap and workout streak

From Monday through Wednesday, open **Home → Today → Last week → Share** to preview the previous Monday–Sunday recap. Only saved days are selected initially. You can add sleep, steps or available face-off totals. Friend names stay out of the image. Tap **Share image** to choose an app.

**Home → Today → Workout streak** counts recorded workouts once per local day. Missing days are flagged. Up to two marked rest days per Monday–Sunday week keep the streak going. Late workouts replace rest marks. STRIDE checks the last 31 days and keeps previously recorded dates encrypted on this device, even if a source later removes a workout. To clear them, open **Review days and mark rest → Reset workout streak**. Counting resumes tomorrow. Streaks earn no XP and stay off the friend board.

### Home screen widget

Add **STRIDE today** from your launcher and open Today while signed in. The widget shows cached steps, team relay legs and your rank among friends sharing verified XP. Ties share a rank. Tap to reopen Today. Anyone looking at your home screen can see these values. Android controls launcher refresh timing. Signing out, deleting the account or removing the last widget clears the cache.

### Accounts and notifications

Profile has separate opt-in alerts for app updates and disconnected health sources. Challenge notifications use Android’s private lock-screen visibility. Signing out clears cached health summaries, local XP progress, widget values, temporary recap images and challenge notifications. Account-specific workout dates remain encrypted on the device.

### Supabase availability

Deployment of six December 24–25 migrations is pending confirmation. See [migration files](backend/migrations) and [known issues](docs/KNOWN_ISSUES.md).

| Migration | Effect after deployment |
| --- | --- |
| 20261224090000_claim_limits | Adds date checks, retry handling and claim limits. |
| 20261224100000_delete_account | Enables deletion in Profile. A missing endpoint leaves you signed in with your data intact. |
| 20261224110000_relay_join_dates | Counts runs from each runner’s join date. |
| 20261225090000_relay_routes | Adds Mumbai–Pune and Chennai–Ooty. An empty list cannot confirm support, so setup offers Hyderabad–Goa until a relay response includes a recognized route. |
| 20261225100000_friend_reactions | Enables preset reactions and per-friend mute controls in Compare after refresh. |
| 20261225120000_security_hardening | Restricts teammate visibility, removes unfriended guests from unfinished relays, limits comparison shares to 300 per minute per sender and filters blocked authors from room history. |

### Testing status

Google may show an unverified app warning when you connect Google Health. Challenge and relay awards use server checks. Activity readings still come from each device. Automatic sharing between two real accounts and hands-on TalkBack testing remain open. See [project status](PROJECT_STATUS.md) for test evidence and release history.

## For developers

For online access, copy `stride.properties.example` to an untracked `stride.properties` file and supply the Supabase project URL and publishable key. Keep privileged keys outside the app. GitHub Actions checks every pull request and push to main with a dummy Android configuration and a disposable PostgreSQL database. The SQL tests simulate Supabase authentication.

[Backend](backend/README.md) · [Google setup](docs/GOOGLE_SETUP.md) · [Health Connect setup](docs/HEALTH_CONNECT_SETUP.md) · [Feature tracker](FEATURE_MATRIX.md) · [Product audit](docs/PRODUCT_AUDIT.md) · [Navigation review](docs/NAVIGATION_REVIEW.md) · [Full handoff](STRIDE_HANDOFF.txt)

## Open and build on Windows

Open this directory in Android Studio. Set Gradle JDK to Studio's bundled JBR (or supported JDK 21+). Install Android SDK platform 37 and build tools 36.0.0. Set `sdk.dir` in untracked `local.properties` to your SDK location.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug
.\gradlew.bat test -PstrideUiTests=true lintDebug
.\gradlew.bat assembleRelease
```

Release builds use R8 minification and resource shrinking. Verify startup on a device with a compatible signing certificate before distribution. Release builds are unsigned until a separately managed signing identity is configured. Signed releases are built and published from [STRIDE-updates](https://github.com/gmanideepreddy07-code/STRIDE-updates), so merging here does not update anyone's phone. Never distribute an unsigned build as a signed release. Debug builds use Android's development signing only.

On a dedicated Android 10+ test device with a matching debug signature or a fresh installation, use `adb install -r app/build/outputs/apk/debug/app-debug.apk`, or transfer the debug APK and permit installation from that source.

[Historical foundation notes](docs/FOUNDATION_NOTES.md)
