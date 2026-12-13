package app.stride.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.*

class PrivateTrendsTest {
    private val steps=HealthMetric.Steps
    private val today=LocalDate.of(2026,12,13)
    private val zone=ZoneId.of("Asia/Kolkata")
    private val sample=HealthHistory((0..14).map {
        HealthDay(today.minusDays(it.toLong()),mapOf(steps to when(it){0->9000L;1->0L;else->it.toLong()}))
    },setOf(steps),today.atStartOfDay(zone).toInstant(),zone)

    @Test fun excludesPartialDayAndIncludesZero() {
        val (now,before)=sample.completedWeeks(steps)
        assertEquals(27.0/7,now.average!!,0.0001)
        assertEquals(11.0,before.average!!,0.0001)
    }
    @Test fun missingDatesDoNotShiftWeeks() {
        val (now,before)=sample.copy(days=sample.days.drop(5)).completedWeeks(steps)
        assertEquals(3,now.count)
        assertNull(now.average)
        assertEquals(7,before.count)
    }
    @Test fun deniedAccessHidesValues() {
        assertEquals(WeekSummary(0,null),sample.copy(allowed=emptySet()).completedWeeks(steps).first)
    }
    @Test fun fourRecordsPermitAverage() {
        assertEquals(5.5,sample.copy(days=sample.days.drop(4)).completedWeeks(steps).first.average!!,0.001)
    }
}
