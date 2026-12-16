package app.stride.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DailyBriefTest {
    private val end=LocalDate.of(2027,1,2)
    private val history=(0L..9L).map { end.minusDays(it) to it*10L }
    private fun row(n:Int)=SharedAverage("steps",7,end.toString(),n,7)
    @Test fun priorSevenExcludeSelectedAndOlderDays() {
        assertEquals(DayContrast(end,0,40,7),DailyBrief.day(history.reversed(),end))
    }
    @Test fun skipsPartialAndMissing() {
        assertNull(DailyBrief.day(history,end,end))
        assertNull(DailyBrief.day(history.drop(1),end))
        assertNull(DailyBrief.day(history.take(3),end))
    }
    @Test fun countsRealZeroAndDistinctDates() {
        val few=history.take(4)+history[1]
        assertEquals(DayContrast(end,0,20,3),DailyBrief.day(few,end))
    }
    @Test fun completeFriendsAcrossPagesOnly() {
        assertEquals(FriendContrast(5L,2),DailyBrief.friends(listOf(row(10),row(0),null,row(9).copy(samples=2),
            row(9).copy(date="2027-01-01"),row(10),row(99).copy(metric="sleep"))))
    }
    @Test fun noComparisonForPartialOrAbsentOwner() {
        assertNull(DailyBrief.friends(listOf(row(1).copy(samples=1),row(2))))
        assertNull(DailyBrief.friends(listOf(null,row(2))))
        assertNull(DailyBrief.friends(listOf(row(2),null)))
    }
    @Test fun friendMeanIgnoresOwnerAndIncompletePeriods() {
        assertEquals(FriendMean(5,2),DailyBrief.mean(listOf(null,row(0),null,row(10),row(90).copy(samples=2))))
        assertNull(DailyBrief.mean(listOf(row(1),row(2).copy(samples=1),null)))
        assertNull(DailyBrief.mean(listOf(row(1),row(2).copy(metric="xp"))))
    }
    @Test fun friendMeanAgreesWithDifference() {
        val rows=listOf(row(10),row(1),row(2))
        assertEquals(10L-DailyBrief.mean(rows)!!.value,DailyBrief.friends(rows)!!.difference)
    }
    @Test fun usualIsTheMiddleHalfOfEarlierDays() {
        val days=(1L..8L).map { end.minusDays(it) to it*10L }
        assertEquals(30L..70L,DailyBrief.usual(days+(end to 9999L),end))
        assertEquals(30L..70L,DailyBrief.usual(days.shuffled()+(end.minusDays(9) to null),end))
    }
    @Test fun usualNeedsAWeekOfRecords() {
        assertNull(DailyBrief.usual((1L..6L).map { end.minusDays(it) to it }+(end.minusDays(7) to null)+(end to 5L),end))
        assertEquals(0L..0L,DailyBrief.usual((1L..7L).map { end.minusDays(it) to 0L },end))
    }
    @Test fun noXpBaseline() {
        assertNull(DailyBrief.friends(listOf(row(1),row(2)).map { it.copy(metric="xp") }))
    }
}
