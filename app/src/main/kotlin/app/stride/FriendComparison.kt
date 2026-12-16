package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.*
import kotlinx.coroutines.*
import java.time.*

internal suspend fun snapshot(ctx:android.content.Context,key:String,span:Int,end:LocalDate,series:((List<Pair<LocalDate,Long?>>)->Unit)?=null):SharedAverage? {
    val zone=ZoneId.systemDefault()
    val dates=(0 until span).map { end.minusDays(it.toLong()) }
    if(key=="xp") {
        val ledger=PrivateHealthStore(ctx).progress() ?: return null
        return FriendBoard.xpSummary(ledger,span,end)
    }
    val client=HealthConnectClient.getOrCreate(ctx)
    val permission=HealthPermission.getReadPermission(recordFor(key))
    suspend fun checkAccess() {
        if(permission !in client.permissionController.getGrantedPermissions()) throw SecurityException()
    }
    checkAccess()
    val daily=dates.map { date ->
        currentCoroutineContext().ensureActive()
        val range=TimeRangeFilter.between(date.atStartOfDay(zone).toInstant(),date.plusDays(1).atStartOfDay(zone).toInstant())
        when(key) {
            "sleep" -> client.aggregate(AggregateRequest(setOf(SleepSessionRecord.SLEEP_DURATION_TOTAL),range))[SleepSessionRecord.SLEEP_DURATION_TOTAL]?.toMinutes()
            "exercise" -> client.aggregate(AggregateRequest(setOf(ExerciseSessionRecord.EXERCISE_DURATION_TOTAL),range))[ExerciseSessionRecord.EXERCISE_DURATION_TOTAL]?.toMinutes()
            "pulse" -> client.aggregate(AggregateRequest(setOf(RestingHeartRateRecord.BPM_AVG),range))[RestingHeartRateRecord.BPM_AVG]?.toLong()
            else -> client.extraValue(key,date,zone)
        }
    }
    checkAccess()
    series?.invoke(dates.zip(daily).asReversed())
    val (value,n)=CompareStats.average(daily) ?: return null
    return SharedAverage(key,span,end.toString(),value,n)
}

internal fun label(key:String,n:Int)=when(key) {
    "sleep",in stages->CompareStats.sleepLabel(n)
    "exercise"->"$n min"
    "pulse","bpm"->"$n bpm"
    "steps"->"$n steps"
    "distance"->"%.2f km".format(n/1000.0)
    "floors"->"$n floors"
    "oxygen"->"$n%"
    "hrv"->"$n ms"
    "resp"->"$n breaths/min"
    "vo2"->"$n mL/kg/min"
    "load"->"$n pts"
    in zones->"$n min"
    else->"$n XP"
}

private data class Line(val name:String,val sample:SharedAverage?,val status:String="Not shared")

internal val metrics=listOf("sleep" to "Sleep","exercise" to "Exercise","pulse" to "Pulse","xp" to "XP",
    "deep" to "Deep sleep","light" to "Light sleep","rem" to "REM sleep","awake" to "Awake time",
    "steps" to "Steps","distance" to "Distance","floors" to "Floors",
    "load" to "Cardio load estimate","z1" to "Zone 1","z2" to "Zone 2","z3" to "Zone 3","z4" to "Zone 4","z5" to "Zone 5",
    "bpm" to "Heart rate","hrv" to "HRV","oxygen" to "Oxygen saturation","resp" to "Breathing rate","vo2" to "VO₂ max")
private val periods=listOf(1,7,30)
/** Your own result, as last sent to a friend, when every copy agrees. */
internal fun OnlineAccount.sharedByMe(code:String,span:Int,end:LocalDate)=summaries.values.flatten()
    .filter { it.self && it.metric==code && it.days==span && it.date==end.toString() }.distinct().singleOrNull()

@Composable private fun ComparisonCard(metric:String,title:String,period:String,lines:List<Line>) {
    val places=if(metric=="xp") FriendBoard.xpPlaces(lines.map { it.sample?.value }) else emptyList()
    val standings=lines.mapIndexed { i,line ->
        val rank=places.getOrNull(i)
        i to (if(rank==null) line else line.copy(name="#$rank  "+line.name))
    }.sortedByDescending { if(metric=="xp") it.second.sample?.value else null }
    val peak=maxOf(1,lines.maxOfOrNull { it.sample?.value ?: 0 } ?: 0)
    val t=revealProgress(listOf(metric,period))
    val c=MaterialTheme.colorScheme
    val theme=app.stride.design.LocalStrideTheme.current
    val series=theme.series
    val soft=c.onSurfaceVariant
    Surface(shape=MaterialTheme.shapes.large,color=c.surface,contentColor=c.onSurface,
        border=BorderStroke(1.dp,c.outlineVariant)) {
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(series[0].copy(.07f),Color.Transparent,series[1].copy(.04f))))) {
            Box(Modifier.fillMaxWidth()) {
                SportPhoto(true,Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(.93f),Color.Black.copy(.54f)))))
                Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    CoverTitle(title.uppercase(),size=30)
                    Text(period,style=MaterialTheme.typography.bodyMedium,color=Color.White)
                }
            }
            Column(Modifier.padding(horizontal=19.dp,vertical=20.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
                standings.forEach { (index,line) ->
                    val color=if(index==0) series.first() else series[1+(index-1)%3]
                    val row=line.sample
                    val value=row?.let { label(metric,it.value) } ?: line.status
                    Column(Modifier.fillMaxWidth().semantics(mergeDescendants=true) {},verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                            Text(line.name,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
                            Text(value,Modifier.weight(1f),textAlign=androidx.compose.ui.text.style.TextAlign.End,color=if(row==null) soft else color,
                                fontSize=if(row==null) 14.sp else 20.sp,fontWeight=FontWeight.Bold)
                        }
                        Canvas(Modifier.fillMaxWidth().height(8.dp)) {
                            val r=androidx.compose.ui.geometry.CornerRadius(size.height/2)
                            drawRoundRect(c.onSurface.copy(.12f),cornerRadius=r)
                            val w=t*size.width*(row?.value ?: 0)/peak
                            if(w>0) drawRoundRect(Brush.horizontalGradient(listOf(color.copy(.56f),color)),
                                size=androidx.compose.ui.geometry.Size(w,size.height),cornerRadius=r)
                        }
                        if(row!=null && metric!="xp" && row.days>1)
                            Text("${row.samples} of ${row.days} days recorded",style=MaterialTheme.typography.bodySmall,color=soft)
                    }
                }
            }
        }
    }
}

@Composable fun ComparisonPreview() {
    val raw=listOf(455,42,62,250,74,265,116,24,8234,5420,12,64,22,12,6,0,0,78,48,97,15,43)
    val values=raw.mapIndexed { i,v -> listOf(100,92,106,88).mapIndexed { n,factor ->
        val value=when(i) {
            3 -> listOf(250,300,250,150)[n]
            19 -> listOf(97,98,96,97)[n]
            else -> v*factor/100
        }
        SharedAverage(metrics[i].first,7,"",value,7,n==0)
    } }
    Text("Last 7 days · Fictional data",style=MaterialTheme.typography.bodyMedium)
    var focus by rememberSaveable { mutableIntStateOf(1) }
    AllStats(listOf("You","Maya","Alex","Noah"),values,7,sample=true,focus=focus,choose={focus=it},previous=200,changes=mapOf("sleep" to listOf("Maya"),"steps" to listOf("Alex"))) {}
}

@Composable private fun SharePreference(enabled:Boolean, count:Int, busy:Boolean, change:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min=56.dp).toggleable(enabled,enabled=!busy,role=Role.Switch,onValueChange=change),
        verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end=8.dp)) {
            Text("Auto-share with all friends ($count)",style=MaterialTheme.typography.titleMedium)
            Text("Opening a stat or changing its period sends that result, date and recorded-day count to every accepted friend, including new friends. Turn off to stop future shares.",
                style=MaterialTheme.typography.bodySmall)
        }
        Switch(enabled,null,enabled=!busy)
    }
}

@Composable private fun CompareTitle(action:String,click:()->Unit) {
    FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Text("Compare",Modifier.padding(end=8.dp).semantics { heading() },style=MaterialTheme.typography.headlineLarge)
        FilledTonalButton(onClick=click,modifier=Modifier.heightIn(min=48.dp)) { Text(action) }
    }
}

/** [open] is the chosen friend, or "" for everyone. Null opens the saved favourite. */
@Composable fun FriendComparison(model:OnlineAccount,health:()->Unit,requests:()->Unit,open:String?=null,choose:(String)->Unit={},challenges:()->Unit={},duel:(String)->Unit={},groups:()->Unit={},friends:()->Unit) {
    val ctx=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    var active by remember { mutableStateOf(false) }
    DisposableEffect(lifecycle) {
        val observer=LifecycleEventObserver { _,event ->
            if(event==Lifecycle.Event.ON_RESUME) active=true
            if(event==Lifecycle.Event.ON_PAUSE) active=false
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    SecureScreen()
    if(!active && !androidx.compose.ui.platform.LocalInspectionMode.current) return
    val account=model.session?.userId
    if(account==null || model.friends.isEmpty()) {
        CompareTitle("Challenges",challenges)
        val signedIn=account!=null
        if(model.busy) { LinearProgressIndicator(Modifier.fillMaxWidth()); return }
        val incoming=model.requests.count { it.receiver==account }
        if(!signedIn) PhotoHeader("MOVE TOGETHER",track=true)
        Text(when {
            !signedIn -> "Sign in to find your friends, invitations and shared results. Health access is separate."
            model.profile==null -> "Your profile couldn’t load. Try again."
            incoming>0 -> "You have $incoming pending friend requests."
            else -> "Add a friend to start comparing."
        })
        if(signedIn && model.profile!=null) {
            if(incoming>0) Button(onClick=requests) { Text("Review requests ($incoming)") }
            FriendPass(model)
            var username by remember(account) { mutableStateOf("") }
            var confirm by remember { mutableStateOf(false) }
            OutlinedTextField(username,{username=FriendBoard.inviteId(it) ?: it.trim().removePrefix("@").take(64)},singleLine=true,
                label={Text("Friend ID or invite link")},modifier=Modifier.fillMaxWidth())
            Button(onClick={confirm=true},enabled=FriendBoard.inviteId(username)!=null && username!=model.profile?.username,modifier=Modifier.fillMaxWidth().heightIn(min=50.dp)) { Text("Send friend request") }
            if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Send request to @"+username+"?")},
                confirmButton={TextButton(onClick={confirm=false;model.sendRequest(username)}) { Text("Send") }},
                dismissButton={TextButton(onClick={confirm=false}) { Text("Cancel") }})
            if(incoming==0) TextButton(onClick=requests) { Text("View requests") }
        } else if(signedIn) {
            Button(onClick=model::refresh) { Text("Retry profile setup") }
        } else {
            GoogleEntry(model)
            TextButton(onClick=friends) { Text("More sign-in options") }
        }
        model.message?.let { Text(it) }
        HorizontalDivider()
        Fold("View example") { ComparisonPreview() }
        return
    }
    key(account) {
        val prefs=remember(account) { ctx.getSharedPreferences("comparison_"+account,android.content.Context.MODE_PRIVATE) }
        var index by rememberSaveable { mutableIntStateOf(prefs.getInt("metric",0).coerceIn(0,metrics.lastIndex)) }
        var span by rememberSaveable { mutableIntStateOf(prefs.getInt("period",7).takeIf { it in periods } ?: 7) }
        val (metric,title)=metrics[index]
        var end by remember { mutableStateOf(LocalDate.now().minusDays(1)) }
        LaunchedEffect(Unit) { while(true) { delay(30000);end=LocalDate.now().minusDays(1) } }
        val ids=model.friends
        fun name(id:String)=model.memberLabels[id] ?: "Friend "+id.take(6)
        var requested by remember(ids,end) { mutableStateOf(false) }
        LaunchedEffect(ids,model.busy,end) {
            if(!requested && !model.busy) { requested=true;model.loadBoard() }
        }
        val scroll=LocalPageScroll.current
        var returnOffset by rememberSaveable { mutableIntStateOf(0) }
        var detail by rememberSaveable { mutableStateOf(false) }
        var restoring by remember { mutableStateOf(false) }
        var autoShare by remember { mutableStateOf(prefs.getBoolean("autoShareOpened",false)) }
        var publishNext by remember { mutableStateOf(false) }
        var pins by remember { mutableStateOf(prefs.getStringSet("pins",emptySet()).orEmpty().toSet()) }
        var sendPins by remember { mutableStateOf(prefs.getBoolean("sendPins",false)) }
        fun setSendPins(enabled:Boolean) {
            sendPins=enabled
            prefs.edit().putBoolean("sendPins",enabled).apply()
        }
        fun updatePins(next:Set<String>) {
            setSendPins(false)
            pins=next
            prefs.edit().putStringSet("pins",next).apply()
        }
        fun setSharing(enabled:Boolean) {
            autoShare=enabled
            if(!enabled) {publishNext=false;setSendPins(false)}
            prefs.edit().putBoolean("autoShareOpened",enabled).apply()
        }
        fun closeDetail() { publishNext=false; restoring=true; detail=false }
        LaunchedEffect(detail) {
            if(detail) scroll?.scrollTo(0)
            else if(restoring) { scroll?.scrollTo(returnOffset); restoring=false }
        }
        val mineByStat=remember(end) { mutableStateMapOf<Pair<String,Int>,SharedAverage>() }
        val statuses=remember(end) { mutableStateMapOf<Pair<String,Int>,String>() }
        val brief=remember(end,span,pins) { mutableStateMapOf<String,DayContrast>() }
        var refresh by remember { mutableIntStateOf(0) }
        var syncing by remember { mutableStateOf(false) }
        var previousWeek by remember(end) { mutableStateOf<Int?>(null) }
        val xpRevision=PrivateHealthStore.revision.intValue
        LaunchedEffect(xpRevision,end) {
            if(xpRevision>0) {
                val ledger=try { PrivateHealthStore(ctx).progress() } catch(e:CancellationException) { throw e } catch(_:Exception) { null }
                for(period in periods) {
                    val k="xp" to period
                    val row=ledger?.let { FriendBoard.xpSummary(it,period,end) }
                    if(row==null) { mineByStat.remove(k);statuses[k]="No saved days" }
                    else { mineByStat[k]=row;statuses.remove(k) }
                }
            }
        }
        LaunchedEffect(span,end,pins,refresh,ids,sendPins) {
            syncing=true
            try {
                val pending=mutableListOf<SharedAverage>()
                val selected=metrics.map { it.first }.filter { it in pins || it=="xp" }
                for(code in selected) {
                    val k=code to span
                    statuses[k]="Reading…"
                    mineByStat.remove(k)
                    try {
                        brief.remove(code)
                        val row=snapshot(ctx,code,span,end) { days ->
                            DailyBrief.day(days,end)?.let { brief[code]=it }
                        }
                        if(row==null) statuses[k]=if(code=="xp") "No saved days" else "No records"
                        else {
                            statuses.remove(k)
                            mineByStat[k]=row
                            if(code in pins) pending.add(row)
                        }
                    } catch(e:CancellationException) { throw e }
                    catch(e:SecurityException) { statuses[k]="Allow access" }
                    catch(e:Exception) { statuses[k]="Check Health" }
                }
                if(span==7) previousWeek=try { PrivateHealthStore(ctx).progress()?.let { FriendBoard.xpSummary(it,7,end.minusDays(7))?.value } }
                    catch(e:CancellationException) { throw e } catch(e:Exception) { null }
                if(sendPins && pending.isNotEmpty()) {
                    while(model.busy) delay(100)
                    currentCoroutineContext().ensureActive()
                    if(active && model.session?.userId==account && sendPins) {
                        val job=model.sendSelected(account,ids,pending) { active && sendPins && model.session?.userId==account }
                        try { job?.join() } finally { job?.cancel() }
                    }
                }
            } finally { syncing=false }
        }
        @Composable fun ManageShares() {
            var revoke by remember(ids) { mutableStateOf<String?>(null) }
            val mine=ids.associateWith { id -> model.summaries[id].orEmpty().filter { it.self } }.filterValues { it.isNotEmpty() }
            if(mine.isNotEmpty()) Fold("Manage sharing ("+mine.size+")") {
                mine.forEach { (id,items) ->
                    Text(name(id),style=MaterialTheme.typography.titleMedium)
                    items.forEach { item ->
                        Text((metrics.firstOrNull { it.first==item.metric }?.second ?: item.metric)+" · "+label(item.metric,item.value)+" · "+item.days+"d ending "+item.date)
                    }
                    TextButton(onClick={revoke=id},enabled=!model.busy) { Text("Remove my shares for "+name(id)) }
                }
            }
            revoke?.let { id ->
                AlertDialog(onDismissRequest={revoke=null},title={Text("Stop sharing with "+name(id)+"?")},
                    text={Text("Remove all your summaries for this friend and turn off automatic sharing. Your private records stay on this phone.")},
                    confirmButton={TextButton(onClick={revoke=null;setSharing(false);model.removeShares(id)},enabled=!model.busy){Text("Remove all")}},
                    dismissButton={TextButton(onClick={revoke=null}){Text("Cancel")}})
            }
        }
        val changes=remember(end,ids) { mutableStateMapOf<Int,Map<String,Set<String>>>() }
        LaunchedEffect(span,end,model.lastBoardRead,ids) {
            if(model.lastBoardRead!=null && !model.busy && ids.all { it in model.summaries } && model.unavailable.isEmpty()) {
                changes[span]=checkChanges(ctx,account,span,end.toString(),model.summaries)
            }
        }
        var options by rememberSaveable { mutableStateOf(false) }
        var favorite by remember(account) { mutableStateOf(prefs.getString("spotlight",null)) }
        val focus=ids.indexOf(open?.takeIf { it.isEmpty() || it in ids } ?: favorite)+1
        if(!detail) {
            CompareTitle(if(options) "Close" else "Options") { options=!options }
            val dateFormat=java.time.format.DateTimeFormatter.ofPattern("d MMM")
            val dates=if(span==1) end.format(dateFormat) else end.minusDays(span-1L).format(dateFormat)+" – "+end.format(dateFormat)
            var tools by remember(options) { mutableIntStateOf(0) }
            if(options) FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(2.dp)) {
                TextButton(onClick={refresh++;model.loadBoard()},enabled=!model.busy && !syncing) { Text(if(syncing || model.busy) "Checking…" else "Refresh") }
                TextButton(onClick={tools=if(tools==1) 0 else 1}) { Text(if(tools==1) "Done" else "Choose stats") }
                TextButton(onClick={tools=if(tools==2) 0 else 2}) { Text(if(tools==2) "Done" else if(autoShare || sendPins) "Sharing on" else "Sharing") }
            }
            val time=model.lastBoardRead?.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
            if(model.busy || syncing) LinearProgressIndicator(Modifier.fillMaxWidth())
            model.message?.let { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite }) }
            val board=remember(ids,model.summaries,span,end,mineByStat.toMap(),statuses.toMap()) {
                metrics.map { (code,_) ->
                    val peers=FriendBoard.matching(ids,model.summaries,code,span,end.toString())
                    val mine=mineByStat[code to span] ?: if((code to span) in statuses) null else model.sharedByMe(code,span,end)
                    listOf(mine)+ids.map { peers[it] }
                }
            }
            if(tools==1) {
                Text("${pins.size} of 6 pinned · Refreshes from this phone when Compare or Home opens. XP uses saved days.")
                FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    metrics.forEach { (code,title) ->
                        FilterChip(selected=code in pins,onClick={
                            updatePins(if(code in pins) pins-code else pins+code)
                        },enabled=code in pins || pins.size<6,label={Text(title)})
                    }
                }
                TextButton(onClick=health) { Text("Manage Health access") }
            }
            if(tools==2) {
                TextButton(onClick=friends) { Text("Add a friend") }
                SharePreference(autoShare,ids.size,model.busy,::setSharing)
                if(pins.isNotEmpty()) Row(Modifier.fillMaxWidth().heightIn(min=56.dp).toggleable(sendPins,role=Role.Switch,onValueChange=::setSendPins)) {
                    Column(Modifier.weight(1f)) {
                        Text("Share pinned results on refresh",style=MaterialTheme.typography.titleMedium)
                        Text("Send "+metrics.filter { it.first in pins }.joinToString { it.second }+" for the selected period, date and day counts to all "+ids.size+" friends, including future friends. Runs now, on opening Compare, refreshing and when the date or period changes. Changing pins turns this off.",style=MaterialTheme.typography.bodySmall)
                    }
                    Switch(sendPins,null)
                }
                if(autoShare || sendPins) TextButton(onClick={setSharing(false)}) { Text("Pause all automatic sharing") }
                ManageShares()
            }
            val status=metrics.map { (code,_) ->
                listOf(statuses[code to span] ?: "Tap to read")+ids.map { id ->
                    val old=model.summaries[id]?.find { !it.self && it.days==span && it.metric==code }
                    when {
                        id in model.unavailable -> "Refresh needed"
                        id !in model.summaries -> if(model.busy) "Loading…" else "Refresh needed"
                        old!=null -> "Through "+old.date
                        else -> "Not shared"
                    }
                }
            }
            AllStats(listOf("You")+ids.map { name(it) },board,span,focus=focus,choose={ choose(ids.getOrNull(it-1).orEmpty()) },
                favourite=ids.indexOf(favorite)+1,
                between={
                    SectionPicker(listOf("Yesterday","7 days","30 days"),periods.indexOf(span)) {
                        span=periods[it]
                        prefs.edit().putInt("period",span).apply()
                    }
                    Text(listOfNotNull(dates,time?.takeIf { !model.busy }?.let { "Checked $it" },if(autoShare || sendPins) "Sharing on" else "Sharing off").joinToString(" · "),
                        style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    if(pins.isEmpty()) {
                        OutlinedButton(onClick={updatePins(setOf("steps","sleep"))},enabled=!syncing && !model.busy,
                            modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
                            Text("Pin steps and sleep · Read on opening")
                        }
                        Text("Uses allowed data on this phone. Pinning does not share it.",style=MaterialTheme.typography.bodySmall)
                    }
                },
                actions={ pos ->
                    val friend=ids.getOrNull(pos-1)
                    if(friend!=null) Button(onClick={duel(friend)},modifier=Modifier.heightIn(min=48.dp)) { Text("Challenge "+FriendBoard.displayNames(listOf(name(friend))).first()) }
                    else {
                        Button(onClick=groups,modifier=Modifier.heightIn(min=48.dp)) { Text("Group challenges") }
                        FilledTonalButton(onClick={duel("")},modifier=Modifier.heightIn(min=48.dp)) { Text("1-on-1 challenges") }
                    }
                },follow={ pos ->
                choose(ids.getOrNull(focus-1).orEmpty())
                favorite=ids.getOrNull(pos-1)
                prefs.edit().putString("spotlight",favorite).apply()
            },pinned=pins,brief=brief,missing=status,previous=previousWeek,changes=changes[span].orEmpty().mapValues { (_,updated) -> updated.map { name(it) } }) {
                returnOffset=scroll?.value ?: 0
                publishNext=autoShare
                index=it
                prefs.edit().putInt("metric",it).apply()
                detail=true
            }
            TextButton(onClick=friends) { Text("Add a friend") }
            return
        }
        androidx.activity.compose.BackHandler { closeDetail() }
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick=::closeDetail) { Text("← All stats") }
            TextButton(onClick={updatePins(if(metric in pins) pins-metric else pins+metric)},
                enabled=!syncing && !model.busy && (metric in pins || pins.size<6)) {
                Text(when { metric in pins -> "Unpin $title"; pins.size>=6 -> "6 of 6 pinned"; else -> "Pin $title" })
            }
        }
        if(sendPins) Text("Changing pins pauses automatic sharing of pinned results.",style=MaterialTheme.typography.bodySmall)
        key(metric,span,end) {
            val rows=FriendBoard.matching(ids,model.summaries,metric,span,end.toString())
            var local by remember { mutableStateOf(mineByStat[metric to span]) }
            var note by remember { mutableStateOf("") }
            var loading by remember { mutableStateOf(false) }
            var sharing by remember(ids) { mutableStateOf(false) }
            val scope=rememberCoroutineScope()
            val access=remember { ctx.getSharedPreferences("compare_access",android.content.Context.MODE_PRIVATE) }
            val permissionKey=account+"_"+metric
            var auto by remember { mutableStateOf(access.getBoolean(permissionKey,false)) }
            var pendingSample by remember(ids) { mutableStateOf<SharedAverage?>(null) }
            LaunchedEffect(pendingSample,model.busy,autoShare) {
                val sample=pendingSample ?: return@LaunchedEffect
                if(!autoShare) { pendingSample=null; return@LaunchedEffect }
                if(!model.busy && model.session?.userId==account && active) {
                    pendingSample=null
                    val recipients=AutoShare.targets(sample,ids,model.summaries)
                    if(recipients.isNotEmpty()) model.shareBoard(recipients,sample)
                    else note="All friends have this result."
                }
            }
            val period=if(span==1) "Yesterday · $end" else (if(metric=="xp") "Total" else "Daily average")+" · $span days to $end"
            val lines=rows.map { (id,sample) ->
                val old=model.summaries[id]?.find { !it.self && it.days==span && it.metric==metric }
                Line(name(id),sample,when {
                    id in model.unavailable -> "Refresh needed"
                    id !in model.summaries -> if(model.busy) "Loading…" else "Refresh needed"
                    old!=null -> "Last shared "+old.date
                    else -> "Not shared"
                })
            }
            var series by remember { mutableStateOf<List<Pair<LocalDate,Long?>>>(emptyList()) }
            val saved=model.sharedByMe(metric,span,end)
            val own=local ?: saved?.takeIf { note.isEmpty() && !loading }
            if(series.size>1 && series.any { it.second!=null }) DailyChart(metric,"Your "+title.lowercase(),series)
            ComparisonCard(metric,if(metric=="pulse") "Resting pulse" else if(metric=="xp" && span==7) "Weekly XP" else title,period,
                listOf(Line(if(local==null && saved!=null) "You · shared" else "You",own,if(loading) "Reading…" else "No data"))+lines)
            SectionPicker(listOf("Yesterday","7 days","30 days"),periods.indexOf(span)) {
                if(span!=periods[it]) {
                    publishNext=autoShare
                    span=periods[it]
                    prefs.edit().putInt("period",span).apply()
                }
            }
            if(metric in zones) Text("Estimated load uses minutes in five heart-rate bands. Gaps over 60 seconds are skipped.",style=MaterialTheme.typography.bodySmall)
            if(metric in stages) Text("Calendar-day minutes from recorded stages. Missing days stay blank.",style=MaterialTheme.typography.bodySmall)
            if(metric=="xp") Text("50 XP per saved day with steps or sleep. Device scores are unverified. Ties share a place.",style=MaterialTheme.typography.bodySmall)
            if(model.busy || loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if(note.isNotEmpty()) Text(note,Modifier.semantics { liveRegion=LiveRegionMode.Polite })
            if(note.isNotEmpty() && local==null) TextButton(onClick=health) { Text("Open Health") }
            model.message?.let { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite }) }
            fun readMine(sync:Boolean=false,send:Boolean=false) {
                scope.launch {
                    loading=true;note="";local=null;series=emptyList()
                    try {
                        if(sync && metric=="xp") {
                            val source=HealthConnectHistorySource(HealthConnectClient.getOrCreate(ctx))
                            val zone=ZoneId.systemDefault()
                            val until=end.plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1)
                            val history=HealthHistoryImporter(source).read(span,until,zone)
                            currentCoroutineContext().ensureActive()
                            if(!source.grantedMetrics().containsAll(history.allowed)) throw SecurityException()
                            PrivateHealthStore(ctx).progress(history)
                        }
                        mineByStat.remove(metric to span)
                        statuses.remove(metric to span)
                        brief.remove(metric)
                        local=snapshot(ctx,metric,span,end) { days ->
                            series=days
                            if(metric in pins) DailyBrief.day(days,end)?.let { brief[metric]=it }
                        }
                        local?.let {
                            mineByStat[metric to span]=it
                            if(send && autoShare && model.session?.userId==account) pendingSample=it
                        }
                        if(local==null) note="No records for these dates. Check Health access or saved XP."
                    } catch(e:CancellationException) {throw e}
                    catch(e:SecurityException){ note="Allow this measurement in Health → Access." }
                    catch(e:Exception){ note="Could not read this measurement. Check Health Connect." }
                    finally { loading=false;if(local==null) statuses[metric to span]=if(note.startsWith("Allow")) "Allow access" else if(note.startsWith("No records")) "No records" else "Check Health" }
                }
            }
            LaunchedEffect(Unit) {
                val send=publishNext
                publishNext=false
                readMine(auto,send)
            }
            SharePreference(autoShare,ids.size,model.busy || loading) {
                setSharing(it)
                pendingSample=if(it) local else null
            }
            if(!autoShare && own!=null) {
                Button(onClick={sharing=true},enabled=!loading && !model.busy,
                    modifier=Modifier.fillMaxWidth().heightIn(min=54.dp)) { Text("Share with specific friends") }
            }
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                TextButton(onClick={model.loadBoard()},enabled=!model.busy){Text("Refresh friends")}
                TextButton(onClick={readMine(auto,autoShare)},enabled=!loading && !model.busy){Text(if(autoShare) "Refresh & share" else "Refresh mine")}
                TextButton(onClick=friends){Text("Add friend")}
            }
            if(metric=="xp") Row(Modifier.fillMaxWidth().toggleable(auto,enabled=!loading,role=Role.Switch) {
                auto=it
                access.edit().putBoolean(permissionKey,it).apply()
            }.padding(vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end=12.dp)) {
                    Text("Auto-save XP",style=MaterialTheme.typography.titleMedium)
                    Text("When you open XP, save qualifying dates from allowed steps and sleep on this phone.",style=MaterialTheme.typography.bodySmall)
                }
                Switch(auto,null,enabled=!loading)
            }
            if(metric=="xp") Text("50 private XP per saved date with steps or sleep. Device totals are unverified.",style=MaterialTheme.typography.bodySmall)
            if(metric=="exercise" || metric=="pulse") Text("Exercise minutes and resting pulse are separate from Cardio Load and Recovery scores.",style=MaterialTheme.typography.bodySmall)
            if(sharing && own!=null) {
                var selected by remember { mutableStateOf(emptyList<String>()) }
                AlertDialog(onDismissRequest={sharing=false},title={Text("Share "+label(metric,own.value)+"?")},
                    text={Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(title+" · "+period+". Each selected friend gets only your result and recorded-day count until replaced, removed or unfriended.")
                        ids.forEach { id ->
                            val checked=id in selected
                            Row(Modifier.fillMaxWidth().heightIn(min=52.dp).toggleable(checked,role=Role.Checkbox) {
                                selected=if(it) selected+id else selected-id
                            },verticalAlignment=Alignment.CenterVertically) {
                                Checkbox(checked,null)
                                Text(name(id),Modifier.padding(start=10.dp))
                            }
                        }
                    }},
                    confirmButton={TextButton(onClick={sharing=false;model.shareBoard(selected,own)},enabled=selected.isNotEmpty() && !model.busy) { Text("Share ("+selected.size+")") }},
                    dismissButton={TextButton(onClick={sharing=false}){Text("Cancel")}})
            }
            ManageShares()
        }
    }
}
