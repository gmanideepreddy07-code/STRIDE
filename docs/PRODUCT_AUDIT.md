# STRIDE · First-use and daily-use audit

## 0.36.0 | Does it help me compare?

A returning user wants to see a person, a time window and a result. The earlier design asked them to read two calendars, understand a level and discover an invisible action inside the leaderboard before they could focus on their friend. Those are costs imposed by the screen.

| Friction | Change | Acceptance check |
| --- | --- | --- |
| The tallest object on Home was a photo with lifetime points. A saved date is a record of an import, not a fitness assessment. | Shorten the cover. Keep date, comparison and Health access prominent. Put the rolling log, rank and level in one disclosure. | Home can open Compare with one tap. The current Monday-based target stays visible without expanding the rolling log. |
| One ring per person made a missing XP score look like inactivity. People interested in sleep had to scroll past rankings. | Keep ranks and milestones behind standings by default. Honour existing XP pins. | Compare an empty board and a pinned XP board. No extra permissions or changes to auto-share. |
| Choosing someone depended on discovering that their name in a legend was tappable. | Offer Everyone and named filters. Keep the whole group and put the selected person beside you. | Check duplicate names and page navigation. Only a complete matching pair can show a gap. |
| A first visit presented up to 21 ungrouped measurements. | Use four frequent choices, then group the remaining options under All other stats. Keep known and pinned results in cards. | Every non-XP choice occurs once as a card or shortcut. XP details stay available through standings. |
| Repeated explanations competed with actual readings. | Remove the per-card warning for incomplete pairs. Keep the actual day counts and absence reasons. Clarify the saved-day flow and estimated load. | Review partial, missing and recorded-zero rows together. |

Outstanding evidence before broad rollout includes two-way friend use with real consent, revoked sharing on a second device and hands-on TalkBack. The new presentation does not solve the trust limits of device-reported XP. Confirm that new users can find less-common metrics in the disclosure before reducing it further.

## 0.34.0 · 14 December 2026

The main question for a returning visitor is what has changed. The previous dashboard required checking each measurement and matching initials to colours. The new board highlights changed stats, names people directly and uses IDs when names collide. Empty measurements are compact buttons. A group with visible scores can reach seven combined saved days without goals for sleep duration, heart rate or exercise intensity.

Remaining friction: someone without friends still needs account setup, a request and reciprocal sharing. A group larger than four requires paging on the overview. The milestone is a rolling total visible to the viewer. It does not establish a server-verified team event. A real return-visit rate has not been measured. Avoid making a retention claim based on these previews.

Next design test: recruit three consenting users. Ask each to sign in, find their first invitation, compare one week of steps, explain the group total, identify missing data and pause sharing. Record completion, wrong turns and time to the first correct comparison without prompting. Repeat at 200% text, with reduced motion and with TalkBack. The pass condition is for everyone to explain both the result and who can see it.

## 0.33.0 follow-up

The example is collapsed, requests appear earlier, invitations open a recipient review, selected stats refresh together and the board reports the period and fetch time. Missing local XP no longer supplies a new zero to the group. Separate switches control pinned refresh and opened-stat sharing. No health data is sent simply by visiting the invitation website.

Open issues include server-verified daily XP, historical trends for friends, device timestamps and proof with multiple independent phones. A friend summary is overwritten for the same metric and period. The weekly change therefore uses only the local saved-date history. Test actual sharing revocation, Google Health consent and accessible navigation before calling this flow production ready.

## 14 December 2026 · 0.32.0 review

5/10 for casual group competition. Based on implementation, private test profiles and device checks. No new end-to-end friend session or visual accessibility sign-off.

### Quick wins

- Put the sample board behind View example. Show one next action for each missing step, including pending requests.
- Put recorded days and freshness on each card. Replace ambiguous dashes with No records, Not shared or Out of date as appropriate.
- Label the default period with exact dates ending yesterday. Explain the flat 50 personal XP per qualifying date separately from competitive scores.

### Bold bets

- Add a revocable invitation link that takes a friend straight to the correct group after login. Test three independent accounts joining without instructions.
- Let each person select stats to refresh together on app open. Separate sharing permission from chart navigation, show recipients and support a single pause action.
- Add a weekly group recap with comparable dates, ties and a transparent server-calculated XP breakdown. Never rank physiology or reward excessive activity.
- Test sign-in, missing records, cloud consent, stale data, revocation and updates on physical devices. Check TalkBack reading order, keyboard focus, reduced motion, contrast and 200% text on every theme.

13 December 2026 · Android preview 0.21.0 · Baseline 0.20.0

**The biggest problem was trust.** I could see “0 XP” without having imported anything. After importing, I could earn XP in a preview, leave and see zero again. The app made these states look like a lost reward. The new flow names the state, explains how to save and tells me when a repeat import adds nothing.

This audit combines a simulated customer walkthrough, code inspection, synthetic Compose previews, domain tests and color calculations. It is not a study with recruited users. The walkthrough assumes a first-time customer who wants a personal dashboard first and a single friend comparison later.

## Phase 1 · First-time friction log

| Step | What went wrong in 0.20 | Impact | Fix |
|---|---|---|---|
| Launch | “Explore STRIDE” led to a second release screen. I had to dismiss the product twice before using it. | Blocker for fast setup | B1 |
| Decide whether to register | The opening pitch put private tracking and social setup in the same paragraph without a direct route to either. | High | B1 |
| Arrive on Home | A big zero looked like a measurement. Today’s white circle looked like an award. The dates looked tappable and did nothing. | High | B3 |
| Start an import | “Import steps & sleep” just changed tabs. “Update progress” was equally indirect. | High | Q1 |
| Allow data | Broad permissions could lead to many unrelated record counts before seeing steps. A missing category and an empty day both felt like failure. | High | B2 |
| Wait | A read of up to 30 days lacked a cancel control. Read feedback and saving feedback were easy to miss. | High | Q2 |
| Understand XP | I had to infer whether a total was temporary, new, cumulative or a duplicate. | High | B2 |
| Leave and return | An unsaved preview disappeared. Saved XP and the optional encrypted history copy are different features with similar names. | High | B2, B3 |
| Register | A disabled submit button gave no explanation for malformed addresses. Software keyboard navigation had no explicit next or done action. | High | Q3 |
| Find a partner | Anonymous users landed on empty comparison bars. A person with no friends got the same visual result as a friend who had not shared. | High | Q4 |
| Compare | XP could be offscreen. “Month” meant the prior 30 days, not a calendar month. A dash could mean no data, a stale date or a request still loading. | High | Q4, B4 |
| Review consent | I could remove everything I shared with someone but could not see the entire list first. | High | B4 |
| Join a cup | Room cups routed to People, so I had to discover Rooms for myself. | Medium | Q5 |
| Disconnect | One action could remove my local progress and history. Shared summaries survived and the consequence was not explicit enough. | Critical | Q6 |
| Increase text size | Five tabs competed for one row. Small day numbers used color and tiny dots. Labels in the reorder screen spoke internal names. | High | Q7 |

## Phase 2 · Quick Wins applied

| Change | Exact interaction |
|---|---|
| Q1 · Accurate verbs | Home says **Open Health**. The Health button names the chosen duration, or **Count allowed records** when no XP category is available. |
| Q2 · Make waiting reversible | Show the category or day being read. **Cancel import** interrupts the read stage. Hide cancel while persisting results. |
| Q3 · Fix the form | Keep registration and sign-in separate. Show an example email after invalid input. Next advances to password. Done invokes the same guarded submit action. Resize content above the keyboard. |
| Q4 · Remove empty comparisons | Offer sign-in or finding a friend before showing comparison controls. Wrap metric choices. Use **Yesterday**, **7 days**, **30 days** and an end date. Give a route to Health for missing access or records. |
| Q5 · Send people where the label promises | Compete → Room cups now enters Rooms directly for an authenticated person with a profile. Android Back returns to Compete. |
| Q6 · State destructive consequences | Confirm disconnect with **Keep connected** and **Disconnect and erase**. Explain that Health Connect records and existing friend shares remain. |
| Q7 · Make controls discoverable | Add explicit tab roles, public-facing names, larger date targets, selected state, status announcements and wrapping controls. Hide ornamental arrows from speech. |

## Phase 3 · Bold Bets implemented

1. **Choose the first destination.** People opening a friend invitation should not have to connect a wearable. The welcome screen offers Health Connect, Friends or browsing. First-time release details expand inline. Existing users retain the upgrade overview.
2. **Fast import with a receipt.** People need to know what the import changed. Daily reads use steps and sleep by default when available. A checkbox adds other allowed record counts. The receipt distinguishes a temporary preview, newly saved dates, already counted dates and no qualifying records. Repeating an import does not create another reward.
3. **A week you can inspect.** Tap a date to see why that date did or did not earn saved XP. Positive dates show +50 in text. The first-use hero reads YOUR WEEK instead of implying a measured zero. No loss language, penalties or streak pressure.
4. **A sharing review for each friend.** Select an accepted friend, compare matching periods, then expand **Shared with…**. See each saved metric, value, period and date before deciding whether to remove all shares for that person. A private preview never auto-publishes. A previously shared date stays visible in the review even if it no longer matches the comparison.

## Phase 4 · Accessibility and inclusion

### Quick Wins

- **Screen readers.** Tab roles and selected state, expanded/collapsed sections, human-readable day labels, polite XP/error feedback and explicit recorded-day counts. Large numbers still have text equivalents. Verify speech order on a real device, especially the date cells.
- **Keyboard.** Email Next, password Done, native button focus and keyboard insets. Test Tab, Shift+Tab, Enter and Android Back with a physical keyboard. No hardware-keyboard pass is implied.
- **Scale and reach.** The phone tab bar wraps into two rows with text labels when available width per font scale is small. Dates have a minimum 48 dp target and scroll horizontally to the latest day. Metric filters wrap. Setup buttons and the import action remain full width.
- **Cognitive load.** Keep sample content under Profile, show one primary setup step, announce temporary versus saved state and preserve optional disclosure. Avoid ranking resting heart rate, exercise volume or sleep duration.
- **Motion.** Existing reveal transitions respect reduced motion. New receipts and date explanations appear without a required animation. No result depends on watching a transition.

### Measured color pairs

Ratios calculated from the shipped sRGB theme constants using relative luminance. The internal review target was 4.5 to 1 for normal text. These figures cover opaque token pairs only. Photographs, disabled controls, composited glass and focus states need separate visual checks.

| Theme | Button text / accent | Accent / surface | Muted text / surface |
|---|---:|---:|---:|
| Midnight | 7.63 | 6.59 | 8.31 |
| Graphite | 16.44 | 12.05 | 7.06 |
| Mono | 18.42 | 15.06 | 7.87 |
| Ocean | 10.97 | 8.17 | 7.17 |
| Aurora | 9.05 | 7.04 | 7.49 |
| Light | 8.14 | 8.14 | 7.44 |

### Bold Bets and remaining acceptance checks

- **Trust before growth.** Test the same two phones across midnight and across time zones. Confirm mismatched dates stay out of the chart. Refresh after withdrawal and after blocking. Screenshots already viewed cannot be recalled.
- **Real-world accessibility.** Test TalkBack and Switch Access on an authorized test phone with synthetic records. Check 200% text, landscape, keyboard focus visibility, one-handed reach, high contrast and long names. Run cold start and chart performance traces on a lower-end phone. These are open checks.
- **Known product boundaries.** No automatic background import, no native Cardio Load or Recovery score, no provider-verified competitive XP and no remote recovery for a deleted private ledger. Compete uses local completed days. Do not imply that exercise minutes are cardio load or that resting pulse is a recovery score.

## 0.21.0 validation — 2026-12-13

Final debug build, tests, lint and screenshot generation passed in 3m26s. 60 JVM tests passed including four receipt cases. Lint reported zero errors and 14 warnings. APK v2 signature verified. Installed preserving data on A001T. Package manager confirmed 0.21.0-daily-preview (22) and Android reported a 1123 ms cold launch and foreground activity. The filtered accessibility dump did not return expected control labels. First-run interaction, TalkBack, real imports and two-phone flows remain unverified. No database changes or SQL rerun.

Inspected synthetic 340 dp Home and Friends and 360 dp onboarding at 1.5x, receipt states and saved Light Home at 1.3x, Midnight Home and the update overview. First pass showed white XP fading into the light background and earlier dates at the start of the compact strip. Darkened the lower artwork and date backing, substituted YOUR WEEK for missing saved XP, and used reversed scrolling to keep today at the trailing edge. Confirmed these fixes in the second render. Large fonts require scrolling to see older dates. Host previews do not exercise actual taps or keyboard order.
