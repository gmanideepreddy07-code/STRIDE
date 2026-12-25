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
        ReleaseNote(54,"0.50.0","Friends and Today in one place",listOf(
            "Home now has Friends and Today. Daily reminders still open Today directly. The four main tabs are Home, Compare, Relay and Health.",
            "Scroll down on Friends to see comparisons for everyone or one friend over your chosen period. Home respects hidden stats and uses the same heart readings for load and zones. Compare still has details and sharing controls.",
            "Profile has separate switches for new app versions and missing health connections. Tap an alert to check for updates or connect your data. Each reminder appears once until you reconnect."
        ),"Android may delay background checks. Update alerts are available on builds with the GitHub updater. The account deletion and relay changes in 0.49.0 require the server update."),
        ReleaseNote(53,"0.49.0","Health privacy and fairer relays",listOf(
            "Health Connect now asks for 11 read permissions. Google Health skips glucose, weight, body fat and temperature readings. Health explains the permissions and keeps the sample charts.",
            "Challenges and relays limit repeat claims and check dates. Late watch syncs still count within the allowed window.",
            "Relay runs count from the day you join. Earlier days use rest days. Invitations show how many remain and close when it is too late to finish. The guide, relay screen and postcards explain your dates.",
            "Profile → Account now lets you permanently delete your account. Read the confirmation before deleting. Hosted activities end and friends keep earned XP. STRIDE clears its data on this device and closes.",
            "Automated checks now cover Android builds, unit tests, screen interactions and database changes."
        ),"Results are device-reported. Account deletion and updated relay rules require the server update. Health records in source apps and local copies on other devices are managed separately."),
        ReleaseNote(52,"0.48.0","Your own relay",listOf(
            "The Relay has its own tab, and it no longer shows on Home. Choose 7 to 30 days, your rest days, the distance for each run day and which friends are in it.",
            "Runs count from real kilometres in Health Connect or Google Health. Choose walks and runs, or only running workouts.",
            "You and your friends count at the same time. There are no turns and no button to press each day.",
            "Settings lock when a relay starts. After that you can cancel it or start a new one.",
            "Do all your runs in time for a postcard and 50 XP.",
            "A new S icon appears on your launcher, Home and welcome screen, with a matching notification symbol and support for Android themed icons.",
            "STRIDE now looks for updates every hour instead of every six."
        ),"The new relay needs the matching server update, and friends need 0.48.0 to join. The weekly relay from 0.47.0 ends here. Runs are added when you open the Relay tab. Distance comes from each person’s device and isn’t independently checked, and with walks and runs, distance typed into another app can count."),
        ReleaseNote(51,"0.47.0","The Relay",listOf(
            "Carry one baton from Hyderabad to Goa with your friends each week. Your own usual steps or sleep moves it one leg, so everyone counts the same.",
            "Reach Goa by Sunday and everyone who ran a leg gets a postcard and 50 XP. Days off never move the baton back.",
            "A short tutorial opens the first time you see The Relay. Tap the small question mark on its card to open it again.",
            "Friends see that you ran your leg, never your readings. Challenge notifications can tell you when a friend passes you the baton."
        ),"The Relay needs the matching server update and at least one friend. Your relay is you and your own friends, so theirs can include other people. Legs come from each person’s device and aren’t independently checked."),
        ReleaseNote(50,"0.46.0","Challenge everyone",listOf(
            "A new Today tab holds your own day: steps, sleep, today’s challenges, weekly goal, last week and the daily face-off. Home is now just you and your friends.",
            "Pick steps, kilometres or sleep, choose a ready-made target and send it to every friend with one tap. A different stat is suggested each day.",
            "Finish a challenge and claim 50 XP. The new XP leaderboard adds up every challenge you and your friends finished.",
            "Challenges and friend requests waiting for you appear at the top of Home, with a count on the Challenges tab.",
            "Turn on Challenge notifications to hear about new challenges and friend requests while STRIDE is closed.",
            "Compare opens on Everyone with every stat, then yesterday, 7 days or 30 days. Choose a friend to see only their stats beside yours.",
            "Fixed: Home and Compare often left friends out. Someone whose latest result ends on another day now appears, with that date.",
            "No Google Health? More stats now come from Health Connect, and automatic sharing includes them.",
            "1-on-1 weeks show what needs your answer first. Groups, group chats and group challenges are gone."
        ),"Challenges need the matching server update. Notifications are off until each person turns them on and can take half an hour or longer. Results come from each person’s device and aren’t independently checked."),
        ReleaseNote(49,"0.45.1","Clearer readings",listOf(
            "Hours, minutes and points now sit in smaller type beside the numbers. Decimal points and thousands separators match the dotted digits.",
            "Bolder dots make the STRIDE lettering easier to read. Friends and short profile headings use the same style.",
            "Long titles get more room. Update notes use a shorter heading, a separate version label and more compact paragraphs."
        ),"Larger text settings still use standard lettering. No changes to your health records or sharing choices."),
        ReleaseNote(48,"0.45.0","A new dot-matrix typeface",listOf(
            "The STRIDE wordmark and Home, Compare and Health headings use a new original dot-matrix typeface.",
            "Large numbers on your cards, comparison and health charts use matching digits. Units, labels and friend results keep their familiar type.",
            "Larger text settings automatically switch back to standard lettering. Your underlying readings and screen reader text stay the same."
        ),"Typography only. Your permissions, sharing settings, goals and data are unchanged."),
        ReleaseNote(47,"0.44.0","Your circle at a glance",listOf(
            "Cardio load leads Home with a dotted daily chart. Sleep and steps each have their own trend card. Date ranges and friend comparisons stay in place.",
            "Friends have separate panels, colour accents and a Compare action. In Compare, look for the favourite star, larger values and rounded filters.",
            "Open Compare to see your reading above the group with reference ticks. XP keeps its ranking. Health groups the range controls and separates the summary.",
            "Simpler backgrounds replace the track and runner. Welcome, profile, sharing checks and update notes use new banners. Profile groups privacy and app settings.",
            "Health charts have stronger lines, lighter points and a selection halo. Missing days still break the line.",
            "On tablets, personal progress now sits beside your circle. At large text sizes, friend names wrap and comparison tabs stack.",
            "New light and dark surfaces, aligned numbers, updated account icons and clearer introductory text. Navigation and dates use a moving selection with a reduced-motion fallback."
        ),"No changes to permissions, sharing, scoring or stored health data. Cardio load remains an estimate."),
        ReleaseNote(46,"0.43.0","Your favourite, one tap away",listOf(
            "Tap a friend on Home to make them your favourite. A star marks them at the top, even when you have more than four friends. Compare uses the same favourite.",
            "Open All stats inside a friend’s row to compare with just them. Compare all stats below the list still opens everyone.",
            "Home remembers yesterday, 7 days or 30 days on this device. Both shortcuts keep your chosen range.",
            "The Friends heading shows when results were checked. Refresh reads shared results without sending yours. Incomplete checks show a retry message."
        ),"The check time describes when STRIDE read the group, not when each friend recorded or shared a result. Existing sharing settings still apply in Compare."),
        ReleaseNote(45,"0.42.0","Your circle on Home",listOf(
            "STRIDE opens on Home. Compare cardio load, sleep and steps with friends above your personal dashboard. Daily face-off folds away.",
            "Switch between yesterday and daily averages over 7 or 30 days. Open Compare for all stats in the same period.",
            "Tap a reading to focus on it or a friend to see differences. Mini charts show your history. White marks on the bars show your readings.",
            "Edit hides or restores Home readings on this device without changing sharing. Large text stacks the readings and reduced motion skips animation."
        ),"Cardio load needs heart rate samples. Missing readings stay blank or labelled. Differences need complete matching dates."),
        ReleaseNote(44,"0.41.0","Cardio load with friends",listOf(
            "Compare opens on cardio load. See named bars for everyone or pick one friend. Switch between yesterday, 7 days and 30 days. Only XP is ranked.",
            "Today shows your estimated daily load over the last seven full days. Tap Compare to see everyone over the same dates.",
            "Open Details to share cardio load with selected friends. Existing sharing choices stay in place. Steps, sleep and XP remain shortcuts.",
            "Coming from 0.39? Explore the new track background, goal ring, sharing check and version status. Open your profile from Compare for settings and updates."
        ),"Load is estimated from Health Connect heart-rate samples, not a watch score. Missing readings stay blank and gaps over a minute are skipped. Friends need to share matching dates."),
        ReleaseNote(43,"0.40.0","Everything on Today",listOf(
            "Friends, Health, You and detail screens now share a track backdrop, glass panels and mint controls. Charts use teal and lavender for comparisons. Light and dark modes follow your theme.",
            "STRIDE opens on Compare. Switch between steps, sleep, XP and more stats to see named bars for the whole group or a single friend. Only XP is ranked. Challenges and groups have their own tabs.",
            "Open your profile from Compare to see the installed and public versions. The updater explains when your phone is ahead of GitHub. The original teal running track stays in place.",
            "Today has a new step ring, sleep and heart or saved-day cards, and an XP comparison. Edit goal changes the ring only. Tap a reading to see its chart. Phones have a new navigation bar.",
            "Today shows every stat STRIDE can read, grouped as in Health, for yesterday, 7 or 30 days.",
            "Each stat shows a friend’s result beside yours when they shared the same days. Choose one friend or everyone’s average.",
            "Sharing is automatic. Agree once, and each time you open STRIDE your friends get your stats for yesterday, 7 and 30 days. Nobody has to open each stat any more.",
            "Today shows when your stats were last sent. Turn sharing off there and every kind of automatic sharing stops.",
            "Sharing check, under You, shows whether you’re signed in, what each friend has from you and what you have from them, and why a send failed. It shows no health numbers.",
            "Review sharing reopens the choice even after Back. Off and Optional describe your settings. Waiting means results are missing or older. A failed refresh no longer counts as a successful check.",
            "Tap or hold your friend ID to copy it, or a friend’s name in Your friends to copy theirs. You can paste an ID, link or whole invite when adding a friend.",
            "On tablets the menu is a slim bar at the bottom, or a narrow one at the side in landscape. Today uses the full width, with two columns in landscape.",
            "Face-off moved below your stats. Screen readers no longer read a stray pause after a result."
        ),"Each friend needs this version and has to agree once too. Sharing runs while STRIDE is open, not in the background. Weight, body, calorie and temperature stats stay private. Heart-rate zones and cardio load show here only when a friend shares them; yours are in Compare."),
        ReleaseNote(42,"0.39.0","Straight from your watch",listOf(
            "Fitbit and Pixel Watch: sleep and steps from Google Health now appear in Today, Health, Compare and saved days. Before, they stayed on the import screen.",
            "Connect Google Health at the top of Health, or in Data and permissions. If you connected it before, tap Connect once more.",
            "Google Health is used first. Health Connect fills missing days, and the two are never added together. STRIDE refreshes while it is open and shows the last update time.",
            "Each night now counts in full on the day you wake up. Before, sleep was split at midnight, so one night could look too short. Sleep stages follow the same rule, and past days may change.",
            "Health lists more from Google Health: VO₂ max, blood oxygen, resting pulse, heart rate variability, breathing, exercise, distance, calories, sleep stages, skin temperature, weight, body fat and more. Tap one for its chart.",
            "Stats you pin or open in Compare use Google Health when it has those days. If you turned on sharing for them, friends get that result. The new Health-only stats, such as weight and calories, are never shared.",
            "Google Health has Refresh and Disconnect. The old seven-day preview is gone. Your sharing choices have not changed.",
            "In Data and permissions, the access button now opens Health Connect when everything you selected is already allowed. Before, it did nothing.",
            "Access now ticks what is already allowed and lines up its categories. The chosen option in every row of chips is solid and easy to spot.",
            "What’s new has its Back button at the top. Back closes an open sample before leaving Demos and drafts. Corrected a few labels, including 1 floor and 1 step.",
            "Daily face-off on Today: tap Play to take on every friend over yesterday’s steps and sleep. Each of you is scored against your own 30-day average, and Today keeps your wins and losses for the month and all time.",
            "Playing sends yesterday’s steps and sleep and your 30-day averages to your friends. STRIDE asks before the first round, and nothing is sent until you tap.",
            "Call tomorrow’s steps: guess below, about usual or above. Today shows how the last call went and how many you got right.",
            "Weeks in a row at your goal, your best run, and badges from your first saved day to 1,000. Rest days count when sleep is recorded.",
            "An optional daily reminder in Profile. It is off until you turn it on, shows no health numbers and skips days you already opened STRIDE.",
            "Pull down on Today, Friends or Health to refresh your records and your friends’ results."
        ),"New readings appear after your watch syncs with Google and you open STRIDE. Face-offs need this version on both phones, a full day and 7 recorded days. The reminder can arrive up to an hour late. Friend challenges, heart-rate zones and cardio load still use Health Connect. Food, water, ECG, rhythm alerts and cycle records are not read from Google. Google may show an unverified app warning."),
        ReleaseNote(41,"0.38.0","At a glance",listOf(
            "Three tabs replace five: Today, Friends and Health. STRIDE opens on Today. Your profile and Find anything are at the top of it.",
            "Today opens with a running track. Everyone who shares saved days has a lane, with one mark per day saved in the last seven.",
            "Save today in one tap. It reads the last seven days of allowed steps and sleep and saves the days that count on this phone.",
            "Sleep and steps now show next to your usual range, the middle half of your recorded days over the last four weeks. It needs at least seven recorded days.",
            "Every stat in Compare uses the same line. Orange is you, blue is who you compare with, grey dots are your other friends. Sleep stages are drawn as one night.",
            "Health opens on your history. Drag across the chart to read any day, or open the list. Import, saved copy, access and deletion moved to Data and permissions.",
            "Today, Health and Compare now read allowed steps and sleep while they are open. Nothing is sent by reading, and results clear when you leave the app.",
            "Friends holds Compare, Challenges and Groups. Friend requests show as a number on the add friend button.",
            "Light, Dark or Same as phone replace the seven themes. Light themes become Light and the others become Dark. The setting to reorder tabs is gone.",
            "Removed the stock photos, glows and gradients. New Welcome page, clearer type, and flatter lists and buttons throughout. The yesterday line under pinned stats moved into each stat’s chart."
        ),"Friends’ results are still device reported. Google Health verification remains pending. TalkBack and live two-phone testing are still to be done for this design."),
        ReleaseNote(40,"0.37.0","Yesterday at a glance",listOf(
            "Pin steps and sleep together on an empty pin list, or pin one result from its chart. Changing pins pauses pinned sharing.",
            "On 7 and 30 day boards, pinned health cards compare your yesterday with up to seven earlier days in that period. At least three earlier readings are needed.",
            "Tap a completed day in a private chart to see the same comparison. Missing or partial days are never treated as zero.",
            "Everyone shows your difference from friends with complete matching periods across pages. Choose a friend for a direct comparison.",
            "Clearer sign-in copy explains what your account restores. No new permissions, automatic sharing or XP changes."
        ),"The daily recap uses existing readings on this phone. Friends share summaries only. Google Health cloud verification remains pending."),
        ReleaseNote(39,"0.36.0","Friends first",listOf(
            "Home opens with a shorter photo, today’s date and shortcuts to Compare and Health. Weekly goals stay visible. Expand Saved days and XP for levels and the seven-day log.",
            "Choose Everyone or a friend directly on the board. The group stays visible. Save or clear a favourite here.",
            "Open XP and standings for rings and milestones. Steps, sleep, exercise and estimated load have quick shortcuts when absent. Other choices are grouped by topic.",
            "Pinned XP stays visible. Clarified how days count, single-day labels and the cardio load estimate. Removed repeated hints. No changes to scoring or sharing."
        ),"XP is device reported. Google Health verification remains pending."),
        ReleaseNote(38,"0.35.0","Make every week count",listOf(
            "Set a recurring goal on Home. It starts at three saved days, resets on Mondays and keeps six weeks of recaps. Tap a week to revisit it. No bonus XP or penalties.",
            "Steps use daily columns. Sleep uses a duration curve with gaps for missing days. Tap a date to see its value or move through earlier weeks. Totals moved to Daily details.",
            "Compare now plots your daily readings for multi-day stats without sharing additional data. Step bars have segments and sleep bars have end markers.",
            "Tap a name and choose Always compare to remember a favourite. See the gap on complete matching periods. Other friends stay visible.",
            "Home updates as saved XP changes. Your goal and favourite stay on this device."
        ),"The weekly goal uses saved dates on this phone. Friend values are shared summaries. Google Health verification remains pending."),
        ReleaseNote(37,"0.34.0","Catch up with your group",listOf(
            "Compare shows updated friend results since your last check for that period. Changes appear from your second check. STRIDE compares results on this phone without saving a copy of your friends’ readings.",
            "The weekly XP card marks every seven saved days combined across people with scores. No extra XP is awarded. The milestone reflects this board only.",
            "Named bars show exact results and partial coverage. Matching names use friend IDs across all pages. Empty stats become shortcuts. Refresh, Choose stats and Sharing now share a single toolbar.",
            "Home shows all seven days without sideways scrolling. Activity, challenge and collection choices wrap to fit. Sign-in previews render without a live device.",
            "The update checker now skips unavailable package information so the rest of STRIDE can still open.",
            "The example group includes a weekly recap. Larger text stacks names and values. Already enabled automatic sharing also applies when opening an updated stat."
        ),"Milestones use rolling, device-reported XP. No background updates, friend history or Google Health verification yet."),
        ReleaseNote(36,"0.33.0","Your group at a glance",listOf(
            "Compare shows the date range, last friend check, XP gaps, ties and your previous seven days when available. Missing saved days no longer create new zero scores.",
            "Choose up to six stats to refresh together when Compare opens. XP reads saved days. Pinned charts appear first. Refresh all checks your selection and your friends.",
            "Sharing settings include separate opt-in sharing of pinned results, a pause button and removal controls. Changing pins pauses pinned sharing.",
            "Invite a friend by link or paste an ID. Review requests first. Example charts are collapsed. Cards use readable values, day counts, missing-data labels and richer screen reader descriptions."
        ),"Device XP remains unverified. A friend check is not a device sync time. Links need STRIDE installed and a compatible messaging app. Cloud approval is pending."),
        ReleaseNote(35,"0.32.0","Updates come to you",listOf(
            "STRIDE checks GitHub for updates when opened. Review what changed and choose Update now. Profile also has a manual check.",
            "The installer checks the download, version, package and signing certificate. Android still asks you to approve installation. Existing testers use a compatible build.",
            "Health now offers separate Google Health cloud consent for seven days of steps and sleep. Review results privately and optionally save eligible XP dates. Phone Health Connect remains separate."
        ),"Google Health requires an eligible account and API access. Cloud imports do not automatically publish results to friends."),
        ReleaseNote(34,"0.31.1","Steps in one tap",listOf(
            "Tap Steps to see your chart immediately. Turn on Auto-share in Compare once to send each stat you open to all accepted friends, including future friends.",
            "Manage sharing now opens directly on the board or below a chart. Turning off automatic sharing stops future sends. Remove previous summaries separately.",
            "What’s New now shows the latest changes and limitations without opening another menu. The old theme tip is gone."
        ),"Google sign-in is in testing. Health Connect reads allowed data on this phone. No background sharing or direct Google Health cloud sync."),
        ReleaseNote(33,"0.31.0","One tap to your stats",listOf(
            "Tap Steps or any comparison card to open its chart and read available data immediately. Period controls sit below the chart. Back restores your place.",
            "Turn on Auto-share once per account on this phone. Open a stat, change its period or refresh it to send your summary to all accepted friends, including new friends.",
            "Identical shares are skipped. Manual sharing remains available when off. Removing a friend’s shares switches off automatic sharing. Updated privacy text and XP controls."
        ),"No background sharing. Health Connect permission is required for device readings. Google sign-in remains in testing."),
        ReleaseNote(32,"0.30.0","Straight to friends",listOf(
            "Continue with Google directly in Compare. Email sign-in and registration are grouped under one option.",
            "New profiles get an editable friend ID and nickname automatically. Existing profiles keep their names. Retry setup if the connection drops.",
            "Allow requests and share your ID from Compare when adding your first friend, Friends or Account. Requests start off for new profiles.",
            "Account and Health Connect now explain the separate phone permission. Profile editing is tucked under your friend ID."
        ),"Google sign-in is in testing. Health Connect stays on this device. Google Health cloud sync is unavailable."),
        ReleaseNote(31,"0.29.0","New themes",listOf(
            "Apple Glass adds a pearl background, translucent navigation, blue controls, softer corners and a coordinated chart palette.",
            "Afterglow, Volt, Lagoon, Ultraviolet and Citrus refresh the five color themes. Your saved choice stays selected.",
            "Nothing Mono retains its base colors. Rings, charts and photos use grayscale. Charts and details follow each theme.",
            "Preview chart colors in Themes and motion. Updated overview, motion artwork, demo charts and screen previews."
        ),"Google sign-in still requires provider configuration. Cardio load is estimated."),
        ReleaseNote(30,"0.28.0","Group rings",listOf(
            "Compare now shows animated XP rings, a person selector and charts grouped by activity, sleep, heart rate and breathing. No horizontal table.",
            "Choose one person to update every card. See up to four people together and page through larger groups. XP places cover the whole group.",
            "Fictional examples are visible before your first connection. Updated empty screen, sharing shortcut, overview, adaptive layouts and chart descriptions."
        ),"Only shared or locally previewed results appear. Estimated load is separate from Fitbit. Google sign-in still needs provider setup."),
        ReleaseNote(29,"0.27.0","Five tabs",listOf(
            "One comparison table groups all 22 stats. Swipe across friends, change dates once, and tap a row for details. Updated sample values and search terms.",
            "Home, Health, Friends, Compare and Profile are all one tap away. Your saved order stays in place. Compare opens first.",
            "Updated sports photos on sign-in, first comparison and challenges. New rounded tab bar, Find button, profile icons, grouped measurement menu and motion-aware expanding sections.",
            "Updated typography, spacing, segmented controls, blue Midnight and Light accents, sheets, dialogs, grouped Profile lists, photo titles and large-text layouts. All six themes and 22 comparison choices remain.",
            "Includes the Google access preview. Health → Sync on app open is optional. Email works independently of Google provider configuration."
        ),"Google login requires provider setup. Live group sharing, foreground health sync and accessibility still need device testing. Cardio load is an estimate."),
        ReleaseNote(28,"0.26.0","Google access",listOf(
            "Continue with Google uses your browser and a single sign-in exchange. Email remains available while provider setup is pending.",
            "Profile → Health has optional sync on app open for permitted steps and sleep. Qualifying dates add private XP once.",
            "Updated Health labels, last sync feedback, overview and account preview."
        ),"Google login requires Supabase provider configuration. Health Connect only reads data other apps write on this phone. No background sharing."),
        ReleaseNote(27,"0.25.0","Choose your stats",listOf(
            "The measurement menu now has 22 options including deep, light, REM and awake minutes, steps, distance and floors.",
            "Compare five fixed heart-rate bands, STRIDE estimated cardio load, mean heart rate, HRV, oxygen saturation, breathing rate and VO₂ max.",
            "Updated chart units, explanations, sharing validation, previews, calculation tests and deployment notes."
        ),"Requires data from your source app and read access. STRIDE load is an estimate. Personal Fitbit zones, native Cardio Load and Recovery are unavailable."),
        ReleaseNote(26,"0.24.0","Weekly XP",listOf(
            "Three tabs keep Compare, Friends and Profile within reach. Reorder them in Profile. Health and My week moved there. Challenges opens directly to event choices.",
            "Compare remembers your measurement and period for this account. XP scores show places, including ties. Missing results stay unranked.",
            "Optional private refresh reads the selected measurement on opening. Auto-save XP imports allowed steps and sleep when viewing XP and stores qualifying dates locally.",
            "Resetting XP or disconnecting clears automatic refresh selections. Sharing still requires confirmation.",
            "Updated labels, overview, previews, comparison guide and ranking tests."
        ),"XP is device-reported. Standings use the selected rolling period. No background uploads or permanent weekly awards. Live multi-account testing is pending."),
        ReleaseNote(25,"0.23.0","Compare friends",listOf(
            "STRIDE opens on Compare. Choose Sleep, Exercise, Pulse or XP and yesterday, 7 days or 30 days for everyone together.",
            "Animated bars show matching dates. Missing, older and unavailable results have separate labels. Examples use fictional friends.",
            "Add your result privately. Select multiple friends to share with in one confirmation. Review and remove shares per friend.",
            "Send a first request from Compare or go straight to incoming requests. Challenges moved to the top right.",
            "Updated welcome, Find, overview, Health privacy text, compact filters, previews, comparison tests and documentation."
        ),"Only summaries shared with you are visible. Sharing is per friend and can partially succeed. Live multi-account testing is pending. Pulse and exercise are not Recovery or Cardio Load."),
        ReleaseNote(24,"0.22.1","Account access",listOf(
            "Sign in and Create account now use larger tabs that stack when space is tight.",
            "Tapping the selected tab keeps your password in the field. Switching modes still clears it.",
            "Updated the overview, signed-out previews, navigation review and handoff."
        ),"Email delivery and live sign-in still need testing. See earlier updates for the navigation changes."),
        ReleaseNote(23,"0.22.0","Find your way",listOf(
            "Tapping a tab now takes you to its main screen instead of restoring an old group or challenge. Your tab order stays the same.",
            "Use Find on the main screens to search for actions. Compare replaces Compete and Settings replaces Profile.",
            "Health separates imports, saved charts and permissions. Saved totals and XP have clearer labels. Deleting totals asks first.",
            "Friends separates friends, groups and requests. Manage friendship contains remove and block. Verified XP moved to Account.",
            "Compare separates stats from 1-on-1 and group challenges. Demos and local drafts live in Settings.",
            "Updated icons, messages and accessibility labels. Find opens friend requests directly and accepts old feature names. Paste a username with or without @. Updated previews and the navigation review."
        ),"This preview still needs two-account testing. Saved XP is private. Provider Cardio Load and Recovery scores remain unavailable."),
        ReleaseNote(22,"0.21.0","Daily flow",listOf(
            "Choose Health, Friends or an unconnected tour on first launch. Release details are available there. Existing users still get the update overview.",
            "Home distinguishes unsaved XP from zero. Darkened the photo edge and date label. Wider date controls start at today. Select a date for an explanation. Open Health now describes where the button takes you.",
            "Imports prioritize steps and sleep. Other category counts are optional when those permissions are present. Cancel a read or check how much XP is new, repeated or temporary.",
            "Friends adds email format feedback and keyboard actions. Room cups open Rooms. Compare shows exact periods, guidance for missing summaries and a per-friend sharing list.",
            "Confirm before disconnecting or removing shared summaries. Larger text gets more navigation space. Improved control labels, touch targets, keyboard insets, status announcements and preview coverage.",
            "Updated product audit, tests and project handoff. No XP formula, backend or theme changes."
        ),"Private XP stays on this device. Live sign-in, real-device comparison and screen-reader acceptance still need testing."),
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
