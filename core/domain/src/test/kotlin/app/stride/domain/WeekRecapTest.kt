package app.stride.domain

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class WeekRecapTest {
    private val monday=LocalDate.of(2026,12,14)
    @Test fun coversTheLastFullWeekAndSkipsMissingDays() {
        val steps=listOf(monday to 99999L,monday.minusDays(1) to 6000L,monday.minusDays(3) to null,monday.minusDays(5) to 8000L,monday.minusDays(7) to 7000L,monday.minusDays(8) to 1L)
        val r=WeekRecap.of(setOf(monday,monday.minusDays(1),monday.minusDays(7),monday.minusDays(8)),emptyList(),steps,monday.plusDays(2))!!
        assertEquals(monday.minusDays(7),r.start);assertEquals(2,r.saved);assertEquals(7000L,r.steps)
        assertNull(r.stepsBefore);assertNull(r.sleep)
    }
    @Test fun hidesLaterInTheWeekOrWithoutRecords() {
        assertNull(WeekRecap.of(setOf(monday.minusDays(1)),emptyList(),emptyList(),monday.plusDays(3)))
        assertNull(WeekRecap.of(emptySet(),emptyList(),emptyList(),monday))
    }
}
