package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.*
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
import java.time.format.DateTimeFormatter

internal suspend fun snapshot(ctx:android.content.Context,key:String,span:Int,end:LocalDate,series:((List<Pair<LocalDate,Long?>>)->Unit)?=null):SharedAverage? {
    val zone=ZoneId.systemDefault()
    val dates=(0 until span).map { end.minusDays(it.toLong()) }
    if(key=="xp") {
        val ledger=PrivateHealthStore(ctx).progress() ?: return null
        return FriendBoard.xpSummary(ledger,span,end)
    }
    val metric=when(key) { "steps"->HealthMetric.Steps;"sleep"->HealthMetric.SleepMinutes;else->null }
    if(metric!=null && GoogleHealth.readsDays(ctx)) {
        // readDays covers 30 days up to a moment, so end at the last instant of the period.
        val history=readDays(ctx,span,end.plusDays(1).atStartOfDay(zone).toInstant().minusMillis(1))
        if(metric !in history.allowed) throw SecurityException()
        series?.invoke(history.points(metric))
        val (value,n)=CompareStats.average(history.points(metric).map { it.second }) ?: return null
        return SharedAverage(key,span,end.toString(),value,n)
    }
    // One source per stat: Google when it has any of these days, otherwise Health Connect.
    if(key !in zones && GoogleHealth.connected(ctx)) {
        GoogleHealth.load(ctx,listOf(key))
        val days=dates.map { it to GoogleHealth.more[key]?.get(it) }
        CompareStats.average(days.map { it.second })?.let { (value,n) ->
            series?.invoke(days.asReversed())
            return SharedAverage(key,span,end.toString(),value,n)
        }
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
            "sleep" -> HealthConnectHistorySource(client).aggregate(HealthMetric.SleepMinutes,date.atStartOfDay(zone).toInstant(),date.plusDays(1).atStartOfDay(zone).toInstant())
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
    "steps"->if(n==1) "1 step" else "%,d steps".format(n)
    "distance"->"%.2f km".format(n/1000.0)
    "floors"->if(n==1) "1 floor" else "$n floors"
    "oxygen"->"$n%"
    "hrv"->"$n ms"
    "resp"->"$n breaths/min"
    "vo2"->"$n mL/kg/min"
    "load"->"$n pts"
    in zones,"azm","moving"->"$n min"
    "weight"->"%.1f kg".format(n/1000.0)
    "fat"->"%.1f%%".format(n/10.0)
    "skin","temp"->"%.1f °C".format(n/10.0)
    "glucose"->"$n mg/dL"
    "calories","burned"->"%,d kcal".format(n)
    "climb"->"$n m"
    "runvo2"->"$n mL/kg/min"
    "sitting"->CompareStats.sleepLabel(n)
    "swim"->if(n==1) "1 stroke" else "%,d strokes".format(n)
    else->"$n XP"
}

internal val metrics=listOf("sleep" to "Sleep","exercise" to "Exercise","pulse" to "Pulse","xp" to "XP",
    "deep" to "Deep sleep","light" to "Light sleep","rem" to "REM sleep","awake" to "Awake time",
    "steps" to "Steps","distance" to "Distance","floors" to "Floors",
    "load" to "Cardio load estimate","z1" to "Zone 1","z2" to "Zone 2","z3" to "Zone 3","z4" to "Zone 4","z5" to "Zone 5",
    "bpm" to "Heart rate","hrv" to "HRV","oxygen" to "Oxygen saturation","resp" to "Breathing rate","vo2" to "VO₂ max")
private val periods=listOf(1,7,30)
/** Your own result, as last sent to a friend, when every copy agrees. */
internal fun OnlineAccount.sharedByMe(code:String,span:Int,end:LocalDate)=summaries.values.flatten()
    .filter { it.self && it.metric==code && it.days==span && it.date==end.toString() }.distinct().singleOrNull()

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
    var focus by rememberSaveable { mutableIntStateOf(0) }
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

/** [open] is the chosen friend, or "" for everyone. Null opens the saved favourite. */
@Composable fun FriendComparison(model:OnlineAccount,health:()->Unit,requests:()->Unit,open:String?=null,weekLoad:Boolean=false,choose:(String)->Unit={},header:@Composable ()->Unit={},duel:(String)->Unit={},groups:()->Unit={},friends:()->Unit) {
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
    healthGlance()
    if(!active && !androidx.compose.ui.platform.LocalInspectionMode.current) return
    val account=model.session?.userId
    if(account==null || model.friends.isEmpty()) {
        header()
        val signedIn=account!=null
        if(model.busy) { LinearProgressIndicator(Modifier.fillMaxWidth()); return }
        val incoming=model.requests.count { it.receiver==account }
        if(!signedIn) Text("See everyone side by side",style=MaterialTheme.typography.headlineMedium)
        Text(when {
            !signedIn -> "Compare cardio load, steps, sleep and XP. You decide what to share."
            model.profile==null -> "Your profile couldn’t load. Try again."
            incoming>0 -> if(incoming==1) "You have a pending friend request." else "You have $incoming pending friend requests."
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
        Fold("Try a sample comparison") { ComparisonPreview() }
        return
    }
    key(account) {
        val prefs=remember(account) { ctx.getSharedPreferences("comparison_"+account,android.content.Context.MODE_PRIVATE) }
        var index by rememberSaveable { mutableIntStateOf(prefs.getInt("metric",0).coerceIn(0,metrics.lastIndex)) }
        var span by rememberSaveable { mutableIntStateOf(if(weekLoad) 7 else prefs.getInt("period",7).takeIf { it in periods } ?: 7) }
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
        val shareAll=StatSharing.choice(ctx,account)==true
        var autoShare by remember(shareAll) { mutableStateOf(prefs.getBoolean("autoShareOpened",false)) }
        var publishNext by remember { mutableStateOf(false) }
        var pins by remember { mutableStateOf(prefs.getStringSet("pins",emptySet()).orEmpty().toSet()) }
        var sendPins by remember(shareAll) { mutableStateOf(prefs.getBoolean("sendPins",false)) }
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
            if(!enabled) {publishNext=false;setSendPins(false);if(StatSharing.choice(ctx,account)==true) StatSharing.stop(ctx,account)}
            prefs.edit().putBoolean("autoShareOpened",enabled).apply()
        }
        fun closeDetail() { publishNext=false; restoring=true; detail=false }
        LaunchedEffect(detail) {
            if(detail) scroll?.scrollTo(0)
            else if(restoring) { scroll?.scrollTo(returnOffset); restoring=false }
        }
        val mineByStat=remember(end) { mutableStateMapOf<Pair<String,Int>,SharedAverage>() }
        val statuses=remember(end) { mutableStateMapOf<Pair<String,Int>,String>() }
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
        LaunchedEffect(span,end,pins,refresh,HealthGlance.pulls,ids,sendPins) {
            syncing=true
            try {
                val pending=mutableListOf<SharedAverage>()
                // Cardio load, steps, sleep and saved days are read for this screen. Only pinned stats can be sent.
                val selected=metrics.map { it.first }.filter { it in pins || it in listOf("xp","steps","sleep","load") }
                for(code in selected) {
                    val k=code to span
                    statuses[k]="Reading…"
                    mineByStat.remove(k)
                    try {
                        val row=snapshot(ctx,code,span,end)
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
            header()
            val dateFormat=java.time.format.DateTimeFormatter.ofPattern("d MMM")
            val dates=if(span==1) end.format(dateFormat) else end.minusDays(span-1L).format(dateFormat)+" – "+end.format(dateFormat)
            var tools by remember(options) { mutableIntStateOf(0) }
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
            @Composable fun Tools() {
            FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(2.dp)) {
                TextButton(onClick={refresh++;model.loadBoard()},enabled=!model.busy && !syncing) { Text(if(syncing || model.busy) "Checking…" else "Refresh") }
                TextButton(onClick={tools=if(tools==1) 0 else 1}) { Text(if(tools==1) "Done" else "Pin stats") }
                TextButton(onClick={tools=if(tools==2) 0 else 2}) { Text(if(tools==2) "Done" else if(autoShare || sendPins || shareAll) "Sharing on" else "Sharing") }
            }
            if(tools==1) {
                Text("${pins.size} of 6 pinned. Pinned stats are read from this phone when you open Compare. Load, sleep, steps and saved days always are.")
                FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                    metrics.forEach { (code,title) ->
                        FilterChip(colors=chipColors(),selected=code in pins,onClick={
                            updatePins(if(code in pins) pins-code else pins+code)
                        },enabled=code in pins || pins.size<6,label={Text(title)})
                    }
                }
                TextButton(onClick=health) { Text("Manage Health access") }
            }
            if(tools==2) {
                TextButton(onClick=friends) { Text("Add a friend") }
                SharingStatus(account)
                if(!shareAll) SharePreference(autoShare,ids.size,model.busy,::setSharing)
                if(!shareAll && pins.isNotEmpty()) Row(Modifier.fillMaxWidth().heightIn(min=56.dp).toggleable(sendPins,role=Role.Switch,onValueChange=::setSendPins)) {
                    Column(Modifier.weight(1f)) {
                        Text("Share pinned results on refresh",style=MaterialTheme.typography.titleMedium)
                        Text("Send "+metrics.filter { it.first in pins }.joinToString { it.second }+" for the selected period, date and day counts to all "+ids.size+" friends, including future friends. Runs now, on opening Compare, refreshing and when the date or period changes. Changing pins turns this off.",style=MaterialTheme.typography.bodySmall)
                    }
                    Switch(sendPins,null)
                }
                if(autoShare || sendPins || shareAll) TextButton(onClick={setSharing(false)}) { Text("Pause all automatic sharing") }
                ManageShares()
            }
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
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(listOfNotNull(dates,time?.takeIf { !model.busy }?.let { "checked $it" },if(autoShare || sendPins || shareAll) "sharing on" else null).joinToString(", "),Modifier.weight(1f),
                            style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick={options=!options}) { Text(if(options) "Close" else "Settings") }
                    }
                    if(options) Tools()
                },
                actions={ pos ->
                    val friend=ids.getOrNull(pos-1)
                    if(friend!=null) Button(onClick={duel(friend)},modifier=Modifier.heightIn(min=48.dp)) { Text("Challenge") }
                    else {
                        FilledTonalButton(onClick=groups) { Text("Group challenges") }
                        FilledTonalButton(onClick={duel("")}) { Text("Challenge a friend") }
                    }
                },follow={ pos ->
                choose(ids.getOrNull(focus-1).orEmpty())
                favorite=ids.getOrNull(pos-1)
                prefs.edit().putString("spotlight",favorite).apply()
            },pinned=pins,usual={ HealthGlance.usual(it) },missing=status,previous=previousWeek,changes=changes[span].orEmpty().mapValues { (_,updated) -> updated.map { name(it) } }) {
                returnOffset=scroll?.value ?: 0
                publishNext=autoShare
                index=it
                prefs.edit().putInt("metric",it).apply()
                detail=true
            }
            return
        }
        androidx.activity.compose.BackHandler { closeDetail() }
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick=::closeDetail) { Text("Back to all stats") }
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
            val period=end.format(DateTimeFormatter.ofPattern("d MMMM")).let { if(span==1) "Yesterday, $it" else (if(metric=="xp") "Total" else "Daily average")+", $span days to $it" }
            val places=if(metric=="xp") FriendBoard.xpPlaces(listOf((local ?: mineByStat[metric to span])?.value)+rows.values.map { it?.value }) else emptyList()
            var series by remember { mutableStateOf<List<Pair<LocalDate,Long?>>>(emptyList()) }
            val saved=model.sharedByMe(metric,span,end)
            val own=local ?: saved?.takeIf { note.isEmpty() && !loading }
            val colors=app.stride.design.LocalStrideColors.current
            Text(nameFor(index),Modifier.semantics { heading() },style=MaterialTheme.typography.displaySmall)
            Text(period,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            SectionPicker(listOf("Yesterday","7 days","30 days"),periods.indexOf(span)) {
                if(span!=periods[it]) {
                    publishNext=autoShare
                    span=periods[it]
                    prefs.edit().putInt("period",span).apply()
                }
            }
            fun amount(sample:SharedAverage)=if(metric=="steps") "%,d".format(sample.value) else label(metric,sample.value)
            fun note(sample:SharedAverage?)=sample?.let(::partly) ?: ""
            fun place(i:Int)=places.getOrNull(i)?.let { "#$it  " } ?: ""
            val people=FriendBoard.displayNames(ids.map(::name))
            val bars=listOf(PersonBar(place(0)+"You",own?.value,own?.let(::amount) ?: if(loading) "Reading…" else "No data",colors.you,note(own)))+rows.entries.mapIndexed { i,(id,sample) ->
                val old=model.summaries[id]?.find { !it.self && it.days==span && it.metric==metric }
                PersonBar(place(i+1)+people[i],sample?.value,sample?.let(::amount) ?: when {
                    id in model.unavailable -> "Refresh needed"
                    id !in model.summaries -> if(model.busy) "Loading…" else "Refresh needed"
                    old!=null -> "Last shared "+LocalDate.parse(old.date).format(DateTimeFormatter.ofPattern("d MMM"))
                    else -> "Not shared"
                },if(i+1==focus) colors.them else colors.mute,note(sample))
            }
            PersonBars(if(metric=="xp") bars.sortedByDescending { it.value ?: -1 } else bars)
            if(local==null && saved!=null) Text("Yours is the result you last shared.",style=MaterialTheme.typography.bodySmall)
            if(series.size>1 && series.any { it.second!=null }) {
                HorizontalDivider()
                DailyChart(metric,"Your days",series,usual=HealthGlance.usual(metric))
            }
            HorizontalDivider()
            if(metric in zones) Text("Estimated load uses minutes in five heart-rate bands. Gaps over 60 seconds are skipped.",style=MaterialTheme.typography.bodySmall)
            if(metric in stages) Text("Minutes from recorded stages, counted on the day you wake up. Missing days stay blank.",style=MaterialTheme.typography.bodySmall)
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
                            PrivateHealthStore(ctx).progress(readDays(ctx,span,end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().minusMillis(1)))
                        }
                        mineByStat.remove(metric to span)
                        statuses.remove(metric to span)
                        local=snapshot(ctx,metric,span,end) { days ->
                            series=days
                        }
                        local?.let {
                            mineByStat[metric to span]=it
                            if(send && autoShare && model.session?.userId==account) pendingSample=it
                        }
                        if(local==null) note="No records for these dates. Check Health access or saved XP."
                    } catch(e:CancellationException) {throw e}
                    catch(e:SecurityException){ note="Allow this measurement in Health, under Data and permissions." }
                    catch(e:Exception){ note="Could not read this measurement. Check Health, under Data and permissions." }
                    finally { loading=false;if(local==null) statuses[metric to span]=if(note.startsWith("Allow")) "Allow access" else if(note.startsWith("No records")) "No records" else "Check Health" }
                }
            }
            LaunchedEffect(Unit) {
                val send=publishNext
                publishNext=false
                readMine(auto,send)
            }
            if(shareAll) SharingStatus(account) else SharePreference(autoShare,ids.size,model.busy || loading) {
                setSharing(it)
                pendingSample=if(it) local else null
            }
            if(own!=null && (metric=="load" || (!autoShare && !shareAll))) {
                Button(onClick={sharing=true},enabled=!loading && !model.busy,
                    modifier=Modifier.fillMaxWidth().heightIn(min=54.dp)) { Text(if(metric=="load") "Share cardio load with friends" else "Share with specific friends") }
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
