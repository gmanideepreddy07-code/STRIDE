package app.stride

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.stride.domain.*
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

private const val LOOKBACK=30L

// Read session starts, not duration buckets. A workout crossing midnight counts once.
private suspend fun phoneWorkouts(ctx:Context,today:LocalDate,zone:ZoneId):Set<LocalDate> {
    val client=HealthConnectClient.getOrCreate(ctx)
    val permission=HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    if(permission !in client.permissionController.getGrantedPermissions()) return emptySet()
    val now=Instant.now()
    val range=TimeRangeFilter.between(today.minusDays(LOOKBACK).atStartOfDay(zone).toInstant(),now)
    val sessions=client.recordsFor(ExerciseSessionRecord::class,range)
    if(permission !in client.permissionController.getGrantedPermissions()) return emptySet()
    return sessions.filter { it.startTime<=now }.mapTo(mutableSetOf()) {
        workoutDate(it.startTime,it.startZoneOffset,zone)
    }
}

private class WorkoutArchive(private val store:SessionStore) {
    private val lock=Mutex()
    var log by mutableStateOf<WorkoutLog?>(null)
        private set
    var failed by mutableStateOf(false)
        private set

    suspend fun update(reset:Boolean=false,change:(WorkoutLog)->WorkoutLog)=lock.withLock {
        try {
            val before=if(reset) WorkoutLog() else store.read()?.let(WorkoutLog::decode) ?: WorkoutLog()
            val next=change(before)
            if(next!=before) store.save(next.encode())
            log=next
            failed=false
        } catch(e:CancellationException) { throw e }
        catch(_:Exception) { failed=true }
    }

    fun hide() { log=null }
}

@Composable internal fun PrivateWorkoutStreak(today:LocalDate,zone:ZoneId,account:String?) {
    SecureScreen()
    val ctx=LocalContext.current.applicationContext
    val owner=LocalLifecycleOwner.current
    val scope=rememberCoroutineScope()
    val archive=remember(account) { WorkoutArchive(SessionStore.workouts(ctx,account)) }
    var confirm by remember(account) { mutableStateOf(false) }
    LaunchedEffect(owner,archive,today,zone,HealthGlance.pulls) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                archive.update { it }
                while(isActive) {
                    val phone=try { phoneWorkouts(ctx,today,zone) }
                        catch(e:CancellationException) { throw e }
                        catch(_:Exception) { emptySet() }
                    GoogleHealth.load(ctx,listOf("exercise"))
                    val cloud=GoogleHealth.more["exercise"].orEmpty().keys
                    if(zone==ZoneId.systemDefault() && today==LocalDate.now(zone)) {
                        archive.update { it.include(phone+cloud,today) }
                    }
                    delay(300_000)
                }
            } finally { archive.hide() }
        }
    }
    if(archive.failed) {
        Text("Couldn’t read or save your private streak. Pull down to retry.",color=MaterialTheme.colorScheme.error)
        TextButton(onClick={ confirm=true }) { Text("Reset workout streak") }
    } else {
        val log=archive.log
        if(log==null) Text("Checking workouts…")
        else WorkoutStreakCard(WorkoutStreak(today,log.active,log.rests),log.resetThrough,reset={ confirm=true }) { day ->
            scope.launch { archive.update { it.toggleRest(day,today) } }
        }
    }
    if(confirm) AlertDialog(onDismissRequest={ confirm=false },
        title={ Text("Reset workout streak?") },
        text={ Text("Delete your workout and rest dates on this device through today. Counting resumes tomorrow. Source workouts and XP stay unchanged.") },
        confirmButton={ TextButton(onClick={
            confirm=false
            scope.launch { archive.update(reset=true) { WorkoutLog(resetThrough=today) } }
        }) { Text("Reset streak") } },
        dismissButton={ TextButton(onClick={ confirm=false }) { Text("Cancel") } })
}

private fun WorkoutDay.label()=when(this) {
    WorkoutDay.Active -> "Active"
    WorkoutDay.Rest -> "Rest"
    WorkoutDay.NoData -> "No data"
    WorkoutDay.Future -> "Upcoming"
}

@Composable internal fun WorkoutStreakCard(streak:WorkoutStreak,resetThrough:LocalDate?=null,reset:()->Unit={},toggle:(LocalDate)->Unit) {
    val c=MaterialTheme.colorScheme
    val fmt=DateTimeFormatter.ofPattern("d MMM")
    val today=streak.today
    val first=maxOf(today.minusDays(LOOKBACK),resetThrough?.plusDays(1) ?: LocalDate.MIN)
    var monday by remember(today) { mutableStateOf(streak.monday) }
    val count=streak.count
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("Workout streak",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text(when(count) {
            0 -> if(resetThrough!=null && resetThrough>=today) "Counting resumes tomorrow" else "No active days yet"
            1 -> "1 active day"
            else -> "$count active days"
        },style=MaterialTheme.typography.headlineSmall)
        Text("Private  ·  No XP",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            repeat(7) { i ->
                val day=streak.monday.plusDays(i.toLong())
                val state=streak.status(day)
                val (bg,fg)=when(state) {
                    WorkoutDay.Active -> c.primary to c.onPrimary
                    WorkoutDay.Rest -> c.tertiaryContainer to c.onTertiaryContainer
                    else -> c.surfaceVariant to c.onSurfaceVariant
                }
                Column(Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription=day.format(DateTimeFormatter.ofPattern("EEEE d MMM"))+", "+state.label()
                },horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("MTWTFSS"[i].toString(),style=MaterialTheme.typography.labelMedium)
                    Box(Modifier.fillMaxWidth().background(bg,CircleShape).heightIn(min=32.dp),contentAlignment=Alignment.Center) {
                        Text(when(state) {
                            WorkoutDay.Active -> "✓"
                            WorkoutDay.Rest -> "R"
                            WorkoutDay.NoData -> "?"
                            WorkoutDay.Future -> "–"
                        },color=fg,style=MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Text("✓ Active    R Rest    ? No data",style=MaterialTheme.typography.bodyMedium)
        Text("This week · ${streak.restsThisWeek} rest "+if(streak.restsThisWeek==1) "day" else "days")
        if(streak.gaps>0) Text("No data for ${streak.gaps} "+(if(streak.gaps==1) "day" else "days")+" since this streak began. Other workouts still count.",style=MaterialTheme.typography.bodySmall)
        Text("Two rest days per Monday–Sunday week keep the streak going. A third starts a new streak.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        Fold("Review days and mark rest") {
            Text("Workouts count on their local start date. Review the last 31 days here. Late workouts replace rest marks. Pull down to refresh.",style=MaterialTheme.typography.bodyMedium)
            if(first<=today) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                TextButton(enabled=monday>first,onClick={monday=monday.minusWeeks(1)}) { Text("Earlier") }
                Text(monday.format(fmt)+" – "+monday.plusDays(6).format(fmt),Modifier.weight(1f),style=MaterialTheme.typography.labelLarge)
                TextButton(enabled=monday<streak.monday,onClick={monday=monday.plusWeeks(1)}) { Text("Later") }
            }
            repeat(7) { i ->
                val date=monday.plusDays(i.toLong())
                if(date in first..today) {
                    val state=streak.status(date)
                    val label=date.format(DateTimeFormatter.ofPattern("EEE d MMM"))
                    FlowRow(Modifier.fillMaxWidth().heightIn(min=48.dp),horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
                        Text("$label · "+state.label(),style=MaterialTheme.typography.bodyMedium)
                        if(date<today && state!=WorkoutDay.Active) {
                            val action=if(state==WorkoutDay.Rest) "Undo rest" else "Mark rest"
                            TextButton(onClick={toggle(date)},modifier=Modifier.semantics { contentDescription="$action, $label" }) { Text(action) }
                        }
                    }
                }
            }
            Text("Workout and rest dates stay encrypted on this device until reset.",style=MaterialTheme.typography.bodySmall)
            TextButton(onClick=reset) { Text("Reset workout streak") }
        }
    }
}
