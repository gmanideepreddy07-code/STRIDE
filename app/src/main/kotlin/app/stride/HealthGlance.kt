package app.stride

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.*
import androidx.health.connect.client.HealthConnectClient
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.stride.domain.*
import java.time.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.*

/** Reads daily steps and sleep: Google Health first when connected, Health Connect for missing days. Throws [SecurityException] when neither is allowed or access changed midway. */
internal suspend fun readDays(ctx:Context,days:Int,now:Instant=Instant.now()):HealthHistory {
    val zone=ZoneId.systemDefault()
    val cloud=GoogleHealth.read(ctx)
    val phone=try {
        val source=HealthConnectHistorySource(HealthConnectClient.getOrCreate(ctx))
        HealthHistoryImporter(source).read(days,now,zone).also { if(!source.grantedMetrics().containsAll(it.allowed)) throw SecurityException() }
    } catch(e:CancellationException) { throw e }
    catch(e:Exception) {
        if(cloud==null) throw if(GoogleHealth.readsDays(ctx)) IllegalStateException("No health source could be read",e) else e
        null
    }
    currentCoroutineContext().ensureActive()
    if(cloud==null) return requireNotNull(phone)
    val today=now.atZone(zone).toLocalDate()
    return cloud.fillFrom(phone,List(days) { today.minusDays(days-1L-it) }).copy(readAt=now,zone=zone)
}

internal enum class Glance { Loading,Ready,NoAccess,Failed }

/** Today and thirty full days for Today, Health and your usual range. Memory only: cleared when the app leaves the screen. */
internal object HealthGlance {
    var state by mutableStateOf(Glance.Loading); private set
    var history by mutableStateOf<HealthHistory?>(null); private set
    private val lock=Mutex()

    /** Counts pulls, so Compare reads its stats again too. */
    var pulls by mutableIntStateOf(0); private set

    /** Reads again on request. Old values stay on screen until new ones arrive. */
    suspend fun pull(ctx:Context) {
        // Repeated pulls within 15 seconds reuse the last read, for the rate limit below.
        if(history?.let { Duration.between(it.readAt,Instant.now()).seconds in 0 until 15 }!=true) {
            GoogleHealth.expire();PhoneStats.expire()
            load(ctx,0)
        }
        pulls++
        loadStats(ctx)
    }
    suspend fun load(ctx:Context,keepMinutes:Long=5)=lock.withLock {
        val old=history
        val now=Instant.now()
        // shortcut: each load is about 60 Health Connect reads, reuse it for five minutes to stay far from its rate limit
        if(old!=null && Duration.between(old.readAt,now).toMinutes()<keepMinutes && old.today==LocalDate.now(old.zone)) return@withLock
        try {
            val fresh=readDays(ctx,31,now)
            history=fresh;state=Glance.Ready
        } catch(e:CancellationException) { throw e }
        catch(_:SecurityException) { history=null;state=Glance.NoAccess }
        catch(_:Exception) { history=null;state=Glance.Failed }
    }
    fun clear() { history=null;state=Glance.Loading }
    fun usual(code:String):LongRange? {
        allStats[code]?.let { return DailyBrief.usual(it.toSortedMap().toList(),LocalDate.now()) }
        val metric=when(code) { "steps"->HealthMetric.Steps;"sleep"->HealthMetric.SleepMinutes;else->return null }
        return history?.let { DailyBrief.usual(it.points(metric),it.today) }
    }
}

/** Starts reading while a screen that shows health data is open, and hides that screen from screenshots. */
@Composable internal fun healthGlance():HealthGlance {
    if(LocalInspectionMode.current) return HealthGlance
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { HealthGlance.load(ctx) } }
    if(HealthGlance.history!=null) SecureScreen()
    return HealthGlance
}
