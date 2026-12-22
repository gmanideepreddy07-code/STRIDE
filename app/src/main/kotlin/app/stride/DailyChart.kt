package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.*
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.*

internal fun chartValue(code:String,value:Long?):String=when {
    value==null -> "No records"
    code=="steps" -> "%,d".format(value)
    inHours(code) -> "${value/60}h ${value%60}m"
    else -> label(code,value.toInt())
}

internal fun differenceText(code:String,difference:Long):String {
    if(difference==0L) return "Same as"
    val amount=kotlin.math.abs(difference)
    val units=when(code) {
        "steps" -> "%,d steps".format(amount)
        "oxygen" -> "$amount percentage "+if(amount==1L) "point" else "points"
        else -> chartValue(code,amount)
    }
    return units+if(difference>0) " above" else " below"
}

internal fun DayContrast.contextLine(code:String):String =
    differenceText(code,amount-baseline)+" your prior average · "+chartValue(code,baseline)+" over $days recorded days"

/** Every day as a dot against your usual range. Drag, tap or use volume keys with TalkBack to read one. A missing day is a gap. */
@Composable internal fun DailyChart(code:String,title:String,points:List<Pair<LocalDate,Long?>>,partial:LocalDate?=null,usual:LongRange?=null,end:String="Yesterday") {
    if(points.isEmpty()) return
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val signal=when(code) {
        "load" -> if(s.dark) Color(0xFFFF9EB0) else Color(0xFFAB184D)
        "sleep" -> if(s.dark) Color(0xFFC8B6FF) else Color(0xFF6341BD)
        "steps" -> if(s.dark) Color(0xFFDAFF76) else Color(0xFF42610A)
        else -> s.you
    }
    var chosen by remember(code,points) { mutableIntStateOf(points.indexOfLast { it.second!=null && it.first!=partial }.takeIf { it>=0 } ?: points.lastIndex) }
    val (day,value)=points[chosen]
    val values=points.mapNotNull { it.second }
    val scale=scaleOf(code,values+listOfNotNull(usual?.first,usual?.last))
    val lines=ticks(code,scale)
    val measure=rememberTextMeasurer()
    val small=MaterialTheme.typography.labelMedium.copy(color=c.onSurfaceVariant)
    val marks=lines.map { it to measure.measure(tickLabel(code,it),small) }
    val gutter=with(LocalDensity.current) { (marks.maxOfOrNull { it.second.size.width } ?: 0).toDp()+14.dp }
    val stamp=DateTimeFormatter.ofPattern("EEEE, d MMMM")
    val words=when {
        value==null -> "Nothing was recorded this day"
        day==partial -> "So far today"
        usual!=null -> if(value<usual.first) "Below your usual range" else if(value>usual.last) "Above your usual range" else "Within your usual range"
        else -> DailyBrief.day(points,day,partial)?.contextLine(code) ?: "Recorded by your device"
    }
    Column(Modifier.fillMaxWidth().innerGlass(26).padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        if(title.isNotEmpty()) Text(title,style=MaterialTheme.typography.titleLarge,modifier=Modifier.semantics { heading() })
        Text(day.format(stamp),style=MaterialTheme.typography.labelLarge,color=c.onSurfaceVariant)
        Text(matrixReading(if(value==null) "No record" else chartValue(code,value)),style=MaterialTheme.typography.displayLarge,modifier=Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        Text(words,Modifier.background(signal.copy(.12f),RoundedCornerShape(14.dp)).padding(horizontal=10.dp,vertical=6.dp),style=MaterialTheme.typography.bodySmall,color=c.onSurface)
        Canvas(Modifier.fillMaxWidth().height(220.dp).padding(top=18.dp,end=gutter).semantics {
            contentDescription=(title.ifEmpty { "History" })+" by day"
            stateDescription=day.format(stamp)+", "+(if(value==null) "no record" else chartValue(code,value))+". "+words
            progressBarRangeInfo=ProgressBarRangeInfo(chosen.toFloat(),0f..points.lastIndex.coerceAtLeast(1).toFloat(),(points.size-2).coerceAtLeast(0))
            setProgress { chosen=it.roundToInt().coerceIn(points.indices);true }
        }.pointerInput(points) {
            fun read(x:Float) { val pad=12.dp.toPx();chosen=((x-pad)/(size.width-2*pad).coerceAtLeast(1f)*points.lastIndex).roundToInt().coerceIn(points.indices) }
            awaitEachGesture {
                val down=awaitFirstDown(requireUnconsumed=false)
                // Vertical movement still scrolls the page.
                val drag=awaitHorizontalTouchSlopOrCancellation(down.id) { change,_ -> change.consume();read(change.position.x) }
                if(drag!=null) horizontalDrag(drag.id) { it.consume();read(it.position.x) }
                else if(currentEvent.changes.none { it.isConsumed }) read(down.position.x)
            }
        }) {
            val pad=12.dp.toPx()
            val base=size.height-18.dp.toPx()
            fun x(i:Int)=if(points.size==1) size.width/2 else pad+(size.width-2*pad)*i/points.lastIndex
            fun y(v:Long)=base-(base-pad)*scale.at(v)
            usual?.let { drawRoundRect(s.band.copy(.6f),Offset(0f,y(it.last)),Size(size.width,(y(it.first)-y(it.last)).coerceAtLeast(3.dp.toPx())),CornerRadius(3.dp.toPx())) }
            marks.forEach { (v,text) ->
                drawLine(s.line,Offset(0f,y(v)),Offset(size.width,y(v)),1.dp.toPx())
                drawText(text,topLeft=Offset(size.width+10.dp.toPx(),y(v)-text.size.height/2f))
            }
            val wash=Brush.verticalGradient(listOf(signal.copy(.22f),Color.Transparent))
            drawLine(c.onSurfaceVariant.copy(.65f),Offset(x(chosen),0f),Offset(x(chosen),size.height),1.dp.toPx())
            points.zipWithNext().forEachIndexed { i,(a,b) ->
                val from=a.second;val to=b.second
                if(from!=null && to!=null) {
                    val area=Path().apply {
                        moveTo(x(i),base);lineTo(x(i),y(from));lineTo(x(i+1),y(to));lineTo(x(i+1),base);close()
                    }
                    drawPath(area,wash)
                    drawLine(signal,Offset(x(i),y(from)),Offset(x(i+1),y(to)),2.dp.toPx(),StrokeCap.Round)
                }
            }
            points.forEachIndexed { i,(date,v) ->
                if(v==null) drawLine(c.onSurfaceVariant,Offset(x(i)-4.dp.toPx(),base),Offset(x(i)+4.dp.toPx(),base),2.dp.toPx())
                else if(i!=chosen) {
                    val at=Offset(x(i),y(v))
                    val far=usual!=null && date!=partial && v !in usual
                    if(date==partial || far || points.size<=7) drawCircle(c.surface,5.dp.toPx(),at)
                    if(date==partial) drawCircle(s.dot,4.dp.toPx(),at,style=Stroke(2.dp.toPx())) else drawCircle(if(far) c.onSurface else signal,if(far || points.size<=7) 3.5.dp.toPx() else 2.dp.toPx(),at)
                }
            }
            value?.let { val at=Offset(x(chosen),y(it))
                drawCircle(signal.copy(.23f),15.dp.toPx(),at)
                drawCircle(c.surface,10.dp.toPx(),at)
                drawCircle(signal,7.dp.toPx(),at) }
        }
        Row(Modifier.fillMaxWidth().padding(top=4.dp,end=gutter).clearAndSetSemantics {},horizontalArrangement=Arrangement.SpaceBetween) {
            Text(points.first().first.format(DateTimeFormatter.ofPattern("d MMM")),style=small)
            if(usual!=null && !LargeText()) Text("Shaded: your usual",style=small)
            Text(end,style=small)
        }
        if(usual!=null && LargeText()) Text("Shaded: your usual",style=small)
        if(values.size<points.size) Text("${values.size} of ${points.size} days recorded. A dash at the bottom means no record.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
    }
}
