package app.stride
import app.stride.domain.HealthMetric
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class CloudPageTest {
    @Test fun overnightWorkoutUsesLocalStartEvenIfShorterThanAMinute() {
        val input=JSONObject("""{"dataPoints":[{"exercise":{"interval":{"startTime":"2026-12-31T18:29:55Z","startUtcOffset":"19800s","endTime":"2026-12-31T18:30:05Z"},"activeDuration":"10s"}}]}""")
        val result=mutableMapOf<String,MutableMap<LocalDate,Double>>()
        parseCloudStat(cloudStats.first { it.path=="exercise" },input,ZoneId.of("Asia/Tokyo"),result)
        val minutes=result.getValue("exercise").whole()
        assertEquals(setOf(LocalDate.of(2026,12,31)),minutes.keys)
        assertEquals(0L,minutes.values.single())
    }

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
    private fun read(code:String,json:String)=mutableMapOf<String,MutableMap<LocalDate,Double>>().also {
        parseCloudStat(cloudStats.first { stat -> code in stat.codes },JSONObject(json),ZoneOffset.UTC,it)
    }.mapValues { it.value.whole().values.toList() }
    @Test fun otherStatsKeepUnitsAndLeaveMissingFieldsOut() {
        val date="\"date\":{\"year\":2026,\"month\":12,\"day\":1}"
        assertEquals(mapOf("vo2" to listOf(43L)),read("vo2","""{"dataPoints":[{"dailyVo2Max":{$date,"vo2Max":42.6}}]}"""))
        assertEquals(mapOf("pulse" to listOf(58L)),read("pulse","""{"dataPoints":[{"dailyRestingHeartRate":{$date,"beatsPerMinute":"58"}}]}"""))
        assertTrue(read("hrv","""{"dataPoints":[{"dailyHeartRateVariability":{$date,"entropy":2.1}}]}""").isEmpty())
        assertEquals(mapOf("distance" to listOf(5420L)),read("distance","""{"rollupDataPoints":[{"civilStartTime":{$date},"distance":{"millimetersSum":"5420000"}}]}"""))
        assertEquals(mapOf("moving" to listOf(0L)),read("moving","""{"rollupDataPoints":[{"civilStartTime":{$date},"activeMinutes":{"activeMinutesRollupByActivityLevel":[{"activityLevel":"LIGHT","activeMinutesSum":"90"},{"activityLevel":"VIGOROUS","activeMinutesSum":"0"}]}}]}"""))
        assertEquals(mapOf("sitting" to listOf(90L)),read("sitting","""{"rollupDataPoints":[{"civilStartTime":{$date},"sedentaryPeriod":{"durationSum":"5400s"}}]}"""))
    }
    @Test fun sessionsOnOneDayAddUp() {
        fun session(minutes:Int)="""{"exercise":{"interval":{"startTime":"2026-12-01T10:00:00Z","endTime":"2026-12-01T11:00:00Z"},"activeDuration":"${minutes*60}s"}}"""
        assertEquals(mapOf("exercise" to listOf(50L)),read("exercise","""{"dataPoints":[${session(30)},${session(20)}]}"""))
        assertEquals(mapOf("deep" to listOf(61L),"rem" to listOf(80L)),read("deep","""{"dataPoints":[{"sleep":{"interval":{"endTime":"2026-12-01T07:00:00Z"},"summary":{"stagesSummary":[{"type":"DEEP","minutes":"61"},{"type":"REM","minutes":"80"}]}}}]}"""))
    }
    @Test fun sampleMeasurementsKeepLabelsWithoutLiveReads() {
        val samples = mapOf("weight" to "Weight", "fat" to "Body fat", "skin" to "Skin temperature at night")
        val liveCodes = cloudStats.flatMap { it.codes }
        samples.forEach { (code, title) ->
            assertFalse(code in liveCodes)
            assertEquals(title, statName(code))
        }
    }

    @Test fun everyStatHasAPlaceAndAName() {
        val codes=cloudStats.flatMap { it.codes }
        assertEquals(codes.toSet(),cloudSections.flatMap { it.second }.toSet())
        assertEquals(codes.size,codes.toSet().size)
        codes.forEach { assertFalse(it,label(it,1).endsWith("XP"));assertTrue(statName(it).isNotBlank()) }
    }
}
