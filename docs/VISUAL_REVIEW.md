# Visual review — 2026-12-09

## 0.29.0 · Theme gallery

Rendered the same fictional weekly comparison in seven themes. The saved theme keys stay stable. Apple Glass uses softly tinted backgrounds and translucent surfaces. Nothing Mono uses its original neutral base and desaturated photography. XP labels use the main text color in Mono for legibility. Real user data is absent from these fixtures.

| Apple Glass | Nothing Mono | Afterglow |
|---|---|---|
| ![Apple Glass](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteApple_767864aa_0.png) | ![Nothing Mono](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteMono_767864aa_0.png) | ![Afterglow](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteMidnight_767864aa_0.png) |

| Volt | Lagoon | Ultraviolet | Citrus |
|---|---|---|---|
| ![Volt](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteGraphite_767864aa_0.png) | ![Lagoon](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteOcean_767864aa_0.png) | ![Ultraviolet](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteAurora_767864aa_0.png) | ![Citrus](../app/src/screenshotTestDebug/reference/app/stride/AppPreviewsKt/PaletteLight_767864aa_0.png) |

0.28.0 · Inspected rendered XP rings and chart cards on standard and compact large-text fixtures. The narrow layout stacks the legend under the rings and uses a single column.

0.27.0 · Reviewed standard and enlarged comparison previews, sign-in, Home in dark and Light, Profile and onboarding. Corrected white title contrast over the Light theme Home photo. The comparison header wraps at enlarged text and the navigation uses two rows. Horizontal scrolling is necessary for large groups. Values and XP places remain visible independently of color.

0.24.0 · Reviewed the three-tab Compare preview with fictional data and Profile with direct Health and My week links. Phone confirmed the empty state.

Real native Compose host renders were generated with the optional screenshot plugin and opened for inspection. These are renders of AnalyticsScreen, not mockups and not emulator screenshots. Motion is disabled in preview fixtures so the final visual state is deterministic.

Inspected final references:
- ActivityDark: 400dp wide, line/area chart, readable scale, selected day visible.
- ActivityLight: 400dp wide, dark green curve and text on the light palette.
- SleepDark: 400dp wide, distinct ring segments and corresponding exact stage labels.
- RecoveryDark: 400dp wide, intentionally unavailable metrics without fabricated scores.
- SleepLargeText: 360dp wide at 1.5x font scale; text remains readable and the content can scroll. Horizontal selectors scroll rather than truncate their internal labels.

Refinements from the first renders: replaced default purple chip selection with STRIDE primary color; kept selected Tuesday visible on initial load; separated ring segment endcaps; removed the deprecated lifecycle-owner import. Navigation now resets its scroll position when changing tabs.

Evidence lives in app/src/screenshotTestDebug/reference/app/stride/AnalyticsPreviewsKt. Matching PNG copies are delivered in ../STRIDE-0.2.0-previews relative to repository root.

Scope limits: no animation playback or touch interaction was observed; no screen-reader session or complete contrast audit; no all-destination/all-theme/tablet acceptance. This review does not complete M1. Screenshot comparison validation has not been run; these inspected renders are the initial references for future regression testing.


## Navigation preview — 2026-12-09

Inspected twelve new AppPreviewsKt references: Home/Analytics/Squads/Compete/Profile at phone widths; Home in Midnight, Graphite, Mono, Ocean, Aurora and Light; Home at 840dp tablet width; welcome at 360dp and 1.5x font scale. Visible typography, selected navigation and controls fit these renders. Content continues by scrolling below the viewport. This is not the full destination/theme cross product. No device interaction, animation playback, TalkBack or runtime state restoration was verified. Earlier scroll-reset behavior is superseded by Navigation Compose save/restore configuration, pending runtime verification.

## Physical phone check — 2026-12-09

Nothing Phone (3a) Lite / A001T authorized over USB. Installed version 0.3.0 successfully and launched app.stride.demo/app.stride.MainActivity (cold start reported 925 ms, single observation, not a benchmark).

Verified through visible UI hierarchy: all five tabs open; Activity-to-Sleep selection changes the chart; navigation settings open; moving Home later changes both the settings list and bottom bar; Android Back returns to Profile; the changed order survives force-stop/relaunch. Restored original tab order and left Home open. Existing Mono theme and quest enrollments were preserved. XP remains zero.

Visually inspected physical-device screenshots of Home, Activity, Sleep and navigation settings. Other captures are evidence only, not a complete visual review. Screenshots are in ../STRIDE-0.3.0-device-checks. No reset, deep-link, TalkBack, full theme matrix, motion timing or performance acceptance performed. M1 remains in progress.


## Offline and health preview — 2026-12-09

New offline composer/feed and health-connection screen are implemented in 0.4.0. No new screenshot inspection yet because the phone disconnected before installation. Earlier 0.3.0 renders do not validate these new screens. Keep visual acceptance open.


## Health history checkpoint — 2026-12-10

Inspected HealthHistoryPhone at 400dp and HealthHistoryLargeText at 360dp / 1.5x font. Date range wraps at larger text size, totals and coverage remain readable, daily detail preserves absent values as No records, and content continues below the viewport by scrolling. Fixtures are labeled synthetic; these are host renders, not on-device health results. Evidence: app/src/screenshotTestDebug/reference/app/stride/HealthPreviewsKt/.

OfflineFeedPhone host render also inspected: fictional and owner-created post states, cheer counts and owner-only Delete fit at 400dp. Preview fixture regeneration succeeded in 1m 23s. This does not verify interactions or persistence.


## 0.11.0 — 2026-12-12

Inspected enlarged-font builder and team-review host renders. Name/description fields, original Orbit banner, categories, participant form and readable team/rules review are visible. Format chips scroll horizontally. Full screen interaction, TalkBack and maximum font testing remain pending on phone.

## 0.14.0 — 2026-12-13

Inspected the 360dp scorecard at 1.3x font. Both numeric scores and game status remain readable, with distinct colored progress bars and a visible unverified-device explanation. The preview uses synthetic values. Live two-person rendering is unverified.

## 0.15.0 — 2026-12-13

Inspected synthetic host screenshots for cup standings at 1.3x font and Health history. Two second-place labels match tied scores, with a visible You label. Health bars were initially captured at the first frame. Enabled reduced motion only in the screenshot fixture and re-rendered the Health previews successfully in 55 seconds. Pixel checks show decreasing bar heights across recorded step values with a dash at the missing day. The chart scrolls horizontally with part of the next date visible. On-device gesture and TalkBack checks are still pending.

## 0.16.0 — 2026-12-13

Inspected Aurora and final Midnight Home renders and synthetic personal XP at 1.3x font. Confined contour drawing to artwork bounds and shortened import CTA. The preview renderer lacks an Android package service. Inspection mode shows unavailable Health Connect without starting the permission contract. Production checks are unchanged. 31 host reference images. User interaction and real-device motion still need testing.

## 0.17.0 — 2026-12-13

Inspected phone renders for Home in Midnight, Light and Aurora, Friends, Health, Profile, Compete and the update overview. Revised registration to make both modes accessible before typing. The Health preview models an unavailable provider. Inspected final Home, signed-out Friends and Health again after rendering.

## 0.18.0 — 2026-12-13

Reviewed Midnight and Aurora Home, tablet, Friends, Profile, Compete, unavailable Health, and the update overview host renders. No device screenshot of private data was taken.

## 0.20.0 — 2026-12-13

Inspected host comparison with synthetic weekly sleep averages and release overview. The fixture illustrates the glass-style card. Real device consent and multi-user screens need interactive testing.

## 0.21.0 validation — 2026-12-13

Inspected synthetic 340 dp Home and Friends and 360 dp onboarding at 1.5x, receipt states and saved Light Home at 1.3x, Midnight Home and the update overview. First pass showed white XP fading into the light background and earlier dates at the start of the compact strip. Darkened the lower artwork and date backing, substituted YOUR WEEK for missing saved XP, and used reversed scrolling to keep today at the trailing edge. Confirmed these fixes in the second render. Large fonts require scrolling to see older dates. Host previews do not exercise actual taps or keyboard order.

## 0.22.0 and 0.22.1 · 2026-12-13

Home retains editorial photography. The Settings list removes the large header image and uses distinct icons. Inspected Mono Home, Settings and compact Friends. Small sign-in chips prompted an adaptive full-width selector in 0.22.1. See NAVIGATION_REVIEW.md for accessibility limits.

## 0.23.0 · 2026-12-13

Reviewed CompetePhone and CompactComparison at 340 dp and 1.4 font scale. Fictional four-person charts show aligned values, separate recorded-day counts and large compact selectors. Phone empty-state controls checked separately.
