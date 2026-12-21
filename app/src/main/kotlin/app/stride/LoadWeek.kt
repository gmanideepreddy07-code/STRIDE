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
private val accents=listOf(Color(0xFF90F3D3),Color(0xFFB6C6FF),Color(0xFFFFCE91))
private val subdued=Color(0xFFB7C9CE)
private val slate=Color(0xFF142329)
private fun accent(code:String)=accents[homeCodes.indexOf(code)]
private fun titleFor(code:String)=if(code=="load") "Cardio load" else statName(code)
internal fun homePeers(lanes:Lanes,code:String,span:Int,end:LocalDate):List<SharedAverage?> {
    require(code in homeCodes)
    val matches=FriendBoard.matching(lanes.ids,lanes.board,code,span,end.toString())
    return lanes.ids.map { if(it in lanes.unavailable) null else matches[it] }
}
internal fun homeGap(mine:SharedAverage?,friend:SharedAverage?):String {
    val delta=WeeklyRhythm.gap(mine,friend) ?: return when {
        mine==null -> "No personal reading"
        friend==null -> "No matching result"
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
                drawLine(subdued.copy(.55f),Offset(x-step*.19f,base),Offset(x+step*.19f,base),1.dp.toPx())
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

@Composable internal fun CircleBoard(date:LocalDate,lanes:Lanes,days:Map<String,Map<LocalDate,Long>>,state:Glance,
    data:()->Unit,all:(Int,String)->Unit,profile:()->Unit) {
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
    var loadDays by remember(end,span,includeLoad) { mutableStateOf<Map<LocalDate,Long>>(emptyMap()) }
    var loadStatus by remember(end,span,includeLoad) { mutableStateOf("Reading…") }
    if(!preview && includeLoad) {
        SecureScreen()
        LaunchedEffect(lifecycle,end,span,HealthGlance.pulls) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    loadStatus="Reading…"
                    snapshot(ctx,"load",span,end) { series ->
                        loadDays=series.mapNotNull { (d,v) -> v?.let { d to it } }.toMap()
                    }
                    loadStatus="No samples"
                    awaitCancellation()
                } catch(e:CancellationException) { throw e }
                catch(e:SecurityException) { loadStatus="Allow access" }
                catch(e:Exception) { loadStatus="Check access" }
                finally { loadDays=emptyMap() }
            }
        }
    }
    val series=days+("load" to if(preview) lanes.previewLoad else loadDays)
    val readings=codes.associateWith { code ->
        listOf(CompareStats.period(code,series[code].orEmpty(),span,end))+homePeers(lanes,code,span,end)
    }
    val labelDate=DateTimeFormatter.ofPattern("d MMM")
    val large=LargeText() || LocalDensity.current.fontScale>1.16f
    val reduced=LocalReducedMotion.current
    val active=detail?.takeIf { it in codes }
    val visible=if(active==null) codes else listOf(active)
    fun status(i:Int,code:String):String {
        if(i==0) return when {
            code=="load" -> if(preview) "No samples" else loadStatus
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
    val shape=RoundedCornerShape(28.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(listOf(Color(0xFA182D32),Color(0xFC0C151B))))
        .border(1.dp,Color.White.copy(.16f),shape).padding(horizontal=14.dp,vertical=12.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("Your circle",Modifier.weight(1f).semantics { heading() },color=Color.White,style=MaterialTheme.typography.headlineMedium)
            TextButton(onClick={editing=true}) { Text("Edit",color=accents[0]) }
        }
        val spans=homePeriods
        val periods=listOf("Yesterday","7 days","30 days")
        @Composable fun Period(i:Int,m:Modifier) {
            val on=span==spans[i]
            Box(m.clip(CircleShape).background(if(on) Color.White else Color.Transparent)
                .selectable(on,role=Role.Tab) {
                    span=spans[i]
                    if(!preview) prefs.edit().putInt("home_period",span).apply()
                }.heightIn(min=48.dp),contentAlignment=Alignment.Center) {
                Text(if(large) listOf("1d","7d","30d")[i] else periods[i],Modifier.clearAndSetSemantics { contentDescription=periods[i] },color=if(on) slate else Color.White,style=MaterialTheme.typography.labelLarge)
            }
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Color.Black.copy(.29f)).padding(3.dp)
            .selectableGroup()) {
            spans.indices.forEach { Period(it,Modifier.weight(1f)) }
        }
        Text(if(span==1) "Yesterday  ·  "+end.format(labelDate) else "Daily averages  ·  "+dates.first().format(labelDate)+" – "+end.format(labelDate),
            color=subdued,style=MaterialTheme.typography.bodySmall)
        @Composable fun Tile(code:String,m:Modifier) {
            val on=active==code
            val tint=accent(code)
            val own=readings.getValue(code)[0]
            val rounded=RoundedCornerShape(18.dp)
            Column(m.clip(rounded).background(tint.copy(if(on) .19f else .075f))
                .border(1.dp,tint.copy(if(on) .82f else .12f),rounded)
                .selectable(on,role=Role.Tab) { detail=if(on) null else code }
                .padding(horizontal=8.dp,vertical=11.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text(titleFor(code),color=tint,style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.Bold)
                Text(own?.let { chartValue(code,it.value.toLong()) } ?: status(0,code),
                    color=Color.White,style=if(own==null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleMedium)
                if(span>1 && own!=null) MiniTrace(dates.map { series[code]?.get(it) },tint)
                if(own!=null && partly(own).isNotEmpty()) Text(partly(own),color=subdued,style=MaterialTheme.typography.labelMedium)
            }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("You",Modifier.weight(1f),color=Color.White,style=MaterialTheme.typography.titleMedium)
            if(!large && active==null) Text("Tap a stat to focus",color=subdued,style=MaterialTheme.typography.bodySmall)
        }
        if(large) Column(Modifier.selectableGroup(),verticalArrangement=Arrangement.spacedBy(6.dp)) { codes.forEach { Tile(it,Modifier.fillMaxWidth()) } }
        else Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            codes.forEach { Tile(it,Modifier.weight(1f).fillMaxHeight()) }
        }
        if(active!=null) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(titleFor(active),Modifier.weight(1f),color=accent(active),style=MaterialTheme.typography.titleLarge)
                TextButton(onClick={detail=null}) { Text("Show all",color=Color.White) }
            }
        }
        if(active!=null && span>1 && readings.getValue(active)[0]!=null) key(active,span) { Surface(shape=RoundedCornerShape(20.dp)) {
            DailyChart(active,"Your "+titleFor(active).lowercase(),dates.map { it to series[active]?.get(it) })
        } }
        if(lanes.ids.isEmpty()) {
            Button(onClick=profile,colors=ButtonDefaults.buttonColors(containerColor=accents[0],contentColor=slate),modifier=Modifier.fillMaxWidth()) { Text("Find friends") }
        } else {
            val maxima=visible.associateWith { code -> readings.getValue(code).mapNotNull { it?.value }.maxOrNull() ?: 0 }
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Friends",style=MaterialTheme.typography.titleMedium,color=Color.White)
                    Text(homeChecked(date,lanes),Modifier.semantics { liveRegion=LiveRegionMode.Polite },
                        color=subdued,style=MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick=lanes.refresh,enabled=!lanes.loading,
                    modifier=Modifier.semantics { contentDescription="Refresh friends’ results" }) {
                    Text("Refresh",color=if(lanes.loading) subdued else accents[0])
                }
            }
            val shown=homeOrder(lanes.ids.size,lanes.favourite,more)
            shown.forEach { i ->
                val id=lanes.ids[i-1]
                val selected=person==id
                val name=lanes.names[i]
                key(id) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(if(selected) .10f else .045f))
                        .clickable(role=Role.Button,onClickLabel=if(selected) "Hide differences" else "Compare with $name") { person=if(selected) null else id }
                        .then(if(reduced) Modifier else Modifier.animateContentSize()).padding(horizontal=9.dp,vertical=10.dp),
                        verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(28.dp).background(Color.White.copy(.12f),CircleShape),contentAlignment=Alignment.Center) {
                                Text(initial(name),color=Color.White,style=MaterialTheme.typography.labelMedium,modifier=Modifier.clearAndSetSemantics {})
                            }
                            Text(if(i==lanes.favourite) "★ $name" else name,Modifier.weight(1f).semantics { if(i==lanes.favourite) stateDescription="Favourite" },maxLines=2,overflow=TextOverflow.Ellipsis,color=Color.White,style=MaterialTheme.typography.titleMedium)
                            Text(if(selected) "Hide" else "See gaps",style=MaterialTheme.typography.labelMedium,color=accents[0])
                        }
                        @Composable fun Result(code:String,m:Modifier) {
                            val row=readings.getValue(code)
                            val value=row[i]
                            val tint=accent(code)
                            val amount=comparisonFraction(value?.value,maxima.getValue(code))
                            val fill=animateFloatAsState(amount ?: 0f,if(reduced) snap() else tween(350),label="Shared result")
                            Column(m,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Text(titleFor(code),color=tint,style=MaterialTheme.typography.labelMedium)
                                Text(value?.let { chartValue(code,it.value.toLong()) } ?: status(i,code),color=if(value==null) subdued else Color.White,
                                    style=if(value==null) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium)
                                if(value!=null) {
                                    Canvas(Modifier.fillMaxWidth().height(8.dp)) {
                                        val y=size.height/2
                                        drawLine(tint.copy(.15f),Offset(0f,y),Offset(size.width,y),4.dp.toPx(),StrokeCap.Round)
                                        if(fill.value>0f) drawLine(tint,Offset(0f,y),Offset(size.width*fill.value,y),4.dp.toPx(),StrokeCap.Round)
                                        comparisonFraction(row[0]?.value,maxima.getValue(code))?.let {
                                            val x=size.width*it
                                            drawLine(Color.White,Offset(x,0f),Offset(x,size.height),2.dp.toPx())
                                        }
                                    }
                                    if(partly(value).isNotEmpty()) Text(partly(value),color=subdued,style=MaterialTheme.typography.labelMedium)
                                }
                                if(selected) Text(homeGap(row[0],value),color=Color.White,style=MaterialTheme.typography.bodySmall)
                            }
                        }
                        if(large) Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { visible.forEach { Result(it,Modifier.fillMaxWidth()) } }
                        else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            visible.forEach { Result(it,Modifier.weight(1f)) }
                        }
                        if(selected) {
                            HorizontalDivider(color=subdued.copy(.2f))
                            @Composable fun Favourite() {
                                val pinned=i==lanes.favourite
                                TextButton(onClick={ lanes.pin(if(pinned) null else id) }) {
                                    Text(if(pinned) "Remove favourite" else "Make favourite",color=accents[0])
                                }
                            }
                            @Composable fun ComparePerson() {
                                TextButton(onClick={ all(span,id) }) { Text("All stats  ↗",color=Color.White) }
                            }
                            if(large) Column { Favourite();ComparePerson() }
                            else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Favourite();ComparePerson() }
                        }
                    }
                }
            }
            if(lanes.ids.size>4) TextButton(onClick={more=!more}) { Text(if(more) "Show fewer" else "Show all ${lanes.ids.size} friends",color=accents[0]) }
            Text("White marks show your values. Only matching dates are included.",color=subdued,style=MaterialTheme.typography.bodySmall)
        }
        if(includeLoad) Text("Load is estimated from heart rate in Health Connect.",color=subdued,style=MaterialTheme.typography.bodySmall)
        if(codes.any { readings.getValue(it)[0]==null && status(0,it)!="Reading…" }) {
            TextButton(onClick=data) { Text("Check health access",color=accents[0]) }
        }
        TextButton(onClick={all(span,"")},modifier=Modifier.fillMaxWidth()) { Text("Compare all stats  ↗",color=accents[0]) }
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
