package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.*

private val foam=Color(0xFFACF8DF)
internal val lagoon=Color(0xFF102B28)
private val frost=Brush.linearGradient(listOf(Color(0xED374844),Color(0xEA192B2C)))
internal val lime=Brush.linearGradient(listOf(Color(0xFFE3FBB0),Color(0xFF8EF0D6),Color(0xFF50CEBD)))
internal fun Modifier.pane(brush:Brush=frost,r:Int=25):Modifier {
    val shape=RoundedCornerShape(r.dp)
    return this.clip(shape).background(brush).border(1.dp,Color.White.copy(.29f),shape)
}

internal fun stepFraction(count:Long?,goal:Int):Float? =
    count?.takeIf { it>=0 && goal>0 }?.let { (it.toFloat()/goal).coerceIn(0f,1f) }

@Composable private fun StepDial(steps:Long?,loading:Boolean,open:()->Unit,modifier:Modifier) {
    val ctx=LocalContext.current
    val preview=LocalInspectionMode.current
    val prefs=remember(ctx,preview) { if(preview) null else ctx.getSharedPreferences("stride_spatial",0) }
    var goal by remember { mutableIntStateOf(prefs?.getInt("step_target",10000)?.coerceIn(1000,30000) ?: 10000) }
    var editing by rememberSaveable { mutableStateOf(false) }
    val ratio=stepFraction(steps,goal)
    val move=revealProgress(ratio ?: -1f)
    val value=steps?.let { "%,d".format(it) } ?: "—"
    val caption=if(steps==null) (if(loading) "Reading…" else "No reading") else "of %,d".format(goal)
    Column(modifier.pane().clickable(onClickLabel="Open step details",onClick=open).padding(12.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceEvenly) {
        Text("Daily steps",style=MaterialTheme.typography.titleMedium,color=Color.White)
        Box(Modifier.widthIn(max=192.dp).fillMaxWidth().aspectRatio(1.12f),contentAlignment=Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val radius=size.width*.424f
                val origin=Offset(size.width/2,size.height*.545f)
                val tl=origin-Offset(radius,radius)
                val dim=Size(radius*2,radius*2)
                val width=size.width*.076f
                val stroke=Stroke(width,cap=StrokeCap.Round)
                val progress=(ratio ?: 0f)*move
                fun position(at:Float,scale:Float=1f):Offset {
                    val a=(135f+270f*at)*PI/180
                    return origin+Offset(cos(a).toFloat(),sin(a).toFloat())*(radius*scale)
                }
                drawArc(Color.Black.copy(.33f),135f,270f,false,tl,dim,style=stroke)
                if(progress>0f) {
                    drawArc(Brush.horizontalGradient(listOf(Color(0xFF53D7C6),foam,Color(0xFFDAFFAD))),135f,270f*progress,false,tl,dim,style=stroke)
                    drawCircle(Color.White,width*.37f,position(progress))
                }
                for(i in 0..30) {
                    val t=i/30f
                    drawLine(Color.White.copy(if(t<=progress && progress>0f) .88f else .26f),position(t,.83f),position(t,if(i%5==0) .74f else .79f),1.3.dp.toPx(),StrokeCap.Round)
                }
            }
            if(!LargeText()) Column(Modifier.padding(top=10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Text(value,color=Color.White,style=MaterialTheme.typography.headlineMedium,fontSize=with(LocalDensity.current){ (if(value.length>5) 21.dp else 25.dp).toSp() })
                Text(caption,color=foam,style=MaterialTheme.typography.labelMedium)
            }
        }
        if(LargeText()) Text("$value $caption",color=Color.White,style=MaterialTheme.typography.titleLarge)
        TextButton(onClick={editing=true},modifier=Modifier.heightIn(min=48.dp),colors=ButtonDefaults.textButtonColors(contentColor=foam)) {
            Text("Edit goal",style=MaterialTheme.typography.labelLarge)
        }
    }
    if(editing) {
        var draft by rememberSaveable(goal) { mutableIntStateOf(goal) }
        AlertDialog(onDismissRequest={editing=false},title={Text("Daily step goal")},text={
            Column {
                Text("%,d steps".format(draft),style=MaterialTheme.typography.headlineMedium)
                Slider(value=draft.toFloat(),onValueChange={draft=(it/500).roundToInt()*500},valueRange=1000f..30000f,steps=57,
                    modifier=Modifier.semantics { contentDescription="Target steps";stateDescription="$draft steps" })
                Text("This only changes the goal ring. Your records and XP stay the same.")
            }
        },confirmButton={TextButton(onClick={goal=draft;prefs?.edit()?.putInt("step_target",goal)?.apply();editing=false}) { Text("Save goal") }},
        dismissButton={TextButton(onClick={editing=false}) { Text("Cancel") }})
    }
}

@Composable private fun ReadingCard(title:String,value:String,points:List<Long?>,bright:Boolean,open:()->Unit,modifier:Modifier) {
    val ink=if(bright) lagoon else Color.White
    val brush=if(bright) lime else Brush.linearGradient(listOf(Color(0xF358566D),Color(0xF234384D)))
    val grow=revealProgress(points)
    Column(modifier.pane(brush,22).clickable(role=Role.Button,onClick=open).padding(horizontal=15.dp,vertical=12.dp),
        verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Text(title,Modifier.weight(1f),color=ink,style=MaterialTheme.typography.labelLarge)
            Text("↗",Modifier.clearAndSetSemantics{},color=ink,style=MaterialTheme.typography.titleMedium)
        }
        Text(value,color=ink,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
        val peak=points.filterNotNull().maxOrNull()?.coerceAtLeast(1L)
        if(peak!=null) Canvas(Modifier.fillMaxWidth().height(23.dp)) {
            val dx=size.width/points.size
            points.forEachIndexed { i,v ->
                if(v!=null) {
                    val h=(v.toFloat()/peak*size.height*grow).coerceAtLeast(2f)
                    val w=dx*.56f
                    drawRoundRect(if(bright) lagoon.copy(.67f) else Color(0xFFCFC6FF),
                        Offset(dx*i+(dx-w)/2,size.height-h),Size(w,h),CornerRadius(w*.28f))
                }
            }
        } else Text("View details",style=MaterialTheme.typography.labelMedium,color=ink)
    }
}

@Composable private fun FriendGlass(lanes:Lanes,compare:(Int)->Unit) {
    val order=lanes.names.indices.sortedByDescending { lanes.xp[it]?.value ?: -1 }
    val shown=order.take(4).let { if(0 in it) it else it.dropLast(1)+0 }
    Column(Modifier.fillMaxWidth().pane().padding(horizontal=15.dp,vertical=8.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).clickable { compare(0) },verticalAlignment=Alignment.CenterVertically) {
            Text("Friends",Modifier.weight(1f).semantics{heading()},style=MaterialTheme.typography.titleLarge,color=Color.White)
            Text("Compare  ↗",style=MaterialTheme.typography.labelLarge,color=foam)
        }
        if(lanes.ids.isEmpty()) {
            TextButton(onClick={compare(0)}) { Text("Find friends to compare",color=Color.White) }
        } else {
            Text("XP  ·  Last 7 full days",style=MaterialTheme.typography.labelMedium,color=Color.White.copy(.8f))
            shown.forEach { i ->
                val name=lanes.names[i]
                val score=lanes.xp[i]?.value
                val label=score?.let { "$it XP" } ?: lanes.missing[i]
                val color=if(i==0) foam else Color.White
                val grow=revealProgress(name+label)
                Row(Modifier.fillMaxWidth().clickable { compare(i) }.heightIn(min=48.dp)
                    .clearAndSetSemantics { contentDescription="$name, $label";role=Role.Button;onClick { compare(i);true } },
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(30.dp).background(color.copy(.16f),CircleShape),contentAlignment=Alignment.Center) {
                        Text(initial(name),color=color,style=MaterialTheme.typography.labelLarge)
                    }
                    Text(name,Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis,color=color,style=MaterialTheme.typography.titleSmall)
                    if(score!=null && !LargeText()) Box(Modifier.weight(1.45f).height(8.dp).clip(CircleShape).background(Color.Black.copy(.26f))) {
                        val fraction=(score.toFloat()/(PersonalXp.DAILY*7)).coerceIn(0f,1f)*grow
                        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(color,CircleShape))
                    }
                    Text(label,color=color,style=MaterialTheme.typography.labelMedium)
                }
            }
            if(order.size>shown.size) TextButton(onClick={compare(0)}) { Text("See all friends",color=foam) }
        }
    }
}

@Composable internal fun SpatialToday(date:LocalDate,xp:PersonalXp?,lanes:Lanes,history:HealthHistory?,state:Glance,
    find:()->Unit,profile:()->Unit,compare:(Int)->Unit,health:(String)->Unit,data:()->Unit,save:()->Unit,saving:Boolean,note:String,compareLoad:()->Unit) {
    val more=GoogleHealth.more
    val days=remember(history,more){statDays(history,more)}
    val week=remember(date){(6 downTo 0).map { date.minusDays(it.toLong()) }}
    val steps=days["steps"]?.get(date)
    val sleep=days["sleep"]?.get(date)
    val heartKey=listOf("bpm","pulse").firstOrNull { days[it]?.get(date)!=null }
    val current=xp?.dates?.contains(date)==true
    fun open(code:String) {
        if(code in days) health(code) else data()
    }
    @Composable fun Gauges() {
        val single=LargeText()
        @Composable fun Minis(modifier:Modifier) {
            Column(modifier,verticalArrangement=Arrangement.spacedBy(10.dp)) {
                ReadingCard("Sleep",sleep?.let { label("sleep",it.toInt()) } ?: "—",week.map { days["sleep"]?.get(it) },false,{open("sleep")},Modifier.fillMaxWidth())
                if(heartKey!=null) {
                    ReadingCard(if(heartKey=="bpm") "Heart rate" else "Resting pulse",label(heartKey,days.getValue(heartKey).getValue(date).toInt()),
                        week.map { days[heartKey]?.get(it) },true,{open(heartKey)},Modifier.fillMaxWidth())
                } else {
                    ReadingCard("Saved days",xp?.let { ledger -> week.count { it in ledger.dates }.toString()+" / 7" } ?: "—",
                        week.map { d -> xp?.let { if(d in it.dates) 1L else 0L } },true,{compare(0)},Modifier.fillMaxWidth())
                }
            }
        }
        if(single) {
            StepDial(steps,state==Glance.Loading,{open("steps")},Modifier.fillMaxWidth())
            Minis(Modifier.fillMaxWidth())
        } else Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            StepDial(steps,state==Glance.Loading,{open("steps")},Modifier.weight(1.12f).fillMaxHeight())
            Minis(Modifier.weight(1f))
        }
    }
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x9F071711),Color(0x40102B28),Color(0xED102B28)))))
        BoxWithConstraints(Modifier.align(Alignment.TopCenter).widthIn(max=1040.dp).fillMaxWidth().padding(horizontal=15.dp).padding(bottom=18.dp)) {
            val wide=maxWidth>=700.dp && !LargeText()
            Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Wordmark(Modifier.weight(1f),Color.White)
                    IconAction(10,"Find anything",Color.White,click=find)
                    IconAction(4,"Your profile and settings",Color.White,click=profile)
                }
                @Composable fun Hero() {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).border(1.dp,Color.White.copy(.32f),RoundedCornerShape(26.dp))) {
                        Image(painterResource(R.drawable.stride_run),null,Modifier.matchParentSize(),contentScale=ContentScale.Crop)
                        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(Color(0xD410191B),Color(0x3010191B),Color(0x7710191B)))))
                        Column(Modifier.fillMaxWidth().heightIn(min=142.dp).padding(17.dp),verticalArrangement=Arrangement.SpaceBetween) {
                            Text(date.format(DateTimeFormatter.ofPattern("EEE, d MMM")),Modifier.background(Color.Black.copy(.45f),CircleShape).padding(horizontal=12.dp,vertical=6.dp),color=Color.White,style=MaterialTheme.typography.labelMedium)
                            FlowRow(Modifier.fillMaxWidth().padding(top=10.dp),horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
                                Column {
                                    Text("Today",Modifier.semantics { heading() },color=Color.White,style=MaterialTheme.typography.displaySmall)
                                    Text(xp?.let { "Level ${it.level}  ·  ${it.total} XP" } ?: "Daily progress",color=Color.White,style=MaterialTheme.typography.bodySmall)
                                }
                                if(current) Text("Saved  ✓",Modifier.background(lagoon,CircleShape).padding(13.dp),color=foam,style=MaterialTheme.typography.labelLarge)
                                else if(xp!=null) Button(onClick=save,enabled=!saving,colors=ButtonDefaults.buttonColors(containerColor=foam,contentColor=lagoon)) { Text(if(saving) "Saving…" else "Save today") }
                            }
                        }
                    }
                }
                if(wide) Row(horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(12.dp)) { Hero();LoadWeek(date,compareLoad,data);FriendGlass(lanes,compare) }
                    Column(Modifier.weight(1f)) { Gauges() }
                } else { Hero();LoadWeek(date,compareLoad,data);Gauges();FriendGlass(lanes,compare) }
                if(note.isNotEmpty()) Text(note,Modifier.pane().padding(12.dp).semantics { liveRegion=LiveRegionMode.Polite },color=Color.White)
            }
        }
    }
}

@Composable internal fun BoxScope.RoomBackdrop() {
    Image(painterResource(R.drawable.stride_room),null,Modifier.matchParentSize(),contentScale=ContentScale.Crop)
    val dark=app.stride.design.LocalStrideColors.current.dark
    Box(Modifier.matchParentSize().background(Brush.verticalGradient(
        if(dark) listOf(Color(0xA40A201D),Color(0x56102B28),Color(0xB8102926))
        else listOf(Color(0xABE9FFF4),Color(0x18102B28),Color(0x60102926)))))
}

@Composable internal fun Modifier.windowGlass():Modifier {
    val dark=app.stride.design.LocalStrideColors.current.dark
    return pane(Brush.linearGradient(if(dark) listOf(Color(0xEB243B37),Color(0xDC0B2120))
        else listOf(Color(0xECF7FFFA),Color(0xD3E2F5EE))),30)
}

@Composable internal fun Modifier.innerGlass(radius:Int=22):Modifier {
    val dark=app.stride.design.LocalStrideColors.current.dark
    return pane(Brush.linearGradient(if(dark) listOf(Color(0x2029A88D),Color(0x13FFFFFF))
        else listOf(Color(0xDBFFFFFF),Color(0x7ADAF5ED))),radius)
}
