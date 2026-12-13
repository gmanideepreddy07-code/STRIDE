package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class CompareStatsTest {
    @Test fun missingIsNotZero() { assertEquals(30 to 2,CompareStats.average(listOf(null,60L,0L))) }
    @Test fun missingStaysMissing() { assertNull(CompareStats.average(List(30){null})) }
    @Test fun duration() { assertEquals("7h 36m",CompareStats.sleepLabel(456)) }
}
