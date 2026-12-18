package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class CompareStatsTest {
    @Test fun missingIsNotZero() { assertEquals(30 to 2,CompareStats.average(listOf(null,60L,0L))) }
    @Test fun missingStaysMissing() { assertNull(CompareStats.average(List(30){null})) }
    @Test fun periodSkipsTodayAndMissingDays() {
        val end=java.time.LocalDate.of(2026,12,16)
        val days=mapOf(end.plusDays(1) to 900L,end to 100L,end.minusDays(2) to 0L,end.minusDays(7) to 5000L)
        assertEquals(SharedAverage("steps",7,"2026-12-16",50,2),CompareStats.period("steps",days,7,end))
        assertNull(CompareStats.period("steps",days,1,end.minusDays(1)))
    }
    @Test fun duration() { assertEquals("7h 36m",CompareStats.sleepLabel(456)) }
}
