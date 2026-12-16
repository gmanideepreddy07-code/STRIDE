# Compare with friends

## Unreleased · Face to face

Pick Everyone or a friend at the top. Your result is on the left, theirs is on the right, and bars grow from the middle on one scale per stat. A missing result has a reason and no bar. Everyone shows your XP place and the average of friends with complete matching periods. Open standings for the XP list and group milestone. Options holds Refresh, Choose stats and Sharing. Home shows your favourite, or your first friend, for seven days. It reads your own pinned stats and never shares. Older sections below describe earlier layouts.

## 0.37.0 · Daily context

With friends and no pins, select Pin steps and sleep to include both in the normal foreground reads. Pin or unpin directly on a detail. Changing pins pauses sendPins. It does not turn off the independent opened-stat sharing preference. All pins remain local to the account on this device.

On 7 or 30 days, a pinned health card reuses the daily values behind the average. Yesterday is compared with up to seven prior dates in the same period, requiring three earlier records. On a seven-day board there are at most six earlier dates. Charts also explain the selected complete day. Missing days are excluded, zero is valid, no fallback to another day. There is no new personal history file or additional shared field.

Everyone uses your complete value minus the rounded equal-weight mean of complete friend summaries, excluding you, across pages. A single selected friend retains pairwise gaps. No health metric is ranked. XP is separate.

Google OAuth opens a Supabase account. ProfileSetup creates an ID if needed. refreshData loads profile, friends, requests, rooms, challenge and reward data. Sign-in alone grants no access to Health Connect or cloud records. Local health history and pins do not migrate with sign-in.

## 0.36.0 · Choose people directly

From Home, tap Compare with friends. On a connected board, choose a name or Everyone above the results. A name brings the friend beside you. Always compare remembers the choice on this device. Clear favourite removes that preference. Open standings for the XP legend or pin XP in Choose stats. Common missing charts have shortcuts and other choices are grouped under All other stats. Previously pinned health cards and sharing choices still work.

## 0.35.0 · Personal weekly goals and favourite friends

Home → Weekly goal uses the current local Monday through Sunday. The default is three qualifying dates, adjustable to 1–7. Tap any column to inspect the current or five earlier weeks. They use the current goal and existing date ledger only. Saving or resetting XP triggers a new local read. The six-week display never creates XP. It can show only dates previously saved on this device.

In Compare, tap a friend’s name and choose Always compare. This stores one ID in account-specific preferences and restores that page and focus on the next visit. Tap your own name to return to the group, or remove the favourite. Full matching windows can show absolute differences without ranking health values. XP still ranks the entire group. Steps use segmented bars and sleep uses end markers.

Tap any supported measurement in Compare for a private day-by-day trend on multi-day windows. It reuses the Health Connect reads behind your average. Only the original summary follows the sharing preference. Sleep and stages use smooth lines between consecutive days only. Columns show steps and other measurements. Use Earlier and Later to navigate longer imports, and tap a day to inspect its actual value. Means include the selected window’s recorded values, including a partial current day if imported. Completed-week comparisons exclude today. Personal totals appear under Daily details.

## 0.34.0 · Return visits

Since your last check uses a per-account, per-period set of local Android Keystore keyed fingerprints. Compare checks only after all friend reads succeeded. The first snapshot is quiet, repeated snapshots stay quiet, older dates and own rows are ignored. A shared result with a new end date, amount or coverage counts as changed. The summary does not distinguish which field changed. Tapping a new result uses the normal detail action, including any auto-share preference. Private display names, raw readings and time series are absent from this cache. App storage clearing removes local markers.

The rolling seven-day milestone combines earned dates across current device XP scores. Two people earning XP on one date count twice. Each seven person-days completes a segment. This is a visualization of the viewer’s group, not a synchronized group challenge. Different friends can see different totals. It issues no rewards.

The XP ring focuses one person. Metric bars label each participant, recorded-day coverage if partial and the exact reading or reason for absence. Next and Previous page through groups larger than three friends plus you. Tapping a live stat opens the full group. Unpopulated cards are compact shortcuts.

## 0.33.0 · 14 December 2026

### From invitation to shared results

1. In Friends or the empty Compare screen, enable requests by ID to receive requests. Invite a friend opens Android sharing. The link contains the public friend ID after #invite= and carries no session or health information. Disable requests to stop receiving requests through an existing link. This is a reusable ID link, not a secret token.
2. The landing page displays the ID, a link to STRIDE and installer options. Open the invitation, check the account and send a request. If a messaging app drops the link, paste the ID or full URL into Compare. Each friendship requires acceptance.
3. After a friend accepts, open Compare. Choose yesterday, seven or thirty completed local calendar days. Tap Choose stats to pin up to six measurements. Pins are stored by signed-in account on this phone. XP reads saved dates even when unpinned. Other measurements need Health Connect permission. Cloud results do not fill these cards.
4. Refresh all reloads the board and selected readings. A successful friend check time is the time this phone fetched summaries. Source watch sync times are unavailable. The XP card compares the current seven-day total with the prior seven completed days when both have data. A gap or shared place uses only current scores, across all pages.
5. Sharing settings offers independent choices for opened stats and pinned stats. Pinning alone never authorizes sending a new stat. Pinned sharing includes all accepted friends, runs immediately when enabled and refreshes with the selected period, Compare entry or a date change. Changing pins disables pinned sharing. Pause all stops automatic sends. Manage sharing removes previous summaries for a selected friend. Existing in-flight sends may complete.
6. Private XP counts each qualifying saved day once. No qualifying dates means an absent local result. Previously shared valid snapshots may remain visible to friends until replaced or removed. The backend validates ranges but cannot independently verify the underlying watch readings. Do not convert device scores to redeemable rewards.

### Device acceptance checks

Use three consenting accounts. Verify link routing after app restart, Google cancellation, new requests, acceptance, expired permissions, different time zones, partial coverage, ties, muted animations, TalkBack and text at 200%. Compare with a fourth peer to check paging. Revoke sharing and confirm removed summaries on the second device. Never publish real test readings.

## 0.28.0 dashboard

One period drives an XP ring per person and 21 metric cards. Tap a name to change the highlighted values. A full ring represents 50 XP per date in the selected period. Places cover the whole group. Use Previous and Next to compare yourself with up to three friends per page. Each card uses the visible group's largest reading as its scale. Compare bars within a card only. A dash indicates missing data. Live cards open the reading and sharing controls. The fictional example only changes focus.

## 0.27.0 overview

After a friend connects, the board opens with all 22 measurements. Choose yesterday, 7 days or 30 days once. Read across a row for the same metric. Bars use that row's largest available value. Compare bar lengths only within one row. A dash means no current matching result, which can include missing data, an unavailable connection or an older share. Swipe across for more people. Only device-reported XP has places.

Tap a row to inspect coverage, add your own value or confirm sharing. Use All stats to return. The table includes directly shared summaries and results previewed during the current comparison session. It never initiates 22 Health Connect reads. Previously configured automatic per-stat reads run on the detail view. Empty accounts can open a fictional example. Health and Home are back as direct destinations. Older entries below describe their original versions.

0.25.0 adds a 22-item selector. Stages are clipped to calendar days and merged for overlap. Missing stages stay blank. Fixed heart-rate bands start at 100, 120, 140, 160 and 180 bpm. STRIDE estimates load as observed minutes times band number, ignoring sample gaps over 60 seconds and days with less than a minute observed. Coverage can vary by device. This is a custom estimate, separate from Fitbit. Release bundles require production signing. Upgrade all friends before sharing new keys.

## Weekly XP in 0.24.0

Select XP and 7 days. The board orders available scores through yesterday and gives equal scores the same place. The next place skips tied entries. No score means no place. These are rolling device-reported standings. No permanent trophy or verified award is issued.

Compare remembers your period and measurement for this account on this phone. Open XP and enable Auto-save XP to read qualifying dates from permitted steps and sleep when you view XP. Other stats have separate private refresh switches. Nothing syncs while STRIDE is closed. Turn switches off individually or reset private XP to clear all automatic refresh selections on this device. Always confirm recipients before sharing.

Use Profile for Health, My week and settings. Friends manages requests and groups. Challenges remains at the top of Compare.

## Everyday use

Compare opens after onboarding or the update overview. If you have no friends yet, sign in, save your profile and send a request using a friend's username. For incoming requests choose View requests. The sample comparison is optional and fictional.

Everyone in your loaded friends list has a row. Friends need to share with you directly. They cannot see each other's rows through your board. Pick one measurement and one period for everyone. On compact displays, open the measurement or period menu. Challenges at the top opens competitive events.

* Sleep and exercise show duration. Pulse means resting heart rate. These are separate from provider Cardio Load and Recovery.
* Yesterday is the most recent complete local date. Seven and thirty days end yesterday. Averages use recorded days only. Each row shows its coverage. Equal windows may have different numbers of recorded days.
* XP totals count saved dates with qualifying steps or sleep. These device totals are unverified. Sharing does not award XP.
* Missing data has no measured value. An older summary is labeled with its date. Refresh checks shared summaries for the loaded friends. Revisit Friends to refresh membership.

## Sharing

Add your result to preview it privately with existing Health access. A matching result you already sent can appear as You · shared. Choose Update mine to reread it. Select recipients individually, inspect the value and period, then confirm once. No recipients are preselected. Each friend receives your summary and coverage only. A new result replaces that measurement and period length for that recipient. Under Manage sharing, removal affects all your summaries sent to that one friend. It leaves local data intact.

## Engineering and validation

FriendBoard matches metric, span, end date and sender direction. It drops disconnected peers and deduplicates selected recipients. The Android client calls the existing compare_friend RPC for each recipient with up to four simultaneous calls. Reads load all available periods for each friend so filter changes are local. The current friendship query loads up to 100 peers. Partial writes are possible. Check Refresh after an interrupted share before retrying. No new tables or privileges.

Before production, test with three consenting test accounts. Share different coverage from B and C to A for identical dates. Verify both rows on A, switch periods, then have A share with B only. Ensure C receives nothing. Repeat for both recipients and remove B's shares independently. Test friendship removal, offline retry, relaunch and expiry across midnight. Verify TalkBack reads name, value and coverage. Do not use personal health records as fixtures.
