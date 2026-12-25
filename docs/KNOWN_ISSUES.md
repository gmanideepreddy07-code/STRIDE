# STRIDE known issues · 25 December 2026

The public Android release is 0.48.0 (52). Development is based on 0.50.0-github (54) with additional work since the release build. Older APKs do not contain these fixes.

## Pending Supabase migrations

The owner reports that all five changes below are pending. This is a compatibility checklist, not a live schema audit. Repository merges and passing CI do not deploy them.

| Migration in backend/migrations | Current behavior and limitation |
| --- | --- |
| 20261224090000_claim_limits.sql | The old server accepts the existing challenge and relay requests. New limits, date checks and retry protections are pending. The app checks returned completion and XP, but cannot enforce server-side limits or verify activity origins. |
| 20261224100000_delete_account.sql | A missing deletion RPC (404) leaves the session and local data in place. Retry from Profile after deployment. No deletion is queued. |
| 20261224110000_relay_join_dates.sql | Older responses have top-level dates and no joined_day. Qualifying days from the relay start can count and be visible to teammates. No exact join date can be inferred. Updated responses use the shared schedule and individual join dates. |
| 20261225090000_relay_routes.sql | Only Hyderabad to Goa is offered until a nonempty response supplies recognized routes. Both servers return the same empty array. The first relay may therefore still need to be Goa after deployment. A returned route enables Pune and Ooty automatically. Older clients may display Goa for any route. |
| 20261225100000_friend_reactions.sql | Reaction and mute controls require a successful inbox response with a row for the friend. Refresh after rollout. Reactions have no push delivery. |

Refresh the account to pick up supported features. No new APK or reinstall is needed for this build. No synthetic writes are used to test capabilities.

## Device and rollout checks

- Widget data is cached. Samsung launcher placement, removal, day rollover and live signed-in refresh still need verification. A component test on the Galaxy Tab A7 Lite rendered the widget, streak card and recap with synthetic values and opened the Android share sheet. Nothing was sent.
- Weekly recap normally appears Monday through Wednesday. Check live late workout sync, account isolation and multi-account interactions separately. Missing readings remain unknown.
- Firebase push remains a plan. Existing polling and local reminders continue. Do not assume push delivery.
- Production rollout still requires backend verification, compatible regular and original legacy signatures, and upgrade testing. Keep private credentials and test fixtures off production.
