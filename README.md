# STRIDE

Move together. Grow together.

**Android preview 0.20.0** · Kotlin, Jetpack Compose, Health Connect and Supabase.

Home shows saved private XP. Import steps or sleep in Health, then select Keep my private XP to retain qualifying dates. Friends includes sign-in, invitations, rooms and duels. Compete compares daily, seven-day or 30-day summaries shared with one friend. It also links to seven-day room cups. Sample content lives in Profile. Private XP stays separate from verified online scores.

[Current status](PROJECT_STATUS.md) · [Full handoff](STRIDE_HANDOFF.txt) · [Backend](backend/README.md) · [Feature tracker](FEATURE_MATRIX.md)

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
