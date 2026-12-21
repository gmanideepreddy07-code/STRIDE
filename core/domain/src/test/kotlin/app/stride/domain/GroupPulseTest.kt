package app.stride.domain

import org.junit.Assert.*
import org.junit.Test

class GroupPulseTest {
    private val day="2026-12-13"
    private val xp=SharedAverage("xp",7,day,200,7,false)
    private val board=mapOf("a" to listOf(xp,xp.copy(self=true),xp.copy(date="2026-12-12"),xp.copy(days=30)))
    @Test fun noFalseNewsOnFirstReadOrRepeat() {
        val first=GroupPulse.compare(board,7,day,null){it}
        assertEquals(1,first.seen.size)
        assertTrue(first.changed.isEmpty())
        assertTrue(GroupPulse.compare(board,7,day,first.seen){it}.changed.isEmpty())
    }
    @Test fun newFriendAndUpdatedCoverage() {
        val first=GroupPulse.compare(board,7,day,null){it}
        val next=mapOf("a" to listOf(xp.copy(samples=4)),"b" to listOf(xp))
        assertEquals(setOf("a","b"),GroupPulse.compare(next,7,day,first.seen){it}.changed["xp"])
    }
}
