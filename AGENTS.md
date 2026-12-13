# STRIDE project rules

Read this file, PROJECT_STATUS.md and git status before continuing. Preserve working code. Work milestone by milestone; never claim production functionality from a demo screen.

Read STRIDE_HANDOFF.txt for cross-model context and current owner preferences. Keep its current-state summary, change history, test evidence and pending work updated after every change; synchronize the portable copy at ../STRIDE-HANDOFF.txt. Preserve its full master-spec and requirement-tracker appendices when refreshing them. Every update must include an overview of all changes, including minor text/visual changes. What's New and release history are implemented from 0.10.0. For every distributed update, increment versionCode/versionName and add a complete entry to core/domain/.../ReleaseNotes.kt, including small wording/visual changes and remaining limitations. ReleaseVersionTest must match the installed version to the newest entry. Build and install verified updates on the owner's authorized connected phone without asking them to transfer APKs manually; preserve app data and leave Android permission consent to the owner.

Native Kotlin / Compose, Android API 29+. Modular MVVM and Clean Architecture. Start with app, core:domain and core:design-system; extract feature/data modules when implemented. Supabase is the planned social backend; Room is the planned local store. No paid infrastructure or public repository without explicit authorization.

Health data stays private. Missing is not zero. Demo data must be labeled and isolated. No physiological leaderboards, excessive-exercise rewards, rest penalties, unsolicited messaging or account restriction bypasses. All production rewards must be transactional, idempotent and server-authoritative. Never commit secrets, signing keys or health data.

Use original AMOLED editorial UI, accessible controls, configurable motion and six themes. Inspect emulator renders before completing M1 or expanding to M2. No claims of polished UI without visual inspection.

Build: .\gradlew.bat assembleDebug. Check: .\gradlew.bat test lint. Use JDK 17+ supported by the pinned Gradle; this machine has Studio JBR 25. CI uses JDK 21. Run focused unit tests for business rules. Update status, feature matrix and decisions at checkpoints. Commit verified milestone changes locally; never push without approval.
