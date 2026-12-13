# Offline data checkpoint

core:data contains a Room 2.8.5 database named stride_offline_demo.db. Its five tables hold fictional profiles, social posts, quest enrollments, seven days of illustrative steps/sleep, and a seed marker. Java Room annotations use the annotation processor; the coroutine repository is Kotlin. Exported schema version 1 is checked in.

Initial seeding and legacy enrollment/cheer migration occur in one transaction. A seed marker prevents repeated launches from duplicating or restoring deleted posts. Primary keys deduplicate enrollments. Reset clears and deterministically reseeds the demo in one transaction. Appearance, onboarding and tab order remain in the existing preferences store.

Database work runs on Dispatchers.IO and repository mutations are serialized. UI storage errors offer retry and disable actions until loading succeeds. Local posts are trimmed and limited to 280 characters; only owner-created posts can be deleted by the DAO. Cheers toggle once per local user. There are no cloud messages or uploads.

This database must never receive real Health Connect or Google Health data. A separate protected store and retention design are required before persistent real imports. App backup remains disabled. No destructive migration fallback is configured.

XP stays zero. Neither seed data, local posts, cheers, nor quest enrollment grants rewards. This follows the owner's correction overriding fictional XP progression in the original demo specification.

M2 foundation is implemented, not the entire finished-demo inventory. Messages, tournaments, achievements, inventory and other later feature milestones remain pending. The initial M3 permission/foreground-reader slice is separate from this database.


## Schema v2: local squad conversation

0.7.0 adds demo_messages using Room automatic migration from the checked-in v1 schema. A separate chat seed marker initializes upgraded installations exactly once. Messages use stable UUIDs, chronological ordering, an initial 50-message window and 50-message increments. SQL guards deletion to owned messages; tombstones clear body/reaction/reply fields while preserving IDs for replies. Reactions cannot modify deleted messages. Reset clears chat and both seed markers before deterministic reseeding. No destructive migration fallback.

Run `python tools/check_chat_storage.py` after `assembleDebug`. Six isolated SQLite fixture checks execute the generated migration and DAO queries for data preservation, duplicate IDs, owner deletion, reply-target preservation, reaction guards and bounded ordering. They complement, but do not replace, Android Room lifecycle tests.


Schema v3 adds demo_challenge_drafts with generated 2→3 migration, retaining 1→2. Drafts store stable IDs, planning fields, participant/team names and proposed cap. Save validates in domain/repository and upserts by ID; delete is scoped; reset clears drafts. No Health Connect data, invitations or XP ledger entries are created. tools/check_chat_storage.py now checks both migrations plus draft replacement and deletion isolation using synthetic fixtures.
