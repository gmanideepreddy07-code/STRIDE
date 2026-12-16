# Integration gates

## Release preparation, 14 December 2026

STRIDE uses the existing Supabase project and Google sign-in in testing mode. Keep the Play upload identity outside Git. The owner approved local signing only. The installed debug build and upload bundle use different signatures. Do not uninstall the phone build or clear data to test the upload bundle.

For subsequent builds set JAVA_HOME to the Android Studio JBR and run Gradle test, lint and :app:bundleRelease. From the repo root run `./tools/sign-release.ps1 -Output ../STRIDE-VERSION-release.aab` under the original Windows account. Use a new versioned path. Never initialize another key for an existing app. The PKCS12 key and Windows DPAPI password file are under %LOCALAPPDATA%/STRIDE/upload. Arrange a secure, recoverable owner backup before publication. The protected file by itself is not portable.

For a local integration check, install @electric-sql/pglite@0.6.3 in a temporary directory and copy tools/check_comparison.mjs there. Run node with that script path from the repository root. Uses an ephemeral database and synthetic profiles only.

## Historical M0 notes

No production services configured or deployed. These are implementation prerequisites, not completed setup guides.

M3 Google Health: verify official API availability, device/account eligibility (including supervised accounts), scopes, OAuth verification, PKCE, quotas, retention and derived-data restrictions. Do not invent proprietary readiness/sleep scores or simulate authorization.

M3 Health Connect: verify current SDK, supported record types, foreground/background/history permissions and Android-version availability. Implement revocation tests and source attribution. Real-device tests cannot pass using demo samples.

M4 Supabase: create a free project only when setup is authorized; apply reviewed migrations and RLS; run pgTAP adversarial tests before real data. Privileged service keys are server-only. No migrations or backend functions have been implemented in M0.

Firebase: configure FCM and sanitized crash reporting in a future milestone. Keep google-services.json outside Git. Verify free-tier quotas at deployment; never enable paid upgrades automatically.

Release signing: owner supplies a securely managed keystore or authorizes creation of a new signing identity. Passwords and private keys must stay outside Git. No signed release produced in M0.


## Offline and health preview — 2026-12-09

0.4.0 implements the initial local Health Connect permission and seven-day foreground aggregate reader only. Real permission/deny/revocation tests, protected persistent imports, historical/background synchronization, full metric coverage and Google Health OAuth remain open. Phone owner must choose Android permissions; no grant via ADB.


## 0.12.0 checkpoint — 2026-12-12

0.12.0 supersedes the M0 no-backend statement: Supabase project connected, identity/friend migrations deployed, RLS and pgTAP checks run. No raw health or production rewards deployed. See backend/README.md for configuration and outstanding production gates.
