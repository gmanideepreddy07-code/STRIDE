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
private const val LANES=6
/** Tablets use the width instead of a centred phone column. */
private val WIDE=1200.dp

/** [person] is a position in the names list, where 0 is you. */
internal data class News(val person:Int,val stat:Int,val value:String)
internal class Lanes(val names:List<String>,val ids:List<String>,val xp:List<SharedAverage?>,val missing:List<String>,val favourite:Int,val news:List<News>)

/** Reads the same friend summaries as Compare. Nothing is sent. */
@Composable private fun friendLanes(model:OnlineAccount?,own:SharedAverage?,end:LocalDate):Lanes {
    val account=model?.session?.userId
    val ids=model?.friends.orEmpty()
    if(model==null || account==null || ids.isEmpty()) return Lanes(listOf("You"),emptyList(),listOf(own),listOf("No saved days"),0,emptyList())
    SecureScreen()
    return key(account) {
        val ctx=LocalContext.current
        val prefs=remember { ctx.getSharedPreferences("comparison_"+account,0) }
        var loaded by remember { mutableStateOf("") }
        LaunchedEffect(ids,end,model.busy) {
            val stamp=end.toString()+ids.joinToString()
            if(!model.busy && loaded!=stamp) {
                if(loaded.isNotEmpty() || model.lastBoardRead==null || ids.any { it !in model.summaries }) model.loadBoard()
                loaded=stamp
            }
        }
        var fresh by remember(end) { mutableStateOf<Map<String,Set<String>>>(emptyMap()) }
        LaunchedEffect(end,model.lastBoardRead) {
            if(model.lastBoardRead!=null && model.unavailable.isEmpty()) fresh=checkChanges(ctx,account,WEEK,end.toString(),model.summaries,markSeen=false)
        }
        fun row(code:String)=FriendBoard.matching(ids,model.summaries,code,WEEK,end.toString())
        val xp=row("xp")
        val names=FriendBoard.displayNames(listOf("You")+ids.map { model.memberLabels[it] ?: "Friend "+it.take(6) })
        val news=metrics.indices.flatMap { i ->
            val code=metrics[i].first
            val rows=row(code)
            fresh[code].orEmpty().mapNotNull { id -> rows[id]?.let { News(ids.indexOf(id)+1,i,label(code,it.value)) } }
        }.filter { it.person>0 }
        Lanes(names,ids,listOf(own)+ids.map { xp[it] },
            listOf("No saved days")+ids.map { if(it in model.summaries) "Not shared" else if(model.busy) "Loading" else "Refresh needed" },
            ids.indexOf(prefs.getString("spotlight",null))+1,news)
    }
}

/** [compare] takes a friend ID, or "" for everyone. */
@Composable internal fun Today(model:OnlineAccount?,find:()->Unit,profile:()->Unit,compare:(String)->Unit,health:(String)->Unit,data:()->Unit,invite:(String)->Unit={}) {
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val preview=LocalInspectionMode.current
    var xp by remember { mutableStateOf<PersonalXp?>(null) }
    var failed by remember { mutableStateOf(false) }
    val revision=PrivateHealthStore.revision.intValue
    var date by remember { mutableStateOf(if(preview) LocalDate.of(2026,12,13) else LocalDate.now()) }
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
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { while(true) { date=LocalDate.now();delay(30000) } }
        }
    }
    val glance=healthGlance()
    if(!preview) LaunchedEffect(lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { loadStats(ctx) } }
    if(allStats.isNotEmpty()) SecureScreen()
    val scope=rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var note by remember(date) { mutableStateOf("") }
    val end=date.minusDays(1)
    val lanes=friendLanes(model,xp?.let { FriendBoard.xpSummary(it,WEEK,end) },end)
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
        waiting=if(model==null) emptyList() else invites(model.session?.userId,model.requests,model.duels,model.memberLabels,java.time.Instant.now()),invite=invite,
        recap=remember(xp,glance.history,date) { WeekRecap.of(xp?.dates.orEmpty(),glance.history?.points(HealthMetric.SleepMinutes).orEmpty(),glance.history?.points(HealthMetric.Steps).orEmpty(),date) },
        faceoffs={ start -> model?.session?.userId?.let { weekTally(ctx,it,start) } ?: emptyList() },
        stats=if(preview) null else {{ HomeStats(model,glance.history,lanes.favourite,lanes.names,lanes.ids,date,health) }})
}

@Composable internal fun TodayContent(date:LocalDate,xp:PersonalXp?,lanes:Lanes,history:HealthHistory?,state:Glance,failed:Boolean=false,saving:Boolean=false,note:String="",
    find:()->Unit={},profile:()->Unit={},compare:(Int)->Unit={},health:(String)->Unit={},data:()->Unit={},save:()->Unit={},faceoff:(@Composable ()->Unit)?=null,stats:(@Composable ()->Unit)?=null,
    waiting:List<Invite> = emptyList(),invite:(String)->Unit={},recap:WeekRecap?=null,faceoffs:(LocalDate)->List<Int> = { emptyList() }) {
    Track(lanes,find,profile,compare)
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
    BoxWithConstraints(Modifier.widthIn(max=WIDE).padding(horizontal=20.dp,vertical=20.dp)) {
        val two=maxWidth>=760.dp && !LargeText()
        Column(verticalArrangement=Arrangement.spacedBy(20.dp)) {
            if(waiting.isNotEmpty()) InviteList(waiting,invite)
            if(two) Row(horizontalArrangement=Arrangement.spacedBy(32.dp)) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(20.dp)) { Goal();Call() }
                Column(Modifier.weight(1f)) { Day() }
            } else { Goal();HorizontalDivider();Day() }
            if(recap!=null) { HorizontalDivider();RecapCard(recap,faceoffs(recap.start)) }
            if(stats!=null) { HorizontalDivider();stats() }
            if(faceoff!=null) { HorizontalDivider();faceoff() }
            if(!two) Call()
            if(lanes.news.isNotEmpty()) { HorizontalDivider();FriendNews(lanes,compare) }
        }
    }
}

@Composable private fun FriendNews(lanes:Lanes,compare:(Int)->Unit) {
    Column {
        Text("New from friends",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        lanes.news.take(4).forEach { item ->
            Row(Modifier.fillMaxWidth().clickable { compare(item.person) }.heightIn(min=64.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(40.dp).background(LocalStrideColors.current.fill,CircleShape).clearAndSetSemantics {},contentAlignment=Alignment.Center) {
                    Text(initial(lanes.names[item.person]),style=MaterialTheme.typography.titleMedium)
                }
                Column(Modifier.weight(1f)) {
                    Text(lanes.names[item.person]+" shared "+nameFor(item.stat).replaceFirstChar { if(item.stat==3) it else it.lowercaseChar() },style=MaterialTheme.typography.titleMedium)
                    Text(item.value+(if(metrics[item.stat].first=="xp") " in 7 days" else " a day, last 7 days"),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Chevron()
            }
        }
    }
}

/** A lane per person and a mark per saved day. Only saved days are ranked, never health readings. */
@Composable private fun Track(lanes:Lanes,find:()->Unit,profile:()->Unit,compare:(Int)->Unit) {
    val red=LocalStrideColors.current.track
    val line=Color.White.copy(.66f)
    // You always keep a lane, even when more than six people have results.
    val order=lanes.names.indices.sortedByDescending { lanes.xp[it]?.value ?: -1 }
    val shown=order.take(LANES).let { if(0 in it) it else it.dropLast(1)+0 }
    Box(Modifier.fillMaxWidth().background(red),contentAlignment=Alignment.TopCenter) { Column(Modifier.widthIn(max=WIDE).padding(bottom=18.dp)) {
        Row(Modifier.fillMaxWidth().padding(start=20.dp,end=8.dp),verticalAlignment=Alignment.CenterVertically) {
            Wordmark(Modifier.weight(1f),Color.White)
            IconAction(10,"Find anything",Color.White,click=find)
            IconAction(4,"Your profile and settings",Color.White,click=profile)
        }
        Text(FriendBoard.lead(lanes.names,lanes.xp.map { it?.value }),Modifier.padding(horizontal=20.dp).padding(top=8.dp).semantics { heading() },color=Color.White,style=MaterialTheme.typography.headlineLarge)
        Text("Days saved in the last 7, 50 XP each",Modifier.padding(horizontal=20.dp).padding(top=2.dp,bottom=14.dp),color=Color.White,style=MaterialTheme.typography.bodySmall)
        HorizontalDivider(color=line,thickness=1.5.dp)
        shown.forEach { i ->
            val score=lanes.xp[i]?.value
            val days=(score ?: 0)/PersonalXp.DAILY.toInt()
            val move=revealProgress("lane"+lanes.names[i]+score)
            val name=lanes.names[i]
            val words=if(score==null) "$name, ${lanes.missing[i]}" else "$name, $days of 7 days, $score XP"
            Row(Modifier.fillMaxWidth().clickable(onClickLabel=if(i==0) "Compare" else "Compare with $name") { compare(i) }
                .clearAndSetSemantics { contentDescription=words;role=Role.Button;onClick { compare(i);true } }.padding(horizontal=20.dp).heightIn(min=48.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Text(name,Modifier.width(64.dp*LocalDensity.current.fontScale.coerceIn(1f,1.6f)),color=Color.White,style=MaterialTheme.typography.titleSmall,maxLines=1,overflow=TextOverflow.Ellipsis)
                Lane(days,score!=null,i==0,if(i==0) "" else initial(name),move,Modifier.weight(1f))
                Text(score?.toString() ?: "–",Modifier.width(36.dp*LocalDensity.current.fontScale.coerceAtLeast(1f)),color=Color.White,style=MaterialTheme.typography.titleMedium,textAlign=TextAlign.End)
            }
            HorizontalDivider(color=line,thickness=1.5.dp)
        }
        if(lanes.ids.isEmpty()) FilledTonalButton(onClick={compare(0)},modifier=Modifier.padding(start=20.dp,top=16.dp)) { Text("Run it with friends") }
        else if(order.size>shown.size) TextButton(onClick={compare(0)},modifier=Modifier.padding(start=8.dp)) { Text("See all ${lanes.ids.size} friends",color=Color.White) }
    } }
}

@Composable private fun Lane(days:Int,shared:Boolean,me:Boolean,letter:String,move:Float,modifier:Modifier) {
    val red=LocalStrideColors.current.track
    BoxWithConstraints(modifier.height(48.dp)) {
        val disc=26.dp
        val length=maxWidth-disc
        Canvas(Modifier.matchParentSize()) {
            val start=disc.toPx()/2
            val step=(size.width-2*start)/7
            for(n in 0..7) drawLine(Color.White.copy(if(n==7) 1f else .36f),Offset(start+n*step,0f),Offset(start+n*step,size.height),(if(n==7) 3.dp else 1.5.dp).toPx())
            if(days>0) drawLine(Color.White,Offset(start,center.y),Offset(start+step*days*move,center.y),3.dp.toPx())
        }
        if(shared) Box(Modifier.align(Alignment.CenterStart).offset(x=length*(days/7f*move)).size(disc).background(Color.White,CircleShape)
            .then(if(me) Modifier.padding(2.5.dp).background(Color(0xFF141414),CircleShape) else Modifier),contentAlignment=Alignment.Center) {
            if(!me) Text(letter,color=red,fontSize=with(LocalDensity.current) { 13.dp.toSp() },lineHeight=with(LocalDensity.current) { 14.dp.toSp() },fontWeight=FontWeight.Bold)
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
    val day=days.first { it.date==picked }
    val long=DateTimeFormatter.ofPattern("EEEE, d MMMM")
    val sleepUsual=DailyBrief.usual(history.points(HealthMetric.SleepMinutes),today)
    val stepsUsual=DailyBrief.usual(history.points(HealthMetric.Steps),today)
    val sleep=day.values[HealthMetric.SleepMinutes]
    val steps=day.values[HealthMetric.Steps]
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(if(picked==today) "Today" else picked.format(long),Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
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
