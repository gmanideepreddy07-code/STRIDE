package app.stride.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class ChallengesTest {
    private val today=LocalDate.of(2026,12,21)
    private val item=EveryoneChallenge("1","maya",ChallengeKind.Distance,5000,today,emptyList())
    private fun state(value:Long?,day:LocalDate=today,done:List<String> = emptyList())=Challenges.state(item.copy(day=day,finished=done),"me",value,today)
    @Test fun onlyAReachedTargetCanBeClaimed() {
        assertEquals(ChallengeState.Open,state(null))
        assertEquals(ChallengeState.Open,state(4999))
        assertEquals(ChallengeState.Ready,state(5000))
        assertEquals(ChallengeState.Done,state(5000,done=listOf("me")))
        assertEquals(ChallengeState.Ready,state(5000,done=listOf("maya")))
    }
    @Test fun lateSyncGetsOneMoreDay() {
        assertEquals(ChallengeState.Ready,state(5000,today.minusDays(1)))
        assertEquals(ChallengeState.Ended,state(4000,today.minusDays(1)))
        assertEquals(ChallengeState.Ended,state(5000,today.minusDays(2)))
        assertEquals(ChallengeState.Upcoming,state(5000,today.plusDays(1)))
    }
    @Test fun sleepIsForTonight() {
        assertEquals(today.plusDays(1),ChallengeKind.Sleep.day(today))
        assertEquals(today,ChallengeKind.Steps.day(today))
    }
    @Test fun noticesSkipMineFinishedAndOld() {
        val list=listOf(item,item.copy(creator="me"),item.copy(finished=listOf("me")),item.copy(day=today.minusDays(1)))
        assertEquals(listOf(item),Challenges.waiting(list,"me",today))
    }
    @Test fun xpCountsOncePerStatAndDay() {
        val done=item.copy(target=2000,finished=listOf("me"))
        assertTrue(Challenges.paid(listOf(done,item),item,"me"))
        assertFalse(Challenges.paid(listOf(done.copy(day=today.minusDays(1)),done.copy(kind=ChallengeKind.Steps),item),item,"me"))
        assertFalse(Challenges.paid(listOf(done.copy(finished=listOf("maya")),item),item,"me"))
    }
    /** These are the exact reasons the migration raises. */
    @Test fun eachRefusalHasItsOwnExplanation() {
        val reasons=listOf("Already sent","Add a friend first","Invalid day","Closed","Unavailable")
        assertEquals(reasons.size,reasons.mapNotNull(Challenges::refusal).toSet().size)
        assertNull(Challenges.refusal("violates check constraint"))
    }
    @Test fun amountsNeverRoundUpToTheTarget() {
        assertEquals("4.9 km",ChallengeKind.Distance.amount(4999))
        assertEquals("5 km",ChallengeKind.Distance.amount(5000))
        assertEquals("7h 30m",ChallengeKind.Sleep.amount(450))
        assertEquals("8h",ChallengeKind.Sleep.amount(480))
        assertEquals("7h 10m",ChallengeKind.Sleep.amount(430))
        assertEquals(ChallengeKind.entries.toSet(),(0L..2L).map { Challenges.suggested(today.plusDays(it)) }.toSet())
    }
}
