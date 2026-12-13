"""Checks generated migration/DAO SQL with isolated SQLite fixtures; run after assembleDebug.

Complements Android runtime checks; does not claim to execute Room on a device.
"""
import json
from pathlib import Path
import re
import sqlite3
import unittest

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "core/data"


class ChatStorageTest(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        schema = json.loads((DATA / "schemas/app.stride.data.DemoDatabase/1.json").read_text())
        for entity in schema["database"]["entities"]:
            self.db.execute(entity["createSql"].replace("${TABLE_NAME}", entity["tableName"]))
        self.db.execute("INSERT INTO demo_posts VALUES ('keep','Alex','Keep my post',123,0,1,1)")
        self.db.execute("INSERT INTO demo_enrollments VALUES ('keep-quest')")
        for version in ("1_2", "2_3"):
            generated = (DATA / f"build/generated/ap_generated_sources/debug/out/app/stride/data/DemoDatabase_AutoMigration_{version}_Impl.java").read_text()
            statements = re.findall(r'SQLite.execSQL\(connection, (".*?")\);', generated)
            self.assertTrue(statements)
            for statement in statements:
                self.db.execute(json.loads(statement))
        dao = (DATA / "src/main/java/app/stride/data/DemoDao.java").read_text()
        self.queries = {name: sql for sql, name in re.findall(r'@Query\("([^"]+)"\)\s+[^\n;]+?\s+(\w+)\(', dao)}

    def tearDown(self):
        self.db.close()

    def message(self, id, owned=1, reply=None):
        self.db.execute("INSERT OR IGNORE INTO demo_messages VALUES (?,?,?,1,?,0,0,?)", (id, "Alex", "Fixture text", owned, reply))

    def test_upgrade_preserves_existing_data(self):
        self.assertEqual(("Keep my post", 1), self.db.execute("SELECT body,liked FROM demo_posts WHERE id='keep'").fetchone())
        self.assertEqual("keep-quest", self.db.execute("SELECT id FROM demo_enrollments").fetchone()[0])

    def test_leaving_only_removes_selected_enrollment(self):
        self.db.execute("INSERT INTO demo_enrollments VALUES ('other-quest')")
        self.db.execute(self.queries["leaveQuest"], {"id": "keep-quest"})
        self.db.execute(self.queries["leaveQuest"], {"id": "keep-quest"})
        self.assertEqual([("other-quest",)], self.db.execute("SELECT id FROM demo_enrollments").fetchall())
        self.assertEqual(1, self.db.execute("SELECT COUNT(*) FROM demo_posts").fetchone()[0])
        self.db.execute("INSERT INTO demo_enrollments VALUES ('keep-quest')")
        self.assertEqual(2, self.db.execute("SELECT COUNT(*) FROM demo_enrollments").fetchone()[0])

    def test_owner_delete_preserves_reply_target(self):
        self.message("parent")
        self.message("reply", reply="parent")
        self.db.execute(self.queries["deleteMessage"], {"id": "parent"})
        self.assertEqual(("", 1, 0), self.db.execute("SELECT body,deleted,liked FROM demo_messages WHERE id='parent'").fetchone())
        self.assertEqual("parent", self.db.execute("SELECT replyTo FROM demo_messages WHERE id='reply'").fetchone()[0])

    def test_cannot_delete_other_members_message(self):
        self.message("other", owned=0)
        self.db.execute(self.queries["deleteMessage"], {"id": "other"})
        self.assertEqual(0, self.db.execute("SELECT deleted FROM demo_messages").fetchone()[0])

    def test_reaction_toggle_and_deleted_guard(self):
        self.message("own")
        for expected in (1, 0):
            self.db.execute(self.queries["reactMessage"], {"id": "own"})
            self.assertEqual(expected, self.db.execute("SELECT liked FROM demo_messages").fetchone()[0])
        self.db.execute(self.queries["deleteMessage"], {"id": "own"})
        self.db.execute(self.queries["reactMessage"], {"id": "own"})
        self.assertEqual(0, self.db.execute("SELECT liked FROM demo_messages").fetchone()[0])

    def test_duplicate_id_is_not_duplicated(self):
        self.message("retry")
        self.message("retry")
        self.assertEqual(1, self.db.execute("SELECT COUNT(*) FROM demo_messages").fetchone()[0])

    def test_bounded_history_has_deterministic_tie_order(self):
        for id in ("a", "c", "b"):
            self.message(id)
        rows = self.db.execute(self.queries["messages"], {"limit": 2}).fetchall()
        self.assertEqual(["c", "b"], [row[0] for row in rows])

    def test_draft_update_keeps_one_record_and_other_data(self):
        values = ("draft", "First name", "Plan", "Activity", "Friends", "Alex\nMaya", "", "2026-12-12", "2026-12-18", 5, "Orbit")
        sql = "INSERT OR REPLACE INTO demo_challenge_drafts VALUES (?,?,?,?,?,?,?,?,?,?,?)"
        self.db.execute(sql, values)
        self.db.execute(sql, (values[0], "Updated name", *values[2:]))
        self.assertEqual([("Updated name", "Alex\nMaya")], self.db.execute("SELECT title,participants FROM demo_challenge_drafts").fetchall())
        self.assertEqual(1, self.db.execute("SELECT COUNT(*) FROM demo_posts").fetchone()[0])

    def test_deleting_draft_is_scoped(self):
        for id in ("one", "two"):
            self.db.execute("INSERT INTO demo_challenge_drafts VALUES (?,?,?,'Sleep','Solo','Alex','','2026-12-12','2026-12-12',1,'Pulse')", (id, "Draft", "Plan"))
        self.message("existing-message")
        self.db.execute(self.queries["deleteChallengeDraft"], {"id": "one"})
        self.assertEqual([("two",)], self.db.execute("SELECT id FROM demo_challenge_drafts").fetchall())
        self.assertEqual(1, self.db.execute("SELECT COUNT(*) FROM demo_messages").fetchone()[0])


if __name__ == "__main__":
    unittest.main(verbosity=2)
