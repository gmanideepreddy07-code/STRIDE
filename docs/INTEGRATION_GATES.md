# Integration gates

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
