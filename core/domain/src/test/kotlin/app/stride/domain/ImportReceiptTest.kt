package app.stride.domain

import java.time.*
import org.junit.Test
import org.junit.Assert.*

class ImportReceiptTest {
    private val today=LocalDate.of(2026,12,13)
    private val history=HealthHistory(listOf(100L,0L,null,400L).mapIndexed { index,n ->
        HealthDay(today.minusDays(index.toLong()),mapOf(HealthMetric.Steps to n))
    },setOf(HealthMetric.Steps),today.atTime(12,0).toInstant(ZoneOffset.UTC),ZoneOffset.UTC)
    @Test fun previewIsTemporary() = assertEquals(ImportReceipt(2,0,false),ImportReceipt.from(history,null))
    @Test fun repeatedImportsCannotReportNewXp() {
        val result=ImportReceipt.from(history,PersonalXp().include(history))
        assertEquals(0L,result.xp)
        assertEquals("Already up to date",result.headline)
    }
    @Test fun overlapCountsOnlyNewDates() {
        val result=ImportReceipt.from(history,PersonalXp(setOf(today)))
        assertEquals(50L,result.xp)
        assertEquals(1,result.existing)
    }
    @Test fun missingDaysHaveActionableState() {
        assertEquals("No qualifying days",ImportReceipt.from(history.copy(allowed=emptySet()),null).headline)
    }
}
