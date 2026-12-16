package app.stride
import app.stride.domain.HealthMetric
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class CloudPageTest {
    @Test fun recordedZeroAndMissingStepsStayDistinct() {
        val totals=mutableMapOf<LocalDate,Long>()
        parseCloudPage(HealthMetric.Steps,JSONObject("""{"rollupDataPoints":[{"civilStartTime":{"date":{"year":2026,"month":12,"day":1}},"steps":{"countSum":"0"}},{"steps":{}}]}"""),ZoneOffset.UTC,totals)
        assertEquals(mapOf(LocalDate.of(2026,12,1) to 0L),totals)
    }
    @Test fun sleepUsesWakeDateAndReportedSleepMinutes() {
        val totals=mutableMapOf<LocalDate,Long>()
        parseCloudPage(HealthMetric.SleepMinutes,JSONObject("""{"dataPoints":[{"sleep":{"interval":{"endTime":"2026-12-01T22:30:00Z","endUtcOffset":"19800s"},"summary":{"minutesAsleep":"327"}}},{"sleep":{"interval":{"civilEndTime":{"date":{"year":2026,"month":12,"day":2}}},"summary":{"minutesAsleep":"32"}}}]}"""),ZoneOffset.UTC,totals)
        assertEquals(mapOf(LocalDate.of(2026,12,2) to 359L),totals)
    }
}