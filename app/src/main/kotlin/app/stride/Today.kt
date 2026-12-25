package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

private const val WEEK=7

internal class Lanes(val names:List<String>,val ids:List<String>,val favourite:Int=0,
    val board:Map<String,List<SharedAverage>> = emptyMap(),val unavailable:Set<String> = emptySet(),
    val loading:Boolean=false,val checked:java.time.LocalDateTime?=null,
    val refresh:()->Unit={},val pin:(String?)->Unit={},val previewLoad:Map<LocalDate,Long> = emptyMap())

/** Reads the same friend summaries as Compare. Nothing is sent. */
@Composable private fun friendLanes(model:OnlineAccount?,end:LocalDate):Lanes {
    val account=model?.session?.userId
    val ids=model?.friends.orEmpty()
    if(model==null || account==null || ids.isEmpty()) return Lanes(listOf("You"),emptyList())
    SecureScreen()
    return key(account) {
        val ctx=LocalContext.current
        val prefs=remember { ctx.getSharedPreferences("comparison_"+account,0) }
        var favourite by remember { mutableStateOf(prefs.getString("spotlight",null)) }
        DisposableEffect(prefs) {
            val listener=android.content.SharedPreferences.OnSharedPreferenceChangeListener { store,key ->
                if(key=="spotlight" || key==null) favourite=store.getString("spotlight",null)
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }
        var loaded by remember { mutableStateOf("") }
        LaunchedEffect(ids,end,model.busy) {
            val stamp=end.toString()+ids.joinToString()
            if(!model.busy && loaded!=stamp) {
                if(loaded.isNotEmpty() || model.lastBoardRead?.toLocalDate()!=end.plusDays(1) || ids.any { it !in model.summaries }) model.loadBoard()
                loaded=stamp
            }
        }
        val names=FriendBoard.displayNames(listOf("You")+ids.map { model.memberLabels[it] ?: "Friend "+it.take(6) })
        Lanes(names,ids,ids.indexOf(favourite)+1,model.summaries,model.unavailable,model.busy,model.lastBoardRead,
            refresh={ if(model.session?.userId==account && !model.busy) model.loadBoard() },
            pin={ id ->
                if(model.session?.userId==account && (id==null || id in model.friends))
                    prefs.edit().putString("spotlight",id).apply()
            })
    }
}

/** Home when [day] is false: you and your friends. Otherwise the Today page. [compare] takes a friend ID, or "" for everyone. */
@Composable internal fun Today(model:OnlineAccount?,day:Boolean=false,section:(Destination)->Unit,find:()->Unit,profile:()->Unit,compare:(String)->Unit,health:(String)->Unit,data:()->Unit,invite:(String)->Unit={},findFriends:()->Unit={compare("")}) {
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val preview=LocalInspectionMode.current
    var xp by remember { mutableStateOf<PersonalXp?>(null) }
    var failed by remember { mutableStateOf(false) }
    val revision=PrivateHealthStore.revision.intValue
    var date by remember { mutableStateOf(if(preview) LocalDate.of(2026,12,13) else LocalDate.now()) }
    var zone by remember { mutableStateOf(java.time.ZoneId.systemDefault()) }
    if(!preview) {
        LaunchedEffect(lifecycle,revision) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    xp=PrivateHealthStore(ctx).progress() ?: PersonalXp()
                    failed=false
                    awaitCancellation()
                } catch(e:CancellationException) { throw e }
                catch(e:Exception) { failed=true }
                finally { xp=null }
            }
        }
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { while(true) { zone=java.time.ZoneId.systemDefault();date=LocalDate.now(zone);delay(30000) } }
        }
    }
    val glance=healthGlance()
    if(!preview) LoadStatsOnReturn()
    if(allStats.isNotEmpty()) SecureScreen()
    val scope=rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var note by remember(date) { mutableStateOf("") }
    val end=date.minusDays(1)
    val lanes=friendLanes(model,end)
    TodayContent(date,if(preview) PersonalXp() else xp,lanes,glance.history,glance.state,failed,saving,note,find,profile,
        compare={ person -> compare(lanes.ids.getOrElse((if(person==0) lanes.favourite else person)-1) { "" }) },health,data,save={
        scope.launch {
            saving=true;note=""
            try {
                val next=PrivateHealthStore(ctx).progress(readDays(ctx,WEEK))
                if(next?.dates?.contains(date)!=true) note="No steps or sleep recorded yet today."
            } catch(e:CancellationException) { throw e }
            catch(_:SecurityException) { data() }
            catch(_:Exception) { note="Couldn’t read your health data. Check it in Health, under Data and permissions." }
            finally { saving=false }
        }
    },faceoff=if(model?.session!=null && model.friends.isNotEmpty()) {{ FaceoffCard(model,date,data) }} else null,
        waiting=if(model==null) emptyList() else invites(model.session?.userId,model.requests,model.duels,model.memberLabels,java.time.Instant.now(),model.challenges.orEmpty(),date),invite=invite,
        recap=remember(xp,glance.history,date) { WeekRecap.of(xp?.dates.orEmpty(),glance.history?.points(HealthMetric.SleepMinutes).orEmpty(),glance.history?.points(HealthMetric.Steps).orEmpty(),date) },
        faceoffs={ start -> model?.session?.userId?.let { weekTally(ctx,it,start) } ?: emptyList() },
        streak=if(preview) null else {{ PrivateWorkoutStreak(date,zone,model?.session?.userId) }},
        day=day,section=section,findFriends=findFriends,stats=if(preview || model?.session==null) null else {{ model.session?.userId?.let { SharingStatus(it) } }})
}

@Composable internal fun TodayContent(date:LocalDate,xp:PersonalXp?,lanes:Lanes,history:HealthHistory?,state:Glance,failed:Boolean=false,saving:Boolean=false,note:String="",
    find:()->Unit={},profile:()->Unit={},compare:(Int)->Unit={},health:(String)->Unit={},data:()->Unit={},save:()->Unit={},faceoff:(@Composable ()->Unit)?=null,stats:(@Composable ()->Unit)?=null,
    streak:(@Composable ()->Unit)?=null,waiting:List<Invite> = emptyList(),invite:(String)->Unit={},recap:WeekRecap?=null,faceoffs:(LocalDate)->List<Int> = { emptyList() },day:Boolean=false,section:(Destination)->Unit={},findFriends:()->Unit={compare(0)}) {
    @Composable fun Goal() {
        if(failed) Text("Saved days are unavailable. Open Health to check your progress.")
        else if(xp==null) Text("Checking saved days…")
        else WeeklyGoal(xp,date,saving,note,save)
    }
    @Composable fun Day() {
        if(history!=null) DayView(history,health)
        else Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Steps and sleep",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
            when(state) {
                Glance.Loading -> Text("Reading your records…",color=MaterialTheme.colorScheme.onSurfaceVariant)
                else -> {
                    Text(if(state==Glance.Failed) "Your health data couldn’t be read." else "Connect Google Health or Health Connect to see each day next to what’s usual for you. It stays on this phone.")
                    FilledTonalButton(onClick=data) { Text(if(state==Glance.Failed) "Check connections" else "Connect steps and sleep") }
                }
            }
        }
    }
    @Composable fun Call() { if(history!=null && HealthMetric.Steps in history.allowed) { HorizontalDivider();DayCallCard(history) } }
    SpatialToday(date,xp,lanes,history,state,find,profile,compare,health,data,findFriends,day,top={
        SubTabs(listOf("Friends","Today"),if(day) 1 else 0) { section(if(it==0) Destination.Home else Destination.Today) }
        val shown=if(day) waiting.filter { it.route=="challenges" } else waiting
        if(shown.isNotEmpty()) InviteList(shown,invite)
    }) {
        Column(Modifier.fillMaxWidth().innerGlass(24).padding(16.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
            Goal()
            HorizontalDivider()
            Day()
            if(streak!=null) { HorizontalDivider();streak() }
            if(recap!=null) { HorizontalDivider();RecapCard(recap,faceoffs(recap.start)) }
            if(stats!=null) { HorizontalDivider();stats() }
            if(faceoff!=null) Fold("Daily face-off") { faceoff() }
            Call()
        }
    }
}

private fun against(value:Long,usual:LongRange)=if(value<usual.first) "less than usual" else if(value>usual.last) "more than usual" else "about as usual"

/** [today] is still running, so its steps are never judged against a full day. */
internal fun daySentence(sleep:Long?,steps:Long?,usualSleep:LongRange?,usualSteps:LongRange?,today:Boolean):String {
    val slept=sleep?.let { "You slept "+(usualSleep?.let { u -> against(it,u) } ?: chartValue("sleep",it)) }
    val walked=steps?.let { if(today) chartValue("steps",it)+" steps so far" else "walked "+(usualSteps?.let { u -> against(it,u) } ?: chartValue("steps",it)+" steps") }
    return when {
        slept!=null && walked!=null -> slept+(if(today) ", with " else " and ")+walked+"."
        slept!=null -> "$slept."
        walked!=null -> if(today) "$walked." else "You $walked."
        else -> if(today) "Nothing recorded yet." else "Nothing was recorded this day."
    }
}

@Composable private fun DayView(history:HealthHistory,health:(String)->Unit) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val today=history.today
    val days=history.days.sortedBy { it.date }.takeLast(WEEK)
    var picked by remember(history) { mutableStateOf(today) }
    val day=days.firstOrNull { it.date==picked } ?: days.lastOrNull() ?: return
    val long=DateTimeFormatter.ofPattern("EEEE, d MMMM")
    val sleepUsual=DailyBrief.usual(history.points(HealthMetric.SleepMinutes),today)
    val stepsUsual=DailyBrief.usual(history.points(HealthMetric.Steps),today)
    val sleep=day.values[HealthMetric.SleepMinutes]
    val steps=day.values[HealthMetric.Steps]
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(if(picked==today) "So far today" else picked.format(long),Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text(daySentence(sleep,steps,sleepUsual,stepsUsual,picked==today),Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        val barMetric=if(HealthMetric.Steps in history.allowed) HealthMetric.Steps else HealthMetric.SleepMinutes
        val code=if(barMetric==HealthMetric.Steps) "steps" else "sleep"
        val peak=maxOf(1L,days.mapNotNull { it.values[barMetric] }.maxOrNull() ?: 1L)
        val grow=revealProgress(history)
        Row(Modifier.fillMaxWidth().padding(top=8.dp).selectableGroup()) {
            days.forEach { d ->
                val on=d.date==picked
                val value=d.values[barMetric]
                Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if(on) s.fill else Color.Transparent).selectable(on,role=Role.Tab) { picked=d.date }
                    .clearAndSetSemantics { selected=on;role=Role.Tab;onClick { picked=d.date;true };contentDescription=d.date.format(long)+", "+chartValue(code,value)+if(value!=null && code=="steps") " steps" else "" }.padding(vertical=6.dp),
                    horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Box(Modifier.height(74.dp),contentAlignment=Alignment.BottomCenter) {
                        if(value==null) Box(Modifier.size(12.dp,2.dp).background(c.onSurfaceVariant))
                        else Box(Modifier.width(20.dp).height((74f*value/peak*grow).coerceAtLeast(2f).dp).background(if(on) s.you else s.mute,RoundedCornerShape(topStart=4.dp,topEnd=4.dp)))
                    }
                    Text(d.date.format(DateTimeFormatter.ofPattern(if(LargeText()) "EEEEE" else "EEE")),style=MaterialTheme.typography.labelMedium,fontWeight=if(on) FontWeight.Bold else FontWeight.Medium,color=if(on) c.onSurface else c.onSurfaceVariant)
                }
            }
        }
        Text(if(code=="steps") "Bars show steps" else "Bars show sleep",style=MaterialTheme.typography.labelMedium,color=c.onSurfaceVariant)
        if(HealthMetric.SleepMinutes in history.allowed) DayStat("sleep",sleep,sleepUsual,false) { health("sleep") }
        if(history.allowed.size==2) HorizontalDivider()
        if(HealthMetric.Steps in history.allowed) DayStat("steps",steps,stepsUsual,picked==today) { health("steps") }
    }
}

@Composable private fun DayStat(code:String,value:Long?,usual:LongRange?,partial:Boolean,click:()->Unit) {
    val c=MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().clickable(onClickLabel="Open history",onClick=click).semantics(mergeDescendants=true) {}.padding(vertical=10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
            Text(if(code=="sleep") "Sleep" else "Steps",style=MaterialTheme.typography.titleMedium)
            Text(if(value==null) "No record" else chartValue(code,value),style=if(value==null) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.displaySmall,fontWeight=if(value==null) FontWeight.Normal else FontWeight.SemiBold)
        }
        Ruler(code,value,usual=usual)
        Text(if(usual==null) "Your usual range appears after ${DailyBrief.USUAL_DAYS} recorded days" else (if(partial) "So far. A full day is usually " else "Usually ")+chartValue(code,usual.first)+" to "+chartValue(code,usual.last),
            style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
    }
}
