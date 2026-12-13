package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

data class SharedAverage(val metric:String,val days:Int,val date:String,val value:Int,val samples:Int,val self:Boolean=true)

private suspend fun snapshot(ctx:android.content.Context,key:String,span:Int,end:LocalDate):SharedAverage? {
    val zone=ZoneId.systemDefault()
    val dates=(0 until span).map { end.minusDays(it.toLong()) }
    if(key=="xp") {
        val ledger=PrivateHealthStore(ctx).progress() ?: return null
        return SharedAverage(key,span,end.toString(),dates.count { it in ledger.dates }*PersonalXp.DAILY.toInt(),span)
    }
    val client=HealthConnectClient.getOrCreate(ctx)
    val permission=HealthPermission.getReadPermission(when(key) {
        "sleep"->SleepSessionRecord::class
        "exercise"->ExerciseSessionRecord::class
        else->RestingHeartRateRecord::class
    })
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
            else -> client.aggregate(AggregateRequest(setOf(RestingHeartRateRecord.BPM_AVG),range))[RestingHeartRateRecord.BPM_AVG]?.toLong()
        }
    }
    checkAccess()
    val (value,n)=CompareStats.average(daily) ?: return null
    return SharedAverage(key,span,end.toString(),value,n)
}

private fun label(key:String,n:Int)=when(key) {
    "sleep"->CompareStats.sleepLabel(n)
    "exercise"->"$n min"
    "pulse"->"$n bpm"
    else->"$n XP"
}

@Composable private fun GlassComparison(key:String,title:String,me:SharedAverage?,other:SharedAverage?,friend:String) {
    val shape=RoundedCornerShape(28.dp)
    val peak=maxOf(1,me?.value ?: 0,other?.value ?: 0)
    val t=revealProgress(listOf(me,other,key))
    Surface(shape=shape,color=Color(0xff13151d),contentColor=Color.White,border=BorderStroke(1.dp,Brush.linearGradient(listOf(Color.White.copy(.55f),Color.White.copy(.08f),Color.White.copy(.30f))))) {
        Box(Modifier.fillMaxWidth()) {
            SportPhoto(true,Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.linearGradient(listOf(Color(0xb8342330),Color(0xf50e1220),Color(0xd933304c)))))
            Column(Modifier.fillMaxWidth().padding(21.dp),verticalArrangement=Arrangement.spacedBy(15.dp)) {
                CoverTitle(title.uppercase(),size=26)
                listOf("You" to me,friend to other).forEachIndexed { i,(name,s) ->
                    val ink=if(i==0) Color(0xffffa27a) else Color(0xff92ecff)
                    Row {
                        Text(name,Modifier.weight(1f))
                        Text(if(s==null) "—" else label(key,s.value),style=MaterialTheme.typography.titleLarge,color=ink)
                    }
                    LinearProgressIndicator(progress={t*(s?.value ?: 0)/peak},color=ink,trackColor=Color.White.copy(.14f),modifier=Modifier.fillMaxWidth().height(9.dp))
                    if(s!=null && key!="xp") Text(s.samples.toString()+" of "+s.days+" days recorded",style=MaterialTheme.typography.bodySmall)
                }
                if(key=="xp" && me!=null && other!=null) {
                    val gap=me.value-other.value
                    Text(when { gap>0 -> "You lead by $gap XP"; gap<0 -> friend+" leads by "+(-gap)+" XP";else -> "Tied" })
                }
            }
        }
    }
}

@Composable fun ComparisonPreview() {
    Text("Compare",style=MaterialTheme.typography.displaySmall)
    GlassComparison("sleep","Sleep",SharedAverage("sleep",7,"",455,7),SharedAverage("sleep",7,"",429,6,false),"Demo friend")
    Text("Sample data · Weekly averages")
}

@Composable fun FriendComparison(model:OnlineAccount,friends:()->Unit) {
    val ctx=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    var active by remember { mutableStateOf(false) }
    DisposableEffect(lifecycle) {
        val window=generateSequence(ctx) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()?.window
        val flag=android.view.WindowManager.LayoutParams.FLAG_SECURE
        val was=((window?.attributes?.flags ?: 0) and flag)!=0
        window?.addFlags(flag)
        val observer=LifecycleEventObserver { _,event ->
            if(event==Lifecycle.Event.ON_RESUME) active=true
            if(event==Lifecycle.Event.ON_PAUSE) active=false
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer);if(!was) window?.clearFlags(flag) }
    }
    Text("Compare",style=MaterialTheme.typography.displaySmall)
    if(!active) return
    val choices=listOf("sleep" to "Sleep","exercise" to "Exercise","pulse" to "Resting HR","xp" to "XP")
    var index by remember { mutableIntStateOf(0) }
    var span by remember { mutableIntStateOf(7) }
    var peer by remember(model.friends,model.session?.userId) { mutableStateOf(model.friends.firstOrNull()) }
    val id=peer
    val (metric,title)=choices[index]
    val end=LocalDate.now().minusDays(1)
    if(model.friends.size>1) Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        model.friends.forEach { user -> FilterChip(selected=user==id,onClick={peer=user},label={Text(model.memberLabels[user] ?: "Friend")}) }
    }
    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        choices.forEachIndexed { i,item -> FilterChip(selected=index==i,onClick={index=i},label={Text(item.second)}) }
    }
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf(1 to "Day",7 to "Week",30 to "Month").forEach { (n,name) ->
            FilterChip(selected=span==n,onClick={span=n},label={Text(name)})
        }
    }
    key(metric,span,end,id) {
        val friend=id?.let { model.memberLabels[it] } ?: "Friend"
        val shared=if(id!=null && model.comparisonPeer==id) model.comparisons else emptyList()
        val rows=shared.filter { it.days==span && it.metric==metric && it.date==end.toString() }
        val other=rows.find { !it.self }
        var local by remember { mutableStateOf<SharedAverage?>(null) }
        var note by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }
        var consent by remember { mutableStateOf(false) }
        val scope=rememberCoroutineScope()
        LaunchedEffect(id) { if(id!=null && model.comparisonPeer!=id && !model.busy) model.compare(id) }
        Text(if(span==1) "Yesterday · $end" else "$span days through $end · "+if(metric=="xp") "Total" else "Daily average",style=MaterialTheme.typography.bodyMedium)
        GlassComparison(metric,title,local ?: rows.find { it.self },other,friend)
        if(id!=null && other==null) Text("No matching summary from this friend yet.",style=MaterialTheme.typography.bodySmall)
        if(metric=="exercise" || metric=="pulse") Text("Provider Cardio Load and Recovery scores are unavailable. These measurements are separate.",style=MaterialTheme.typography.bodySmall)
        if(metric=="xp") Text("50 private XP per saved date with steps or sleep. Device totals are unverified.",style=MaterialTheme.typography.bodySmall)
        if(note.isNotEmpty()) Text(note)
        if(loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        Button(onClick={
            scope.launch {
                loading=true;note="";local=null
                try {
                    local=snapshot(ctx,metric,span,end)
                    note=if(local==null) "No records. Check your access or saved XP in Health." else "Private preview. Share only if you choose."
                } catch(e:CancellationException) {throw e}
                catch(e:SecurityException){note="Allow "+title+" in Health → Permissions."}
                catch(e:Exception){note="Unable to read this measurement. Check Health Connect."}
                finally { loading=false }
            }
        },enabled=!loading,modifier=Modifier.fillMaxWidth()) { Text(if(metric=="xp") "Read saved XP" else "Read my "+title.lowercase()) }
        if(id==null) TextButton(onClick=friends) { Text("Add a friend to compare") }
        else {
            if(local!=null) OutlinedButton(onClick={consent=true},enabled=!model.busy) { Text("Share with "+friend) }
            if(consent) local?.let { sample ->
                AlertDialog(onDismissRequest={consent=false},title={Text("Share with "+friend+"?")},
                    text={Text(title+" · "+label(metric,sample.value)+" · $span days through $end. STRIDE stores this value and record-day count for this friend until replaced, removed or unfriended. No automatic sharing.")},
                    confirmButton={TextButton(onClick={model.compare(id,"share",sample);consent=false},enabled=!model.busy){Text("Share")}},
                    dismissButton={TextButton(onClick={consent=false}){Text("Cancel")}})
            }
            TextButton(onClick={model.compare(id)},enabled=!model.busy){Text("Refresh comparison")}
            if(shared.any {it.self}) TextButton(onClick={model.compare(id,"remove")},enabled=!model.busy){Text("Stop sharing all summaries with "+friend)}
            model.message?.let { Text(it) }
        }
    }
}
