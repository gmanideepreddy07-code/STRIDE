package app.stride.domain
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class WeeklyRhythmTest {
    private val monday=LocalDate.of(2026,12,14)
    @Test fun rollsOnMondayAndRejectsFuture() {
        val weeks=WeeklyRhythm.history(setOf(monday.minusDays(1),monday,monday.plusDays(1)),monday)
        assertEquals(6,weeks.size)
        assertEquals(1,weeks[0].days)
        assertEquals(50L,weeks[1].points)
        assertEquals(0,weeks[2].days)
    }
    @Test fun yearBoundaryAndSunday() {
        val day=LocalDate.of(2027,1,3)
        val weeks=WeeklyRhythm.history((0L..50).map {day.minusDays(it)}.toSet(),day)
        assertEquals(LocalDate.of(2026,12,28),weeks.first().monday)
        assertTrue(weeks.all { it.days==7 && it.points==350L })
    }
    @Test fun matchingOnly() {
        val a=SharedAverage("steps",7,monday.toString(),1200,7)
        assertEquals(-50,WeeklyRhythm.gap(a,a.copy(value=1250)))
        assertEquals(0,WeeklyRhythm.gap(a,a))
        listOf(null,a.copy(samples=6),a.copy(days=1),a.copy(date="old"),a.copy(metric="sleep")).forEach {
            assertNull(WeeklyRhythm.gap(a,it))
        }
    }
    @Test fun newestSevenFirstAndNoLostDates() {
        assertEquals(23..29,WeeklyRhythm.page(30,0))
        assertEquals(0..1,WeeklyRhythm.page(30,4))
        for(n in 1..30) assertEquals((0 until n).toList(),((n-1)/7 downTo 0).flatMap { WeeklyRhythm.page(n,it) })
    }
}
