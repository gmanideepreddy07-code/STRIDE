package app.stride.domain

data class ReleaseNote(
    val code: Int,
    val version: String,
    val title: String,
    val changes: List<String>,
    val limitations: String,
)

object ReleaseNotes {
    /** Newest first. Add an entry for every distributed build, including wording-only updates. */
    val history = listOf(
        ReleaseNote(21,"0.20.0","Compare",listOf(
            "Compete now has animated glass-style comparisons for yesterday, seven days and thirty days through yesterday.",
            "View average sleep, exercise minutes and resting heart rate on recorded days. Compare private XP totals and see who leads.",
            "Share one summary with one friend by confirmation. Refresh or remove shared summaries. Room cups and duels remain below.",
            "Updated server permissions, tests, overview, preview and handoff."
        ),"Provider Cardio Load and Recovery scores are unavailable. Only XP has a winner. Private XP totals are device-reported."),
        ReleaseNote(20,"0.19.0","Sign in",listOf(
            "Creating an account now returns you to Sign in if confirmation is needed. A valid signup session opens directly.",
            "Email and password fields use dedicated keyboards. New messages distinguish credentials, confirmation, delivery restrictions and retry limits.",
            "Kept the sports design. Updated help, tests and project handoff. The private GitHub copy includes a disabled build workflow example."
        ),"Email links still require a return to the app. Private XP stays local. Online scoring verification and two-device acceptance remain pending."),
        ReleaseNote(19,"0.18.0","Your week",listOf(
            "Home now pairs original running artwork with your saved XP, rank, level and progress. The last seven dates show saved awards with a dot and your weekly total. Today is highlighted.",
            "The import button opens Health. Its new animated illustration is decorative. No health reading is implied.",
            "Original track photography leads Friends and Compete. Welcome, Profile and this overview have new cover layouts.",
            "Midnight uses warm orange accents. Updated headings, controls, selected colors, compact spacing, screenshots and handoff notes. Other themes keep their accents."
        ),"Private XP requires saving to show on Home. It stays separate from verified online scores. No scoring or permission rules changed."),
        ReleaseNote(18,"0.17.0","A clearer view",listOf(
            "Home has one action, an animated contour ring, your level or saved private XP, and a simpler date header. The wordmark and navigation bar have a new shape. The ring adapts to short screens and expandable sections announce their state.",
            "Health shows the next available step. Permissions, storage, daily rows and other records open on demand. Import labels and feedback are shorter. Connection status has its own panel.",
            "Friends separates people, rooms and duels. Account editing, sign-in details and XP history are tucked away. Choose sign-in or registration before typing. Profile opens account editing directly. Compete links to the protected duels screen and groups drafts.",
            "Profile groups appearance and demo screens. Sample content moved out of the main tabs. Update summaries open first, with full notes and history below.",
            "Refreshed previews and the development handoff. Scoring, permission choices and existing data are unchanged."
        ),"This is a preview. Private XP stays on your phone. Online verification, background sync and full multiplayer testing remain pending."),
        ReleaseNote(17,"0.16.0","Your private XP journey",listOf(
            "A new Today screen pairs an animated mountain sunrise with saved XP, quick actions and simpler navigation. Analytics is now Health. Squads is now Friends.",
            "Demo screens are tucked away. Compete opens a challenge studio and links to Friends. Profile groups settings and shows theme swatches. Updated welcome, back labels and release pages. Sign-in fields come first and import messages sit near the controls. Refined artwork edges and the import button.",
            "Health offers a quick steps and sleep connection, with other permissions under Manage all permissions. Home and Health now link to your personal XP. Read Health Connect history to earn 50 private XP per date with positive steps or sleep. Multiple records and repeated dates count once.",
            "See your rank, level progress, monthly XP and dated awards. Rest days cost nothing. The offline demo is labelled separately.",
            "Choose Keep my private XP to save qualifying dates encrypted on this phone across imports. Reset removes the dates and turns saving off. Disconnect also deletes saved progress.",
            "Updated privacy and history wording, moved daily charts before the category overview and added tests, screenshots and handoff notes."
        ),"Private XP uses device imports and stays off online leaderboards. Unsaved totals reflect only the selected import. Saved history does not generate new rewards. Cloud verification remains pending."),
        ReleaseNote(16,"0.15.0","A cup for your circle",listOf(
            "Open online rooms from Compete. Room owners can open Activity or Sleep registration and start a seven-day tournament with two or more players.",
            "Register, withdraw, confirm a sync and refresh standings. See shared places, progress bars, finish times, every matchup and recent results.",
            "Analytics now links to private Health Connect history. Tap animated bars for steps or sleep. Recorded zeroes and missing days have separate labels.",
            "A 30-day import can compare the last two weeks of daily averages. Each week needs four recorded days. Today stays out of both averages.",
            "Updated room permissions, sync checks, tests, preview images and the development handoff."
        ),"Online cups require accounts and mutual friends. Everyone in the room can see participation totals. Only qualifying day numbers are shared for scoring. These points earn no XP. The offline screens still use sample data."),
        ReleaseNote(15,"0.14.0","Your week, side by side",listOf(
            "Added private friend and group rooms with invitations, join, leave, recent messages, reports, deletion and automatic refresh while open. Everyone must be mutual friends.",
            "Added a friends leaderboard for verified XP with optional sharing, tied ranks and updated removal warnings.",
            "Saved sign-in uses an encrypted refresh token. Added session renewal, retry and forget controls. Passwords are never saved.",
            "Accepted Activity and Sleep duels now show both friends’ progress bars, ties, leads and final standings.",
            "Sync participation asks before reading Health Connect. Only qualifying day indexes go to the server. Each day counts once, with no bonus for volume.",
            "Optional automatic sync runs every 15 minutes while the account screen is open. Added stop controls, provider availability checks and a sharing explanation in Health connections.",
            "Added a private verified XP history, scoring access checks, challenge window tests, updated sharing text and an enlarged-text preview."
        ),"Device reports are unverified and do not issue XP. Recovery is unscored. Refresh manually for replies. Background health sync and the trusted verification service are pending."),
        ReleaseNote(14,"0.13.0","Seven days together",listOf(
            "Account & friends now lets you invite an accepted friend to a seven-day Activity, Sleep or Recovery challenge.",
            "Added invitation confirmation, accept, decline, withdraw, leave and a shared history with local deadlines. Refresh to see replies.",
            "Only participants can read invitations. One invitation per friend per day, one open challenge per pair. Removing or blocking clears shared challenges.",
            "Updated friend removal warnings and refresh labels. Added database access tests and refreshed the portable handoff."
        ),"Scores, XP and automatic refresh are pending. The separate Compete builder still saves local plans. Email delivery for new accounts depends on the project mail setup."),
        ReleaseNote(13,"0.12.0","Your connected circle",listOf(
            "Added a real Account & friends screen: email signup/sign-in, profile editing, opt-in username requests, accept/decline/cancel, remove, block and unblock. Online data stays separate from the offline demo.",
            "Connected the STRIDE Supabase project and added protected profiles, friend requests, friendships and block lists. Requests are limited and retries do not create duplicates.",
            "Added optional encrypted saving and reopening of daily steps/sleep history, imported-time labels and a delete control. The saved snapshot expires after 30 days and is removed when revoked permissions are detected. Disconnect deletes it too.",
            "Completed all six local draft format choices: solo, friend duel, collaborative team, squad versus squad, seasonal event and custom. Added format explanations and participant validation.",
            "Main-tab navigation now asks before discarding unsaved challenge edits, and discarded editor screens are removed from navigation state.",
            "Updated private-data wording, profile navigation, enlarged-text previews, tests, backend setup documentation and the complete development handoff."
        ),"Online account sessions are kept in memory only; sign in again after the app process closes. Friend lists show up to 100 entries. Main feed/chat/challenge events remain local demo features; live multiplayer, verified XP, automatic health sync and full Google Health cloud access remain unfinished."),
        ReleaseNote(12,"0.11.0","Plan a friendly competition",listOf(
            "Added Compete → Create a friend challenge with solo, friend-versus-friend and team-versus-team local drafts.",
            "Set a name, description, Activity/Sleep/Recovery category, dates, participant placeholders, team assignments and one of three original banner styles.",
            "Added a proposed daily participation cap of 1–10 points. Extra exercise and physiological rankings cannot be configured as scoring rules; XP remains pending.",
            "Review before saving, reopen and edit saved drafts, or delete a draft with confirmation. Back warns before discarding unsaved edits.",
            "Added validation for dates, participant counts, duplicate names, team membership and point limits. Existing posts, chat and enrollments are preserved by the database upgrade.",
            "Added a draft section to Compete, updated its explanatory text, and kept Compete selected in the builder. Updated the development handoff."
        ),"Drafts stay on this phone. They do not invite friends, start live events, award XP or generate results. Cooperative, seasonal and other custom formats, backend scoring and tie handling remain unfinished."),
        ReleaseNote(11,"0.10.0","Every change, in one place",listOf(
            "What's New opens after an update and after onboarding on a new install.",
            "Continue or Android Back closes the overview. Your choice is saved, so the same version does not reopen it on every launch.",
            "Profile now has a What's New button with the current overview and expandable earlier updates.",
            "Release pages list feature, visual, wording and bug-fix changes, plus what remains unfinished. They work offline.",
            "Resetting the offline demo preserves the update acknowledgement. Reopening release history never changes your progress.",
            "The project now includes a maintained plain-text handoff containing the original specification, completed work, tests and remaining requirements."
        ),"This update adds release overviews. Live messaging, verified XP, cloud health access and the full challenge engine are still in development."),
        ReleaseNote(10,"0.9.0","Your collection takes shape",listOf(
            "Added Profile → Achievements & inventory, six original vector badge previews, category filters, rarity labels and provisional descriptions.",
            "Added free Orbit, Signal and Ripple profile frames. Preview separately from Equip; the equipped frame appears on Profile and survives restarting.",
            "Constellation is shown as a locked future seasonal reward without an equip action. Unknown or locked saved frames fall back to Orbit.",
            "Reset restores Orbit. Achievement browsing and starter frames do not award XP.",
            "Fixed parent-tab highlighting on collection/settings, squad chat and quest detail screens."
        ),"Achievements remain locked. Earned unlocks, seasonal ownership, showcase, history and reward animations are not implemented."),
        ReleaseNote(9,"0.8.0","Choose your next quest",listOf(
            "Replaced the simple Compete list with Activity, Sleep and Recovery filters, My quests and an empty-state link back to all quests.",
            "Added quest details with participation steps, rest-friendly rules and clear pending-verification labels.",
            "Added saved join, confirmed leave and rejoin controls. Leaving only removes the selected enrollment; no XP or health permission changes.",
            "Removed the old static quest list. No invented progress percentages, dates or results are shown."
        ),"Custom challenges, multiplayer, live teams, invitations, verified scoring and results remain pending."),
        ReleaseNote(8,"0.7.0","A space for squad conversations",listOf(
            "Added Squads → Open squad conversation with fictional seed messages, a local message composer, replies and heart reactions.",
            "Messages are saved on this phone only. Text is limited to 1,000 characters; drafts clear after saving and retries avoid duplicate messages.",
            "You can delete your own messages with confirmation. Replies show Message deleted instead of retaining the deleted text.",
            "Added 50-message history increments and a database upgrade that preserves existing posts and enrollments. Reset also clears and reseeds chat."
        ),"This is local demo chat. It does not deliver messages, simulate replies, show read receipts or award XP."),
        ReleaseNote(7,"0.6.0","More health categories, your choice",listOf(
            "Expanded Health Connect access to 41 record types supported by the bundled SDK, grouped under 38 read permissions.",
            "Added Select all supported data, grouped expandable categories and individual permission choices. Nothing is selected automatically.",
            "Added phone feature checks for optional types and a private record-count overview across allowed categories.",
            "Reads check permission throughout and are capped at 10,000 records per type. A + means more records exist; counts are not activity totals.",
            "Expanded privacy wording and permission declarations. Results remain on this screen and clear when you leave or background the app."
        ),"Detailed daily values cover steps and sleep. Medical documents, exercise route maps, newer SDK types and Google cloud access are not included."),
        ReleaseNote(6,"0.5.0","Your private daily history",listOf(
            "Added explicit 7- and 30-day Health Connect history reads, progress text, step/sleep totals, record coverage and daily details.",
            "Missing records show No records rather than zero. Date boundaries follow the local calendar, including daylight-saving changes.",
            "Permission changes, cancellation and failures discard incomplete reads. Repeated reads replace the snapshot instead of accumulating it.",
            "Real summaries stay in memory, separate from demo data, with screenshot protection while displayed."
        ),"Foreground preview only: no protected persistent health store, background sync, cloud OAuth or imported XP yet."),
        ReleaseNote(5,"0.4.0","An offline social foundation",listOf(
            "Added a local database for fictional profiles, posts, quest enrollments and illustrative daily activity/sleep history.",
            "Added local post composition, cheers, owner-only deletion, loading/error states and transactional demo reset.",
            "Added Health connections with availability, steps/sleep consent choices, Android permission flow, privacy explanation and disconnect.",
            "Appearance and navigation preferences remain saved locally. Real health data does not enter the demo database."
        ),"Posts are local only. Backend delivery and production health integration are not configured."),
        ReleaseNote(4,"0.3.0","Your space, your navigation",listOf(
            "Added navigation with independent main-tab state, nested settings and main-screen deep links.",
            "Added Arrange navigation with saved tab ordering and a side rail on wider screens.",
            "Verified the initial phone installation, main tabs, Sleep selection, Back and tab-order persistence."
        ),"Broad accessibility and device acceptance remain incomplete."),
        ReleaseNote(3,"0.2.0","A more expressive STRIDE",listOf(
            "Added the visual system, animated analytics, chart interactions, bundled fonts and original navigation artwork.",
            "Added six palettes, configurable reduced motion and system animation awareness.",
            "Added phone/tablet and enlarged-text visual previews."
        ),"Analytics on the main dashboard uses fictional demo data, not wearable measurements."),
        ReleaseNote(2,"0.1.1","Rewards must come from real data",listOf(
            "Removed fabricated starting XP and rewards earned by tapping Join.",
            "Joining a quest now saves enrollment only. Existing click-based completion choices become enrollments without rewards.",
            "Updated wording to show that eligible imports and verified scoring are required."
        ),"XP remains zero until eligible health imports and server-authoritative reward scoring are implemented."),
        ReleaseNote(1,"0.1.0","The first STRIDE preview",listOf(
            "Created the native Android foundation, offline onboarding and Home, Analytics, Squads, Compete and Profile screens.",
            "Added fictional profiles and sample wellness quests, appearance choices, local preferences and reset confirmation."
        ),"An early foundation preview, not the complete application.")
    )

    fun needsOverview(lastAcknowledged: Int, installed: Int): Boolean = installed > lastAcknowledged
    fun acknowledge(lastAcknowledged: Int, installed: Int): Int = maxOf(lastAcknowledged,installed)
}
