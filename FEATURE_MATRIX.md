# Feature matrix

Security hardening · Account cleanup, private challenge notifications and per-window screenshot protection implemented. Relay privacy, share rate limits and blocked-author filtering are pending live deployment. Minified release builds locally; matching-signed runtime acceptance remains pending.

Legacy server compatibility · Relay setup defaults to Goa until a response confirms route support. Missing optional endpoints disable only their own features. See [known issues](docs/KNOWN_ISSUES.md) for the five pending migrations and device coverage.

Development · Compare now shows preset reactions and Your turn for a selected friend and the latest received reaction per friend over 24 hours on refresh. No free text or push. New migration 20261225100000_friend_reactions.sql checks friendships and blocks, keeps mutes private, and limits each sender to one per friend per 10 minutes and 12 total per rolling day. Daily expiry is enforced on read and old rows are pruned on send. Profile deletion cascades. Gradle test, lint and assembleDebug passed with 196 tests, 56 warnings and 2 hints. One screenshot validated and 187 isolated pgTAP checks passed. Live clients, notification delivery and concurrent requests untested.

Development · Route selection now follows the plan through invitations, progress and destination-specific postcards. New migration 20261225090000_relay_routes.sql preserves the RPC and defaults old plans to Goa. Older clients display Goa regardless of route. Deploy before enabling new routes. Local Gradle test, lint and assembleDebug passed with 196 tests, 56 warnings and 2 hints. One screenshot validated and 177 isolated pgTAP checks passed. Live upgrades and physical-device sync untested.

Development · Home screen widget with a timestamp and tap to open Today. Uses existing foreground data when signed in, shows tied ranks only when sharing XP and hides yesterday’s values on the next widget refresh. Clears on session removal, account deletion and final widget removal. Local Gradle test, lint and assembleDebug passed with 197 tests, 56 warnings and 2 hints. Rendered and inspected the RemoteViews screenshot with synthetic data. All 172 isolated pgTAP checks passed. Launcher sizing, live sign-out and physical tablet delivery remain untested.

Development — Private workout streaks on feature/rest-day-streaks. Today counts synced workouts by local start day, including late arrivals. Missing days stay No data and other active days count. Review the last 31 days, mark or undo past rest days and reset with confirmation. Two rests per Monday–Sunday week preserve a streak. The third or later starts a new run. Dates persist beyond the read window encrypted on-device by account, with a separate signed-out history. Reset excludes dates through today. Added search terms, privacy text, tests and dark and large-text screenshot references. No new health permissions, backend changes, XP, sharing or release.

Planning · docs/FCM_PLAN.md covers opt-in for social invitations, owner setup, data handling, costs, staging and polling fallback. No implementation or Firebase configuration. Implementation awaits approval. Local test, assembleDebug and lint passed on the unchanged app with 194 tests, 56 warnings and 2 hints. All 172 isolated pgTAP checks passed. No push delivery tested.

Development — Weekly recap sharing on feature/share-weekly-recap. Today → Last week → Share opens a protected image preview. Days saved starts selected. Sleep and step averages and face-off totals are opt-in each time. No friend names, previous-week details, uploads or new permissions. Android receives a read-only PNG from the private recap cache only after Share image. Added Compose and export tests and two screenshot references. No version bump or release.

0.46.0 (50) source update on top of PR #7. The two-stroke S now appears on Home, welcome, launcher and notifications. Includes round and Android themed icons and a What's New entry. Kept the newer Everyone comparison and challenges. Original 0.45.2 Compare work is separate on feature/compare-logo-0452. Debug assembly and Gradle test passed. No device check or APK release. The challenges migration still needs verification before release.

### 0.45.1 · Clearer readings

21 December 2026 · 0.45.1-github (49) released as Latest at https://github.com/gmanideepreddy07-code/STRIDE-updates/releases/tag/v0.45.1-49. Stronger dot glyphs and matching decimal and thousands separators. Scaled-down unit labels for points, hours and minutes. Friends and short banner headings use the display type. Longer titles have more room. Update overview now separates version, header and body, with compact text. No changes to privacy, data or scoring.

### 0.45.0 · Display typography

21 December 2026 · Local STRIDE 0.45.0-github (48). Added the original 5×7 Stride Matrix typeface for the wordmark, main headings, primary Home and dashboard readings, personal Compare totals and Health chart values. Numeric spans leave labels, separators, other scripts and units in Inter. Above 115% font scaling Inter is used throughout. Standard Compose Text remains selectable by accessibility services. No data, XP, permission or sharing changes.

### 0.44.0 · Visual hierarchy and host interaction tests

21 December 2026 · Local STRIDE 0.44.0-github (47) visual overhaul. First pass retained on checkpoint/stride-0.44-first-pass (4e48944). Shared shell now uses a neutral ambient background, aligned numerals, a moving tab highlight and separated panels instead of the track photo, runner banner and full-page glass frame. Real Home readings lead with a berry cardio load dot chart, lavender sleep and citrus steps cards. Friend rows, favourites, missing data and period selection remain. Compare separates the owner reading from friend bars, with reference ticks outside the XP ranking. Health uses coordinated accent lines and a scrubbable halo, controls before the chart, grouped summary and connections. Welcome, accounts, profile, privacy and update views use new banners, group headings and revised wording. Reduced motion snaps selection; no live blur. No backend, data model, XP or permission changes.

### 0.43.0 · Friend shortcuts (local)

21 December 2026 · Local STRIDE 0.43.0-github (46). Home still compares only cardio load, sleep and steps. The starred favourite from Compare now appears first, without changing account or reading indices. Expand a friend to set or remove that favourite or open All stats for that person. The group shortcut still opens everyone. Both use the selected period. Home remembers a supported range on this device. The focus hint now sits beside You at standard text size. The Friends header shows the last successful read time, or a partial-load message, alongside read-only Refresh. Re-entering Home after midnight checks for a new day. Compare sharing settings, XP, backend and permissions unchanged.

### 0.42.0 · Home comparisons (local)

19 December 2026 · Local STRIDE 0.42.0-github (45). Home now opens first. Your circle shows only cardio load, sleep and steps for you and each friend, with an expandable list, daily averages for 7 or 30 completed days or yesterday, matching dates, coverage and missing states. Select a tile for focus and personal history, a friend for full-period differences, or Edit to hide individual columns locally. Named rows, mini trends, personal reference ticks, reduced motion, stacked large text and compact date labels. Compare all stats opens the full group with the same period. Find friends leads to account management with a neutral Back label. Personal dashboard below, daily face-off collapsed. No changes to sharing choices, server, permissions or XP. Public version remains 0.41.0 (44).

0.37.0 adds yesterday and selected-day context, full-period group differences, direct pins and a steps/sleep shortcut.

0.36.0 places comparison and Health first, exposes friend filters directly and groups secondary stats. Pin XP for always-visible standings.

0.35.0 adds weekly goals, six-week recaps, favourites and private interactive daily charts. 0.33–0.34 added invite links, pinned summaries, new-result notices and group XP milestones.

0.32.0 adds a GitHub updater and separate Google Health step and sleep import. Public deployment and live API tests are tracked separately.

0.31.1 adds direct chart entry, auto-sharing opened summaries with accepted friends, shared-result removal on the board and current update overviews. Private three-profile database test covers 22 metrics over three periods.

0.30.0 adds direct Google entry on Compare, automatic private friend IDs and opt-in ID sharing. Live Google provider enabled. End-to-end verification pending.

0.29.0 adds Apple Glass and refreshes five color themes. Seven palettes cover comparison charts, theme swatches, detail views and app controls.

0.28.0 replaces the horizontal comparison table with XP rings and a responsive card grid. Google provider remains disabled pending owner setup.

0.27.0 integrates the Google preview, five tabs and 22-stat overview. Google provider disabled in last check. Optional foreground sync only. Live multi-person delivery, device sync with real records and production signing remain open.

0.24.0 adds rolling XP places with shared ties and optional private refresh on Compare. Device-reported standings do not fulfill the server-verified reward requirement.

Every source bullet is tracked below. Unless explicitly updated, implementation and testing are pending. Foundation preview interactions are not release-complete features.

| ID | Specification section | Requirement | Implementation | Verification |
|---|---|---|---|---|
| R0001 | 1. Role and objective | Google Health and Fitbit integration. | Pending | Not run |
| R0002 | 1. Role and objective | Advanced wearable analytics. | Pending | Not run |
| R0003 | 1. Role and objective | Social networking. | Pending | Not run |
| R0004 | 1. Role and objective | Friends and squads. | Pending | Not run |
| R0005 | 1. Role and objective | Multiplayer challenges. | Pending | Not run |
| R0006 | 1. Role and objective | RPG-style progression. | Pending | Not run |
| R0007 | 1. Role and objective | Seasonal events. | Pending | Not run |
| R0008 | 1. Role and objective | Sleep, recovery and activity insights. | Pending | Not run |
| R0009 | 1. Role and objective | Achievements and tournaments. | Pending | Not run |
| R0010 | 2. Non-negotiable requirements | Application name: STRIDE. | Implemented in manifest | Compilation verified; runtime untested |
| R0011 | 2. Non-negotiable requirements | Platform: Native Android. | Kotlin/Compose project created | Compilation verified; runtime untested |
| R0012 | 2. Non-negotiable requirements | Minimum Android version: Android 10, API 29. | minSdk 29 configured | Runtime untested |
| R0013 | 2. Non-negotiable requirements | Programming language: Kotlin. | Implemented | Compilation verified; runtime untested |
| R0014 | 2. Non-negotiable requirements | UI framework: Jetpack Compose. | Implemented shell | Compilation verified; runtime untested |
| R0015 | 2. Non-negotiable requirements | Architecture: Modular MVVM and Clean Architecture. | Pending | Not run |
| R0016 | 2. Non-negotiable requirements | Backend: Supabase. | Pending | Not run |
| R0017 | 2. Non-negotiable requirements | Cloud database: PostgreSQL. | Pending | Not run |
| R0018 | 2. Non-negotiable requirements | Local database: Room. | Implemented synthetic database | Compiled; runtime pending |
| R0019 | 2. Non-negotiable requirements | Hosting budget: Free tier only. | Pending | Not run |
| R0020 | 2. Non-negotiable requirements | Initial deployment: Private APK. | Pending | Not run |
| R0021 | 2. Non-negotiable requirements | Deliverables: Signed release APK, debug APK and complete source code. | Pending | Not run |
| R0022 | 2. Non-negotiable requirements | Version control: Git and GitHub. | Pending | Not run |
| R0023 | 2. Non-negotiable requirements | Development strategy: Milestone-based. | Pending | Not run |
| R0024 | 2. Non-negotiable requirements | Offline-first functionality. | Pending | Not run |
| R0025 | 2. Non-negotiable requirements | No advertisements. | Pending | Not run |
| R0026 | 2. Non-negotiable requirements | No mandatory subscriptions. | Pending | Not run |
| R0027 | 2. Non-negotiable requirements | No mandatory paid APIs. | Pending | Not run |
| R0028 | 2. Non-negotiable requirements | No automatic paid infrastructure upgrades. | Pending | Not run |
| R0029 | 2. Non-negotiable requirements | AI-ready architecture. | Pending | Not run |
| R0030 | 2. Non-negotiable requirements | Explicit user consent for health integrations. | Pending | Not run |
| R0031 | 2. Non-negotiable requirements | Age-appropriate account eligibility. | Pending | Not run |
| R0032 | 2. Non-negotiable requirements | Secure handling of sensitive data. | Pending | Not run |
| R0033 | 4. Mandatory premium UI design specification | Default Material 3 appearance. | Pending | Not run |
| R0034 | 4. Mandatory premium UI design specification | Generic rectangular card grids on every screen. | Pending | Not run |
| R0035 | 4. Mandatory premium UI design specification | Excessive use of identical rounded containers. | Pending | Not run |
| R0036 | 4. Mandatory premium UI design specification | Basic stock progress indicators everywhere. | Pending | Not run |
| R0037 | 4. Mandatory premium UI design specification | Inconsistent spacing. | Pending | Not run |
| R0038 | 4. Mandatory premium UI design specification | Unnecessary text. | Pending | Not run |
| R0039 | 4. Mandatory premium UI design specification | Placeholder illustrations. | Pending | Not run |
| R0040 | 4. Mandatory premium UI design specification | Unfinished screens. | Pending | Not run |
| R0041 | 4. Mandatory premium UI design specification | Non-functional decorative controls. | Pending | Not run |
| R0042 | 4. Mandatory premium UI design specification | Excessive gradients and visual clutter. | Pending | Not run |
| R0043 | 4. Mandatory premium UI design specification | AMOLED-first surfaces. | Pending | Not run |
| R0044 | 4. Mandatory premium UI design specification | Editorial layouts. | Pending | Not run |
| R0045 | 4. Mandatory premium UI design specification | Large numerical typography. | Pending | Not run |
| R0046 | 4. Mandatory premium UI design specification | Custom vector illustrations. | Pending | Not run |
| R0047 | 4. Mandatory premium UI design specification | Layered visual hierarchy. | Pending | Not run |
| R0048 | 4. Mandatory premium UI design specification | Asymmetric dashboard arrangements where appropriate. | Pending | Not run |
| R0049 | 4. Mandatory premium UI design specification | Carefully designed charts. | Pending | Not run |
| R0050 | 4. Mandatory premium UI design specification | Subtle motion. | Pending | Not run |
| R0051 | 4. Mandatory premium UI design specification | Custom iconography. | Pending | Not run |
| R0052 | 4. Mandatory premium UI design specification | Futuristic gaming-inspired progression. | Pending | Not run |
| R0053 | 4. Mandatory premium UI design specification | Premium profile customization. | Pending | Not run |
| R0054 | 4. Mandatory premium UI design specification | High-quality empty states. | Pending | Not run |
| R0055 | 4. Mandatory premium UI design specification | Minimal but expressive navigation. | Pending | Not run |
| R0056 | 4. Mandatory premium UI design specification | Space Grotesk for headings and branding. | Pending | Not run |
| R0057 | 4. Mandatory premium UI design specification | Inter for body text. | Pending | Not run |
| R0058 | 4. Mandatory premium UI design specification | JetBrains Mono for selected numerical displays. | Pending | Not run |
| R0059 | 4. Mandatory premium UI design specification | Background: #08090A | Pending | Not run |
| R0060 | 4. Mandatory premium UI design specification | Surface: #191C21 | Pending | Not run |
| R0061 | 4. Mandatory premium UI design specification | Primary text: #F5F6F7 | Pending | Not run |
| R0062 | 4. Mandatory premium UI design specification | Secondary text: #9098A4 | Pending | Not run |
| R0063 | 4. Mandatory premium UI design specification | Activity accent: #C5FA78 | Pending | Not run |
| R0064 | 4. Mandatory premium UI design specification | Recovery accent: #75C9FF | Pending | Not run |
| R0065 | 4. Mandatory premium UI design specification | Sleep accent: #B9A0FF | Pending | Not run |
| R0066 | 4. Mandatory premium UI design specification | Reward accent: #FFBD70 | Pending | Not run |
| R0067 | 4. Mandatory premium UI design specification | Animated splash screen. | Pending | Not run |
| R0068 | 4. Mandatory premium UI design specification | Shared-element transitions where supported. | Pending | Not run |
| R0069 | 4. Mandatory premium UI design specification | Smooth chart transitions. | Pending | Not run |
| R0070 | 4. Mandatory premium UI design specification | Expandable analytics. | Pending | Not run |
| R0071 | 4. Mandatory premium UI design specification | Animated level-up experiences. | Pending | Not run |
| R0072 | 4. Mandatory premium UI design specification | Achievement reveal animations. | Pending | Not run |
| R0073 | 4. Mandatory premium UI design specification | Season pass animations. | Pending | Not run |
| R0074 | 4. Mandatory premium UI design specification | Tournament bracket transitions. | Pending | Not run |
| R0075 | 4. Mandatory premium UI design specification | Wrapped presentations. | Pending | Not run |
| R0076 | 4. Mandatory premium UI design specification | Native haptic feedback. | Pending | Not run |
| R0077 | 4. Mandatory premium UI design specification | Skeleton loading states. | Pending | Not run |
| R0078 | 4. Mandatory premium UI design specification | Subtle interaction feedback. | Pending | Not run |
| R0079 | 4. Mandatory premium UI design specification | Produce actual rendered screens for the main navigation destinations. | Pending | Not run |
| R0080 | 4. Mandatory premium UI design specification | Inspect layouts using emulator screenshots. | Pending | Not run |
| R0081 | 4. Mandatory premium UI design specification | Check hierarchy, spacing, contrast and typography. | Pending | Not run |
| R0082 | 4. Mandatory premium UI design specification | Verify different display sizes. | Pending | Not run |
| R0083 | 4. Mandatory premium UI design specification | Refine weak visual areas. | Pending | Not run |
| R0084 | 4. Mandatory premium UI design specification | Maintain a consistent design language across modules. | Pending | Not run |
| R0085 | 5. Technology stack | Kotlin. | Pending | Not run |
| R0086 | 5. Technology stack | Android Gradle Plugin. | Pending | Not run |
| R0087 | 5. Technology stack | Jetpack Compose. | Pending | Not run |
| R0088 | 5. Technology stack | Material 3 primitives with custom styling. | Pending | Not run |
| R0089 | 5. Technology stack | Navigation Compose. | Implemented in M1 preview | Build passes; device interaction pending |
| R0090 | 5. Technology stack | Kotlin Coroutines. | Pending | Not run |
| R0091 | 5. Technology stack | Kotlin Flow and StateFlow. | Pending | Not run |
| R0092 | 5. Technology stack | Hilt dependency injection. | Pending | Not run |
| R0093 | 5. Technology stack | Room. | Implemented synthetic database | Compiled; runtime pending |
| R0094 | 5. Technology stack | Jetpack DataStore. | Pending | Not run |
| R0095 | 5. Technology stack | WorkManager. | Pending | Not run |
| R0096 | 5. Technology stack | Retrofit. | Pending | Not run |
| R0097 | 5. Technology stack | OkHttp. | Pending | Not run |
| R0098 | 5. Technology stack | Kotlin serialization. | Pending | Not run |
| R0099 | 5. Technology stack | Android Keystore. | Pending | Not run |
| R0100 | 5. Technology stack | Health Connect SDK. | Pending | Not run |
| R0101 | 5. Technology stack | Supabase Auth. | Pending | Not run |
| R0102 | 5. Technology stack | Supabase PostgreSQL. | Pending | Not run |
| R0103 | 5. Technology stack | Supabase Realtime. | Pending | Not run |
| R0104 | 5. Technology stack | Supabase Storage. | Pending | Not run |
| R0105 | 5. Technology stack | Supabase Edge Functions. | Pending | Not run |
| R0106 | 5. Technology stack | Firebase Cloud Messaging. | Pending | Not run |
| R0107 | 5. Technology stack | Firebase Crashlytics with sensitive-data filtering. | Pending | Not run |
| R0108 | 5. Technology stack | Jetpack Glance for widgets. | Pending | Not run |
| R0109 | 5. Technology stack | Gradle version catalogs. | Implemented | Compilation verified; runtime untested |
| R0110 | 7. Authentication and onboarding | Welcome screen. | Pending | Not run |
| R0111 | 7. Authentication and onboarding | Animated onboarding. | Pending | Not run |
| R0112 | 7. Authentication and onboarding | Eligible Google account sign-in. | Pending | Not run |
| R0113 | 7. Authentication and onboarding | Supabase authentication. | Pending | Not run |
| R0114 | 7. Authentication and onboarding | Persistent authenticated sessions. | Pending | Not run |
| R0115 | 7. Authentication and onboarding | Username creation. | Pending | Not run |
| R0116 | 7. Authentication and onboarding | Unique username validation. | Pending | Not run |
| R0117 | 7. Authentication and onboarding | Profile picture. | Pending | Not run |
| R0118 | 7. Authentication and onboarding | Customizable profile. | Pending | Not run |
| R0119 | 7. Authentication and onboarding | Age-appropriate eligibility checks. | Pending | Not run |
| R0120 | 7. Authentication and onboarding | Health permission explanations. | Implemented grouped health-category rationale | Compiled; device review pending |
| R0121 | 7. Authentication and onboarding | Optional wearable connection. | Pending | Not run |
| R0122 | 7. Authentication and onboarding | Device capability detection. | Pending | Not run |
| R0123 | 7. Authentication and onboarding | Historical data import progress. | Pending | Not run |
| R0124 | 7. Authentication and onboarding | Squad creation and joining. | Pending | Not run |
| R0125 | 7. Authentication and onboarding | Demo mode. | Partial: synthetic M0 shell | Runtime untested |
| R0126 | 7. Authentication and onboarding | Sign-out. | Pending | Not run |
| R0127 | 7. Authentication and onboarding | Account deletion. | Pending | Not run |
| R0128 | 7. Authentication and onboarding | Data export. | Pending | Not run |
| R0129 | 8. Health integration | API availability. | Pending | Not run |
| R0130 | 8. Health integration | Supported account types. | Pending | Not run |
| R0131 | 8. Health integration | Supervised-account eligibility. | Pending | Not run |
| R0132 | 8. Health integration | OAuth scopes. | Pending | Not run |
| R0133 | 8. Health integration | Developer verification requirements. | Pending | Not run |
| R0134 | 8. Health integration | Device compatibility. | Pending | Not run |
| R0135 | 8. Health integration | Data types. | Pending | Not run |
| R0136 | 8. Health integration | Rate limits. | Pending | Not run |
| R0137 | 8. Health integration | Data retention rules. | Pending | Not run |
| R0138 | 8. Health integration | Restrictions on sharing and derived data. | Pending | Not run |
| R0139 | 8. Health integration | Proprietary score availability. | Pending | Not run |
| R0140 | 8. Health integration | Google Fitbit Air. | Pending | Not run |
| R0141 | 8. Health integration | Fitbit Edge. | Pending | Not run |
| R0142 | 8. Health integration | Google Pixel Watch family. | Pending | Not run |
| R0143 | 8. Health integration | Other supported Fitbit devices. | Pending | Not run |
| R0144 | 8. Health integration | Other Health Connect-compatible devices. | Pending | Not run |
| R0145 | 8. Health integration | Metric identifier. | Pending | Not run |
| R0146 | 8. Health integration | Display name. | Pending | Not run |
| R0147 | 8. Health integration | Unit. | Pending | Not run |
| R0148 | 8. Health integration | Source provider. | Pending | Not run |
| R0149 | 8. Health integration | Supported devices. | Pending | Not run |
| R0150 | 8. Health integration | Required permission. | Pending | Not run |
| R0151 | 8. Health integration | Aggregation method. | Pending | Not run |
| R0152 | 8. Health integration | Available date ranges. | Pending | Not run |
| R0153 | 8. Health integration | Data quality status. | Pending | Not run |
| R0154 | 8. Health integration | Last updated timestamp. | Pending | Not run |
| R0155 | 8. Health integration | Privacy classification. | Pending | Not run |
| R0156 | 8. Health integration | Visualization type. | Pending | Not run |
| R0157 | 8. Health integration | Steps. | Pending | Not run |
| R0158 | 8. Health integration | Distance. | Pending | Not run |
| R0159 | 8. Health integration | Floors climbed. | Pending | Not run |
| R0160 | 8. Health integration | Active minutes. | Pending | Not run |
| R0161 | 8. Health integration | Active Zone Minutes. | Pending | Not run |
| R0162 | 8. Health integration | Workout sessions. | Pending | Not run |
| R0163 | 8. Health integration | Exercise type. | Pending | Not run |
| R0164 | 8. Health integration | Exercise duration. | Pending | Not run |
| R0165 | 8. Health integration | Speed. | Pending | Not run |
| R0166 | 8. Health integration | Cadence. | Pending | Not run |
| R0167 | 8. Health integration | Stride length. | Pending | Not run |
| R0168 | 8. Health integration | Heart rate. | Pending | Not run |
| R0169 | 8. Health integration | Resting heart rate. | Pending | Not run |
| R0170 | 8. Health integration | Heart rate zones. | Pending | Not run |
| R0171 | 8. Health integration | Heart rate variability. | Pending | Not run |
| R0172 | 8. Health integration | VO2 max. | Pending | Not run |
| R0173 | 8. Health integration | Cardio fitness. | Pending | Not run |
| R0174 | 8. Health integration | Cardio load and target load, if available. | Pending | Not run |
| R0175 | 8. Health integration | Sleep sessions. | Pending | Not run |
| R0176 | 8. Health integration | Sleep duration. | Pending | Not run |
| R0177 | 8. Health integration | Sleep stages. | Pending | Not run |
| R0178 | 8. Health integration | Awake time. | Pending | Not run |
| R0179 | 8. Health integration | Light sleep. | Pending | Not run |
| R0180 | 8. Health integration | Deep sleep. | Pending | Not run |
| R0181 | 8. Health integration | REM sleep. | Pending | Not run |
| R0182 | 8. Health integration | Sleep efficiency. | Pending | Not run |
| R0183 | 8. Health integration | Naps. | Pending | Not run |
| R0184 | 8. Health integration | Bedtime history. | Pending | Not run |
| R0185 | 8. Health integration | Wake time history. | Pending | Not run |
| R0186 | 8. Health integration | Sleep consistency. | Pending | Not run |
| R0187 | 8. Health integration | Native sleep score, if exposed. | Pending | Not run |
| R0188 | 8. Health integration | Readiness score, if exposed. | Pending | Not run |
| R0189 | 8. Health integration | Personal HRV history. | Pending | Not run |
| R0190 | 8. Health integration | Resting heart rate trends. | Pending | Not run |
| R0191 | 8. Health integration | Respiratory rate. | Pending | Not run |
| R0192 | 8. Health integration | Skin temperature variation. | Pending | Not run |
| R0193 | 8. Health integration | Blood oxygen measurements. | Pending | Not run |
| R0194 | 8. Health integration | Other supported recovery indicators. | Pending | Not run |
| R0195 | 8. Health integration | Supported ECG records. | Pending | Not run |
| R0196 | 8. Health integration | Irregular rhythm information, if authorized and exposed. | Pending | Not run |
| R0197 | 8. Health integration | Additional future health data types. | Pending | Not run |
| R0198 | 8. Health integration | Automatic background synchronization. | Pending | Not run |
| R0199 | 8. Health integration | Manual pull-to-refresh. | Pending | Not run |
| R0200 | 8. Health integration | All available authorized historical import. | Pending | Not run |
| R0201 | 8. Health integration | Incremental synchronization. | Pending | Not run |
| R0202 | 8. Health integration | Provider-specific synchronization cursors. | Pending | Not run |
| R0203 | 8. Health integration | Offline caching. | Pending | Not run |
| R0204 | 8. Health integration | Background-read permissions where supported. | Pending | Not run |
| R0205 | 8. Health integration | Historical-read permissions where supported. | Pending | Not run |
| R0206 | 8. Health integration | Retry with exponential backoff. | Pending | Not run |
| R0207 | 8. Health integration | Rate-limit handling. | Pending | Not run |
| R0208 | 8. Health integration | Token expiration handling. | Pending | Not run |
| R0209 | 8. Health integration | Time-zone-aware aggregation. | Pending | Not run |
| R0210 | 8. Health integration | Device switching. | Pending | Not run |
| R0211 | 8. Health integration | Permission revocation. | Pending | Not run |
| R0212 | 8. Health integration | Synchronization diagnostics. | Pending | Not run |
| R0213 | 8. Health integration | Data source attribution. | Pending | Not run |
| R0214 | 8. Health integration | Deduplication between providers. | Pending | Not run |
| R0215 | 8. Health integration | Record updates and deletions. | Pending | Not run |
| R0216 | 8. Health integration | Available. | Pending | Not run |
| R0217 | 8. Health integration | Unavailable. | Pending | Not run |
| R0218 | 8. Health integration | Permission required. | Pending | Not run |
| R0219 | 8. Health integration | Unsupported device. | Pending | Not run |
| R0220 | 8. Health integration | Incomplete. | Pending | Not run |
| R0221 | 8. Health integration | Stale. | Pending | Not run |
| R0222 | 8. Health integration | Synchronizing. | Pending | Not run |
| R0223 | 8. Health integration | Error. | Pending | Not run |
| R0224 | 9. Social-first home screen | Current squad. | Pending | Not run |
| R0225 | 9. Social-first home screen | Friends' voluntarily shared activity updates. | Pending | Not run |
| R0226 | 9. Social-first home screen | Active challenges. | Pending | Not run |
| R0227 | 9. Social-first home screen | Squad event participation. | Pending | Not run |
| R0228 | 9. Social-first home screen | XP and level progression. | Pending | Not run |
| R0229 | 9. Social-first home screen | New achievements. | Pending | Not run |
| R0230 | 9. Social-first home screen | Current season. | Pending | Not run |
| R0231 | 9. Social-first home screen | Upcoming events. | Pending | Not run |
| R0232 | 9. Social-first home screen | Team milestones. | Pending | Not run |
| R0233 | 9. Social-first home screen | Latest social notifications. | Pending | Not run |
| R0234 | 10. Personal health dashboards | Activity history. | Pending | Not run |
| R0235 | 10. Personal health dashboards | Steps and distance history. | Pending | Not run |
| R0236 | 10. Personal health dashboards | Workout session browser. | Pending | Not run |
| R0237 | 10. Personal health dashboards | Heart rate visualizations. | Pending | Not run |
| R0238 | 10. Personal health dashboards | Exercise summaries. | Pending | Not run |
| R0239 | 10. Personal health dashboards | Supported cardio measurements. | Pending | Not run |
| R0240 | 10. Personal health dashboards | Interactive date selection. | Pending | Not run |
| R0241 | 10. Personal health dashboards | Native sleep score when available. | Pending | Not run |
| R0242 | 10. Personal health dashboards | Sleep session detail. | Pending | Not run |
| R0243 | 10. Personal health dashboards | Interactive hypnogram. | Pending | Not run |
| R0244 | 10. Personal health dashboards | Sleep stage breakdown. | Pending | Not run |
| R0245 | 10. Personal health dashboards | Bedtime and wake history. | Pending | Not run |
| R0246 | 10. Personal health dashboards | Sleep consistency. | Pending | Not run |
| R0247 | 10. Personal health dashboards | Naps. | Pending | Not run |
| R0248 | 10. Personal health dashboards | Overnight respiratory and oxygen data. | Pending | Not run |
| R0249 | 10. Personal health dashboards | Private historical comparisons. | Pending | Not run |
| R0250 | 10. Personal health dashboards | Native readiness score when available. | Pending | Not run |
| R0251 | 10. Personal health dashboards | HRV history. | Pending | Not run |
| R0252 | 10. Personal health dashboards | Resting heart rate. | Pending | Not run |
| R0253 | 10. Personal health dashboards | Personal historical baselines. | Pending | Not run |
| R0254 | 10. Personal health dashboards | Respiratory trends. | Pending | Not run |
| R0255 | 10. Personal health dashboards | Skin temperature trends. | Pending | Not run |
| R0256 | 10. Personal health dashboards | Blood oxygen history. | Pending | Not run |
| R0257 | 10. Personal health dashboards | Private recovery summaries. | Pending | Not run |
| R0258 | 11. Advanced analytics engine | Daily, weekly, monthly and yearly views. | Pending | Not run |
| R0259 | 11. Advanced analytics engine | Custom date ranges. | Pending | Not run |
| R0260 | 11. Advanced analytics engine | Interactive graphs. | Pending | Not run |
| R0261 | 11. Advanced analytics engine | Personal historical averages. | Pending | Not run |
| R0262 | 11. Advanced analytics engine | Personal baseline calculations. | Pending | Not run |
| R0263 | 11. Advanced analytics engine | Historical period comparisons. | Pending | Not run |
| R0264 | 11. Advanced analytics engine | Calendar heatmaps. | Pending | Not run |
| R0265 | 11. Advanced analytics engine | Metric explorer. | Pending | Not run |
| R0266 | 11. Advanced analytics engine | Custom graph builder. | Pending | Not run |
| R0267 | 11. Advanced analytics engine | Multiple metric overlays. | Pending | Not run |
| R0268 | 11. Advanced analytics engine | Personal correlation explorer. | Pending | Not run |
| R0269 | 11. Advanced analytics engine | Sleep consistency visualization. | Pending | Not run |
| R0270 | 11. Advanced analytics engine | Recovery trends. | Pending | Not run |
| R0271 | 11. Advanced analytics engine | Data quality indicators. | Pending | Not run |
| R0272 | 11. Advanced analytics engine | Personal wellness journal. | Pending | Not run |
| R0273 | 11. Advanced analytics engine | Optional mood and energy check-ins. | Pending | Not run |
| R0274 | 11. Advanced analytics engine | Weekly personal reports. | Pending | Not run |
| R0275 | 11. Advanced analytics engine | Offline analytics. | Pending | Not run |
| R0276 | 11. Advanced analytics engine | Data export. | Pending | Not run |
| R0277 | 12. Friends system | Username search within the permitted user community. | Pending | Not run |
| R0278 | 12. Friends system | Discoverable usernames. | Pending | Not run |
| R0279 | 12. Friends system | Private profiles. | Pending | Not run |
| R0280 | 12. Friends system | Unique friend codes. | Pending | Not run |
| R0281 | 12. Friends system | QR invitations. | Pending | Not run |
| R0282 | 12. Friends system | Invitation links. | Pending | Not run |
| R0283 | 12. Friends system | Friend requests. | Pending | Not run |
| R0284 | 12. Friends system | Accept and reject requests. | Pending | Not run |
| R0285 | 12. Friends system | Mutual friendships. | Pending | Not run |
| R0286 | 12. Friends system | Favourite friends. | Pending | Not run |
| R0287 | 12. Friends system | Remove friend. | Pending | Not run |
| R0288 | 12. Friends system | Block user. | Pending | Not run |
| R0289 | 12. Friends system | Report user. | Pending | Not run |
| R0290 | 12. Friends system | Friend notifications. | Pending | Not run |
| R0291 | 12. Friends system | Friend profile previews. | Pending | Not run |
| R0292 | 13. User profiles | Username. | Pending | Not run |
| R0293 | 13. User profiles | Display name. | Pending | Not run |
| R0294 | 13. User profiles | Profile picture. | Pending | Not run |
| R0295 | 13. User profiles | Biography. | Pending | Not run |
| R0296 | 13. User profiles | Custom banner. | Pending | Not run |
| R0297 | 13. User profiles | Level. | Pending | Not run |
| R0298 | 13. User profiles | Rank. | Pending | Not run |
| R0299 | 13. User profiles | XP. | Pending | Not run |
| R0300 | 13. User profiles | Equipped achievements. | Pending | Not run |
| R0301 | 13. User profiles | Equipped cosmetic items. | Pending | Not run |
| R0302 | 13. User profiles | Optional wearable model. | Pending | Not run |
| R0303 | 13. User profiles | Friend count. | Pending | Not run |
| R0304 | 13. User profiles | Squad memberships. | Pending | Not run |
| R0305 | 13. User profiles | Achievement showcase. | Pending | Not run |
| R0306 | 13. User profiles | Privacy settings. | Pending | Not run |
| R0307 | 14. Squads | Multiple squad memberships. | Pending | Not run |
| R0308 | 14. Squads | Private invite-only squads. | Pending | Not run |
| R0309 | 14. Squads | Custom squad name. | Pending | Not run |
| R0310 | 14. Squads | Logo. | Pending | Not run |
| R0311 | 14. Squads | Banner. | Pending | Not run |
| R0312 | 14. Squads | Description. | Pending | Not run |
| R0313 | 14. Squads | Owner role. | Pending | Not run |
| R0314 | 14. Squads | Administrator role. | Pending | Not run |
| R0315 | 14. Squads | Member role. | Pending | Not run |
| R0316 | 14. Squads | Invite codes. | Pending | Not run |
| R0317 | 14. Squads | QR invites. | Pending | Not run |
| R0318 | 14. Squads | Invite links. | Pending | Not run |
| R0319 | 14. Squads | Member management. | Pending | Not run |
| R0320 | 14. Squads | Squad XP. | Pending | Not run |
| R0321 | 14. Squads | Squad levels. | Pending | Not run |
| R0322 | 14. Squads | Squad achievements. | Pending | Not run |
| R0323 | 14. Squads | Squad events. | Pending | Not run |
| R0324 | 14. Squads | Squad tournaments. | Pending | Not run |
| R0325 | 14. Squads | Squad activity feed. | Pending | Not run |
| R0326 | 14. Squads | Squad chat. | Pending | Not run |
| R0327 | 14. Squads | Admin announcements. | Pending | Not run |
| R0328 | 14. Squads | Weekly squad recap. | Pending | Not run |
| R0329 | 14. Squads | Historical event statistics. | Pending | Not run |
| R0330 | 14. Squads | Seasonal squad customization. | Pending | Not run |
| R0331 | 15. Social feed | Manual activity sharing. | Pending | Not run |
| R0332 | 15. Social feed | Opt-in automatic achievement announcements. | Pending | Not run |
| R0333 | 15. Social feed | Squad milestones. | Pending | Not run |
| R0334 | 15. Social feed | Challenge updates. | Pending | Not run |
| R0335 | 15. Social feed | Comments. | Pending | Not run |
| R0336 | 15. Social feed | Reactions. | Pending | Not run |
| R0337 | 15. Social feed | Replies. | Pending | Not run |
| R0338 | 15. Social feed | Bookmarks. | Pending | Not run |
| R0339 | 15. Social feed | Post deletion. | Pending | Not run |
| R0340 | 15. Social feed | Reporting. | Pending | Not run |
| R0341 | 15. Social feed | Blocking. | Pending | Not run |
| R0342 | 15. Social feed | Pagination. | Pending | Not run |
| R0343 | 15. Social feed | Offline caching. | Pending | Not run |
| R0344 | 16. Communication | Private squad group chat. | Pending | Not run |
| R0345 | 16. Communication | Direct messaging between accepted friends. | Pending | Not run |
| R0346 | 16. Communication | Emoji reactions. | Pending | Not run |
| R0347 | 16. Communication | Message replies. | Pending | Not run |
| R0348 | 16. Communication | Challenge invitations. | Pending | Not run |
| R0349 | 16. Communication | Achievement sharing. | Pending | Not run |
| R0350 | 16. Communication | Pinned announcements. | Pending | Not run |
| R0351 | 16. Communication | Mute. | Pending | Not run |
| R0352 | 16. Communication | Block. | Pending | Not run |
| R0353 | 16. Communication | Report. | Pending | Not run |
| R0354 | 16. Communication | Notification controls. | Pending | Not run |
| R0355 | 16. Communication | Message pagination. | Pending | Not run |
| R0356 | 16. Communication | Read status where appropriate. | Pending | Not run |
| R0357 | 17. Challenge engine | Challenge name. | Partial: offline quest details/enrollment; custom builder pending | Build/host checks; device pending |
| R0358 | 17. Challenge engine | Description. | Partial: offline quest details/enrollment; custom builder pending | Build/host checks; device pending |
| R0359 | 17. Challenge engine | Banner. | Pending | Not run |
| R0360 | 17. Challenge engine | Category. | Partial: offline quest details/enrollment; custom builder pending | Build/host checks; device pending |
| R0361 | 17. Challenge engine | Participants. | Partial: offline quest details/enrollment; custom builder pending | Build/host checks; device pending |
| R0362 | 17. Challenge engine | Teams. | Pending | Not run |
| R0363 | 17. Challenge engine | Start date. | Pending | Not run |
| R0364 | 17. Challenge engine | End date. | Pending | Not run |
| R0365 | 17. Challenge engine | Configurable participation rules. | Pending | Not run |
| R0366 | 17. Challenge engine | Reward configuration. | Pending | Not run |
| R0367 | 17. Challenge engine | Progress visualization. | Partial: offline quest details/enrollment; custom builder pending | Build/host checks; device pending |
| R0368 | 17. Challenge engine | Invitation system. | Pending | Not run |
| R0369 | 17. Challenge engine | Challenge history. | Pending | Not run |
| R0370 | 17. Challenge engine | Result screens. | Pending | Not run |
| R0371 | 18. Tournament engine | Individual tournaments. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0372 | 18. Tournament engine | Squad tournaments. | Pending | Not run |
| R0373 | 18. Tournament engine | Single elimination. | Pending | Not run |
| R0374 | 18. Tournament engine | Double elimination. | Pending | Not run |
| R0375 | 18. Tournament engine | Round robin. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0376 | 18. Tournament engine | Group stages followed by knockout rounds. | Pending | Not run |
| R0377 | 18. Tournament engine | Automatic brackets. | Pending | Not run |
| R0378 | 18. Tournament engine | Registration. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0379 | 18. Tournament engine | Match scheduling. | Pending | Not run |
| R0380 | 18. Tournament engine | Match results. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0381 | 18. Tournament engine | Tie handling. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0382 | 18. Tournament engine | Tournament history. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0383 | 18. Tournament engine | Invited spectator mode. | Pending | Not run |
| R0384 | 18. Tournament engine | Tournament rewards. | Pending | Not run |
| R0385 | 19. XP and progression | Individual XP. | Partial · private Health Connect XP | Domain tests, provider QA pending |
| R0386 | 19. XP and progression | Squad XP. | Pending | Not run |
| R0387 | 19. XP and progression | Unlimited levels. | Pending | Not run |
| R0388 | 19. XP and progression | Progressive RPG-style leveling. | Partial · private Health Connect XP | Domain tests, provider QA pending |
| R0389 | 19. XP and progression | Seasonal progression. | Pending | Not run |
| R0390 | 19. XP and progression | Rank titles. | Partial · private Health Connect XP | Domain tests, provider QA pending |
| R0391 | 19. XP and progression | Level-up animations. | Pending | Not run |
| R0392 | 19. XP and progression | XP transaction history. | Partial · private Health Connect XP | Domain tests, provider QA pending |
| R0393 | 19. XP and progression | Server-side reward validation. | Pending | Not run |
| R0394 | 19. XP and progression | Levels 1Ã¢â‚¬â€œ9: Rookie. | Pending | Not run |
| R0395 | 19. XP and progression | Levels 10Ã¢â‚¬â€œ19: Explorer. | Pending | Not run |
| R0396 | 19. XP and progression | Levels 20Ã¢â‚¬â€œ29: Pathfinder. | Pending | Not run |
| R0397 | 19. XP and progression | Levels 30Ã¢â‚¬â€œ39: Vanguard. | Pending | Not run |
| R0398 | 19. XP and progression | Levels 40Ã¢â‚¬â€œ49: Elite. | Pending | Not run |
| R0399 | 19. XP and progression | Levels 50Ã¢â‚¬â€œ74: Master. | Pending | Not run |
| R0400 | 19. XP and progression | Levels 75Ã¢â‚¬â€œ99: Champion. | Pending | Not run |
| R0401 | 19. XP and progression | Level 100+: Legend. | Pending | Not run |
| R0402 | 19. XP and progression | Onboarding: 100 XP. | Pending | Not run |
| R0403 | 19. XP and progression | First wearable connection: 100 XP. | Pending | Not run |
| R0404 | 19. XP and progression | First squad joined: 50 XP. | Pending | Not run |
| R0405 | 19. XP and progression | Challenge participation: 50 XP. | Pending | Not run |
| R0406 | 19. XP and progression | Team quest completion: 150 XP. | Pending | Not run |
| R0407 | 19. XP and progression | Exploring a new activity: 50 XP. | Pending | Not run |
| R0408 | 19. XP and progression | Common achievement: 25 XP. | Pending | Not run |
| R0409 | 19. XP and progression | Rare achievement: 100 XP. | Pending | Not run |
| R0410 | 19. XP and progression | Epic achievement: 250 XP. | Pending | Not run |
| R0411 | 19. XP and progression | Legendary achievement: 500 XP. | Pending | Not run |
| R0412 | 19. XP and progression | Seasonal event completion: 300 XP. | Pending | Not run |
| R0413 | 20. Achievements | Common. | Pending | Not run |
| R0414 | 20. Achievements | Rare. | Pending | Not run |
| R0415 | 20. Achievements | Epic. | Pending | Not run |
| R0416 | 20. Achievements | Legendary. | Pending | Not run |
| R0417 | 20. Achievements | Mythic. | Pending | Not run |
| R0418 | 20. Achievements | Individual achievements. | Pending | Not run |
| R0419 | 20. Achievements | Squad achievements. | Pending | Not run |
| R0420 | 20. Achievements | Secret achievements. | Pending | Not run |
| R0421 | 20. Achievements | Limited-edition achievements. | Pending | Not run |
| R0422 | 20. Achievements | Seasonal achievements. | Pending | Not run |
| R0423 | 20. Achievements | Custom squad achievements. | Pending | Not run |
| R0424 | 20. Achievements | Unlock animations. | Pending | Not run |
| R0425 | 20. Achievements | Achievement collection. | Partial offline preview; earned/seasonal systems pending | Host verification; device pending |
| R0426 | 20. Achievements | Achievement showcase. | Pending | Not run |
| R0427 | 20. Achievements | Achievement history. | Pending | Not run |
| R0428 | 20. Achievements | Completion descriptions. | Pending | Not run |
| R0429 | 20. Achievements | Founder. | Pending | Not run |
| R0430 | 20. Achievements | Team Player. | Pending | Not run |
| R0431 | 20. Achievements | Squad Builder. | Pending | Not run |
| R0432 | 20. Achievements | Stronger Together. | Pending | Not run |
| R0433 | 20. Achievements | Explorer. | Pending | Not run |
| R0434 | 20. Achievements | Adventurer. | Pending | Not run |
| R0435 | 20. Achievements | New Horizons. | Pending | Not run |
| R0436 | 20. Achievements | Wind Down. | Pending | Not run |
| R0437 | 20. Achievements | Dream Team. | Pending | Not run |
| R0438 | 20. Achievements | Restful Routine. | Pending | Not run |
| R0439 | 20. Achievements | Recharge. | Pending | Not run |
| R0440 | 20. Achievements | Balance. | Pending | Not run |
| R0441 | 20. Achievements | Rest and Reset. | Pending | Not run |
| R0442 | 21. Leaderboards | Friends leaderboard. | Pending | Not run |
| R0443 | 21. Leaderboards | Squad leaderboard. | Pending | Not run |
| R0444 | 21. Leaderboards | Weekly leaderboard. | Pending | Not run |
| R0445 | 21. Leaderboards | Monthly leaderboard. | Pending | Not run |
| R0446 | 21. Leaderboards | Seasonal leaderboard. | Pending | Not run |
| R0447 | 21. Leaderboards | Tournament leaderboard. | Partial · individual room cups 0.15 | Backend suite only, two-phone QA pending |
| R0448 | 21. Leaderboards | Achievement leaderboard. | Pending | Not run |
| R0449 | 21. Leaderboards | Lifetime XP leaderboard. | Pending | Not run |
| R0450 | 22. Seasons and free season pass | Season scheduling. | Pending | Not run |
| R0451 | 22. Seasons and free season pass | Season rollover. | Pending | Not run |
| R0452 | 22. Seasons and free season pass | Seasonal XP. | Pending | Not run |
| R0453 | 22. Seasons and free season pass | Tier progression. | Pending | Not run |
| R0454 | 22. Seasons and free season pass | Cosmetic rewards. | Pending | Not run |
| R0455 | 22. Seasons and free season pass | Profile frames. | Partial offline preview; earned/seasonal systems pending | Host verification; device pending |
| R0456 | 22. Seasons and free season pass | Banners. | Pending | Not run |
| R0457 | 22. Seasons and free season pass | Titles. | Pending | Not run |
| R0458 | 22. Seasons and free season pass | Animated badges. | Pending | Not run |
| R0459 | 22. Seasons and free season pass | Optional cosmetic themes. | Pending | Not run |
| R0460 | 22. Seasons and free season pass | Seasonal challenges. | Pending | Not run |
| R0461 | 22. Seasons and free season pass | Seasonal tournaments. | Pending | Not run |
| R0462 | 22. Seasons and free season pass | Previous season history. | Pending | Not run |
| R0463 | 22. Seasons and free season pass | Permanent ownership of earned cosmetics. | Pending | Not run |
| R0464 | 23. STRIDE Wrapped | Weekly Wrapped. | Pending | Not run |
| R0465 | 23. STRIDE Wrapped | Monthly Wrapped. | Pending | Not run |
| R0466 | 23. STRIDE Wrapped | Yearly Wrapped. | Pending | Not run |
| R0467 | 23. STRIDE Wrapped | Squad Wrapped. | Pending | Not run |
| R0468 | 23. STRIDE Wrapped | XP earned. | Pending | Not run |
| R0469 | 23. STRIDE Wrapped | Achievements unlocked. | Pending | Not run |
| R0470 | 23. STRIDE Wrapped | Events joined. | Pending | Not run |
| R0471 | 23. STRIDE Wrapped | Team quests completed. | Pending | Not run |
| R0472 | 23. STRIDE Wrapped | New activities explored. | Pending | Not run |
| R0473 | 23. STRIDE Wrapped | Squad milestones. | Pending | Not run |
| R0474 | 23. STRIDE Wrapped | Seasonal highlights. | Pending | Not run |
| R0475 | 24. AI-ready intelligence | Morning briefing. | Pending | Not run |
| R0476 | 24. AI-ready intelligence | Evening briefing. | Pending | Not run |
| R0477 | 24. AI-ready intelligence | Daily personal summaries. | Pending | Not run |
| R0478 | 24. AI-ready intelligence | Weekly reports. | Pending | Not run |
| R0479 | 24. AI-ready intelligence | Metric explanations. | Pending | Not run |
| R0480 | 24. AI-ready intelligence | Personal trend descriptions. | Pending | Not run |
| R0481 | 24. AI-ready intelligence | Correlation observations. | Pending | Not run |
| R0482 | 24. AI-ready intelligence | Squad recap generation. | Pending | Not run |
| R0483 | 24. AI-ready intelligence | Balanced event suggestions. | Pending | Not run |
| R0484 | 24. AI-ready intelligence | Dashboard customization suggestions. | Pending | Not run |
| R0485 | 25. Notifications | Friend requests. | Pending | Not run |
| R0486 | 25. Notifications | Squad invitations. | Pending | Not run |
| R0487 | 25. Notifications | Chat messages. | Pending | Not run |
| R0488 | 25. Notifications | Challenge invitations. | Pending | Not run |
| R0489 | 25. Notifications | Challenge updates. | Pending | Not run |
| R0490 | 25. Notifications | Achievement unlocks. | Pending | Not run |
| R0491 | 25. Notifications | Season updates. | Pending | Not run |
| R0492 | 25. Notifications | Weekly Wrapped. | Pending | Not run |
| R0493 | 25. Notifications | Synchronization warnings. | Pending | Not run |
| R0494 | 25. Notifications | Optional morning briefing. | Pending | Not run |
| R0495 | 25. Notifications | Optional evening briefing. | Pending | Not run |
| R0496 | 25. Notifications | Optional sleep reminders. | Pending | Not run |
| R0497 | 25. Notifications | Android notification channels. | Pending | Not run |
| R0498 | 25. Notifications | Per-category preferences. | Pending | Not run |
| R0499 | 25. Notifications | Quiet hours. | Pending | Not run |
| R0500 | 25. Notifications | Notification permissions. | Pending | Not run |
| R0501 | 25. Notifications | Deep links. | Pending | Not run |
| R0502 | 25. Notifications | Notification deduplication. | Pending | Not run |
| R0503 | 25. Notifications | Private lock-screen content settings. | Pending | Not run |
| R0504 | 26. Android widgets | Private personal overview. | Pending | Not run |
| R0505 | 26. Android widgets | Sleep summary. | Pending | Not run |
| R0506 | 26. Android widgets | Recovery summary. | Pending | Not run |
| R0507 | 26. Android widgets | Squad XP. | Pending | Not run |
| R0508 | 26. Android widgets | Season progression. | Pending | Not run |
| R0509 | 26. Android widgets | Active events. | Pending | Not run |
| R0510 | 26. Android widgets | Recent achievements. | Pending | Not run |
| R0511 | 27. Database architecture | id | Pending | Not run |
| R0512 | 27. Database architecture | username | Pending | Not run |
| R0513 | 27. Database architecture | display_name | Pending | Not run |
| R0514 | 27. Database architecture | avatar_path | Pending | Not run |
| R0515 | 27. Database architecture | banner_path | Pending | Not run |
| R0516 | 27. Database architecture | bio | Pending | Not run |
| R0517 | 27. Database architecture | created_at | Pending | Not run |
| R0518 | 27. Database architecture | updated_at | Pending | Not run |
| R0519 | 27. Database architecture | user_id | Pending | Not run |
| R0520 | 27. Database architecture | theme | Pending | Not run |
| R0521 | 27. Database architecture | accent_color | Pending | Not run |
| R0522 | 27. Database architecture | navigation_preferences | Pending | Not run |
| R0523 | 27. Database architecture | notification_preferences | Pending | Not run |
| R0524 | 27. Database architecture | accessibility_preferences | Pending | Not run |
| R0525 | 27. Database architecture | privacy_preferences | Pending | Not run |
| R0526 | 27. Database architecture | id | Pending | Not run |
| R0527 | 27. Database architecture | sender_id | Pending | Not run |
| R0528 | 27. Database architecture | receiver_id | Pending | Not run |
| R0529 | 27. Database architecture | status | Pending | Not run |
| R0530 | 27. Database architecture | created_at | Pending | Not run |
| R0531 | 27. Database architecture | resolved_at | Pending | Not run |
| R0532 | 27. Database architecture | id | Pending | Not run |
| R0533 | 27. Database architecture | user_a_id | Pending | Not run |
| R0534 | 27. Database architecture | user_b_id | Pending | Not run |
| R0535 | 27. Database architecture | created_at | Pending | Not run |
| R0536 | 27. Database architecture | blocker_id | Pending | Not run |
| R0537 | 27. Database architecture | blocked_id | Pending | Not run |
| R0538 | 27. Database architecture | created_at | Pending | Not run |
| R0539 | 27. Database architecture | id | Pending | Not run |
| R0540 | 27. Database architecture | owner_id | Pending | Not run |
| R0541 | 27. Database architecture | name | Pending | Not run |
| R0542 | 27. Database architecture | description | Pending | Not run |
| R0543 | 27. Database architecture | logo_path | Pending | Not run |
| R0544 | 27. Database architecture | banner_path | Pending | Not run |
| R0545 | 27. Database architecture | member_limit | Pending | Not run |
| R0546 | 27. Database architecture | visibility | Pending | Not run |
| R0547 | 27. Database architecture | created_at | Pending | Not run |
| R0548 | 27. Database architecture | squad_id | Pending | Not run |
| R0549 | 27. Database architecture | user_id | Pending | Not run |
| R0550 | 27. Database architecture | role | Pending | Not run |
| R0551 | 27. Database architecture | joined_at | Pending | Not run |
| R0552 | 27. Database architecture | id | Pending | Not run |
| R0553 | 27. Database architecture | squad_id | Pending | Not run |
| R0554 | 27. Database architecture | created_by | Pending | Not run |
| R0555 | 27. Database architecture | token_hash | Pending | Not run |
| R0556 | 27. Database architecture | expires_at | Pending | Not run |
| R0557 | 27. Database architecture | usage_limit | Pending | Not run |
| R0558 | 27. Database architecture | usage_count | Pending | Not run |
| R0559 | 27. Database architecture | revoked_at | Pending | Not run |
| R0560 | 27. Database architecture | id | Pending | Not run |
| R0561 | 27. Database architecture | author_id | Pending | Not run |
| R0562 | 27. Database architecture | squad_id | Pending | Not run |
| R0563 | 27. Database architecture | post_type | Pending | Not run |
| R0564 | 27. Database architecture | content | Pending | Not run |
| R0565 | 27. Database architecture | visibility | Pending | Not run |
| R0566 | 27. Database architecture | created_at | Pending | Not run |
| R0567 | 27. Database architecture | updated_at | Pending | Not run |
| R0568 | 27. Database architecture | id | Pending | Not run |
| R0569 | 27. Database architecture | post_id | Pending | Not run |
| R0570 | 27. Database architecture | author_id | Pending | Not run |
| R0571 | 27. Database architecture | content | Pending | Not run |
| R0572 | 27. Database architecture | created_at | Pending | Not run |
| R0573 | 27. Database architecture | id | Pending | Not run |
| R0574 | 27. Database architecture | user_id | Pending | Not run |
| R0575 | 27. Database architecture | entity_type | Pending | Not run |
| R0576 | 27. Database architecture | entity_id | Pending | Not run |
| R0577 | 27. Database architecture | reaction_type | Pending | Not run |
| R0578 | 27. Database architecture | created_at | Pending | Not run |
| R0579 | 27. Database architecture | user_id | Pending | Not run |
| R0580 | 27. Database architecture | post_id | Pending | Not run |
| R0581 | 27. Database architecture | created_at | Pending | Not run |
| R0582 | 27. Database architecture | id | Pending | Not run |
| R0583 | 27. Database architecture | conversation_type | Pending | Not run |
| R0584 | 27. Database architecture | squad_id | Pending | Not run |
| R0585 | 27. Database architecture | created_at | Pending | Not run |
| R0586 | 27. Database architecture | conversation_id | Pending | Not run |
| R0587 | 27. Database architecture | user_id | Pending | Not run |
| R0588 | 27. Database architecture | joined_at | Pending | Not run |
| R0589 | 27. Database architecture | last_read_at | Pending | Not run |
| R0590 | 27. Database architecture | id | Pending | Not run |
| R0591 | 27. Database architecture | conversation_id | Pending | Not run |
| R0592 | 27. Database architecture | sender_id | Pending | Not run |
| R0593 | 27. Database architecture | reply_to_id | Pending | Not run |
| R0594 | 27. Database architecture | content | Pending | Not run |
| R0595 | 27. Database architecture | message_type | Pending | Not run |
| R0596 | 27. Database architecture | created_at | Pending | Not run |
| R0597 | 27. Database architecture | deleted_at | Pending | Not run |
| R0598 | 27. Database architecture | id | Pending | Not run |
| R0599 | 27. Database architecture | creator_id | Pending | Not run |
| R0600 | 27. Database architecture | squad_id | Pending | Not run |
| R0601 | 27. Database architecture | name | Pending | Not run |
| R0602 | 27. Database architecture | description | Pending | Not run |
| R0603 | 27. Database architecture | category | Pending | Not run |
| R0604 | 27. Database architecture | challenge_type | Pending | Not run |
| R0605 | 27. Database architecture | rules_json | Pending | Not run |
| R0606 | 27. Database architecture | reward_configuration | Pending | Not run |
| R0607 | 27. Database architecture | starts_at | Pending | Not run |
| R0608 | 27. Database architecture | ends_at | Pending | Not run |
| R0609 | 27. Database architecture | status | Pending | Not run |
| R0610 | 27. Database architecture | challenge_id | Pending | Not run |
| R0611 | 27. Database architecture | user_id | Pending | Not run |
| R0612 | 27. Database architecture | team_id | Pending | Not run |
| R0613 | 27. Database architecture | joined_at | Pending | Not run |
| R0614 | 27. Database architecture | status | Pending | Not run |
| R0615 | 27. Database architecture | id | Pending | Not run |
| R0616 | 27. Database architecture | challenge_id | Pending | Not run |
| R0617 | 27. Database architecture | user_id | Pending | Not run |
| R0618 | 27. Database architecture | participation_points | Pending | Not run |
| R0619 | 27. Database architecture | validation_status | Pending | Not run |
| R0620 | 27. Database architecture | updated_at | Pending | Not run |
| R0621 | 27. Database architecture | id | Pending | Not run |
| R0622 | 27. Database architecture | challenge_id | Pending | Not run |
| R0623 | 27. Database architecture | name | Pending | Not run |
| R0624 | 27. Database architecture | id | Pending | Not run |
| R0625 | 27. Database architecture | creator_id | Pending | Not run |
| R0626 | 27. Database architecture | name | Pending | Not run |
| R0627 | 27. Database architecture | tournament_format | Pending | Not run |
| R0628 | 27. Database architecture | rules_json | Pending | Not run |
| R0629 | 27. Database architecture | starts_at | Pending | Not run |
| R0630 | 27. Database architecture | ends_at | Pending | Not run |
| R0631 | 27. Database architecture | status | Pending | Not run |
| R0632 | 27. Database architecture | id | Pending | Not run |
| R0633 | 27. Database architecture | tournament_id | Pending | Not run |
| R0634 | 27. Database architecture | participant_type | Pending | Not run |
| R0635 | 27. Database architecture | participant_id | Pending | Not run |
| R0636 | 27. Database architecture | id | Pending | Not run |
| R0637 | 27. Database architecture | tournament_id | Pending | Not run |
| R0638 | 27. Database architecture | round_number | Pending | Not run |
| R0639 | 27. Database architecture | participant_a_id | Pending | Not run |
| R0640 | 27. Database architecture | participant_b_id | Pending | Not run |
| R0641 | 27. Database architecture | winner_id | Pending | Not run |
| R0642 | 27. Database architecture | score_a | Pending | Not run |
| R0643 | 27. Database architecture | score_b | Pending | Not run |
| R0644 | 27. Database architecture | status | Pending | Not run |
| R0645 | 27. Database architecture | next_match_id | Pending | Not run |
| R0646 | 27. Database architecture | id | Pending | Not run |
| R0647 | 27. Database architecture | recipient_type | Pending | Not run |
| R0648 | 27. Database architecture | recipient_id | Pending | Not run |
| R0649 | 27. Database architecture | source_type | Pending | Not run |
| R0650 | 27. Database architecture | source_id | Pending | Not run |
| R0651 | 27. Database architecture | amount | Pending | Not run |
| R0652 | 27. Database architecture | idempotency_key | Pending | Not run |
| R0653 | 27. Database architecture | created_at | Pending | Not run |
| R0654 | 27. Database architecture | user_id | Pending | Not run |
| R0655 | 27. Database architecture | total_xp | Pending | Not run |
| R0656 | 27. Database architecture | current_level | Pending | Not run |
| R0657 | 27. Database architecture | current_rank | Pending | Not run |
| R0658 | 27. Database architecture | updated_at | Pending | Not run |
| R0659 | 27. Database architecture | squad_id | Pending | Not run |
| R0660 | 27. Database architecture | total_xp | Pending | Not run |
| R0661 | 27. Database architecture | current_level | Pending | Not run |
| R0662 | 27. Database architecture | updated_at | Pending | Not run |
| R0663 | 27. Database architecture | id | Pending | Not run |
| R0664 | 27. Database architecture | name | Pending | Not run |
| R0665 | 27. Database architecture | description | Pending | Not run |
| R0666 | 27. Database architecture | category | Pending | Not run |
| R0667 | 27. Database architecture | rarity | Pending | Not run |
| R0668 | 27. Database architecture | icon_path | Pending | Not run |
| R0669 | 27. Database architecture | criteria_json | Pending | Not run |
| R0670 | 27. Database architecture | reward_xp | Pending | Not run |
| R0671 | 27. Database architecture | is_secret | Pending | Not run |
| R0672 | 27. Database architecture | user_id | Pending | Not run |
| R0673 | 27. Database architecture | achievement_id | Pending | Not run |
| R0674 | 27. Database architecture | unlocked_at | Pending | Not run |
| R0675 | 27. Database architecture | squad_id | Pending | Not run |
| R0676 | 27. Database architecture | achievement_id | Pending | Not run |
| R0677 | 27. Database architecture | unlocked_at | Pending | Not run |
| R0678 | 27. Database architecture | id | Pending | Not run |
| R0679 | 27. Database architecture | name | Pending | Not run |
| R0680 | 27. Database architecture | description | Pending | Not run |
| R0681 | 27. Database architecture | starts_at | Pending | Not run |
| R0682 | 27. Database architecture | ends_at | Pending | Not run |
| R0683 | 27. Database architecture | status | Pending | Not run |
| R0684 | 27. Database architecture | id | Pending | Not run |
| R0685 | 27. Database architecture | season_id | Pending | Not run |
| R0686 | 27. Database architecture | tier_number | Pending | Not run |
| R0687 | 27. Database architecture | required_xp | Pending | Not run |
| R0688 | 27. Database architecture | reward_id | Pending | Not run |
| R0689 | 27. Database architecture | user_id | Pending | Not run |
| R0690 | 27. Database architecture | season_id | Pending | Not run |
| R0691 | 27. Database architecture | season_xp | Pending | Not run |
| R0692 | 27. Database architecture | current_tier | Pending | Not run |
| R0693 | 27. Database architecture | id | Pending | Not run |
| R0694 | 27. Database architecture | name | Pending | Not run |
| R0695 | 27. Database architecture | item_type | Pending | Not run |
| R0696 | 27. Database architecture | rarity | Pending | Not run |
| R0697 | 27. Database architecture | asset_path | Pending | Not run |
| R0698 | 27. Database architecture | season_id | Pending | Not run |
| R0699 | 27. Database architecture | user_id | Pending | Not run |
| R0700 | 27. Database architecture | cosmetic_id | Pending | Not run |
| R0701 | 27. Database architecture | acquired_at | Pending | Not run |
| R0702 | 27. Database architecture | equipped | Pending | Not run |
| R0703 | 27. Database architecture | id | Pending | Not run |
| R0704 | 27. Database architecture | user_id | Pending | Not run |
| R0705 | 27. Database architecture | provider | Pending | Not run |
| R0706 | 27. Database architecture | device_model | Pending | Not run |
| R0707 | 27. Database architecture | capability_summary | Pending | Not run |
| R0708 | 27. Database architecture | connection_status | Pending | Not run |
| R0709 | 27. Database architecture | last_sync_at | Pending | Not run |
| R0710 | 27. Database architecture | id | Pending | Not run |
| R0711 | 27. Database architecture | user_id | Pending | Not run |
| R0712 | 27. Database architecture | provider | Pending | Not run |
| R0713 | 27. Database architecture | authorized_scopes | Pending | Not run |
| R0714 | 27. Database architecture | connection_status | Pending | Not run |
| R0715 | 27. Database architecture | last_sync_at | Pending | Not run |
| R0716 | 27. Database architecture | revoked_at | Pending | Not run |
| R0717 | 27. Database architecture | id | Pending | Not run |
| R0718 | 27. Database architecture | user_id | Pending | Not run |
| R0719 | 27. Database architecture | audience_type | Pending | Not run |
| R0720 | 27. Database architecture | audience_id | Pending | Not run |
| R0721 | 27. Database architecture | permission_type | Pending | Not run |
| R0722 | 27. Database architecture | enabled | Pending | Not run |
| R0723 | 27. Database architecture | updated_at | Pending | Not run |
| R0724 | 27. Database architecture | id | Pending | Not run |
| R0725 | 27. Database architecture | user_id | Pending | Not run |
| R0726 | 27. Database architecture | notification_type | Pending | Not run |
| R0727 | 27. Database architecture | sanitized_payload | Pending | Not run |
| R0728 | 27. Database architecture | read_at | Pending | Not run |
| R0729 | 27. Database architecture | created_at | Pending | Not run |
| R0730 | 27. Database architecture | id | Pending | Not run |
| R0731 | 27. Database architecture | user_id | Pending | Not run |
| R0732 | 27. Database architecture | token | Pending | Not run |
| R0733 | 27. Database architecture | platform | Pending | Not run |
| R0734 | 27. Database architecture | updated_at | Pending | Not run |
| R0735 | 27. Database architecture | id | Pending | Not run |
| R0736 | 27. Database architecture | reporter_id | Pending | Not run |
| R0737 | 27. Database architecture | target_type | Pending | Not run |
| R0738 | 27. Database architecture | target_id | Pending | Not run |
| R0739 | 27. Database architecture | reason | Pending | Not run |
| R0740 | 27. Database architecture | status | Pending | Not run |
| R0741 | 27. Database architecture | created_at | Pending | Not run |
| R0742 | 27. Database architecture | id | Pending | Not run |
| R0743 | 27. Database architecture | user_id | Pending | Not run |
| R0744 | 27. Database architecture | provider | Pending | Not run |
| R0745 | 27. Database architecture | status | Pending | Not run |
| R0746 | 27. Database architecture | sanitized_error_code | Pending | Not run |
| R0747 | 27. Database architecture | created_at | Pending | Not run |
| R0748 | 27. Database architecture | id | Pending | Not run |
| R0749 | 27. Database architecture | actor_id | Pending | Not run |
| R0750 | 27. Database architecture | event_type | Pending | Not run |
| R0751 | 27. Database architecture | sanitized_metadata | Pending | Not run |
| R0752 | 27. Database architecture | created_at | Pending | Not run |
| R0753 | 28. Local Room database | Health records. | Pending | Not run |
| R0754 | 28. Local Room database | Health metric registry. | Pending | Not run |
| R0755 | 28. Local Room database | Device capabilities. | Pending | Not run |
| R0756 | 28. Local Room database | Sleep sessions. | Pending | Not run |
| R0757 | 28. Local Room database | Sleep stages. | Pending | Not run |
| R0758 | 28. Local Room database | Workout sessions. | Pending | Not run |
| R0759 | 28. Local Room database | Personal daily summaries. | Pending | Not run |
| R0760 | 28. Local Room database | Personal baselines. | Pending | Not run |
| R0761 | 28. Local Room database | Correlation results. | Pending | Not run |
| R0762 | 28. Local Room database | Journal entries. | Pending | Not run |
| R0763 | 28. Local Room database | Mood check-ins. | Pending | Not run |
| R0764 | 28. Local Room database | Sync cursors. | Pending | Not run |
| R0765 | 28. Local Room database | Pending operations. | Pending | Not run |
| R0766 | 28. Local Room database | Cached social feed. | Pending | Not run |
| R0767 | 28. Local Room database | Cached conversations. | Pending | Not run |
| R0768 | 28. Local Room database | Cached achievements. | Pending | Not run |
| R0769 | 28. Local Room database | Cached season progress. | Pending | Not run |
| R0770 | 28. Local Room database | Local identifier. | Pending | Not run |
| R0771 | 28. Local Room database | Provider record identifier. | Pending | Not run |
| R0772 | 28. Local Room database | Provider. | Pending | Not run |
| R0773 | 28. Local Room database | Metric type. | Pending | Not run |
| R0774 | 28. Local Room database | Value or supported structured payload. | Pending | Not run |
| R0775 | 28. Local Room database | Unit. | Pending | Not run |
| R0776 | 28. Local Room database | Start timestamp. | Pending | Not run |
| R0777 | 28. Local Room database | End timestamp. | Pending | Not run |
| R0778 | 28. Local Room database | Device source. | Pending | Not run |
| R0779 | 28. Local Room database | Quality status. | Pending | Not run |
| R0780 | 28. Local Room database | Last updated timestamp. | Pending | Not run |
| R0781 | 29. Backend functions | Friend request acceptance. | Pending | Not run |
| R0782 | 29. Backend functions | Squad creation. | Pending | Not run |
| R0783 | 29. Backend functions | Invite validation. | Pending | Not run |
| R0784 | 29. Backend functions | Squad membership management. | Pending | Not run |
| R0785 | 29. Backend functions | Challenge creation. | Pending | Not run |
| R0786 | 29. Backend functions | Challenge rule validation. | Pending | Not run |
| R0787 | 29. Backend functions | Event participation validation. | Pending | Not run |
| R0788 | 29. Backend functions | XP transactions. | Pending | Not run |
| R0789 | 29. Backend functions | Achievement unlocking. | Pending | Not run |
| R0790 | 29. Backend functions | Squad progression. | Pending | Not run |
| R0791 | 29. Backend functions | Tournament bracket generation. | Pending | Not run |
| R0792 | 29. Backend functions | Match completion. | Pending | Not run |
| R0793 | 29. Backend functions | Season rollover. | Pending | Not run |
| R0794 | 29. Backend functions | Cosmetic reward granting. | Pending | Not run |
| R0795 | 29. Backend functions | Notification delivery. | Pending | Not run |
| R0796 | 29. Backend functions | Account deletion. | Pending | Not run |
| R0797 | 29. Backend functions | Data export requests. | Pending | Not run |
| R0798 | 29. Backend functions | Rate limiting. | Pending | Not run |
| R0799 | 29. Backend functions | Moderation actions. | Pending | Not run |
| R0800 | 30. Security and privacy | HTTPS/TLS. | Pending | Not run |
| R0801 | 30. Security and privacy | Row-level security on every applicable table. | Pending | Not run |
| R0802 | 30. Security and privacy | Least-privilege access. | Pending | Not run |
| R0803 | 30. Security and privacy | Encrypted credential storage. | Pending | Not run |
| R0804 | 30. Security and privacy | OAuth PKCE where applicable. | Pending | Not run |
| R0805 | 30. Security and privacy | Secure token refresh. | Pending | Not run |
| R0806 | 30. Security and privacy | Server-only privileged secrets. | Pending | Not run |
| R0807 | 30. Security and privacy | Input validation. | Pending | Not run |
| R0808 | 30. Security and privacy | Output sanitization. | Pending | Not run |
| R0809 | 30. Security and privacy | Rate limiting. | Pending | Not run |
| R0810 | 30. Security and privacy | Secure storage policies. | Pending | Not run |
| R0811 | 30. Security and privacy | Private health data by default. | Pending | Not run |
| R0812 | 30. Security and privacy | Granular sharing permissions. | Pending | Not run |
| R0813 | 30. Security and privacy | Permission revocation. | Pending | Not run |
| R0814 | 30. Security and privacy | Account deletion. | Pending | Not run |
| R0815 | 30. Security and privacy | Data export. | Pending | Not run |
| R0816 | 30. Security and privacy | Session expiration handling. | Pending | Not run |
| R0817 | 30. Security and privacy | Block and report controls. | Pending | Not run |
| R0818 | 30. Security and privacy | Age-appropriate privacy protections. | Pending | Not run |
| R0819 | 30. Security and privacy | Sanitized crash reporting. | Pending | Not run |
| R0820 | 30. Security and privacy | No automatic GPS location sharing. | Pending | Not run |
| R0821 | 31. Realtime and offline-first architecture | Squad chats. | Pending | Not run |
| R0822 | 31. Realtime and offline-first architecture | Direct messages. | Pending | Not run |
| R0823 | 31. Realtime and offline-first architecture | Friend requests. | Pending | Not run |
| R0824 | 31. Realtime and offline-first architecture | Relevant social feed updates. | Pending | Not run |
| R0825 | 31. Realtime and offline-first architecture | Challenge progress. | Pending | Not run |
| R0826 | 31. Realtime and offline-first architecture | Achievement announcements. | Pending | Not run |
| R0827 | 31. Realtime and offline-first architecture | Tournament results. | Pending | Not run |
| R0828 | 31. Realtime and offline-first architecture | Season updates. | Pending | Not run |
| R0829 | 31. Realtime and offline-first architecture | Queue eligible changes. | Pending | Not run |
| R0830 | 31. Realtime and offline-first architecture | Retry safely. | Pending | Not run |
| R0831 | 31. Realtime and offline-first architecture | Use idempotency keys. | Pending | Not run |
| R0832 | 31. Realtime and offline-first architecture | Resolve conflicts predictably. | Pending | Not run |
| R0833 | 31. Realtime and offline-first architecture | Display synchronization state. | Pending | Not run |
| R0834 | 31. Realtime and offline-first architecture | Preserve local cached records. | Pending | Not run |
| R0835 | 31. Realtime and offline-first architecture | Avoid duplicating rewards or messages. | Pending | Not run |
| R0836 | 32. Free-tier resource management | Database storage. | Pending | Not run |
| R0837 | 32. Free-tier resource management | Realtime messages. | Pending | Not run |
| R0838 | 32. Free-tier resource management | Storage bandwidth. | Pending | Not run |
| R0839 | 32. Free-tier resource management | Edge Function invocations. | Pending | Not run |
| R0840 | 32. Free-tier resource management | API requests. | Pending | Not run |
| R0841 | 32. Free-tier resource management | Image sizes. | Pending | Not run |
| R0842 | 32. Free-tier resource management | Chat pagination. | Pending | Not run |
| R0843 | 32. Free-tier resource management | Cache invalidation. | Pending | Not run |
| R0844 | 32. Free-tier resource management | Historical import. | Pending | Not run |
| R0845 | 32. Free-tier resource management | Background jobs. | Pending | Not run |
| R0846 | 33. Demo environment | A Fitbit Air user. | Pending | Not run |
| R0847 | 33. Demo environment | A Pixel Watch user. | Pending | Not run |
| R0848 | 33. Demo environment | A Fitbit Edge user. | Pending | Not run |
| R0849 | 33. Demo environment | Personal health history. | Pending | Not run |
| R0850 | 33. Demo environment | Sleep sessions. | Pending | Not run |
| R0851 | 33. Demo environment | Recovery records. | Pending | Not run |
| R0852 | 33. Demo environment | Workouts. | Pending | Not run |
| R0853 | 33. Demo environment | Friends. | Pending | Not run |
| R0854 | 33. Demo environment | Squads. | Pending | Not run |
| R0855 | 33. Demo environment | Social posts. | Pending | Not run |
| R0856 | 33. Demo environment | Messages. | Pending | Not run |
| R0857 | 33. Demo environment | Challenges. | Pending | Not run |
| R0858 | 33. Demo environment | Tournaments. | Pending | Not run |
| R0859 | 33. Demo environment | Achievements. | Pending | Not run |
| R0860 | 33. Demo environment | XP progression. | Pending | Not run |
| R0861 | 33. Demo environment | Season pass progress. | Pending | Not run |
| R0862 | 33. Demo environment | Cosmetic inventory. | Pending | Not run |
| R0863 | 33. Demo environment | Wrapped history. | Pending | Not run |
| R0864 | 34. Required screens | Splash. | Pending | Not run |
| R0865 | 34. Required screens | Welcome. | Pending | Not run |
| R0866 | 34. Required screens | Authentication. | Pending | Not run |
| R0867 | 34. Required screens | Profile setup. | Pending | Not run |
| R0868 | 34. Required screens | Permissions. | Pending | Not run |
| R0869 | 34. Required screens | Device linking. | Pending | Not run |
| R0870 | 34. Required screens | Historical import. | Pending | Not run |
| R0871 | 34. Required screens | Squad onboarding. | Pending | Not run |
| R0872 | 34. Required screens | Social-first overview. | Pending | Not run |
| R0873 | 34. Required screens | Personal overview. | Pending | Not run |
| R0874 | 34. Required screens | Notifications. | Pending | Not run |
| R0875 | 34. Required screens | Dashboard customization. | Pending | Not run |
| R0876 | 34. Required screens | Activity. | Pending | Not run |
| R0877 | 34. Required screens | Sleep. | Pending | Not run |
| R0878 | 34. Required screens | Recovery. | Pending | Not run |
| R0879 | 34. Required screens | Metric detail. | Pending | Not run |
| R0880 | 34. Required screens | Metric explorer. | Pending | Not run |
| R0881 | 34. Required screens | Graph builder. | Pending | Not run |
| R0882 | 34. Required screens | Correlation explorer. | Pending | Not run |
| R0883 | 34. Required screens | Journal. | Pending | Not run |
| R0884 | 34. Required screens | Personal reports. | Pending | Not run |
| R0885 | 34. Required screens | Friends. | Pending | Not run |
| R0886 | 34. Required screens | Friend requests. | Pending | Not run |
| R0887 | 34. Required screens | Search. | Pending | Not run |
| R0888 | 34. Required screens | Friend profiles. | Pending | Not run |
| R0889 | 34. Required screens | Activity feed. | Pending | Not run |
| R0890 | 34. Required screens | Post detail. | Pending | Not run |
| R0891 | 34. Required screens | Squad list. | Pending | Not run |
| R0892 | 34. Required screens | Squad dashboard. | Pending | Not run |
| R0893 | 34. Required screens | Squad members. | Pending | Not run |
| R0894 | 34. Required screens | Squad administration. | Pending | Not run |
| R0895 | 34. Required screens | Squad chat. | Pending | Not run |
| R0896 | 34. Required screens | Direct messages. | Pending | Not run |
| R0897 | 34. Required screens | Challenge hub. | Pending | Not run |
| R0898 | 34. Required screens | Challenge builder. | Pending | Not run |
| R0899 | 34. Required screens | Challenge details. | Pending | Not run |
| R0900 | 34. Required screens | Collaborative progress. | Pending | Not run |
| R0901 | 34. Required screens | Challenge history. | Pending | Not run |
| R0902 | 34. Required screens | Tournament hub. | Pending | Not run |
| R0903 | 34. Required screens | Brackets. | Pending | Not run |
| R0904 | 34. Required screens | Tournament results. | Pending | Not run |
| R0905 | 34. Required screens | Leaderboards. | Pending | Not run |
| R0906 | 34. Required screens | XP history. | Pending | Not run |
| R0907 | 34. Required screens | Rank progression. | Pending | Not run |
| R0908 | 34. Required screens | Achievement vault. | Pending | Not run |
| R0909 | 34. Required screens | Achievement detail. | Pending | Not run |
| R0910 | 34. Required screens | Season pass. | Pending | Not run |
| R0911 | 34. Required screens | Cosmetic inventory. | Pending | Not run |
| R0912 | 34. Required screens | Wrapped. | Pending | Not run |
| R0913 | 34. Required screens | Profile settings. | Pending; sample profile only | Not run |
| R0914 | 34. Required screens | Themes. | Partial: six palettes; no custom accents or unlocks | Visual audit pending |
| R0915 | 34. Required screens | Accent customization. | Pending | Not run |
| R0916 | 34. Required screens | Navigation customization. | Pending | Not run |
| R0917 | 34. Required screens | Health connections. | Pending | Not run |
| R0918 | 34. Required screens | Permissions. | Pending | Not run |
| R0919 | 34. Required screens | Privacy. | Pending | Not run |
| R0920 | 34. Required screens | Notifications. | Pending | Not run |
| R0921 | 34. Required screens | Accessibility. | Pending | Not run |
| R0922 | 34. Required screens | Data export. | Pending | Not run |
| R0923 | 34. Required screens | Account deletion. | Pending | Not run |
| R0924 | 34. Required screens | Sync diagnostics. | Pending | Not run |
| R0925 | 34. Required screens | Demo configuration. | Partial: reset with confirmation | Runtime untested |
| R0926 | 35. Error and empty states | Loading. | Pending | Not run |
| R0927 | 35. Error and empty states | Empty. | Pending | Not run |
| R0928 | 35. Error and empty states | Offline. | Pending | Not run |
| R0929 | 35. Error and empty states | Success. | Pending | Not run |
| R0930 | 35. Error and empty states | Partial data. | Pending | Not run |
| R0931 | 35. Error and empty states | Permission denied. | Pending | Not run |
| R0932 | 35. Error and empty states | Device unsupported. | Pending | Not run |
| R0933 | 35. Error and empty states | Connection expired. | Pending | Not run |
| R0934 | 35. Error and empty states | API unavailable. | Pending | Not run |
| R0935 | 35. Error and empty states | Rate limited. | Pending | Not run |
| R0936 | 35. Error and empty states | Sync interrupted. | Pending | Not run |
| R0937 | 35. Error and empty states | Server error. | Pending | Not run |
| R0938 | 36. Performance targets | Cold startup: 2.5 seconds or less. | Pending | Not run |
| R0939 | 36. Performance targets | Warm startup: 1 second or less. | Pending | Not run |
| R0940 | 36. Performance targets | Smooth 60 Hz rendering, with higher refresh rates where supported. | Pending | Not run |
| R0941 | 36. Performance targets | Target APK size: 50 MB or less. | Pending | Not run |
| R0942 | 36. Performance targets | Typical memory usage: 200 MB or less where practical. | Pending | Not run |
| R0943 | 36. Performance targets | Crash-free session target: 99.9%. | Pending | Not run |
| R0944 | 36. Performance targets | Typical realtime update latency: 3 seconds or less under suitable network conditions. | Pending | Not run |
| R0945 | 36. Performance targets | Target background battery overhead: approximately 2% per day or less under defined test conditions. | Pending | Not run |
| R0946 | 36. Performance targets | Lazy layouts. | Pending | Not run |
| R0947 | 36. Performance targets | Image caching. | Pending | Not run |
| R0948 | 36. Performance targets | Incremental synchronization. | Pending | Not run |
| R0949 | 36. Performance targets | Database indexes. | Pending | Not run |
| R0950 | 36. Performance targets | Graph downsampling. | Pending | Not run |
| R0951 | 36. Performance targets | Compose recomposition. | Pending | Not run |
| R0952 | 36. Performance targets | Memory leaks. | Pending | Not run |
| R0953 | 36. Performance targets | Background execution. | Pending | Not run |
| R0954 | 36. Performance targets | Network utilization. | Pending | Not run |
| R0955 | 37. Comprehensive testing | JUnit. | Pending | Not run |
| R0956 | 37. Comprehensive testing | MockK. | Pending | Not run |
| R0957 | 37. Comprehensive testing | Turbine. | Pending | Not run |
| R0958 | 37. Comprehensive testing | Compose UI testing. | Pending | Not run |
| R0959 | 37. Comprehensive testing | Android instrumentation tests. | Pending | Not run |
| R0960 | 37. Comprehensive testing | Macrobenchmark. | Pending | Not run |
| R0961 | 37. Comprehensive testing | Android Profiler. | Pending | Not run |
| R0962 | 37. Comprehensive testing | LeakCanary in development. | Pending | Not run |
| R0963 | 37. Comprehensive testing | Supabase CLI. | Pending | Not run |
| R0964 | 37. Comprehensive testing | pgTAP. | Pending | Not run |
| R0965 | 37. Comprehensive testing | GitHub Actions. | Pending | Not run |
| R0966 | 37. Comprehensive testing | XP calculations. | Domain implemented | 5 domain tests passed |
| R0967 | 37. Comprehensive testing | Level formulas. | Domain implemented | 5 domain tests passed |
| R0968 | 37. Comprehensive testing | Rank transitions. | Pending | Not run |
| R0969 | 37. Comprehensive testing | Achievement criteria. | Pending | Not run |
| R0970 | 37. Comprehensive testing | Seasonal progression. | Pending | Not run |
| R0971 | 37. Comprehensive testing | Date and timezone handling. | Pending | Not run |
| R0972 | 37. Comprehensive testing | Health aggregation. | Pending | Not run |
| R0973 | 37. Comprehensive testing | Deduplication. | Pending | Not run |
| R0974 | 37. Comprehensive testing | Correlation calculations. | Pending | Not run |
| R0975 | 37. Comprehensive testing | Missing-data handling. | Pending | Not run |
| R0976 | 37. Comprehensive testing | Challenge rule validation. | Pending | Not run |
| R0977 | 37. Comprehensive testing | Tournament generation. | Pending | Not run |
| R0978 | 37. Comprehensive testing | Health Connect. | Pending | Not run |
| R0979 | 37. Comprehensive testing | Google Health using authorized test access where available. | Pending | Not run |
| R0980 | 37. Comprehensive testing | OAuth. | Pending | Not run |
| R0981 | 37. Comprehensive testing | Supabase Auth. | Pending | Not run |
| R0982 | 37. Comprehensive testing | Database migrations. | Pending | Not run |
| R0983 | 37. Comprehensive testing | RLS policies. | Pending | Not run |
| R0984 | 37. Comprehensive testing | Realtime subscriptions. | Pending | Not run |
| R0985 | 37. Comprehensive testing | Push notifications. | Pending | Not run |
| R0986 | 37. Comprehensive testing | Offline synchronization. | Pending | Not run |
| R0987 | 37. Comprehensive testing | Account deletion. | Pending | Not run |
| R0988 | 37. Comprehensive testing | Data exports. | Pending | Not run |
| R0989 | 37. Comprehensive testing | Multiple simultaneous users. | Pending | Not run |
| R0990 | 37. Comprehensive testing | Friend request races. | Pending | Not run |
| R0991 | 37. Comprehensive testing | Squad member limits. | Pending | Not run |
| R0992 | 37. Comprehensive testing | Duplicate invitations. | Pending | Not run |
| R0993 | 37. Comprehensive testing | Concurrent XP awards. | Pending | Not run |
| R0994 | 37. Comprehensive testing | Concurrent challenge updates. | Pending | Not run |
| R0995 | 37. Comprehensive testing | Tournament result conflicts. | Pending | Not run |
| R0996 | 37. Comprehensive testing | Duplicate achievement awards. | Pending | Not run |
| R0997 | 37. Comprehensive testing | Chat ordering. | Pending | Not run |
| R0998 | 37. Comprehensive testing | Permission changes. | Pending | Not run |
| R0999 | 37. Comprehensive testing | Unauthorized health access is denied. | Pending | Not run |
| R1000 | 37. Comprehensive testing | Unauthorized squad access is denied. | Pending | Not run |
| R1001 | 37. Comprehensive testing | Unauthorized messages are denied. | Pending | Not run |
| R1002 | 37. Comprehensive testing | Blocked users cannot initiate prohibited interactions. | Pending | Not run |
| R1003 | 37. Comprehensive testing | Users cannot grant themselves admin privileges. | Pending | Not run |
| R1004 | 37. Comprehensive testing | Users cannot directly modify XP balances. | Pending | Not run |
| R1005 | 37. Comprehensive testing | Expired invitations fail. | Pending | Not run |
| R1006 | 37. Comprehensive testing | Sensitive data is absent from logs. | Pending | Not run |
| R1007 | 37. Comprehensive testing | Privileged secrets are absent from APKs. | Pending | Not run |
| R1008 | 37. Comprehensive testing | Revoked permissions stop further reads. | Pending | Not run |
| R1009 | 37. Comprehensive testing | Unsafe custom challenges are rejected. | Pending | Not run |
| R1010 | 37. Comprehensive testing | Fitbit Air. | Pending | Not run |
| R1011 | 37. Comprehensive testing | Fitbit Edge. | Pending | Not run |
| R1012 | 37. Comprehensive testing | Pixel Watch. | Pending | Not run |
| R1013 | 37. Comprehensive testing | Other compatible devices. | Pending | Not run |
| R1014 | 37. Comprehensive testing | Missing metrics. | Pending | Not run |
| R1015 | 37. Comprehensive testing | Device switching. | Pending | Not run |
| R1016 | 37. Comprehensive testing | Delayed records. | Pending | Not run |
| R1017 | 37. Comprehensive testing | Overlapping records. | Pending | Not run |
| R1018 | 37. Comprehensive testing | Permission revocation. | Pending | Not run |
| R1019 | 37. Comprehensive testing | Every navigation destination. | Pending | Not run |
| R1020 | 37. Comprehensive testing | Every actionable control. | Pending | Not run |
| R1021 | 37. Comprehensive testing | All six themes. | Pending | Not run |
| R1022 | 37. Comprehensive testing | Font scaling. | Pending | Not run |
| R1023 | 37. Comprehensive testing | Screen reader semantics. | Pending | Not run |
| R1024 | 37. Comprehensive testing | Reduced motion. | Pending | Not run |
| R1025 | 37. Comprehensive testing | Different screen sizes. | Pending | Not run |
| R1026 | 37. Comprehensive testing | Tablet layouts. | Pending | Not run |
| R1027 | 37. Comprehensive testing | Keyboard handling. | Pending | Not run |
| R1028 | 37. Comprehensive testing | Orientation changes. | Pending | Not run |
| R1029 | 37. Comprehensive testing | Error states. | Pending | Not run |
| R1030 | 37. Comprehensive testing | Offline states. | Pending | Not run |
| R1031 | 37. Comprehensive testing | Chart interaction. | Pending | Not run |
| R1032 | 37. Comprehensive testing | Animation stability. | Pending | Not run |
| R1033 | 38. Release acceptance criteria | Implementation exists. | Pending | Not run |
| R1034 | 38. Release acceptance criteria | Navigation works. | Pending | Not run |
| R1035 | 38. Release acceptance criteria | Business logic works. | Pending | Not run |
| R1036 | 38. Release acceptance criteria | Data persists correctly. | Pending | Not run |
| R1037 | 38. Release acceptance criteria | Loading and error states exist. | Pending | Not run |
| R1038 | 38. Release acceptance criteria | Appropriate tests pass. | Pending | Not run |
| R1039 | 38. Release acceptance criteria | Security restrictions are enforced. | Pending | Not run |
| R1040 | 38. Release acceptance criteria | Accessibility is considered. | Pending | Not run |
| R1041 | 38. Release acceptance criteria | Visual quality meets the design system. | Pending | Not run |
| R1042 | 38. Release acceptance criteria | Known limitations are documented. | Pending | Not run |
| R1043 | 38. Release acceptance criteria | Build the complete application. | Pending | Not run |
| R1044 | 38. Release acceptance criteria | Run lint. | Pending | Not run |
| R1045 | 38. Release acceptance criteria | Run relevant automated tests. | Pending | Not run |
| R1046 | 38. Release acceptance criteria | Verify migrations. | Pending | Not run |
| R1047 | 38. Release acceptance criteria | Verify database security. | Pending | Not run |
| R1048 | 38. Release acceptance criteria | Inspect rendered UI. | Pending | Not run |
| R1049 | 38. Release acceptance criteria | Test offline functionality. | Pending | Not run |
| R1050 | 38. Release acceptance criteria | Test multiple users. | Pending | Not run |
| R1051 | 38. Release acceptance criteria | Test supported Android versions. | Pending | Not run |
| R1052 | 38. Release acceptance criteria | Verify demo and production separation. | Pending | Not run |
| R1053 | 38. Release acceptance criteria | Verify sensitive-data handling. | Pending | Not run |
| R1054 | 38. Release acceptance criteria | Check APK installation. | Pending | Not run |
| R1055 | 39. Development milestones | Inspect development environment. | Pending | Not run |
| R1056 | 39. Development milestones | Initialize repository. | Local Git initialized; no remote | Verified |
| R1057 | 39. Development milestones | Configure Gradle. | Wrapper and modules created | Compilation verified; runtime untested |
| R1058 | 39. Development milestones | Establish module architecture. | Pending | Not run |
| R1059 | 39. Development milestones | Create documentation. | Implemented foundation docs | Reviewed; keep current |
| R1060 | 39. Development milestones | Configure version control. | Pending | Not run |
| R1061 | 39. Development milestones | Produce first working debug APK. | M0 debug APK generated | Build/signature verified; installation untested |
| R1062 | 39. Development milestones | Branding. | Pending | Not run |
| R1063 | 39. Development milestones | Typography. | Pending | Not run |
| R1064 | 39. Development milestones | Themes. | Partial: six palettes; no custom accents or unlocks | Visual audit pending |
| R1065 | 39. Development milestones | Custom icons. | Pending | Not run |
| R1066 | 39. Development milestones | Navigation. | Pending | Not run |
| R1067 | 39. Development milestones | Animation primitives. | Pending | Not run |
| R1068 | 39. Development milestones | Chart primitives. | Pending | Not run |
| R1069 | 39. Development milestones | Main screen visual prototypes. | Pending | Not run |
| R1070 | 39. Development milestones | Screenshot inspection and refinement. | Pending | Not run |
| R1071 | 39. Development milestones | Local database. | Pending | Not run |
| R1072 | 39. Development milestones | Seeded demo accounts. | Pending | Not run |
| R1073 | 39. Development milestones | Social-first dashboard. | Pending | Not run |
| R1074 | 39. Development milestones | Complete primary navigation. | M1 routes, deep links, tab ordering and adaptive rail | Runtime untested |
| R1075 | 39. Development milestones | Personal health dashboards. | Pending | Not run |
| R1076 | 39. Development milestones | Interactive prototype features. | Pending | Not run |
| R1077 | 39. Development milestones | Demonstrable game progression. | Pending | Not run |
| R1078 | 39. Development milestones | Health Connect. | Pending | Not run |
| R1079 | 39. Development milestones | Google Health API adapter. | Pending | Not run |
| R1080 | 39. Development milestones | Permissions. | Pending | Not run |
| R1081 | 39. Development milestones | Device capability detection. | Pending | Not run |
| R1082 | 39. Development milestones | Historical import. | Pending | Not run |
| R1083 | 39. Development milestones | Background synchronization. | Pending | Not run |
| R1084 | 39. Development milestones | Diagnostics. | Pending | Not run |
| R1085 | 39. Development milestones | Integration tests. | Pending | Not run |
| R1086 | 39. Development milestones | Supabase migrations. | Pending | Not run |
| R1087 | 39. Development milestones | Authentication. | Pending | Not run |
| R1088 | 39. Development milestones | Database security. | Pending | Not run |
| R1089 | 39. Development milestones | Storage. | Pending | Not run |
| R1090 | 39. Development milestones | Realtime. | Pending | Not run |
| R1091 | 39. Development milestones | Server functions. | Pending | Not run |
| R1092 | 39. Development milestones | Cloud configuration documentation. | Pending | Not run |
| R1093 | 39. Development milestones | Friends. | Pending | Not run |
| R1094 | 39. Development milestones | Squads. | Pending | Not run |
| R1095 | 39. Development milestones | Activity feed. | Pending | Not run |
| R1096 | 39. Development milestones | Chat. | Pending | Not run |
| R1097 | 39. Development milestones | Notifications. | Pending | Not run |
| R1098 | 39. Development milestones | Moderation. | Pending | Not run |
| R1099 | 39. Development milestones | Privacy enforcement. | Pending | Not run |
| R1100 | 39. Development milestones | XP. | Pending | Not run |
| R1101 | 39. Development milestones | Levels. | Pending | Not run |
| R1102 | 39. Development milestones | Achievements. | Pending | Not run |
| R1103 | 39. Development milestones | Challenges. | Pending | Not run |
| R1104 | 39. Development milestones | Team events. | Pending | Not run |
| R1105 | 39. Development milestones | Tournaments. | Pending | Not run |
| R1106 | 39. Development milestones | Leaderboards. | Pending | Not run |
| R1107 | 39. Development milestones | Seasons. | Pending | Not run |
| R1108 | 39. Development milestones | Cosmetics. | Pending | Not run |
| R1109 | 39. Development milestones | Correlations. | Pending | Not run |
| R1110 | 39. Development milestones | Historical trends. | Pending | Not run |
| R1111 | 39. Development milestones | Sleep hypnograms. | Pending | Not run |
| R1112 | 39. Development milestones | Recovery baselines. | Pending | Not run |
| R1113 | 39. Development milestones | Journal. | Pending | Not run |
| R1114 | 39. Development milestones | Personal reports. | Pending | Not run |
| R1115 | 39. Development milestones | Rule-based intelligence. | Pending | Not run |
| R1116 | 39. Development milestones | Refine all major screens. | Pending | Not run |
| R1117 | 39. Development milestones | Improve visual hierarchy. | Pending | Not run |
| R1118 | 39. Development milestones | Polish motion. | Pending | Not run |
| R1119 | 39. Development milestones | Implement widgets. | Pending | Not run |
| R1120 | 39. Development milestones | Complete Wrapped. | Pending | Not run |
| R1121 | 39. Development milestones | Improve collectible artwork. | Pending | Not run |
| R1122 | 39. Development milestones | Remove generic layouts. | Pending | Not run |
| R1123 | 39. Development milestones | Test all themes. | Pending | Not run |
| R1124 | 39. Development milestones | Inspect screenshots again. | Pending | Not run |
| R1125 | 39. Development milestones | Regression testing. | Pending | Not run |
| R1126 | 39. Development milestones | Security testing. | Pending | Not run |
| R1127 | 39. Development milestones | Performance benchmarking. | Pending | Not run |
| R1128 | 39. Development milestones | Compatibility testing. | Pending | Not run |
| R1129 | 39. Development milestones | Fix verified defects. | Pending | Not run |
| R1130 | 39. Development milestones | Complete documentation. | Pending | Not run |
| R1131 | 39. Development milestones | Build debug APK. | M0 debug APK generated | Build/signature verified; installation untested |
| R1132 | 39. Development milestones | Build signed release APK when signing credentials are available. | Pending | Not run |
| R1133 | 39. Development milestones | Produce final completion report. | Pending | Not run |
| R1134 | 40. Token-efficient Codex workflow | Permanent project rules. | Pending | Not run |
| R1135 | 40. Token-efficient Codex workflow | Architecture summary. | Pending | Not run |
| R1136 | 40. Token-efficient Codex workflow | Coding conventions. | Pending | Not run |
| R1137 | 40. Token-efficient Codex workflow | Security requirements. | Pending | Not run |
| R1138 | 40. Token-efficient Codex workflow | Design requirements. | Pending | Not run |
| R1139 | 40. Token-efficient Codex workflow | Build commands. | Pending | Not run |
| R1140 | 40. Token-efficient Codex workflow | Testing requirements. | Pending | Not run |
| R1141 | 40. Token-efficient Codex workflow | Current milestone. | Pending | Not run |
| R1142 | 40. Token-efficient Codex workflow | Completed features. | Pending | Not run |
| R1143 | 40. Token-efficient Codex workflow | In-progress features. | Pending | Not run |
| R1144 | 40. Token-efficient Codex workflow | Remaining work. | Pending | Not run |
| R1145 | 40. Token-efficient Codex workflow | Current blockers. | Pending | Not run |
| R1146 | 40. Token-efficient Codex workflow | Last successful build. | Pending | Not run |
| R1147 | 40. Token-efficient Codex workflow | Last successful tests. | Pending | Not run |
| R1148 | 40. Token-efficient Codex workflow | Exact next implementation task. | Pending | Not run |
| R1149 | 40. Token-efficient Codex workflow | Every required feature. | Pending | Not run |
| R1150 | 40. Token-efficient Codex workflow | Implementation status. | Pending | Not run |
| R1151 | 40. Token-efficient Codex workflow | Testing status. | Pending | Not run |
| R1152 | 40. Token-efficient Codex workflow | Known limitations. | Pending | Not run |
| R1153 | 40. Token-efficient Codex workflow | Architecture decisions. | Pending | Not run |
| R1154 | 40. Token-efficient Codex workflow | Important trade-offs. | Pending | Not run |
| R1155 | 40. Token-efficient Codex workflow | Dependency changes. | Pending | Not run |
| R1156 | 40. Token-efficient Codex workflow | Deviations from specification. | Pending | Not run |
| R1157 | 40. Token-efficient Codex workflow | Colors. | Pending | Not run |
| R1158 | 40. Token-efficient Codex workflow | Typography. | Pending | Not run |
| R1159 | 40. Token-efficient Codex workflow | Components. | Pending | Not run |
| R1160 | 40. Token-efficient Codex workflow | Motion. | Pending | Not run |
| R1161 | 40. Token-efficient Codex workflow | Spacing. | Pending | Not run |
| R1162 | 40. Token-efficient Codex workflow | Screen patterns. | Pending | Not run |
| R1163 | 41. Git checkpoints | Run the build. | Pending | Not run |
| R1164 | 41. Git checkpoints | Run relevant tests. | Pending | Not run |
| R1165 | 41. Git checkpoints | Resolve blocking compilation errors. | Pending | Not run |
| R1166 | 41. Git checkpoints | Inspect Git diff. | Pending | Not run |
| R1167 | 41. Git checkpoints | Update PROJECT_STATUS.md. | Pending | Not run |
| R1168 | 41. Git checkpoints | Update FEATURE_MATRIX.md. | Pending | Not run |
| R1169 | 41. Git checkpoints | Document decisions. | Pending | Not run |
| R1170 | 41. Git checkpoints | Commit working changes with a descriptive message. | Pending | Not run |
| R1171 | 41. Git checkpoints | API secrets. | Pending | Not run |
| R1172 | 41. Git checkpoints | OAuth credentials. | Pending | Not run |
| R1173 | 41. Git checkpoints | Private signing keys. | Pending | Not run |
| R1174 | 41. Git checkpoints | Real health data. | Pending | Not run |
| R1175 | 41. Git checkpoints | Personal user exports. | Pending | Not run |
| R1176 | 41. Git checkpoints | Sensitive logs. | Pending | Not run |
| R1177 | 42. Build and deployment | Gradle wrapper. | Pending | Not run |
| R1178 | 42. Build and deployment | Dependency configuration. | Pending | Not run |
| R1179 | 42. Build and deployment | Debug build configuration. | Pending | Not run |
| R1180 | 42. Build and deployment | Release build configuration. | Pending | Not run |
| R1181 | 42. Build and deployment | Environment variable templates. | Pending | Not run |
| R1182 | 42. Build and deployment | Local development configuration. | Pending | Not run |
| R1183 | 42. Build and deployment | Supabase configuration templates. | Pending | Not run |
| R1184 | 42. Build and deployment | Firebase setup instructions. | Pending | Not run |
| R1185 | 42. Build and deployment | Google Health OAuth setup instructions. | Pending | Not run |
| R1186 | 42. Build and deployment | CI workflows. | Pending | Not run |
| R1187 | 42. Build and deployment | Database migration commands. | Pending | Not run |
| R1188 | 42. Build and deployment | Demo seed scripts. | Pending | Not run |
| R1189 | 44. Final instructions to Codex | Completed work. | Pending | Not run |
| R1190 | 44. Final instructions to Codex | Build status. | Pending | Not run |
| R1191 | 44. Final instructions to Codex | Test results. | Pending | Not run |
| R1192 | 44. Final instructions to Codex | Current APK location, if generated. | Pending | Not run |
| R1193 | 44. Final instructions to Codex | Remaining blockers. | Pending | Not run |
| R1194 | 44. Final instructions to Codex | Next milestone. | Pending | Not run |

## M0 checkpoint verification

`assembleDebug test lint` passes. First working debug APK generated; debug signature and manifest inspected. Five domain tests pass; app lint has zero errors and eight dependency-version notices. CI is defined, not remotely run. Primary screen interactions and preferences exist but await runtime verification. No production or full-demo feature is release-complete merely because the shell contains a related screen.

## XP correction — 2026-12-08

The owner requires earned XP to come from imported Google Health statistics, not from tapping Join. Joining now only enrolls; existing click-based completions become enrollments with no reward. Removed the prefilled 1,250 XP. Current balance remains zero because no production health adapter exists. The UI keeps the existing layout/themes and identifies rewards as awaiting import. This correction does not implement or claim working Google Health integration.

Future scoring must use consented, eligible imports, capped rewards, deduplicated records and server-authoritative transactions. No highest-score rankings, exercise-volume escalation or rest penalties. Recovery scoring and exact stat-to-XP rules remain pending; do not invent a clinical score or use sensitive measurements competitively. Historical references above describe the initial M0 checkpoint and are superseded by this correction.

## M1 preview checkpoint — 2026-12-09

Implemented: licensed fonts, custom navigation icons, bounded page/chart/indicator motion, reduced-motion preference, selectable synthetic activity curve, sleep stage ring, recovery unavailable state and zero-XP progress track. Five native host renders were inspected, including light theme and enlarged sleep text. Build and lint pass; domain tests remain passing. Runtime interaction, animation, accessibility, all themes/destinations and tablet verification remain pending. M1 is in progress, not complete.


## Navigation preview — 2026-12-09

Navigation checkpoint: Navigation Compose, main-route deep links, persistent navigation order, tablet side rail and scrollable welcome are implemented in 0.3.0. Build/lint and twelve additional host renders verified. State restoration, deep links, reordering and Back/reset still require device interaction testing. M1 remains incomplete.


## Offline and health preview — 2026-12-09

0.4.0 implements the Room offline foundation (profiles/posts/enrollments/daily history), local post creation/cheers/deletion and the initial Health Connect permission plus foreground summary flow. Existing requirements remain pending unless explicitly updated; this is not full M2/M3 acceptance. XP remains zero per owner instruction. Build/test pass; new runtime checks pending phone reconnection.


## Health history checkpoint — 2026-12-10

0.5.0: provider-neutral 7/30-day history importer, Health Connect aggregate adapter, progress, per-day values, coverage and missing-data states. Six new unit tests pass including revocation/cancellation and DST boundaries. Build, lint and host rendering pass. Real permission, read and revoke integration tests remain pending the disconnected phone. Full M3 and Google Health OAuth remain incomplete.


0.6.0: all 41 health/fitness record types in SDK 1.1.0 represented by 38 read permissions; explicit select-all and per-permission controls, feature checks, foreground paginated record counts. No full medical/cloud/route access claimed. Daily detailed values still steps/sleep only. Device permission integration remains pending.


0.7.0: M2 local squad conversation supports saved messages, replies, heart reactions, owner deletion/tombstones, bounded history and reset. Room v1→v2 migration preserves posts/enrollments. This does not implement live squad chat, direct messaging, read receipts, reporting, blocking, server moderation or push notifications from section 16. Four new draft tests and six isolated SQLite checks pass; device interaction pending.


0.8.0: offline challenge library with Activity/Sleep/Recovery filters, My quests, nested details, durable join/leave/rejoin and confirmation. Full custom builder, six challenge formats, invitations, live team aggregation and result screens remain pending. Owner instruction keeps all rewards dependent on eligible real imports and server verification.


0.9.0: partial offline achievement collection, rarity/category labels and original vector designs; all locked with pending criteria. Cosmetic inventory offers three free starter frames, preview/equip and persistent profile display. Earned unlocks, achievement history/showcase, seasonal ownership, server validation and unlock animations remain pending.


Owner-added requirement, 0.10.0: offline What's New overview after updates/onboarding, remembered dismissal, expandable release history from Profile, no repeated notice on the same acknowledged build, acknowledgement preserved across demo reset. Includes features, UI/text changes, fixes and remaining limitations. Full master-spec milestones remain partial as recorded above.


0.11.0: partial custom challenge builder for local solo, friend duel and two-team drafts. Name/description/category, three original banner styles, participant placeholders/team assignment, dates, proposed daily cap, validation, review/save/edit/delete and Room persistence. No active events, connected invitations, progress/results, reward configuration or complete six-format engine.


## 0.12.0 checkpoint — 2026-12-12

0.12.0: all six custom draft formats are represented locally; no live six-format engine is claimed. Added optional encrypted steps/sleep snapshot save/open/delete with permission checks and 30-day expiry. M4/M5 partial foundation: deployed protected profiles/friend requests/friendships/blocks and Android email account/friend controls. Google Health cloud, background sync, live challenges/scoring, seasons, tournaments and advanced analytics remain pending.

## 0.13.0-duels-preview (14) — 2026-12-13

Profile → Account & friends now supports shared seven-day Activity, Sleep or Recovery invitations for accepted friends. The recipient can accept or decline. The host may withdraw a pending invitation. Either participant can end an accepted week. Refresh manually to see replies. History shows the latest 100 with local deadlines. Removing/blocking a friend clears shared challenges. One open week or invite per pair, one new invitation per sender per friendship per 24 hours. Week starts on server acceptance. No scores, XP, health uploads or automatic updates. Compete drafts remain local.

The Supabase migration 20261213051309 was applied. All 33 transactional pgTAP checks passed, including invite deduplication, stranger denial, privacy, acceptance, leaving, cooldown, withdrawal, decline and blocking. No security findings from Supabase. Test accounts rolled back. No real invites sent.

Next: verify email delivery and two signed-in phones, confirm Android Keystore and health lifecycle with owner consent, add persistent sessions, implement trustworthy import verification before awarding XP. Online team events, realtime messaging, full Google Health cloud integration, analytics and release QA remain open.

## 0.14.0-scorecards-preview (15) — 2026-12-13

Profile → Account & friends now includes encrypted refresh-token persistence, retry/forget and renewal, a verified-XP board with opt-in friend visibility and tied ranks, private XP history, mutually accepted friend rooms, and shared weekly scorecards. The Home profile, feed and Squads tab remain the fictional demo. The online features are separate.

Chat supports 2–8 mutual friends, up to five rooms per owner, explicit join/decline, latest 50 messages, 15-second polling while open, owner room deletion, leaving, author-only message deletion and report recording. Block or unfriend removes shared room access for nonowners in the affected pair. Historical messages can remain. Reports require human review. No push notifications or staffed moderation service.

Activity and Sleep use explicit Health Connect import or opt-in foreground sync while Account & friends is open. The server sees the duel and qualifying 24-hour slot index, never step totals or sleep minutes. Both participants see totals. Accepted events allow one point per elapsed or current slot, up to seven. Missed windows have no penalty. Recovery is unscored. A modified client could falsely report participation. Treat points as unverified. The server-only 50 XP operation needs independently verified import evidence before invocation. No production verifier is connected, no client can award XP. The leaderboard shows verified awards only. Removing a friendship cascades to duels and day markers. Disconnecting Health Connect stops new reads but does not remove shared points.

Applied Supabase migrations 20261213052055 and 20261213052452. All 55 pgTAP checks passed in a rolled-back transaction and the final security advisor had no findings. No personal health history, real invitations, emails or user chat messages were used in testing.

Remaining priorities include SMTP for external addresses, real signup and two-phone acceptance, trusted provider integration, background sync, recovery eligibility, chat pagination/moderation, account recovery/export/deletion, team events, analytics and release QA. No claim of complete M2–M9 acceptance.

## 0.15.0 — 2026-12-13

Compete now links to Account & friends. Open a joined room and choose Room tournaments. Hosts open Activity or Sleep registration and start a shared seven-day event after two or more players opt in. The owner can cancel registration. Players can withdraw while open or active. All joined room members see standings, shared ranks, optional pair comparisons, local finish times and up to 12 recent cups. Every pair compares the same totals over one simultaneous window. Refresh standings manually.

Analytics links to Health connections. Import steps or sleep to see scrollable animated bars, day selection, accessible day labels and separate zero and missing values. A 30-day import enables average comparisons over two consecutive seven-day windows before the import date. Each requires at least four observed dates. Averages exclude missing dates and include recorded zeroes. Charts stay on the device.

Cup sync is manual and requires confirmation. A positive step or sleep total in a 24-hour window qualifies once. The server receives a day index and event identifiers. Room membership removal deletes that entry and its points even for past cups. Scores are device-reported participation only. Verified XP still requires trusted provider evidence.

Still outstanding for production are external signup email delivery, two-account phone testing, Google Health/Fitbit provider verification and automatic XP, background sync, account lifecycle and moderation, live feed and squad replacement of sample content, full tournament formats, season and progression systems, wider analytics and release QA. See FEATURE_MATRIX.md for scope.

## 0.16.0 — 2026-12-13

Today now opens with a custom animated sunrise and contour landscape, saved personal progress when enabled, and direct paths to Health, Friends and Compete. The illustration follows the theme and motion preference. Health and Friends replace Analytics and Squads labels while preserving navigation IDs and saved order. The former feed, charts, squad, collection and quest samples are behind explicit demo controls. Compete links to live Friends and the local draft builder. Profile groups settings and shows paired theme swatches. Welcome, tabs, privacy text, overview and back labels were revised.

Health → Connect steps and sleep → choose Android permissions → Read my history. Manage all permissions opens the full picker. Private XP appears before charts and the overview. A date with positive allowed steps or sleep minutes earns 50 private XP once, regardless of volume. A missing day or zero adds nothing. The calculation uses Health Connect local dates within 30 days of import. A monthly subtotal, level, rank, progress bar and dated awards are available. New imports compute temporary totals automatically. Keep my private XP opts into an encrypted union of dates that survives new imports and can be shown on Home. Saved history alone cannot grant XP. Reset private XP and in-app Disconnect remove the ledger. The ledger is independent of the optional expiring snapshot.

Private XP is device-wide, independent of online accounts and unsuitable for competitive verification. It does not validate provenance or exclude manually entered provider records. Timezone changes can alter date boundaries. No date or XP submission to the backend. Existing server XP remains separate. No new database migration.

## 0.17.0 — 2026-12-13

Home now shows a single animated contour ring, date, starting level or saved private XP, and one Health action. A shorter ring fits compact phones. The custom wordmark, rounded navigation and settings rows retain theme and reduced-motion choices. The main tabs no longer display sample content. Find fictional examples under Profile → Sample screens → Browse demos. The draft builder remains local in Compete.

Health shows connection status, quick access or import depending on permissions. Permissions, saved history, daily details, category counts, disconnect and privacy options expand on demand. Import history replaces Read my history. Friends separates sign-in from registration and people from rooms and duels. Profile → Account opens editing directly. Compete links to Friends and a protected duels page when signed in with a profile. Appearance contains theme and motion settings. What’s New shows a short summary with all release details and history available on demand. No change to scoring, Android permissions, storage formats or server data.

## 0.18.0 — 2026-12-13

The Home ring was replaced with an edge-to-edge running cover, rank, saved private XP and a seven-date strip. The strip includes today in local time, dots for dates with saved XP and a subtotal if a ledger exists. Zero XP and level one are the starting display without saved progress. Import steps & sleep opens Health. Unsaved imports remain temporary and no server scores are included.

Original generated sprint and track artwork is bundled in app/src/main/res/drawable-nodpi for offline display. Friends, Compete, Profile, Welcome and the release overview use sports covers. Health has a decorative animated waveform unrelated to readings. Midnight now uses orange and charcoal. Updated headings, selection colors and controls across themes. No changes to scoring, permissions or backend. The simplified navigation from 0.17 remains in place.

## 0.19.0 — 2026-12-13

Kept the sports design. Authentication now distinguishes invalid credentials, unconfirmed email, delivery restrictions, validation, disabled signups and rate limits. Unknown server text stays hidden. Registration switches to Sign in if email confirmation is needed. Confirmation links still require a return to Friends. Signup responses containing a valid session follow the existing secure session path. Email and password keyboards, overview, unit tests, README and handoff updated.

Private GitHub repository https://github.com/gmanideepreddy07-code/STRIDE uses remote main. Local master retains full history. Local github-main publishes a snapshot and follow-up commits with the workflow saved at docs/android.yml.example because the Git credential cannot publish active workflows. Never force-push master over main. Keep local stride.properties private. Backend credentials and signing keys excluded.

Production work still open includes external email delivery setup and owner login testing, real two-device acceptance, trusted provider verification for competitive XP, background sync, full social feed and squads, seasons, remaining tournament formats, release signing and QA.

## 0.20.0 — 2026-12-13

Compete now compares one accepted friend at a time. Select Day (yesterday), Week (seven days) or Month (30 days), all ending yesterday in local time. Read a private preview and confirm before sharing a specific metric and time window. The other friend shares independently. The glass-style panel uses a layered photograph, gradient and animated bars, with a reduced motion option. It compares only matching dates and spans. Swipe the metric row for XP. Refresh manually. Remove all your summaries for that friend with Stop sharing.

Sleep minutes, exercise session minutes and resting heart rate use daily Health Connect aggregates. Missing days are excluded. Native provider Cardio Load and Recovery scores are unavailable, so exercise and resting HR are labeled separately. Only XP has a leader. Saved private XP counts 50 once per eligible local date imported and saved via Health, with no volume bonus. No automatic background award. Totals are self-reported and do not change verified XP. On-device sign-in, health reads and two-friend acceptance still need owner testing.

Supabase migration 20261213105419 applied. Public compare_friend delegates to a guarded function with private tables and no direct client writes. Each friendship has at most one summary per sender, metric and span. The value, observed day count, end date and span persist until replaced, removed or friendship deletion. Revoking Android permissions, resetting private XP or clearing a local snapshot does not erase a shared summary. No automatic sharing or raw session uploads. All 70 pgTAP checks passed with rollback. The advisor flagged disabled leaked-password protection. No setting changes made.

## 0.21.0 — 2026-12-13

The four-phase audit is in docs/PRODUCT_AUDIT.md. First launch offers Health, Friends or browsing with expandable release notes on the same screen. Existing installations see the dedicated overview. Home shows an empty state before any saved XP, a readable photo edge, selectable dates and a direct Health route. The current week scrolls to its newest date. Private totals remain independent of server rewards.

Health imports prioritize steps and sleep. With other permissions, an explicit option adds category counts. The count-only path remains available when neither XP category is allowed. Owners can cancel during reads, preview a receipt, see new and repeated dates separately and save qualifying dates. Confirmation now precedes disconnect. Email gets syntax feedback and Next/Done handling. Cup navigation opens Rooms. Compare distinguishes sign-in, missing friends and unmatched periods, refreshes on entry and lists existing shares with confirmation before removal. Small widths and large type get additional navigation space. No database, permission or scoring changes.

Open work includes live two-account and provider tests, hardware keyboard and TalkBack checks, external email delivery, full remote verification of competitive XP, background sync, native cardio load and recovery access if available, full social and seasonal features and production signing. Supabase leaked password protection was last reported disabled. No change to that setting.

## 0.22.0 and 0.22.1 · 2026-12-13

Navigation and account usability checkpoint. Task search, root navigation, grouped Health, Friends and Compare, Settings and adaptive sign-in controls implemented. See docs/NAVIGATION_REVIEW.md for tested scope. Existing production gates remain open.

## 0.23.0 · 2026-12-13

Implemented multi-friend views of directly shared sleep, exercise, resting pulse and personal XP. Includes multi-recipient confirmation and per-friend removal. Live three-account validation remains pending. See docs/FRIEND_COMPARISON.md.

## 0.38.0 · 2026-12-16 · not released

Implemented three-tab navigation, the Today track, one-tap save, usual ranges, one line design for every stat, the Health history home and three appearance options. Removed tab reordering, six palettes and stock photos, which supersedes R0056, R0058 and R1021. Live server, upgrade, TalkBack and physical phone checks remain pending.

## 0.39.0 daily play · 2026-12-16 · not released

Built: daily face-off, step calls, week runs, badges, opt-in daily reminder and pull-down refresh. Unit tests and previews cover the rules and layouts. A face-off between two real accounts is untested.

## 0.40.0 · 2026-12-17 · not released

Built: all stats and friend comparison on Today, automatic sharing after one consent, Sharing check, Health Connect stats on Today, invitations, weekly recap and stat chooser on Today, slim tablet navigation. Two-account test pending.

0.46.0 (local): Challenge everyone and XP leaderboard implemented; live server pending migration. Compare Everyone and single friend implemented, unverified while signed in on a device. Group chat and group challenges removed from the client.

0.47.0 (local): The Relay implemented with card, one route, postcards, XP and optional notification; released; server live; card and tutorial checked signed in; unverified between two accounts.

0.48.0 (local): Relay tab with locked settings, invitations, real distance and rest days implemented; released, server live; tab and settings checked signed in; a running relay unverified on a device.
