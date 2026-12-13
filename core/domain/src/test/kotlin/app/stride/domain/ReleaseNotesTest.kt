package app.stride.domain

import org.junit.Assert.*
import org.junit.Test

class ReleaseNotesTest {
    @Test fun freshInstallAndUpgradeNeedOverview() {
        assertTrue(ReleaseNotes.needsOverview(0,11))
        assertTrue(ReleaseNotes.needsOverview(8,11))
    }
    @Test fun acknowledgedBuildAndDowngradeDoNotRepeat() {
        assertFalse(ReleaseNotes.needsOverview(11,11))
        assertFalse(ReleaseNotes.needsOverview(11,10))
        assertEquals(11,ReleaseNotes.acknowledge(11,10))
        assertTrue(ReleaseNotes.needsOverview(ReleaseNotes.acknowledge(8,11),12))
    }
    @Test fun catalogueIsOrderedUniqueAndHasChangesAndLimits() {
        val notes=ReleaseNotes.history
        assertEquals(notes.size,notes.map { it.code }.toSet().size)
        assertEquals(notes.map { it.code }.sortedDescending(),notes.map { it.code })
        assertTrue(notes.all { it.changes.isNotEmpty() && it.changes.none(String::isBlank) && it.limitations.isNotBlank() })
    }
}
