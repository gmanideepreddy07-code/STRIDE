# STRIDE push notifications · decision for review

**Plan only.** No Firebase dependency, registration, project, credentials, migration or sending has been added. Keep the current polling job until the owner approves the design and a staged rollout.

## Recommended scope

Use push to shorten the wait for friend requests, challenges and relay invitations. Keep the existing **Challenge notifications** switch, Android permission flow, notification channel and destination allowlist. Keep the daily reminder, disconnected-data check and GitHub update check on the device. Leave reactions in the app for the first rollout. Adding them to push would require a separate choice and the per-friend mute checks.

## Owner setup after approval

1. In the [Firebase console](https://console.firebase.google.com/), choose an owner-controlled project or create one for STRIDE. Start on Spark with Analytics disabled. Give maintainers individual access. Use a separate test project for staging.
2. Follow [Android registration](https://firebase.google.com/docs/android/setup). Register the exact production application ID `app.stride.demo`. The Kotlin namespace is different. Register `app.stride.demo.preview` separately only for preview builds using that ID. Download the matching `google-services.json` per environment. Supply it through local ignored files and controlled build configuration. Keep repo CI runnable without real Firebase configuration.
3. Confirm Firebase Cloud Messaging API (HTTP v1) is enabled in the linked Google Cloud project. Assign a dedicated sender identity only the permissions needed to send for that project. Use [server credentials](https://firebase.google.com/docs/cloud-messaging/auth-server) with short-lived OAuth access. Prefer a managed identity where available. Otherwise store the dedicated credential only in Supabase Edge Function secrets and define rotation and revocation owners. Keep credentials out of Android, GitHub source, logs and chat. The APK signing key is unrelated.
4. Have the Supabase owner approve a staging project, review the schema and private sender function, and verify the existing project quota and billing alerts. Provide project IDs and access through invitations. Never share passwords or private keys.
5. Approve the revised notification explanation, privacy notice and test recipients. Start with two test accounts and two devices including the Samsung tablet. Check Google Play services availability. Keep polling on unsupported devices.

## Consent, data and retention

- Follow [Android FCM setup](https://firebase.google.com/docs/cloud-messaging/android/get-started). Disable automatic registration by default. Reuse NotifySwitch and DailyReminder.allowed. Request Android 13+ notification permission only on user action. Explain Firebase delivery before enrolling an existing polling user. If they decline, keep local polling. Turning the switch off stops delivery and removes registrations.
- The private registry would hold an authenticated user reference, per-install delivery identifier, enabled categories, last refresh time and environment. Bind it to the signed-in account server-side, allow multiple devices, refresh on rotation and prevent a device retaining a previous account mapping. Never expose the registry through friend APIs. See [registration lifecycle](https://firebase.google.com/docs/cloud-messaging/manage-tokens).
- Send only an opaque event ID and an allowlisted category in a short-lived data message. No names, health values, steps, workout dates, rankings, relay distances, friend IDs, credentials or free text. Resolve current authorization before showing generic local text. Restrict lock-screen detail and check the account again on tap. [Message types and payload handling](https://firebase.google.com/docs/cloud-messaging/customize-messages/set-message-type).
- Update the in-app explanation, public privacy page and applicable store data disclosures before enrollment. Explain Google as a delivery provider, device identifiers, delivery metadata, the purpose, user controls and deletion. Review [Firebase data processing and retention](https://firebase.google.com/support/privacy). Removing the app-side mapping alone does not erase provider identifiers.
- Proposed limits for STRIDE storage are 24 hours for pending events, 7 days for redacted delivery diagnostics, and 30 inactive days before pruning registrations. Drop permanently invalid registrations immediately. On sign-out, account switch, revocation or deletion, disable local delivery first, remove server mappings, invalidate push registration and cancel pending notifications. Cascade user-owned rows on deletion. Offline revocation must retry without delivering to the next user.

## Delivery and failure handling

1. Add a new migration only after approval. Record a deduplicated pending event in the same transaction as an eligible invitation. Only a trusted sender may consume it. Never accept arbitrary targets or text from a client.
2. A private Supabase Edge Function batches eligible rows. Before dispatch, check opt-in, current relationships, blocks, mutes, event state, recipient and rate limits. Friend requests use their pending-request rules. Skip revoked, expired, accepted or cancelled events.
3. Send via FCM HTTP v1. Retry transient failures with backoff and a short expiry. Keep event identifiers stable across retries and polling. Use the existing ChallengeAlerts.seen logic and one notification per event. Avoid polling and FCM both posting the same invitation. Delivery can be delayed or dropped.
4. Ship behind a server switch. Disable dispatch on errors or cost increases and use the existing pull path. Keep Android builds functional without Firebase access.

## Costs

[Firebase pricing](https://firebase.google.com/pricing) lists Cloud Messaging as no-cost. This design does not require Firebase hosting, Analytics or Cloud Functions. Supabase compute, network and database storage still count toward the project limits. [Supabase Edge Function pricing](https://supabase.com/docs/guides/functions/pricing) lists 500,000 invocations on Free and 2 million included on Pro, then $2 per additional million on paid plans. Check actual usage before rollout. One scheduled batch every minute for 30 days is 43,200 invocations before retries and other functions. Prefer event-driven batches to avoid empty checks. No paid upgrade is authorized.

## Acceptance before public rollout

Verify first install and upgrade, notification denial, opt-out, rotation, reinstall, two accounts on one device, multiple devices, offline sign-out, account deletion, blocks, mutes, stale invitations, duplicate push plus poll, airplane mode, background restrictions and the fallback switch. Inspect payloads and logs for identifiers and health values. Require Android, SQL and CI checks, physical-device delivery evidence and separate approval for production migration and release.
