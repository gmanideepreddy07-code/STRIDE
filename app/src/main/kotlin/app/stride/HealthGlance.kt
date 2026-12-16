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

/** Reads allowed daily steps and sleep. Throws [SecurityException] when neither is allowed or access changed midway. */
internal suspend fun readDays(ctx:Context,days:Int,now:Instant=Instant.now()):HealthHistory {
    val source=HealthConnectHistorySource(HealthConnectClient.getOrCreate(ctx))
    val history=HealthHistoryImporter(source).read(days,now,ZoneId.systemDefault())
    if(!source.grantedMetrics().containsAll(history.allowed)) throw SecurityException()
    currentCoroutineContext().ensureActive()
    return history
}

internal enum class Glance { Loading,Ready,NoAccess,Failed }

/** Thirty days for Today, Health and your usual range. Memory only: cleared when the app leaves the screen. */
internal object HealthGlance {
    var state by mutableStateOf(Glance.Loading); private set
    var history by mutableStateOf<HealthHistory?>(null); private set
    private val lock=Mutex()

    suspend fun load(ctx:Context)=lock.withLock {
        val old=history
        val now=Instant.now()
        // shortcut: each load is about 60 Health Connect reads, reuse it for five minutes to stay far from its rate limit
        if(old!=null && Duration.between(old.readAt,now).toMinutes()<5 && old.today==LocalDate.now(old.zone)) return@withLock
        try {
            val fresh=readDays(ctx,30,now)
            history=fresh;state=Glance.Ready
        } catch(e:CancellationException) { throw e }
        catch(_:SecurityException) { history=null;state=Glance.NoAccess }
        catch(_:Exception) { history=null;state=Glance.Failed }
    }
    fun clear() { history=null;state=Glance.Loading }
    fun usual(code:String):LongRange? {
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
