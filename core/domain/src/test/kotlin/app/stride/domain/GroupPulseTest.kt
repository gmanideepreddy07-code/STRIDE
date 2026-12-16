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
    @Test fun staleMissingOrMalformedScoresAreExcluded() {
        val w=GroupPulse.week(listOf(null,xp.copy(days=30),xp.copy(value=49),xp.copy(value=400),xp.copy(metric="sleep"),xp.copy(date="old"),xp),day)
        assertEquals(GroupPulse.Week(4,1),w)
        assertEquals(3,w.remaining)
    }
    @Test fun exactMilestoneAndOverflow() {
        val w=GroupPulse.week(listOf(xp,xp.copy(value=150)),day)
        assertEquals(1,w.milestones)
        assertEquals(0,w.remaining)
        assertEquals(6,GroupPulse.week(listOf(xp,xp),day).remaining)
    }
}
