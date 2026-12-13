# Health Connect preview

Open Profile → Health connections. STRIDE checks SDK availability before exposing permission requests. Use Select all supported data, or expand the category cards and select individual permissions, then choose access in Android. Nothing is preselected. Denying access keeps the offline app usable.

The 0.6.0 preview supports all 41 health/fitness record classes in the pinned Health Connect 1.1.0 SDK, using 38 distinct read permissions. Shared permissions (steps/cadence, exercise/cycling, menstruation flow/period) have one control. Planned exercise, skin temperature and mindfulness are feature-gated; mindfulness requires the SDK experimental opt-in. It never requests write access, medical records, background access or extended history. The privacy explanation is registered for both the older Health Connect rationale intent and Android 14+ permission-usage intent.

Read my history first reads paginated source-record availability across supported, granted categories, then performs foreground daily aggregate queries for steps and sleep for the selected 7 or 30 days after checking granted permissions. It rechecks access before displaying results, handles SecurityException, and preserves missing results as “No records” rather than zero. Steps use the aggregate API instead of summing raw records. Permission revocation stops further reads. Disconnect revokes all STRIDE Health Connect grants.

Real summaries are held only in the health screen's in-memory state. Leaving the screen or backgrounding the app clears them. They are not written to the synthetic Room database, included in social posts, uploaded, or converted into XP. No real health values should be included in debugging logs or screenshots committed to the repository.

The main Analytics screen is still a deterministic fictional history. Its labels remain OFFLINE DEMO. The health connection screen is separately labeled PRIVATE HEALTH. The domain importer handles local-calendar day boundaries, including daylight-saving changes, and rechecks permissions before each metric and before returning any history. Repeated reads replace the snapshot instead of accumulating totals. Progress reports categories followed by completed daily totals; cancellation and provider errors never return partial history.

This limited foreground reader does not complete M3: protected persistent import storage, incremental synchronization, background jobs, full value presentation and newer SDK metric support, provider eligibility review and real permission/revocation tests remain necessary.

## Google Health cloud API

Google Health is a separate OAuth integration, not an alias for Health Connect. No client credentials or backend token store are configured. Do not claim a Google account is connected based on local Health Connect permission.

The official Google Health setup requires a Cloud project/OAuth client and verifying the linked Google Health identity after authorization. Before implementing, review account eligibility, scopes, quota, verification and token storage against the official documentation. No secrets belong in the APK. Do not use another person's identity or change account ages to bypass restrictions.

References checked 2026-12-09:
- https://developer.android.com/health-and-fitness/health-connect/get-started
- https://developer.android.com/jetpack/androidx/versions
- https://developers.google.com/health/setup
- https://developers.google.com/health/troubleshooting

Health Connect client is pinned to stable 1.1.0. API permission choices must be made by the phone owner in the Android UI.

## Expanded access scope - 2026-12-10

Select all is an explicit selection, never an automatic permission grant. All categories start unchecked, including cycle/reproductive health. Unsupported feature permissions are not requested. Read access is separate from records actually being present: a wearable must write its data into Health Connect. Medical/FHIR documents, exercise route maps, newer SDK types such as activity intensity, provider-only proprietary scores, extended history and cloud OAuth are outside this preview.

The overview reads pages of 500 records, at most 20 pages per type, retaining only counts in memory. A + suffix means additional records exist. These counts are not deduplicated totals, clinical interpretations or XP inputs. No measurements, identifiers or page tokens are logged or persisted. Empty and null page tokens both terminate pagination; repeated tokens fail safely. Permissions are checked before/after every page and before publishing the final result. Cancellation, revocation and errors discard the whole snapshot.

Reference checked 2026-12-10: https://developer.android.com/health-and-fitness/health-connect/data-types


## 0.12.0 checkpoint — 2026-12-12

0.12.0: optional Save encrypted daily history stores only daily steps/sleep aggregates, scope, timezone and import time. AES-GCM key lives in AndroidKeyStore; ciphertext is AtomicFile in noBackupFilesDir. Each save replaces the snapshot; no demo Room or server write. Open requires current permission checks before and after reading. Expired (30 days), future-dated, malformed, tampered, missing-key or revoked-scope snapshots are rejected/deleted on the next screen check. Delete control works even when provider unavailable. Disconnect deletes local copy before revoking provider access. Screen/background still clears visible results. Revocation while the app is closed is detected next time Health connections checks, not by a background erasure job. Android keystore and real permission lifecycle require device integration verification. Reference: https://developer.android.com/reference/android/security/keystore/KeyGenParameterSpec.

## 0.14.0-scorecards-preview (15) — 2026-12-13

Profile → Account & friends now includes encrypted refresh-token persistence, retry/forget and renewal, a verified-XP board with opt-in friend visibility and tied ranks, private XP history, mutually accepted friend rooms, and shared weekly scorecards. The Home profile, feed and Squads tab remain the fictional demo. The online features are separate.

Chat supports 2–8 mutual friends, up to five rooms per owner, explicit join/decline, latest 50 messages, 15-second polling while open, owner room deletion, leaving, author-only message deletion and report recording. Block or unfriend removes shared room access for nonowners in the affected pair. Historical messages can remain. Reports require human review. No push notifications or staffed moderation service.

Activity and Sleep use explicit Health Connect import or opt-in foreground sync while Account & friends is open. The server sees the duel and qualifying 24-hour slot index, never step totals or sleep minutes. Both participants see totals. Accepted events allow one point per elapsed or current slot, up to seven. Missed windows have no penalty. Recovery is unscored. A modified client could falsely report participation. Treat points as unverified. The server-only 50 XP operation needs independently verified import evidence before invocation. No production verifier is connected, no client can award XP. The leaderboard shows verified awards only. Removing a friendship cascades to duels and day markers. Disconnecting Health Connect stops new reads but does not remove shared points.

Applied Supabase migrations 20261213052055 and 20261213052452. All 55 pgTAP checks passed in a rolled-back transaction and the final security advisor had no findings. No personal health history, real invitations, emails or user chat messages were used in testing.

Remaining priorities include SMTP for external addresses, real signup and two-phone acceptance, trusted provider integration, background sync, recovery eligibility, chat pagination/moderation, account recovery/export/deletion, team events, analytics and release QA. No claim of complete M2–M9 acceptance.
