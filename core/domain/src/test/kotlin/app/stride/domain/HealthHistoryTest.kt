package app.stride.domain

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CancellationException
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class HealthHistoryTest {
    private val now=Instant.parse("2026-03-09T16:00:00Z")
    private class Source: HealthHistorySource {
        var allowed=setOf(HealthMetric.Steps)
        val calls=mutableListOf<Triple<HealthMetric,Instant,Instant>>()
        var result: Long?=0L
        var afterRead: () -> Unit = {}
        override suspend fun grantedMetrics()=allowed
        override suspend fun aggregate(metric: HealthMetric,start: Instant,end: Instant): Long? {
            calls.add(Triple(metric,start,end));afterRead();return result
        }
    }
    @Test fun missingIsDifferentFromRecordedZero()=runBlocking {
        val source=Source();val importer=HealthHistoryImporter(source)
        assertEquals(0L,importer.read(7,now,ZoneOffset.UTC).total(HealthMetric.Steps))
        source.result=null
        val missing=importer.read(7,now,ZoneOffset.UTC)
        assertNull(missing.total(HealthMetric.Steps));assertEquals(0,missing.daysWithRecords(HealthMetric.Steps))
    }
    @Test fun dailyWindowsRespectDaylightSavingAndTodayEndsAtNow()=runBlocking {
        val source=Source()
        HealthHistoryImporter(source).read(3,now,ZoneId.of("America/New_York"))
        val windows=source.calls
        assertEquals(23,Duration.between(windows[1].second,windows[1].third).toHours().toInt())
        assertEquals(windows[0].third,windows[1].second)
        assertEquals(windows[1].third,windows[2].second)
        assertEquals(now,windows.last().third)
    }
    @Test fun onlyAuthorizedMetricsAreReadAndRepeatedReadsDoNotAccumulate()=runBlocking {
        val source=Source().apply { result=10 }
        val importer=HealthHistoryImporter(source)
        val first=importer.read(7,now,ZoneOffset.UTC)
        val second=importer.read(7,now,ZoneOffset.UTC)
        assertEquals(70L,first.total(HealthMetric.Steps));assertEquals(first,second)
        assertNull(first.total(HealthMetric.SleepMinutes))
        assertTrue(source.calls.all { it.first==HealthMetric.Steps })
    }
    @Test fun revokedAccessNeverReturnsPartialHistory()=runBlocking {
        val source=Source();source.afterRead={source.allowed=emptySet()}
        try { HealthHistoryImporter(source).read(7,now,ZoneOffset.UTC);fail("Expected access change") }
        catch(expected: HealthAccessChanged) { assertEquals(1,source.calls.size) }
    }
    @Test fun providerCancellationIsPropagated()=runBlocking {
        val source=Source();source.afterRead={throw CancellationException("cancel")}
        try { HealthHistoryImporter(source).read(7,now,ZoneOffset.UTC);fail("Expected cancellation") }
        catch(expected: CancellationException) { assertEquals(1,source.calls.size) }
    }
    @Test fun progressMatchesCompletedDaysAndRangeIsBounded()=runBlocking {
        val source=Source();val progress=mutableListOf<Int>()
        HealthHistoryImporter(source).read(7,now,ZoneOffset.UTC) { done,total -> assertEquals(7,total);progress.add(done) }
        assertEquals((0..7).toList(),progress)
        try { HealthHistoryImporter(source).read(31,now,ZoneOffset.UTC);fail("Expected bounded range") }
        catch(expected: IllegalArgumentException) { assertEquals(7,source.calls.size) }
    }
}
