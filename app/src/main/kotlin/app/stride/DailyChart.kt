package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

internal fun chartValue(code:String,value:Long?):String=when {
    value==null -> "No records"
    code=="steps" -> "%,d".format(value)
    code=="sleep" || code in stages -> "${value/60}h ${value%60}m"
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

@Composable internal fun DailyChart(code:String,title:String,points:List<Pair<LocalDate,Long?>>,partial:LocalDate?=null) {
    if(points.isEmpty()) return
    val c=MaterialTheme.colorScheme
    val night=code=="sleep" || code in stages
    val tones=app.stride.design.LocalStrideTheme.current.series
    val tone=if(night) tones[1] else tones[0]
    var page by remember(code,points) { mutableIntStateOf(0) }
    val window=WeeklyRhythm.page(points.size,page)
    val dates=points.slice(window)
    var chosen by remember(code,points,page) { mutableIntStateOf(dates.indexOfLast { it.second!=null }.takeIf { it>=0 } ?: dates.lastIndex) }
    val selected=chosen
    val focus=dates[selected]
    val values=dates.mapNotNull { it.second }
    val mean=values.takeIf { it.isNotEmpty() }?.average()?.roundToLong()
    val max=points.mapNotNull { it.second }.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    val t=revealProgress(listOf(code,page,points))
    val stamp=DateTimeFormatter.ofPattern("EEE, d MMM")
    val labelDate=DateTimeFormatter.ofPattern("d MMM")
    Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(26.dp),color=c.surface,
        border=BorderStroke(1.dp,tone.copy(.18f))) {
        Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(tone.copy(.10f),Color.Transparent))).padding(16.dp),
            verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics { heading() })
            if(points.size>7) FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                TextButton(onClick={page++},enabled=window.first>0) { Text("Earlier") }
                TextButton(onClick={page--},enabled=page>0) { Text("Later") }
            }
            Text(focus.first.format(stamp)+(if(focus.first==partial) " · In progress" else ""),style=MaterialTheme.typography.bodyMedium,color=c.onSurfaceVariant)
            Text(chartValue(code,focus.second),style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold,
                modifier=Modifier.semantics { liveRegion=LiveRegionMode.Polite })
            DailyBrief.day(points,focus.first,partial)?.let { comparison ->
                Text(comparison.contextLine(code),style=MaterialTheme.typography.bodyMedium,color=c.onSurfaceVariant)
            }
            val count=dates.size
            Box(Modifier.fillMaxWidth().height(166.dp)) {
                Canvas(Modifier.fillMaxWidth().height(114.dp)) {
                    val slot=size.width/count
                    val base=size.height-8.dp.toPx()
                    val extent=base-12.dp.toPx()
                    fun x(i:Int)=(i+.5f)*slot
                    fun y(v:Long)=base-extent*(v.toFloat()/max)*t
                    for(i in 0..2) {
                        val guide=base-i*extent/2
                        drawLine(c.onSurface.copy(.09f),Offset(0f,guide),Offset(size.width,guide),1.dp.toPx())
                    }
                    val marker=x(selected)
                    drawRoundRect(tone.copy(.08f),Offset(marker-slot*.46f,0f),Size(slot*.92f,size.height),CornerRadius(12.dp.toPx()))
                    if(mean!=null) {
                        val mid=y(mean)
                        drawLine(c.onSurfaceVariant.copy(.55f),Offset(0f,mid),Offset(size.width,mid),1.dp.toPx(),
                            pathEffect=PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(),4.dp.toPx())))
                    }
                    if(night) {
                        dates.zipWithNext().forEachIndexed { i,(a,b) ->
                            val left=a.second ?: return@forEachIndexed
                            val right=b.second ?: return@forEachIndexed
                            val mid=(x(i)+x(i+1))/2
                            val path=Path().apply {
                                moveTo(x(i),y(left))
                                cubicTo(mid,y(left),mid,y(right),x(i+1),y(right))
                            }
                            drawPath(path,tone,style=Stroke(3.dp.toPx(),cap=StrokeCap.Round))
                            path.lineTo(x(i+1),base);path.lineTo(x(i),base);path.close()
                            drawPath(path,Brush.verticalGradient(listOf(tone.copy(.33f),tone.copy(.02f))))
                        }
                    }
                    dates.forEachIndexed { i,(_,v) ->
                        val pos=x(i)
                        if(v==null) {
                            drawLine(c.onSurfaceVariant,Offset(pos-4.dp.toPx(),base),Offset(pos+4.dp.toPx(),base),2.dp.toPx())
                        } else if(night || v==0L) {
                            val center=Offset(pos,y(v))
                            drawCircle(tone,if(i==selected) 7.dp.toPx() else 4.dp.toPx(),center)
                            drawCircle(c.surface,if(i==selected) 3.5.dp.toPx() else 2.dp.toPx(),center)
                        } else {
                            val top=minOf(base-2.dp.toPx(),y(v))
                            val w=minOf(slot*.56f,30.dp.toPx())
                            val ink=if(i==selected) tone else tone.copy(.60f)
                            drawRoundRect(Brush.verticalGradient(listOf(ink,ink.copy(alpha=ink.alpha*.48f)),startY=top,endY=base),
                                Offset(pos-w/2,top),Size(w,base-top),CornerRadius(w/2))
                        }
                    }
                }
                Row(Modifier.fillMaxSize()) {
                    dates.forEachIndexed { i,(day,v) ->
                        Box(Modifier.weight(1f).fillMaxHeight().clickable { chosen=i }
                            .semantics(mergeDescendants=true) {
                                this.selected=i==chosen
                                contentDescription=day.format(stamp)+", "+title+", "+chartValue(code,v)
                            },contentAlignment=Alignment.BottomCenter) {
                            Text(day.dayOfMonth.toString(),Modifier.padding(bottom=6.dp),style=MaterialTheme.typography.labelMedium,
                                color=if(i==selected) c.primary else c.onSurfaceVariant,fontWeight=if(i==selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
            Text(dates.first().first.format(labelDate)+" – "+dates.last().first.format(labelDate)+" · ${values.size}/$count recorded",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            if(mean!=null) Text("Dashed line · "+chartValue(code,mean)+" average",style=MaterialTheme.typography.bodyMedium)
            if(values.size<count) Text("A dash at the bottom means no record.",style=MaterialTheme.typography.bodySmall)
        }
    }
}
