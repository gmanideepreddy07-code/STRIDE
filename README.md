# STRIDE

Move together. Grow together.

**Android preview 0.29.0** · Kotlin, Jetpack Compose, Health Connect and Supabase.

Open Profile → Themes and motion to preview the colors of each theme. Apple Glass is a new light theme. Afterglow, Volt, Lagoon, Ultraviolet and Citrus refresh the existing color choices. Nothing Mono keeps its original grayscale base. Saved theme selections survive the update.

Home, Health, Friends, Compare and Profile are all available in the tab bar. The app opens on Compare. Select a period once for all 22 measurements. Tap a name beside the XP rings to focus the charts on that person. Open a card for details and to share your own result. Only XP is ranked.

In Health, enable optional foreground sync to import allowed steps and sleep on reopening the app. [Google login setup](docs/GOOGLE_SETUP.md) requires provider configuration. Email remains available. Sharing requires confirmation. [Comparison details](docs/FRIEND_COMPARISON.md)

[Comparison guide](docs/FRIEND_COMPARISON.md) · [Navigation review](docs/NAVIGATION_REVIEW.md) · [Product audit](docs/PRODUCT_AUDIT.md) · [Current status](PROJECT_STATUS.md) · [Full handoff](STRIDE_HANDOFF.txt) · [Backend](backend/README.md) · [Feature tracker](FEATURE_MATRIX.md)

For online access, copy stride.properties.example to an untracked stride.properties file and supply the project URL and publishable key. Keep privileged keys out of the client. Confirm email in the browser, then return to Friends and sign in. The GitHub snapshot includes the CI workflow as a disabled example in docs/android.yml.example.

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
