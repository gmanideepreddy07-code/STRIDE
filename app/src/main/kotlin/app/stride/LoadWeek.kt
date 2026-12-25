package app.stride

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

internal val loadIndex get()=metrics.indexOfFirst { it.first=="load" }.also { require(it>=0) }
internal fun loadWeek(today:LocalDate)= (7L downTo 1L).map { today.minusDays(it) }
internal val homePeriods=listOf(1,7,30)
internal fun homePeriod(saved:Int)=saved.takeIf { it in homePeriods } ?: 7

/** Keep source indices intact so the name, reading and selected account always agree. */
internal fun homeOrder(count:Int,favourite:Int,expanded:Boolean):List<Int> {
    val peers=(1..count).sortedBy { if(it==favourite) 0 else 1 }
    return if(expanded) peers else peers.take(4)
}

internal fun homeChecked(date:LocalDate,lanes:Lanes):String {
    if(lanes.unavailable.isNotEmpty() || lanes.ids.any { it !in lanes.board })
        return if(lanes.loading) "Checking friends…" else "Some results unavailable"
    val checked=lanes.checked ?: return if(lanes.loading) "Checking friends…" else "Check for updates"
    val pattern=if(checked.toLocalDate()==date) "HH:mm" else "d MMM, HH:mm"
    return "Checked "+checked.format(DateTimeFormatter.ofPattern(pattern))
}

internal val homeCodes=listOf("load","sleep","steps")
private val accents=listOf(Color(0xFFFF9EB0),Color(0xFFC8B6FF),Color(0xFFDAFF76))
private fun titleFor(code:String)=if(code=="load") "Cardio load" else statName(code)
internal fun homePeers(lanes:Lanes,code:String,span:Int,end:LocalDate):List<SharedAverage?> {
    require(metrics.any { it.first==code })
    val matches=FriendBoard.recent(lanes.ids,lanes.board,code,span,end)
    return lanes.ids.map { if(it in lanes.unavailable) null else matches[it] }
}
internal fun comparisonFraction(value:Int?,peak:Int):Float? =
    value?.let { (it.toFloat()/peak.coerceAtLeast(1)).coerceIn(0f,1f) }
internal fun homeGap(mine:SharedAverage?,friend:SharedAverage?):String {
    val delta=WeeklyRhythm.gap(mine,friend) ?: return when {
        mine==null -> "No personal reading"
        friend==null -> "No matching result"
        mine.date!=friend.date -> "Different dates"
        else -> "Incomplete days"
    }
    if(delta==0) return "Same result"
    return label(requireNotNull(mine).metric,kotlin.math.abs(delta)) + if(delta>0) " more for you" else " less for you"
}

@Composable private fun MiniTrace(values:List<Long?>,tint:Color) {
    val peak=values.filterNotNull().maxOrNull()?.coerceAtLeast(1L) ?: 1L
    val reveal=revealProgress(values)
    Canvas(Modifier.fillMaxWidth().height(32.dp)) {
        val step=size.width/values.size
        val base=size.height-3.dp.toPx()
        var last:Offset?=null
        values.forEachIndexed { i,v ->
            val x=step*(i+.5f)
            if(v==null) {
                drawLine(tint.copy(.6f),Offset(x-step*.19f,base),Offset(x+step*.19f,base),1.dp.toPx())
                last=null
            } else {
                val p=Offset(x,base-(base-3.dp.toPx())*(v.toFloat()/peak)*reveal)
                last?.let { a ->
                    val mid=(a.x+p.x)/2
                    val path=Path().apply { moveTo(a.x,a.y);cubicTo(mid,a.y,mid,p.y,p.x,p.y) }
                    drawPath(path,tint,style=Stroke(2.dp.toPx(),cap=StrokeCap.Round))
                    path.lineTo(p.x,size.height);path.lineTo(a.x,size.height);path.close()
                    drawPath(path,Brush.verticalGradient(listOf(tint.copy(.28f),Color.Transparent)))
                }
                if(last==null || i==values.lastIndex || values[i+1]==null) drawCircle(tint,2.dp.toPx(),p)
                last=p
            }
        }
    }
}

/** A column is one complete calendar day. A dash means missing, a single dot means zero. */
@Composable private fun LoadTrace(values:List<Long?>,modifier:Modifier) {
    val peak=values.filterNotNull().maxOrNull()?.coerceAtLeast(1L) ?: 1L
    val motion=revealProgress(values)
    Canvas(modifier.height(72.dp)) {
        val col=size.width/values.size
        val step=size.height/12
        val radius=minOf(step,col)*.33f
        values.forEachIndexed { i,v ->
            val x=col*(i+.5f)
            if(v==null) drawLine(Color.White,Offset(x-col*.21f,size.height-step/2),Offset(x+col*.21f,size.height-step/2),1.dp.toPx())
            else {
                val count=1+(11*v.toFloat()/peak*motion+.5f).toInt()
                val lanes=if(col>step*3) 3 else 1
                repeat(12) { row ->
                    repeat(lanes) { lane ->
                        drawCircle(if(row<count) Color.White else Color.White.copy(.17f),radius,
                            Offset(x+(lane-lanes/2)*step,size.height-step*(row+.5f)))
                    }
                }
            }
        }
    }
}

@Composable internal fun CircleBoard(date:LocalDate,lanes:Lanes,days:Map<String,Map<LocalDate,Long>>,state:Glance,
    data:()->Unit,xp:PersonalXp?,profile:()->Unit) {
    val ctx=LocalContext.current.applicationContext
    val prefs=remember { ctx.getSharedPreferences("stride_spatial",0) }
    val preview=LocalInspectionMode.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    var span by rememberSaveable { mutableIntStateOf(if(preview) 7 else homePeriod(prefs.getInt("home_period",7))) }
    var hidden by remember { mutableIntStateOf(if(preview) 0 else prefs.getInt("home_hidden",0).coerceIn(0,6)) }
    val codes=homeCodes.filterIndexed { i,_ -> hidden and (1 shl i)==0 }
    var editing by rememberSaveable { mutableStateOf(false) }
    var detail by rememberSaveable { mutableStateOf<String?>(null) }
    var person by remember(lanes.ids) { mutableStateOf<String?>(null) }
    var more by remember(lanes.ids) { mutableStateOf(false) }
    val end=date.minusDays(1)
    val dates=remember(end,span) { (span-1 downTo 0).map { end.minusDays(it.toLong()) } }
    val includeLoad="load" in codes
    var heartDays by remember(end,span,includeLoad) { mutableStateOf<Map<String,Map<LocalDate,Long>>>(emptyMap()) }
    var loadStatus by remember(end,span,includeLoad) { mutableStateOf("Reading…") }
    if(!preview && includeLoad) {
        SecureScreen()
        LaunchedEffect(lifecycle,end,span,HealthGlance.pulls) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    loadStatus="Reading…"
                    val result=mutableMapOf<String,MutableMap<LocalDate,Long>>()
                    withContext(Dispatchers.Default) { snapshot(ctx,"load",span,end,result) }
                    heartDays=result
                    loadStatus="No samples"
                    awaitCancellation()
                } catch(e:CancellationException) { throw e }
                catch(e:SecurityException) { loadStatus="Allow access" }
                catch(e:Exception) { loadStatus="Check access" }
                finally { heartDays=emptyMap() }
            }
        }
    }
    val series=days+if(preview) mapOf("load" to lanes.previewLoad) else heartDays
    val readings=remember(series,span,end,xp,lanes.ids,lanes.board,lanes.unavailable) {
        metrics.associate { (code,_) ->
            val own=if(code=="xp") xp?.let { FriendBoard.xpSummary(it,span,end) }
                else CompareStats.period(code,series[code].orEmpty(),span,end)
            code to listOf(own)+homePeers(lanes,code,span,end)
        }
    }
    val labelDate=DateTimeFormatter.ofPattern("d MMM")
    val large=LargeText() || LocalDensity.current.fontScale>1.16f || LocalConfiguration.current.screenWidthDp<350
    val reduced=LocalReducedMotion.current
    val active=detail?.takeIf { it in codes }
    val visible=if(active==null) codes else listOf(active)
    fun status(i:Int,code:String):String {
        if(i==0) return when {
            code=="xp" -> "No saved days"
            code in zones -> if(!includeLoad) "Load hidden" else if(preview) "No samples" else loadStatus
            state==Glance.Loading -> "Reading…"
            code !in days -> "Check access"
            else -> "No data"
        }
        val id=lanes.ids[i-1]
        return when {
            id in lanes.unavailable -> "Refresh"
            id !in lanes.board -> if(lanes.loading) "Loading…" else "Refresh"
            lanes.board[id].orEmpty().any { !it.self && it.metric==code } -> "Other dates"
            else -> "Not shared"
        }
    }
    val dark=app.stride.design.LocalStrideColors.current.dark
    val ink=MaterialTheme.colorScheme.onSurface
    val muted=MaterialTheme.colorScheme.onSurfaceVariant
    val action=MaterialTheme.colorScheme.primary
    val palette=if(dark) accents else listOf(Color(0xFFAB184D),Color(0xFF6341BD),Color(0xFF42610A))
    Column(Modifier.fillMaxWidth().padding(vertical=6.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Your circle",Modifier.semantics { heading() },color=ink,style=matrixHeading(MaterialTheme.typography.displaySmall))
                Text(if(span==1) "Yesterday  ·  "+end.format(labelDate) else "Daily averages  ·  "+dates.first().format(labelDate)+" – "+end.format(labelDate),
                    color=muted,style=MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick={editing=true}) { Text("Edit",color=action) }
        }
        val spans=homePeriods
        val periods=listOf("Yesterday","7 days","30 days")
        @Composable fun Period(i:Int,m:Modifier) {
            val on=span==spans[i]
            Box(m.clip(CircleShape).background(Color.Transparent)
                .selectable(on,role=Role.Tab) {
                    span=spans[i]
                    if(!preview) prefs.edit().putInt("home_period",span).apply()
                }.heightIn(min=48.dp),contentAlignment=Alignment.Center) {
                Text(if(large) listOf("1d","7d","30d")[i] else periods[i],Modifier.clearAndSetSemantics { contentDescription=periods[i] },color=if(on) Color(0xFFE1FF99) else Color.White,style=MaterialTheme.typography.labelLarge)
            }
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color(0xFF17171F)).padding(4.dp)
            .selectableGroup().selectionLens(spans.indexOf(span),spans.size)) {
            spans.indices.forEach { Period(it,Modifier.weight(1f)) }
        }
        @Composable fun Tile(code:String,m:Modifier) {
            val on=active==code
            val load=code=="load"
            val sleep=code=="sleep"
            val own=readings.getValue(code)[0]
            val rounded=RoundedCornerShape(22.dp)
            val fill=Brush.linearGradient(when {
                load -> listOf(Color(0xFF602B72),Color(0xFFBB134B),Color(0xFFB43048))
                sleep -> listOf(Color(0xFFF1EBFF),Color(0xFFCAB6FF))
                else -> listOf(Color(0xFFF3FFCD),Color(0xFFD0F582))
            })
            val text=if(load) Color.White else Color(0xFF1A1923)
            val values=dates.map { series[code]?.get(it) }
            Column(m.glassFace(rounded,fill).then(if(on) Modifier.border(3.dp,text,rounded) else Modifier)
                .selectable(on,role=Role.Tab) { detail=if(on) null else code }
                .padding(horizontal=14.dp,vertical=14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                @Composable fun Reading() {
                    Text(titleFor(code),color=text,style=MaterialTheme.typography.labelLarge)
                    Text(matrixReading(own?.let { chartValue(code,it.value.toLong()) } ?: status(0,code)),
                        color=text,style=when { own==null -> MaterialTheme.typography.titleMedium
                            load -> MaterialTheme.typography.displayMedium
                            else -> MaterialTheme.typography.headlineMedium })
                    if(own!=null && partly(own).isNotEmpty()) Text(partly(own),color=text,style=MaterialTheme.typography.labelMedium)
                }
                if(load && span>1 && own!=null && !large) Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1.13f)) { Reading() }
                    LoadTrace(values,Modifier.weight(1f))
                } else {
                    Reading()
                    if(span>1 && own!=null) {
                        if(load) LoadTrace(values,Modifier.fillMaxWidth())
                        else MiniTrace(values,if(sleep) Color(0xFF543699) else Color(0xFF3D5E0B))
                    }
                }
            }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("You",Modifier.weight(1f),color=ink,style=MaterialTheme.typography.titleLarge)
            if(!large && active==null) Text("Tap a stat to focus",color=muted,style=MaterialTheme.typography.bodySmall)
        }
        val other=codes.filterNot { it=="load" }
        Column(Modifier.selectableGroup(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            if(includeLoad) Tile("load",Modifier.fillMaxWidth())
            if(large) other.forEach { Tile(it,Modifier.fillMaxWidth()) }
            else if(other.isNotEmpty()) Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                other.forEach { Tile(it,Modifier.weight(1f).fillMaxHeight()) }
            }
        }
        val unread=codes.all { readings.getValue(it)[0]==null && status(0,it)!="Reading…" }
        if(unread) {
            // Allowed but empty is not the same as never connected.
            val connected=state==Glance.Failed || codes.any { it in days } || (includeLoad && loadStatus=="No samples")
            if(connected) Text(if(state==Glance.Failed) "Your health data couldn’t be read." else "No readings for these days yet.",color=muted,style=MaterialTheme.typography.bodyMedium)
            Button(onClick=data,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text(if(connected) "Check your health data" else "Connect your health data") }
        }
        if(active!=null) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(titleFor(active),Modifier.weight(1f),color=palette[homeCodes.indexOf(active)],style=MaterialTheme.typography.titleLarge)
                TextButton(onClick={detail=null}) { Text("Show all",color=ink) }
            }
        }
        if(active!=null && span>1 && readings.getValue(active)[0]!=null) key(active,span) { Surface(shape=RoundedCornerShape(20.dp)) {
            DailyChart(active,"Your "+titleFor(active).lowercase(),dates.map { it to series[active]?.get(it) })
        } }
        if(lanes.ids.isEmpty()) {
            Button(onClick=profile,colors=ButtonDefaults.buttonColors(containerColor=action,contentColor=MaterialTheme.colorScheme.onPrimary),modifier=Modifier.fillMaxWidth()) { Text("Find friends") }
        } else {
            val maxima=visible.associateWith { code -> readings.getValue(code).mapNotNull { it?.value }.maxOrNull() ?: 0 }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Friends",style=matrixHeading(MaterialTheme.typography.headlineMedium),color=ink)
                    Text(homeChecked(date,lanes),Modifier.semantics { liveRegion=LiveRegionMode.Polite },
                        color=muted,style=MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick=lanes.refresh,enabled=!lanes.loading,
                    modifier=Modifier.semantics { contentDescription="Refresh friends’ results" }) {
                    Text("Refresh",color=if(lanes.loading) muted else action)
                }
            }
            val shown=homeOrder(lanes.ids.size,lanes.favourite,more)
            shown.forEach { i ->
                val id=lanes.ids[i-1]
                val selected=person==id
                val name=lanes.names[i]
                key(id) {
                    Column(Modifier.fillMaxWidth().innerGlass(20).then(if(selected) Modifier.border(1.dp,action,RoundedCornerShape(20.dp)) else Modifier)
                        .clickable(role=Role.Button,onClickLabel=if(selected) "Hide differences" else "Compare with $name") { person=if(selected) null else id }
                        .then(if(reduced) Modifier else Modifier.animateContentSize()).padding(horizontal=12.dp,vertical=14.dp),
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(34.dp).background(palette[(i-1)%3].copy(.17f),CircleShape),contentAlignment=Alignment.Center) {
                                Text(initial(name),color=palette[(i-1)%3],style=MaterialTheme.typography.labelMedium,modifier=Modifier.clearAndSetSemantics {})
                            }
                            Text(if(i==lanes.favourite) "★ $name" else name,Modifier.weight(1f).semantics { if(i==lanes.favourite) stateDescription="Favourite" },maxLines=2,overflow=TextOverflow.Ellipsis,color=ink,style=MaterialTheme.typography.titleMedium)
                            Text(if(selected) "Close" else "Compare",style=MaterialTheme.typography.labelMedium,color=action)
                        }
                        @Composable fun Result(code:String,m:Modifier) {
                            val row=readings.getValue(code)
                            val value=row[i]
                            val tint=palette[homeCodes.indexOf(code)]
                            val amount=comparisonFraction(value?.value,maxima.getValue(code))
                            val fill=animateFloatAsState(amount ?: 0f,if(reduced) snap() else tween(350),label="Shared result")
                            Column(m,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Text(titleFor(code),color=tint,style=MaterialTheme.typography.labelMedium)
                                Text(value?.let { chartValue(code,it.value.toLong()) } ?: status(i,code),color=if(value==null) muted else ink,
                                    style=if(value==null) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
                                if(value!=null) {
                                    Canvas(Modifier.fillMaxWidth().height(8.dp)) {
                                        val y=size.height/2
                                        drawLine(tint.copy(.15f),Offset(0f,y),Offset(size.width,y),4.dp.toPx(),StrokeCap.Round)
                                        if(fill.value>0f) drawLine(tint,Offset(0f,y),Offset(size.width*fill.value,y),4.dp.toPx(),StrokeCap.Round)
                                        comparisonFraction(row[0]?.value,maxima.getValue(code))?.let {
                                            val x=size.width*it
                                            drawLine(ink,Offset(x,0f),Offset(x,size.height),2.dp.toPx())
                                        }
                                    }
                                    listOf(partly(value),if(value.date==end.toString()) "" else "to "+shortDate(value.date)).filter { it.isNotEmpty() }.joinToString(", ").let { if(it.isNotEmpty()) Text(it,color=muted,style=MaterialTheme.typography.labelMedium) }
                                }
                                if(selected) Text(homeGap(row[0],value),color=ink,style=MaterialTheme.typography.bodySmall)
                            }
                        }
                        if(large) Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { visible.forEach { Result(it,Modifier.fillMaxWidth()) } }
                        else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            visible.forEach { Result(it,Modifier.weight(1f)) }
                        }
                        if(selected) {
                            HorizontalDivider(color=muted.copy(.2f))
                            @Composable fun Favourite() {
                                val pinned=i==lanes.favourite
                                TextButton(onClick={ lanes.pin(if(pinned) null else id) }) {
                                    Text(if(pinned) "Remove favourite" else "Make favourite",color=action)
                                }
                            }
                            Favourite()
                        }
                    }
                }
            }
            if(lanes.ids.size>4) TextButton(onClick={more=!more}) { Text(if(more) "Show fewer" else "Show all ${lanes.ids.size} friends",color=action) }
            Text("Ticks mark your readings. Results that end on another day show their date.",color=muted,style=MaterialTheme.typography.bodySmall)
        }
        if(includeLoad) Text("Load is estimated from heart rate in Health Connect.",color=muted,style=MaterialTheme.typography.bodySmall)
        if(!unread && codes.any { readings.getValue(it)[0]==null && status(0,it)!="Reading…" }) {
            TextButton(onClick=data) { Text("Check health access",color=action) }
        }
        Text("All stats",Modifier.semantics { heading() },color=ink,style=MaterialTheme.typography.titleLarge)
        Text(if(span==1) "Yesterday" else "Last $span complete days",color=muted,style=MaterialTheme.typography.bodyMedium)
        AllStats(lanes.names,metrics.map { readings.getValue(it.first) },end.toString(),
            focus=lanes.ids.indexOf(person)+1,choose={ person=lanes.ids.getOrNull(it-1) },
            favourite=lanes.favourite,usual={ HealthGlance.usual(it) },
            missing=metrics.map { (code,_) -> lanes.names.indices.map { status(it,code) } },hidden=homeCodes-codes.toSet(),pick=null)
    }
    if(editing) AlertDialog(onDismissRequest={editing=false},title={Text("Home comparisons")},text={
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text("Choose what appears here. Sharing settings stay the same.")
            homeCodes.forEachIndexed { i,code ->
                val bit=1 shl i
                val checked=code in codes
                Row(Modifier.fillMaxWidth().heightIn(min=52.dp).toggleable(checked,enabled=!checked || codes.size>1,role=Role.Checkbox) {
                    hidden=hidden xor bit
                    if(detail==code) detail=null
                    if(!preview) prefs.edit().putInt("home_hidden",hidden).apply()
                },verticalAlignment=Alignment.CenterVertically) {
                    Text(titleFor(code),Modifier.weight(1f))
                    Checkbox(checked,null,enabled=!checked || codes.size>1)
                }
            }
        }
    },confirmButton={TextButton(onClick={editing=false}) { Text("Done") }})
}
