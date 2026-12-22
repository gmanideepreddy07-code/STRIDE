package app.stride

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.aggregate.AggregateMetric
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.stride.domain.ComparisonMath
import java.time.*
import kotlin.math.roundToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.*

/** Google's days win for a stat it has. Health Connect fills whole stats only, so the two are never mixed or added. */
internal fun preferCloud(cloud:Map<String,Map<LocalDate,Long>>,phone:Map<String,Map<LocalDate,Long>>)=cloud+phone.filterKeys { cloud[it].isNullOrEmpty() }

/** Every stat besides steps and sleep, from whichever source has it. */
internal val allStats get()=preferCloud(GoogleHealth.more,PhoneStats.more)
internal suspend fun loadStats(ctx:Context) { GoogleHealth.load(ctx);PhoneStats.load(ctx) }
/** Leaving the app clears the stats, so they are read again on every return and not only when a page first opens. */
@Composable internal fun LoadStatsOnReturn(load:suspend (Context)->Unit=::loadStats) {
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { load(ctx) } }
}

/** Stats the person allowed in Health Connect, for phones without Google Health. Memory only: cleared when the app leaves the screen. */
internal object PhoneStats {
    // Zones and cardio load need every heart-rate sample, too much to read on each open. They stay in Compare.
    private val codes=shareable-zones.toSet()-setOf("steps","sleep")
    var more by mutableStateOf<Map<String,Map<LocalDate,Long>>>(emptyMap()); private set
    private var readAt:Instant?=null
    private val lock=Mutex()
    fun expire() { readAt=null }
    fun clear() { more=emptyMap();readAt=null }

    suspend fun load(ctx:Context)=lock.withLock {
        val now=Instant.now()
        if(readAt?.let { Duration.between(it,now).seconds in 0 until 300 && it.atZone(ZoneId.systemDefault()).toLocalDate()==LocalDate.now() }==true) return@withLock
        val cloud=GoogleHealth.more
        val found=mutableMapOf<String,Map<LocalDate,Long>>()
        try {
            val client=HealthConnectClient.getOrCreate(ctx)
            val granted=client.permissionController.getGrantedPermissions()
            codes.filter { cloud[it].isNullOrEmpty() && HealthPermission.getReadPermission(recordFor(it)) in granted }.groupBy { if(it in stages) "stages" else it }.forEach { (key,list) ->
                // One unreadable stat never hides the others.
                try { found+=if(key=="stages") client.stageDays(list) else mapOf(key to client.statDays(key)) }
                catch(e:CancellationException) { throw e } catch(_:Exception) { }
            }
        } catch(e:CancellationException) { throw e } catch(_:Exception) { }
        more=found.filterValues { it.isNotEmpty() };readAt=now
    }

    private val zone get()=ZoneId.systemDefault()
    private val first get()=LocalDate.now().minusDays(30)

    private suspend fun <T:Any> HealthConnectClient.totals(metric:AggregateMetric<T>,read:(T)->Long)=
        aggregateGroupByPeriod(AggregateGroupByPeriodRequest(setOf(metric),TimeRangeFilter.between(first.atStartOfDay(),LocalDateTime.now()),Period.ofDays(1)))
            .mapNotNull { day -> day.result[metric]?.let { day.startTime.toLocalDate() to read(it) } }.toMap()
    private suspend fun <T:Record> HealthConnectClient.means(type:kotlin.reflect.KClass<T>,at:(T)->Instant,read:(T)->Double)=
        recordsFor(type,TimeRangeFilter.between(first.atStartOfDay(zone).toInstant(),Instant.now())).groupBy { at(it).atZone(zone).toLocalDate() }.mapValues { (_,list) -> list.map(read).average().roundToLong() }

    private suspend fun HealthConnectClient.statDays(code:String):Map<LocalDate,Long> = when(code) {
        "exercise" -> totals(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL) { it.toMinutes() }
        "pulse" -> totals(RestingHeartRateRecord.BPM_AVG) { it }
        "bpm" -> totals(HeartRateRecord.BPM_AVG) { it }
        "distance" -> totals(DistanceRecord.DISTANCE_TOTAL) { it.inMeters.roundToLong() }
        "floors" -> totals(FloorsClimbedRecord.FLOORS_CLIMBED_TOTAL) { it.roundToLong() }
        "hrv" -> means(HeartRateVariabilityRmssdRecord::class,{ it.time }) { it.heartRateVariabilityMillis }
        "oxygen" -> means(OxygenSaturationRecord::class,{ it.time }) { it.percentage.value }
        "resp" -> means(RespiratoryRateRecord::class,{ it.time }) { it.rate }
        "vo2" -> means(Vo2MaxRecord::class,{ it.time }) { it.vo2MillilitersPerMinuteKilogram }
        else -> emptyMap()
    }
    private suspend fun HealthConnectClient.stageDays(list:List<String>):Map<String,Map<LocalDate,Long>> {
        val nights=nightsEnding(first.atStartOfDay(zone).toInstant(),Instant.now()).groupBy { it.endTime.minusMillis(1).atZone(zone).toLocalDate() }
        return list.associateWith { code ->
            nights.mapNotNull { (day,sessions) ->
                val parts=sessions.flatMap { it.stages }.filter { it.stage==stages[code] }.map { it.startTime.toEpochMilli() to it.endTime.toEpochMilli() }
                ComparisonMath.stageMinutes(parts,sessions.minOf { it.startTime }.toEpochMilli(),sessions.maxOf { it.endTime }.toEpochMilli())?.let { day to it }
            }.toMap()
        }
    }
}

/** Metres inside running workouts for each of the last 30 days. Null without access, so it is never mistaken for no running. */
internal suspend fun runMeters(ctx:Context):Map<LocalDate,Long>? = try {
    val client=HealthConnectClient.getOrCreate(ctx)
    val granted=client.permissionController.getGrantedPermissions()
    if(!granted.containsAll(listOf("exercise","distance").map { HealthPermission.getReadPermission(recordFor(it)) })) null else {
        val zone=ZoneId.systemDefault()
        val runs=client.recordsFor(ExerciseSessionRecord::class,TimeRangeFilter.between(LocalDate.now().minusDays(30).atStartOfDay(zone).toInstant(),Instant.now()))
            .filter { it.exerciseType in setOf(ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL) &&
                it.metadata.recordingMethod!=androidx.health.connect.client.records.metadata.Metadata.RECORDING_METHOD_MANUAL_ENTRY }
        // Two apps can save the same run, so overlapping times are read once.
        ComparisonMath.merged(runs.map { it.startTime.toEpochMilli() to it.endTime.toEpochMilli() }).mapNotNull { (from,to) ->
            val start=Instant.ofEpochMilli(from)
            client.aggregate(androidx.health.connect.client.request.AggregateRequest(setOf(DistanceRecord.DISTANCE_TOTAL),TimeRangeFilter.between(start,Instant.ofEpochMilli(to))))[DistanceRecord.DISTANCE_TOTAL]
                ?.let { start.atZone(zone).toLocalDate() to it.inMeters }
        }.groupBy({ it.first },{ it.second }).mapValues { it.value.sum().roundToLong() }
    }
} catch(e:CancellationException) { throw e } catch(_:Exception) { null }
