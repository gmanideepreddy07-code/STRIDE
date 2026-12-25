package app.stride

import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.*
import androidx.health.connect.client.time.TimeRangeFilter
import app.stride.domain.ComparisonMath
import java.time.*
import kotlin.math.roundToLong
import kotlin.reflect.KClass

internal val stages=mapOf("deep" to SleepSessionRecord.STAGE_TYPE_DEEP,"light" to SleepSessionRecord.STAGE_TYPE_LIGHT,
    "rem" to SleepSessionRecord.STAGE_TYPE_REM,"awake" to SleepSessionRecord.STAGE_TYPE_AWAKE)
internal val zones=listOf("z1","z2","z3","z4","z5","load")
internal fun recordFor(key:String):KClass<out Record> = when(key) {
    "sleep",in stages -> SleepSessionRecord::class
    "exercise" -> ExerciseSessionRecord::class
    "steps" -> StepsRecord::class
    "distance" -> DistanceRecord::class
    "floors" -> FloorsClimbedRecord::class
    "hrv" -> HeartRateVariabilityRmssdRecord::class
    "oxygen" -> OxygenSaturationRecord::class
    "resp" -> RespiratoryRateRecord::class
    "vo2" -> Vo2MaxRecord::class
    "pulse" -> RestingHeartRateRecord::class
    else -> HeartRateRecord::class
}

internal suspend fun <T:Record> HealthConnectClient.recordsFor(type:KClass<T>,range:TimeRangeFilter):List<T> {
    val all=mutableListOf<T>()
    var token:String?=null
    do {
        val page=readRecords(ReadRecordsRequest(type,timeRangeFilter=range,pageToken=token))
        all.addAll(page.records)
        token=page.pageToken
    } while(token!=null)
    return all
}
/** A night belongs in full to the day you wake up, so midnight never splits it. */
internal suspend fun HealthConnectClient.nightsEnding(start:Instant,end:Instant)=
    recordsFor(SleepSessionRecord::class,TimeRangeFilter.between(start.minusSeconds(86400),end)).filter { it.endTime>start && it.endTime<=end }
private fun List<Double>.daily()=if(isEmpty()) null else average().roundToLong()

internal suspend fun HealthConnectClient.extraValue(key:String,date:LocalDate,zone:ZoneId,heartDays:MutableMap<String,MutableMap<LocalDate,Long>>?=null):Long? {
    val start=date.atStartOfDay(zone).toInstant()
    val end=date.plusDays(1).atStartOfDay(zone).toInstant()
    val range=TimeRangeFilter.between(start,end)
    return when(key) {
        in stages -> {
            val sessions=nightsEnding(start,end)
            val intervals=sessions.flatMap { it.stages }.filter { it.stage==stages[key] }.map { it.startTime.toEpochMilli() to it.endTime.toEpochMilli() }
            ComparisonMath.stageMinutes(intervals,(sessions.minOfOrNull { it.startTime } ?: start).toEpochMilli(),end.toEpochMilli())
        }
        in zones -> {
            val samples=recordsFor(HeartRateRecord::class,range).flatMap { it.samples }.filter { it.time>=start && it.time<end }
            val points=samples.map { it.time.toEpochMilli() to it.beatsPerMinute }
            // Reuse the load read for Home rather than fetching every sample six times.
            if(heartDays!=null) {
                for(code in zones) ComparisonMath.heart(points,code)?.let { heartDays.getOrPut(code) { mutableMapOf() }[date]=it }
                heartDays[key]?.get(date)
            } else ComparisonMath.heart(points,key)
        }
        "steps" -> aggregate(AggregateRequest(setOf(StepsRecord.COUNT_TOTAL),range))[StepsRecord.COUNT_TOTAL]
        "distance" -> aggregate(AggregateRequest(setOf(DistanceRecord.DISTANCE_TOTAL),range))[DistanceRecord.DISTANCE_TOTAL]?.inMeters?.roundToLong()
        "floors" -> aggregate(AggregateRequest(setOf(FloorsClimbedRecord.FLOORS_CLIMBED_TOTAL),range))[FloorsClimbedRecord.FLOORS_CLIMBED_TOTAL]?.roundToLong()
        "bpm" -> aggregate(AggregateRequest(setOf(HeartRateRecord.BPM_AVG),range))[HeartRateRecord.BPM_AVG]?.toLong()
        "hrv" -> recordsFor(HeartRateVariabilityRmssdRecord::class,range).map { it.heartRateVariabilityMillis }.daily()
        "oxygen" -> recordsFor(OxygenSaturationRecord::class,range).map { it.percentage.value }.daily()
        "resp" -> recordsFor(RespiratoryRateRecord::class,range).map { it.rate }.daily()
        "vo2" -> recordsFor(Vo2MaxRecord::class,range).map { it.vo2MillilitersPerMinuteKilogram }.daily()
        else -> null
    }
}
