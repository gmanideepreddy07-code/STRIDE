# STRIDE — MASTER DEVELOPMENT SPECIFICATION

## 1. Role and objective

Act as a senior Android developer, backend architect, product designer, UI/UX specialist, database engineer, security engineer and QA engineer.

Design, develop, test and deliver a complete premium native Android application named **STRIDE**.

STRIDE is a social wearable wellness platform combining:

- Google Health and Fitbit integration.
- Advanced wearable analytics.
- Social networking.
- Friends and squads.
- Multiplayer challenges.
- RPG-style progression.
- Seasonal events.
- Sleep, recovery and activity insights.
- Achievements and tournaments.

The initial release is for a private group of friends using devices including Google Fitbit Air, Fitbit Edge and Google Pixel Watch.

The architecture must support future expansion to a public application.

Do not build a generic fitness tracker. STRIDE's distinguishing feature is its social experience, multiplayer progression and community wellness events.

The finished product should feel like an independent premium commercial application.

## 2. Non-negotiable requirements

- Application name: STRIDE.
- Platform: Native Android.
- Minimum Android version: Android 10, API 29.
- Programming language: Kotlin.
- UI framework: Jetpack Compose.
- Architecture: Modular MVVM and Clean Architecture.
- Backend: Supabase.
- Cloud database: PostgreSQL.
- Local database: Room.
- Hosting budget: Free tier only.
- Initial deployment: Private APK.
- Deliverables: Signed release APK, debug APK and complete source code.
- Version control: Git and GitHub.
- Development strategy: Milestone-based.
- Offline-first functionality.
- No advertisements.
- No mandatory subscriptions.
- No mandatory paid APIs.
- No automatic paid infrastructure upgrades.
- AI-ready architecture.
- Explicit user consent for health integrations.
- Age-appropriate account eligibility.
- Secure handling of sensitive data.

Do not bypass Google account restrictions, OAuth verification, health permissions or developer policies.

## 3. Product identity

Brand: STRIDE

Tagline: Move together. Grow together.

Design a premium social wellness application with influences from WHOOP, Nothing OS, Strava and high-quality gaming progression interfaces.

Do not directly copy their branding or proprietary assets.

STRIDE has three equally important wellness pillars:

1. Activity.
2. Sleep.
3. Recovery.

The default home screen must be social-first. Detailed personal health dashboards should remain accessible without dominating the social experience.

Social competition should use capped participation points, achievements, team quests and game progression. Do not rank physiological health, incentivize excessive exercise or penalize rest days.

## 4. Mandatory premium UI design specification

The visual quality is a primary release requirement, not an optional finishing step.

Avoid:

- Default Material 3 appearance.
- Generic rectangular card grids on every screen.
- Excessive use of identical rounded containers.
- Basic stock progress indicators everywhere.
- Inconsistent spacing.
- Unnecessary text.
- Placeholder illustrations.
- Unfinished screens.
- Non-functional decorative controls.
- Excessive gradients and visual clutter.

Create an original STRIDE design system.

### 4.1 Design direction

Combine:

- AMOLED-first surfaces.
- Editorial layouts.
- Large numerical typography.
- Custom vector illustrations.
- Layered visual hierarchy.
- Asymmetric dashboard arrangements where appropriate.
- Carefully designed charts.
- Subtle motion.
- Custom iconography.
- Futuristic gaming-inspired progression.
- Premium profile customization.
- High-quality empty states.
- Minimal but expressive navigation.

Use cards selectively rather than making every element a card.

### 4.2 Typography

Preferred fonts:

- Space Grotesk for headings and branding.
- Inter for body text.
- JetBrains Mono for selected numerical displays.

Use appropriately licensed font assets.

Establish reusable typography tokens, font scaling and tabular numerical alignment.

### 4.3 Color system

Default design tokens:

- Background: #08090A
- Surface: #191C21
- Primary text: #F5F6F7
- Secondary text: #9098A4
- Activity accent: #C5FA78
- Recovery accent: #75C9FF
- Sleep accent: #B9A0FF
- Reward accent: #FFBD70

Provide accessible contrast across every theme.

### 4.4 Themes

Implement six fully functional themes:

1. Midnight AMOLED — default.
2. Graphite.
3. Nothing Mono.
4. Ocean.
5. Aurora.
6. Light.

Support custom accent colors, theme previews and cosmetic themes unlocked through achievements.

### 4.5 Motion

Implement polished and configurable:

- Animated splash screen.
- Shared-element transitions where supported.
- Smooth chart transitions.
- Expandable analytics.
- Animated level-up experiences.
- Achievement reveal animations.
- Season pass animations.
- Tournament bracket transitions.
- Wrapped presentations.
- Native haptic feedback.
- Skeleton loading states.
- Subtle interaction feedback.

Provide a reduced-motion setting. Respect system accessibility preferences.

### 4.6 Navigation

Five default bottom navigation tabs:

1. Home.
2. Analytics.
3. Squads.
4. Compete.
5. Profile.

Support customizable navigation ordering.

Use an original animated navigation indicator, deep links, predictable back navigation and adaptive tablet layouts.

### 4.7 Visual verification

Before expanding beyond the design system milestone:

- Produce actual rendered screens for the main navigation destinations.
- Inspect layouts using emulator screenshots.
- Check hierarchy, spacing, contrast and typography.
- Verify different display sizes.
- Refine weak visual areas.
- Maintain a consistent design language across modules.

Do not claim that a screen is polished without inspecting its rendered appearance.

Reserve dedicated development work for UI refinement before release.

## 5. Technology stack

Use stable, mutually compatible versions of:

- Kotlin.
- Android Gradle Plugin.
- Jetpack Compose.
- Material 3 primitives with custom styling.
- Navigation Compose.
- Kotlin Coroutines.
- Kotlin Flow and StateFlow.
- Hilt dependency injection.
- Room.
- Jetpack DataStore.
- WorkManager.
- Retrofit.
- OkHttp.
- Kotlin serialization.
- Android Keystore.
- Health Connect SDK.
- Supabase Auth.
- Supabase PostgreSQL.
- Supabase Realtime.
- Supabase Storage.
- Supabase Edge Functions.
- Firebase Cloud Messaging.
- Firebase Crashlytics with sensitive-data filtering.
- Jetpack Glance for widgets.
- Gradle version catalogs.

Use Compose Canvas or a suitable maintained open-source chart library for analytics.

Verify current dependency versions and official integration documentation rather than inventing APIs.

Use a single network abstraction and avoid unnecessary duplicate networking libraries.

## 6. Project structure

Create a modular repository similar to:

    STRIDE/
    ├── app/
    ├── core/
    │   ├── common/
    │   ├── models/
    │   ├── design-system/
    │   ├── database/
    │   ├── network/
    │   ├── security/
    │   └── testing/
    ├── health/
    │   ├── google-health/
    │   ├── health-connect/
    │   ├── sync-engine/
    │   ├── metric-registry/
    │   └── analytics-engine/
    ├── features/
    │   ├── onboarding/
    │   ├── authentication/
    │   ├── dashboard/
    │   ├── activity/
    │   ├── sleep/
    │   ├── recovery/
    │   ├── analytics/
    │   ├── friends/
    │   ├── squads/
    │   ├── feed/
    │   ├── chat/
    │   ├── challenges/
    │   ├── tournaments/
    │   ├── gamification/
    │   ├── achievements/
    │   ├── seasons/
    │   ├── cosmetics/
    │   ├── wrapped/
    │   ├── journal/
    │   ├── notifications/
    │   ├── widgets/
    │   └── settings/
    ├── backend/
    │   ├── migrations/
    │   ├── functions/
    │   ├── policies/
    │   ├── seeds/
    │   └── tests/
    ├── docs/
    ├── scripts/
    ├── .github/workflows/
    ├── AGENTS.md
    ├── PROJECT_STATUS.md
    ├── ARCHITECTURE.md
    ├── DESIGN_SYSTEM.md
    ├── FEATURE_MATRIX.md
    ├── DECISIONS.md
    └── README.md

Adjust module boundaries if excessive modularization creates unnecessary Gradle overhead. Document significant architectural changes.

## 7. Authentication and onboarding

Implement:

- Welcome screen.
- Animated onboarding.
- Eligible Google account sign-in.
- Supabase authentication.
- Persistent authenticated sessions.
- Username creation.
- Unique username validation.
- Profile picture.
- Customizable profile.
- Age-appropriate eligibility checks.
- Health permission explanations.
- Optional wearable connection.
- Device capability detection.
- Historical data import progress.
- Squad creation and joining.
- Demo mode.
- Sign-out.
- Account deletion.
- Data export.

Users must be able to use demo mode without connecting real accounts.

Keep authentication and health authorization separate so users can revoke wearable access without losing their STRIDE account.

Do not embed privileged credentials in the APK.

## 8. Health integration

Implement a dual-source health integration architecture.

Primary source: Google Health API.

Secondary source: Android Health Connect.

Use only supported and officially documented APIs.

Before implementing production integrations, verify:

- API availability.
- Supported account types.
- Supervised-account eligibility.
- OAuth scopes.
- Developer verification requirements.
- Device compatibility.
- Data types.
- Rate limits.
- Data retention rules.
- Restrictions on sharing and derived data.
- Proprietary score availability.

Never bypass account restrictions or simulate successful production authorization.

### 8.1 Wearable compatibility

Target:

- Google Fitbit Air.
- Fitbit Edge.
- Google Pixel Watch family.
- Other supported Fitbit devices.
- Other Health Connect-compatible devices.

Allow multiple connected wearables.

Identify data capabilities dynamically rather than hardcoding identical metric availability for all devices.

### 8.2 Metric registry

Create an extensible registry containing:

- Metric identifier.
- Display name.
- Unit.
- Source provider.
- Supported devices.
- Required permission.
- Aggregation method.
- Available date ranges.
- Data quality status.
- Last updated timestamp.
- Privacy classification.
- Visualization type.

Support every authorized, documented metric relevant to the application.

Activity metrics:

- Steps.
- Distance.
- Floors climbed.
- Active minutes.
- Active Zone Minutes.
- Workout sessions.
- Exercise type.
- Exercise duration.
- Speed.
- Cadence.
- Stride length.

Cardiovascular metrics:

- Heart rate.
- Resting heart rate.
- Heart rate zones.
- Heart rate variability.
- VO2 max.
- Cardio fitness.
- Cardio load and target load, if available.

Sleep metrics:

- Sleep sessions.
- Sleep duration.
- Sleep stages.
- Awake time.
- Light sleep.
- Deep sleep.
- REM sleep.
- Sleep efficiency.
- Naps.
- Bedtime history.
- Wake time history.
- Sleep consistency.
- Native sleep score, if exposed.

Recovery metrics:

- Readiness score, if exposed.
- Personal HRV history.
- Resting heart rate trends.
- Respiratory rate.
- Skin temperature variation.
- Blood oxygen measurements.
- Other supported recovery indicators.

Advanced metrics:

- Supported ECG records.
- Irregular rhythm information, if authorized and exposed.
- Additional future health data types.

Sensitive advanced measurements must remain private and must not be used for competitive scoring.

Do not invent Fitbit or Google Health proprietary scores. Clearly distinguish provider-generated scores from STRIDE game points.

### 8.3 Synchronization

Implement:

- Automatic background synchronization.
- Manual pull-to-refresh.
- All available authorized historical import.
- Incremental synchronization.
- Provider-specific synchronization cursors.
- Offline caching.
- Background-read permissions where supported.
- Historical-read permissions where supported.
- Retry with exponential backoff.
- Rate-limit handling.
- Token expiration handling.
- Time-zone-aware aggregation.
- Device switching.
- Permission revocation.
- Synchronization diagnostics.
- Data source attribution.
- Deduplication between providers.
- Record updates and deletions.

Use WorkManager for appropriate persistent background tasks.

Respect Android battery optimization and background execution limits.

Do not claim background synchronization is instantaneous.

### 8.4 Data quality

Represent:

- Available.
- Unavailable.
- Permission required.
- Unsupported device.
- Incomplete.
- Stale.
- Synchronizing.
- Error.

Missing measurements must never be treated as zero.

Demo data must be visibly marked and must never enter real leaderboards or production analytics.

## 9. Social-first home screen

The default home experience should prioritize:

- Current squad.
- Friends' voluntarily shared activity updates.
- Active challenges.
- Squad event participation.
- XP and level progression.
- New achievements.
- Current season.
- Upcoming events.
- Team milestones.
- Latest social notifications.

Provide a configurable personal wellness section with the user's private activity, sleep and recovery overview.

Allow users to switch between social and personal views.

Do not expose a person's sensitive physiological records to other users by default.

## 10. Personal health dashboards

Create three equally polished dashboards.

### Activity

- Activity history.
- Steps and distance history.
- Workout session browser.
- Heart rate visualizations.
- Exercise summaries.
- Supported cardio measurements.
- Interactive date selection.

### Sleep

- Native sleep score when available.
- Sleep session detail.
- Interactive hypnogram.
- Sleep stage breakdown.
- Bedtime and wake history.
- Sleep consistency.
- Naps.
- Overnight respiratory and oxygen data.
- Private historical comparisons.

### Recovery

- Native readiness score when available.
- HRV history.
- Resting heart rate.
- Personal historical baselines.
- Respiratory trends.
- Skin temperature trends.
- Blood oxygen history.
- Private recovery summaries.

Use explanatory tooltips and source information. Wearable measurements are estimates, not medical diagnoses.

## 11. Advanced analytics engine

Implement:

- Daily, weekly, monthly and yearly views.
- Custom date ranges.
- Interactive graphs.
- Personal historical averages.
- Personal baseline calculations.
- Historical period comparisons.
- Calendar heatmaps.
- Metric explorer.
- Custom graph builder.
- Multiple metric overlays.
- Personal correlation explorer.
- Sleep consistency visualization.
- Recovery trends.
- Data quality indicators.
- Personal wellness journal.
- Optional mood and energy check-ins.
- Weekly personal reports.
- Offline analytics.
- Data export.

Use sensible minimum sample sizes for statistical calculations.

Do not interpret correlation as causation.

Do not produce clinical diagnoses, prescriptive medical advice or exercise directives based solely on wearable scores.

## 12. Friends system

Implement:

- Username search within the permitted user community.
- Discoverable usernames.
- Private profiles.
- Unique friend codes.
- QR invitations.
- Invitation links.
- Friend requests.
- Accept and reject requests.
- Mutual friendships.
- Favourite friends.
- Remove friend.
- Block user.
- Report user.
- Friend notifications.
- Friend profile previews.

For younger users, use age-appropriate discoverability and restrict interaction with unknown accounts.

Do not require contact book access.

## 13. User profiles

Each profile should support:

- Username.
- Display name.
- Profile picture.
- Biography.
- Custom banner.
- Level.
- Rank.
- XP.
- Equipped achievements.
- Equipped cosmetic items.
- Optional wearable model.
- Friend count.
- Squad memberships.
- Achievement showcase.
- Privacy settings.

Provide polished animated profile frames and seasonal cosmetics.

Detailed health measurements remain in the private health module.

## 14. Squads

Maximum initial squad size: 30 members.

Support:

- Multiple squad memberships.
- Private invite-only squads.
- Custom squad name.
- Logo.
- Banner.
- Description.
- Owner role.
- Administrator role.
- Member role.
- Invite codes.
- QR invites.
- Invite links.
- Member management.
- Squad XP.
- Squad levels.
- Squad achievements.
- Squad events.
- Squad tournaments.
- Squad activity feed.
- Squad chat.
- Admin announcements.
- Weekly squad recap.
- Historical event statistics.
- Seasonal squad customization.

Validate all administrative actions server-side.

## 15. Social feed

Support:

- Manual activity sharing.
- Opt-in automatic achievement announcements.
- Squad milestones.
- Challenge updates.
- Comments.
- Reactions.
- Replies.
- Bookmarks.
- Post deletion.
- Reporting.
- Blocking.
- Pagination.
- Offline caching.

Users must approve what information is shared.

Do not automatically publish raw health records, location routes, exact sleeping schedules or sensitive journal entries.

## 16. Communication

Implement:

- Private squad group chat.
- Direct messaging between accepted friends.
- Emoji reactions.
- Message replies.
- Challenge invitations.
- Achievement sharing.
- Pinned announcements.
- Mute.
- Block.
- Report.
- Notification controls.
- Message pagination.
- Read status where appropriate.

Prevent unsolicited messaging from strangers.

Implement moderation, rate limiting and appropriate account protections.

## 17. Challenge engine

Support six main challenge formats:

1. Solo challenges.
2. One-versus-one challenges.
3. Collaborative team challenges.
4. Squad-versus-squad challenges.
5. Seasonal events.
6. Custom challenges.

Implement a custom challenge builder with:

- Challenge name.
- Description.
- Banner.
- Category.
- Participants.
- Teams.
- Start date.
- End date.
- Configurable participation rules.
- Reward configuration.
- Progress visualization.
- Invitation system.
- Challenge history.
- Result screens.

Support team aggregation of ordinary activity across flexible periods, without demanding individual exercise quotas.

Sleep and recovery must have dedicated challenge categories based on wellness participation, rest-friendly activities and teamwork.

Do not use highest sleep score, highest HRV, lowest resting heart rate, calorie burn or maximum exercise volume as competitive objectives.

Prevent custom challenges from overriding safety constraints.

## 18. Tournament engine

Support:

- Individual tournaments.
- Squad tournaments.
- Single elimination.
- Double elimination.
- Round robin.
- Group stages followed by knockout rounds.
- Automatic brackets.
- Registration.
- Match scheduling.
- Match results.
- Tie handling.
- Tournament history.
- Invited spectator mode.
- Tournament rewards.

Use server-validated event participation and game points as the basis for results.

Design an interactive, visually impressive bracket interface.

## 19. XP and progression

Implement:

- Individual XP.
- Squad XP.
- Unlimited levels.
- Progressive RPG-style leveling.
- Seasonal progression.
- Rank titles.
- Level-up animations.
- XP transaction history.
- Server-side reward validation.

Proposed progression formula:

XP required for the next level:

    500 + 50 * (currentLevel - 1)

Cumulative XP required for a level L:

    500 * (L - 1) + 25 * (L - 1) * (L - 2)

Use integer-safe calculations.

Proposed rank ranges:

- Levels 1–9: Rookie.
- Levels 10–19: Explorer.
- Levels 20–29: Pathfinder.
- Levels 30–39: Vanguard.
- Levels 40–49: Elite.
- Levels 50–74: Master.
- Levels 75–99: Champion.
- Level 100+: Legend.

Proposed XP defaults:

- Onboarding: 100 XP.
- First wearable connection: 100 XP.
- First squad joined: 50 XP.
- Challenge participation: 50 XP.
- Team quest completion: 150 XP.
- Exploring a new activity: 50 XP.
- Common achievement: 25 XP.
- Rare achievement: 100 XP.
- Epic achievement: 250 XP.
- Legendary achievement: 500 XP.
- Seasonal event completion: 300 XP.

Make reward values configurable.

The project owner previously specified 8,250 XP without defining its precise meaning. Preserve it as a configurable proposed milestone. Do not silently treat it as a confirmed level formula or season requirement.

Award participation rewards only once per eligible event. Additional exercise volume must not increase uncapped rewards.

Do not subtract XP for rest days, missed challenges or unavailable health data.

## 20. Achievements

Implement five rarity levels:

- Common.
- Rare.
- Epic.
- Legendary.
- Mythic.

Support:

- Individual achievements.
- Squad achievements.
- Secret achievements.
- Limited-edition achievements.
- Seasonal achievements.
- Custom squad achievements.
- Unlock animations.
- Achievement collection.
- Achievement showcase.
- Achievement history.
- Completion descriptions.

Create original vector badge artwork.

Example collections:

Social:

- Founder.
- Team Player.
- Squad Builder.
- Stronger Together.

Activity:

- Explorer.
- Adventurer.
- New Horizons.

Sleep:

- Wind Down.
- Dream Team.
- Restful Routine.

Recovery:

- Recharge.
- Balance.
- Rest and Reset.

Reward participation and healthy routines without requiring particular physiological measurements.

Prevent unsafe custom achievement criteria.

## 21. Leaderboards

Implement:

- Friends leaderboard.
- Squad leaderboard.
- Weekly leaderboard.
- Monthly leaderboard.
- Seasonal leaderboard.
- Tournament leaderboard.
- Achievement leaderboard.
- Lifetime XP leaderboard.

Provide privacy controls, transparent scoring and fair handling of ties.

Rank game progression, not people's bodies or biological health.

Never penalize users because their device lacks certain health measurements.

## 22. Seasons and free season pass

Season duration: 30 days.

Season pass: 30 tiers.

All season passes are free.

Implement:

- Season scheduling.
- Season rollover.
- Seasonal XP.
- Tier progression.
- Cosmetic rewards.
- Profile frames.
- Banners.
- Titles.
- Animated badges.
- Optional cosmetic themes.
- Seasonal challenges.
- Seasonal tournaments.
- Previous season history.
- Permanent ownership of earned cosmetics.

Separate lifetime XP from seasonal XP.

Avoid pressure-inducing countdowns or loss of earned rewards. Rest and non-participation must not incur penalties.

## 23. STRIDE Wrapped

Implement:

- Weekly Wrapped.
- Monthly Wrapped.
- Yearly Wrapped.
- Squad Wrapped.

Create polished full-screen animated presentations with original artwork, typography and transitions.

Personal recaps may include authorized private health trends.

Social recaps should include:

- XP earned.
- Achievements unlocked.
- Events joined.
- Team quests completed.
- New activities explored.
- Squad milestones.
- Seasonal highlights.

Provide customizable shareable cards that exclude private information by default.

## 24. AI-ready intelligence

Initial implementation must work without a paid AI service.

Create a local rule-based insights engine.

Support:

- Morning briefing.
- Evening briefing.
- Daily personal summaries.
- Weekly reports.
- Metric explanations.
- Personal trend descriptions.
- Correlation observations.
- Squad recap generation.
- Balanced event suggestions.
- Dashboard customization suggestions.

Define an optional future AI provider interface.

Do not require cloud AI for core functionality.

Do not transmit health data to external AI providers without explicit consent and compliance verification.

Do not provide medical diagnoses.

## 25. Notifications

Use Firebase Cloud Messaging for appropriate remote notifications and local Android notifications for local events.

Support:

- Friend requests.
- Squad invitations.
- Chat messages.
- Challenge invitations.
- Challenge updates.
- Achievement unlocks.
- Season updates.
- Weekly Wrapped.
- Synchronization warnings.
- Optional morning briefing.
- Optional evening briefing.
- Optional sleep reminders.

Implement:

- Android notification channels.
- Per-category preferences.
- Quiet hours.
- Notification permissions.
- Deep links.
- Notification deduplication.
- Private lock-screen content settings.

Avoid notifications pressuring users to exercise excessively, maintain streaks or improve physiological scores.

## 26. Android widgets

Implement Jetpack Glance widgets for:

- Private personal overview.
- Sleep summary.
- Recovery summary.
- Squad XP.
- Season progression.
- Active events.
- Recent achievements.

Support resizing, themes and configurable privacy.

Sensitive health widgets should be opt-in.

Plan a future Wear OS companion, but do not make it a blocker for the Android release.

## 27. Database architecture

Use UUID primary keys for cloud entities, UTC timestamps, foreign key constraints, appropriate indexes and explicit uniqueness constraints.

Create version-controlled PostgreSQL migrations.

### Identity and social schema

profiles:

- id
- username
- display_name
- avatar_path
- banner_path
- bio
- created_at
- updated_at

user_preferences:

- user_id
- theme
- accent_color
- navigation_preferences
- notification_preferences
- accessibility_preferences
- privacy_preferences

friend_requests:

- id
- sender_id
- receiver_id
- status
- created_at
- resolved_at

friendships:

- id
- user_a_id
- user_b_id
- created_at

blocked_users:

- blocker_id
- blocked_id
- created_at

squads:

- id
- owner_id
- name
- description
- logo_path
- banner_path
- member_limit
- visibility
- created_at

squad_members:

- squad_id
- user_id
- role
- joined_at

squad_invites:

- id
- squad_id
- created_by
- token_hash
- expires_at
- usage_limit
- usage_count
- revoked_at

posts:

- id
- author_id
- squad_id
- post_type
- content
- visibility
- created_at
- updated_at

comments:

- id
- post_id
- author_id
- content
- created_at

reactions:

- id
- user_id
- entity_type
- entity_id
- reaction_type
- created_at

bookmarks:

- user_id
- post_id
- created_at

### Communication schema

conversations:

- id
- conversation_type
- squad_id
- created_at

conversation_members:

- conversation_id
- user_id
- joined_at
- last_read_at

messages:

- id
- conversation_id
- sender_id
- reply_to_id
- content
- message_type
- created_at
- deleted_at

### Challenges and tournaments

challenges:

- id
- creator_id
- squad_id
- name
- description
- category
- challenge_type
- rules_json
- reward_configuration
- starts_at
- ends_at
- status

challenge_members:

- challenge_id
- user_id
- team_id
- joined_at
- status

challenge_progress:

- id
- challenge_id
- user_id
- participation_points
- validation_status
- updated_at

challenge_teams:

- id
- challenge_id
- name

tournaments:

- id
- creator_id
- name
- tournament_format
- rules_json
- starts_at
- ends_at
- status

tournament_participants:

- id
- tournament_id
- participant_type
- participant_id

tournament_matches:

- id
- tournament_id
- round_number
- participant_a_id
- participant_b_id
- winner_id
- score_a
- score_b
- status
- next_match_id

### Game progression

xp_transactions:

- id
- recipient_type
- recipient_id
- source_type
- source_id
- amount
- idempotency_key
- created_at

player_levels:

- user_id
- total_xp
- current_level
- current_rank
- updated_at

squad_levels:

- squad_id
- total_xp
- current_level
- updated_at

achievements:

- id
- name
- description
- category
- rarity
- icon_path
- criteria_json
- reward_xp
- is_secret

user_achievements:

- user_id
- achievement_id
- unlocked_at

squad_achievements:

- squad_id
- achievement_id
- unlocked_at

seasons:

- id
- name
- description
- starts_at
- ends_at
- status

season_tiers:

- id
- season_id
- tier_number
- required_xp
- reward_id

season_progress:

- user_id
- season_id
- season_xp
- current_tier

cosmetic_items:

- id
- name
- item_type
- rarity
- asset_path
- season_id

user_inventory:

- user_id
- cosmetic_id
- acquired_at
- equipped

### Security and operational schema

devices:

- id
- user_id
- provider
- device_model
- capability_summary
- connection_status
- last_sync_at

health_connections:

- id
- user_id
- provider
- authorized_scopes
- connection_status
- last_sync_at
- revoked_at

sharing_permissions:

- id
- user_id
- audience_type
- audience_id
- permission_type
- enabled
- updated_at

notifications:

- id
- user_id
- notification_type
- sanitized_payload
- read_at
- created_at

push_tokens:

- id
- user_id
- token
- platform
- updated_at

reports:

- id
- reporter_id
- target_type
- target_id
- reason
- status
- created_at

sync_logs:

- id
- user_id
- provider
- status
- sanitized_error_code
- created_at

audit_events:

- id
- actor_id
- event_type
- sanitized_metadata
- created_at

These are initial logical schemas. Normalize relationships, add missing constraints, define enumerations and create necessary indexes.

Prevent duplicate friendships, duplicate rewards, duplicate squad memberships and unauthorized role escalation.

## 28. Local Room database

Maintain private health information locally wherever possible.

Implement entities for:

- Health records.
- Health metric registry.
- Device capabilities.
- Sleep sessions.
- Sleep stages.
- Workout sessions.
- Personal daily summaries.
- Personal baselines.
- Correlation results.
- Journal entries.
- Mood check-ins.
- Sync cursors.
- Pending operations.
- Cached social feed.
- Cached conversations.
- Cached achievements.
- Cached season progress.

Health records must include:

- Local identifier.
- Provider record identifier.
- Provider.
- Metric type.
- Value or supported structured payload.
- Unit.
- Start timestamp.
- End timestamp.
- Device source.
- Quality status.
- Last updated timestamp.

Protect sensitive records using appropriate encryption backed by Android Keystore.

Do not enable insecure backups of sensitive health records or OAuth credentials.

## 29. Backend functions

Implement server-authoritative operations for:

- Friend request acceptance.
- Squad creation.
- Invite validation.
- Squad membership management.
- Challenge creation.
- Challenge rule validation.
- Event participation validation.
- XP transactions.
- Achievement unlocking.
- Squad progression.
- Tournament bracket generation.
- Match completion.
- Season rollover.
- Cosmetic reward granting.
- Notification delivery.
- Account deletion.
- Data export requests.
- Rate limiting.
- Moderation actions.

Use transactional database functions where atomicity is required.

Every reward operation must be idempotent.

Do not trust client-submitted XP totals.

The backend must not claim to cryptographically verify wearable records when the integration does not provide such verification. Clearly document fair-play limitations.

## 30. Security and privacy

Implement:

- HTTPS/TLS.
- Row-level security on every applicable table.
- Least-privilege access.
- Encrypted credential storage.
- OAuth PKCE where applicable.
- Secure token refresh.
- Server-only privileged secrets.
- Input validation.
- Output sanitization.
- Rate limiting.
- Secure storage policies.
- Private health data by default.
- Granular sharing permissions.
- Permission revocation.
- Account deletion.
- Data export.
- Session expiration handling.
- Block and report controls.
- Age-appropriate privacy protections.
- Sanitized crash reporting.
- No automatic GPS location sharing.

Keep sensitive health metrics separate from public profiles and social game records.

Do not store complete raw health histories in the social cloud database unless strictly necessary, compliant and explicitly authorized.

Create a clear privacy policy draft and data-flow documentation.

Health provider requirements and applicable legal requirements must be verified before real-user deployment.

## 31. Realtime and offline-first architecture

Use Supabase Realtime selectively for:

- Squad chats.
- Direct messages.
- Friend requests.
- Relevant social feed updates.
- Challenge progress.
- Achievement announcements.
- Tournament results.
- Season updates.

Do not subscribe every user to every database table.

Use scoped subscriptions and close unused channels.

Offline operations:

- Queue eligible changes.
- Retry safely.
- Use idempotency keys.
- Resolve conflicts predictably.
- Display synchronization state.
- Preserve local cached records.
- Avoid duplicating rewards or messages.

Use cursor-based pagination where appropriate.

## 32. Free-tier resource management

Maintain a zero-cost initial deployment target.

Verify current Supabase, Firebase and Google API free-tier limits before deployment.

Optimize:

- Database storage.
- Realtime messages.
- Storage bandwidth.
- Edge Function invocations.
- API requests.
- Image sizes.
- Chat pagination.
- Cache invalidation.
- Historical import.
- Background jobs.

Implement usage monitoring.

Gracefully degrade non-essential cloud features when limits are reached.

Never purchase a paid plan or deploy billable infrastructure without explicit approval.

## 33. Demo environment

Create a complete offline-first demo that showcases the intended finished experience.

Include synthetic profiles representing:

- A Fitbit Air user.
- A Pixel Watch user.
- A Fitbit Edge user.

Provide fictional:

- Personal health history.
- Sleep sessions.
- Recovery records.
- Workouts.
- Friends.
- Squads.
- Social posts.
- Messages.
- Challenges.
- Tournaments.
- Achievements.
- XP progression.
- Season pass progress.
- Cosmetic inventory.
- Wrapped history.

Clearly mark demo mode.

Provide resettable deterministic seed data.

Never mix demo data with production users.

The demo should remain usable even when Google Health credentials or a Supabase project have not been configured.

## 34. Required screens

Create complete navigation and functional implementations for:

Onboarding:

- Splash.
- Welcome.
- Authentication.
- Profile setup.
- Permissions.
- Device linking.
- Historical import.
- Squad onboarding.

Home:

- Social-first overview.
- Personal overview.
- Notifications.
- Dashboard customization.

Analytics:

- Activity.
- Sleep.
- Recovery.
- Metric detail.
- Metric explorer.
- Graph builder.
- Correlation explorer.
- Journal.
- Personal reports.

Community:

- Friends.
- Friend requests.
- Search.
- Friend profiles.
- Activity feed.
- Post detail.
- Squad list.
- Squad dashboard.
- Squad members.
- Squad administration.
- Squad chat.
- Direct messages.

Competition:

- Challenge hub.
- Challenge builder.
- Challenge details.
- Collaborative progress.
- Challenge history.
- Tournament hub.
- Brackets.
- Tournament results.
- Leaderboards.

Progression:

- XP history.
- Rank progression.
- Achievement vault.
- Achievement detail.
- Season pass.
- Cosmetic inventory.
- Wrapped.

Settings:

- Profile settings.
- Themes.
- Accent customization.
- Navigation customization.
- Health connections.
- Permissions.
- Privacy.
- Notifications.
- Accessibility.
- Data export.
- Account deletion.
- Sync diagnostics.
- Demo configuration.

Every screen must have functional navigation and meaningful interactions.

## 35. Error and empty states

Implement:

- Loading.
- Empty.
- Offline.
- Success.
- Partial data.
- Permission denied.
- Device unsupported.
- Connection expired.
- API unavailable.
- Rate limited.
- Sync interrupted.
- Server error.

Use clear explanations and appropriate recovery actions.

Never fabricate missing health measurements.

## 36. Performance targets

Treat these as measurable engineering targets rather than guaranteed results:

- Cold startup: 2.5 seconds or less.
- Warm startup: 1 second or less.
- Smooth 60 Hz rendering, with higher refresh rates where supported.
- Target APK size: 50 MB or less.
- Typical memory usage: 200 MB or less where practical.
- Crash-free session target: 99.9%.
- Typical realtime update latency: 3 seconds or less under suitable network conditions.
- Target background battery overhead: approximately 2% per day or less under defined test conditions.

Use representative devices and document benchmarking methodology.

Optimize:

- Lazy layouts.
- Image caching.
- Incremental synchronization.
- Database indexes.
- Graph downsampling.
- Compose recomposition.
- Memory leaks.
- Background execution.
- Network utilization.

## 37. Comprehensive testing

Implement automated tests using:

- JUnit.
- MockK.
- Turbine.
- Compose UI testing.
- Android instrumentation tests.
- Macrobenchmark.
- Android Profiler.
- LeakCanary in development.
- Supabase CLI.
- pgTAP.
- GitHub Actions.

### Unit tests

Cover:

- XP calculations.
- Level formulas.
- Rank transitions.
- Achievement criteria.
- Seasonal progression.
- Date and timezone handling.
- Health aggregation.
- Deduplication.
- Correlation calculations.
- Missing-data handling.
- Challenge rule validation.
- Tournament generation.

### Integration tests

Cover:

- Health Connect.
- Google Health using authorized test access where available.
- OAuth.
- Supabase Auth.
- Database migrations.
- RLS policies.
- Realtime subscriptions.
- Push notifications.
- Offline synchronization.
- Account deletion.
- Data exports.

### Multiplayer tests

Cover:

- Multiple simultaneous users.
- Friend request races.
- Squad member limits.
- Duplicate invitations.
- Concurrent XP awards.
- Concurrent challenge updates.
- Tournament result conflicts.
- Duplicate achievement awards.
- Chat ordering.
- Permission changes.

### Security tests

Verify:

- Unauthorized health access is denied.
- Unauthorized squad access is denied.
- Unauthorized messages are denied.
- Blocked users cannot initiate prohibited interactions.
- Users cannot grant themselves admin privileges.
- Users cannot directly modify XP balances.
- Expired invitations fail.
- Sensitive data is absent from logs.
- Privileged secrets are absent from APKs.
- Revoked permissions stop further reads.
- Unsafe custom challenges are rejected.

### Wearable tests

Use actual authorized devices where available.

Test:

- Fitbit Air.
- Fitbit Edge.
- Pixel Watch.
- Other compatible devices.
- Missing metrics.
- Device switching.
- Delayed records.
- Overlapping records.
- Permission revocation.

Do not mark real-device tests as passed using simulated data.

### UI tests

Verify:

- Every navigation destination.
- Every actionable control.
- All six themes.
- Font scaling.
- Screen reader semantics.
- Reduced motion.
- Different screen sizes.
- Tablet layouts.
- Keyboard handling.
- Orientation changes.
- Error states.
- Offline states.
- Chart interaction.
- Animation stability.

## 38. Release acceptance criteria

Do not mark a feature as complete merely because its UI exists.

A feature is complete only when:

- Implementation exists.
- Navigation works.
- Business logic works.
- Data persists correctly.
- Loading and error states exist.
- Appropriate tests pass.
- Security restrictions are enforced.
- Accessibility is considered.
- Visual quality meets the design system.
- Known limitations are documented.

Before release:

- Build the complete application.
- Run lint.
- Run relevant automated tests.
- Verify migrations.
- Verify database security.
- Inspect rendered UI.
- Test offline functionality.
- Test multiple users.
- Test supported Android versions.
- Verify demo and production separation.
- Verify sensitive-data handling.
- Check APK installation.

If production credentials or real devices are unavailable, clearly distinguish verified functionality from blocked integration tests.

## 39. Development milestones

M0 — Foundation

- Inspect development environment.
- Initialize repository.
- Configure Gradle.
- Establish module architecture.
- Create documentation.
- Configure version control.
- Produce first working debug APK.

M1 — Premium design system

- Branding.
- Typography.
- Themes.
- Custom icons.
- Navigation.
- Animation primitives.
- Chart primitives.
- Main screen visual prototypes.
- Screenshot inspection and refinement.

M2 — Functional offline demo

- Local database.
- Seeded demo accounts.
- Social-first dashboard.
- Complete primary navigation.
- Personal health dashboards.
- Interactive prototype features.
- Demonstrable game progression.

M3 — Health integration

- Health Connect.
- Google Health API adapter.
- Permissions.
- Device capability detection.
- Historical import.
- Background synchronization.
- Diagnostics.
- Integration tests.

M4 — Backend foundation

- Supabase migrations.
- Authentication.
- Database security.
- Storage.
- Realtime.
- Server functions.
- Cloud configuration documentation.

M5 — Social system

- Friends.
- Squads.
- Activity feed.
- Chat.
- Notifications.
- Moderation.
- Privacy enforcement.

M6 — Multiplayer game engine

- XP.
- Levels.
- Achievements.
- Challenges.
- Team events.
- Tournaments.
- Leaderboards.
- Seasons.
- Cosmetics.

M7 — Advanced analytics

- Correlations.
- Historical trends.
- Sleep hypnograms.
- Recovery baselines.
- Journal.
- Personal reports.
- Rule-based intelligence.

M8 — Premium visual finishing

- Refine all major screens.
- Improve visual hierarchy.
- Polish motion.
- Implement widgets.
- Complete Wrapped.
- Improve collectible artwork.
- Remove generic layouts.
- Test all themes.
- Inspect screenshots again.

M9 — Testing and delivery

- Regression testing.
- Security testing.
- Performance benchmarking.
- Compatibility testing.
- Fix verified defects.
- Complete documentation.
- Build debug APK.
- Build signed release APK when signing credentials are available.
- Produce final completion report.

Do not attempt to complete every milestone in a single uncontrolled coding pass.

## 40. Token-efficient Codex workflow

The project owner uses ChatGPT Plus and has limited coding-session usage.

Minimize unnecessary token consumption.

Create and maintain:

AGENTS.md:

- Permanent project rules.
- Architecture summary.
- Coding conventions.
- Security requirements.
- Design requirements.
- Build commands.
- Testing requirements.

PROJECT_STATUS.md:

- Current milestone.
- Completed features.
- In-progress features.
- Remaining work.
- Current blockers.
- Last successful build.
- Last successful tests.
- Exact next implementation task.

FEATURE_MATRIX.md:

- Every required feature.
- Implementation status.
- Testing status.
- Known limitations.

DECISIONS.md:

- Architecture decisions.
- Important trade-offs.
- Dependency changes.
- Deviations from specification.

DESIGN_SYSTEM.md:

- Colors.
- Typography.
- Components.
- Motion.
- Spacing.
- Screen patterns.

At the beginning of a new session:

1. Read AGENTS.md.
2. Read PROJECT_STATUS.md.
3. Inspect Git status and recent relevant commits.
4. Inspect only files relevant to the next task.
5. Continue from the existing milestone.

Do not repeatedly scan the entire repository.

Do not rewrite functioning modules without justification.

Do not recreate the project after a session interruption.

Use targeted file searches.

Prefer small, focused patches.

Avoid printing full source files unnecessarily.

Keep explanations concise while coding.

Run targeted tests during implementation and broader tests at milestone checkpoints.

Use build logs selectively to diagnose actual errors.

Maintain persistent documentation instead of repeatedly reproducing the full specification.

## 41. Git checkpoints

After every completed milestone:

- Run the build.
- Run relevant tests.
- Resolve blocking compilation errors.
- Inspect Git diff.
- Update PROJECT_STATUS.md.
- Update FEATURE_MATRIX.md.
- Document decisions.
- Commit working changes with a descriptive message.

Do not commit:

- API secrets.
- OAuth credentials.
- Private signing keys.
- Real health data.
- Personal user exports.
- Sensitive logs.

Do not push private code or create public repositories without approval.

## 42. Build and deployment

Provide:

- Gradle wrapper.
- Dependency configuration.
- Debug build configuration.
- Release build configuration.
- Environment variable templates.
- Local development configuration.
- Supabase configuration templates.
- Firebase setup instructions.
- Google Health OAuth setup instructions.
- CI workflows.
- Database migration commands.
- Demo seed scripts.

Support commands equivalent to:

    gradlew.bat assembleDebug

    gradlew.bat test

    gradlew.bat lint

    gradlew.bat assembleRelease

Provide clear Windows installation instructions.

Do not invent credentials or signing keys belonging to the user.

Request user interaction only when necessary for external account setup, permissions or irreversible actions.

Generate and deliver actual APK files when builds succeed.

## 43. Final deliverables

Deliver:

1. Complete Android application source code.
2. Complete backend source code.
3. Debug APK.
4. Signed release APK, subject to signing configuration.
5. Database migrations.
6. Row-level security policies.
7. Backend functions.
8. Automated tests.
9. Demo environment.
10. Synthetic seed data.
11. Installation instructions.
12. Google Health setup guide.
13. Health Connect setup guide.
14. Supabase deployment guide.
15. Firebase setup guide.
16. Architecture documentation.
17. Design system documentation.
18. Privacy documentation.
19. Feature completion report.
20. Known issues report.
21. Performance report.
22. Testing report.
23. Git history.
24. Continuation instructions.

## 44. Final instructions to Codex

Begin by inspecting the current project directory and development environment.

If an existing STRIDE project is present, preserve its working implementation and continue appropriately.

If no project exists, initialize M0.

Verify installed Android SDKs, Java, Gradle and available emulator tooling.

Create the permanent project documentation immediately.

Do not spend the first session merely describing what you could build. Implement working functionality.

Prioritize a visually impressive and functional vertical slice early in development.

Use demo mode to validate the complete experience while external services are being configured.

Treat premium UI design as a core engineering requirement.

Do not falsely claim that unsupported integrations, untested features or incomplete screens are working.

When blocked by missing credentials or provider approval, document the blocker and continue independent development tasks.

Maintain all privacy, security and age-appropriate wellness protections throughout implementation.

At every checkpoint, provide a concise summary containing:

- Completed work.
- Build status.
- Test results.
- Current APK location, if generated.
- Remaining blockers.
- Next milestone.

Start STRIDE development now.