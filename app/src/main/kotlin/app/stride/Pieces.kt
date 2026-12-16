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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import app.stride.design.LocalStrideColors
import kotlin.math.*

/* Same names as Material's buttons, so every screen in this package gets STRIDE's shape and touch size. */
@Composable fun Button(onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true,content:@Composable RowScope.()->Unit)=
    androidx.compose.material3.Button(onClick,modifier.heightIn(min=48.dp),enabled,MaterialTheme.shapes.medium,content=content)
@Composable fun FilledTonalButton(onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true,content:@Composable RowScope.()->Unit)=
    androidx.compose.material3.FilledTonalButton(onClick,modifier.heightIn(min=48.dp),enabled,MaterialTheme.shapes.medium,content=content)
@Composable fun OutlinedButton(onClick:()->Unit,modifier:Modifier=Modifier,enabled:Boolean=true,content:@Composable RowScope.()->Unit)=
    FilledTonalButton(onClick,modifier,enabled,content)

@Composable internal fun LargeText()=LocalDensity.current.fontScale>1.35f

/** The underlined tabs inside a screen. [SectionPicker] is for changing what a chart shows. */
@Composable internal fun SubTabs(labels:List<String>,active:Int,pick:(Int)->Unit) {
    val c=MaterialTheme.colorScheme
    Column {
        Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),horizontalArrangement=Arrangement.spacedBy(22.dp)) {
            labels.forEachIndexed { i,label ->
                Box(Modifier.selectable(i==active,role=Role.Tab) { pick(i) }.heightIn(min=48.dp).width(IntrinsicSize.Max),contentAlignment=Alignment.Center) {
                    Text(label,style=MaterialTheme.typography.titleMedium,color=if(i==active) c.onSurface else c.onSurfaceVariant)
                    if(i==active) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp).background(c.onSurface))
                }
            }
        }
        HorizontalDivider()
    }
}

@Composable internal fun IconAction(index:Int,label:String,tint:Color=MaterialTheme.colorScheme.onSurface,badge:Int=0,click:()->Unit) {
    val c=MaterialTheme.colorScheme
    Box(Modifier.size(48.dp).clearAndSetSemantics {
        contentDescription=label;role=Role.Button;onClick { click();true }
    }) {
        Box(Modifier.fillMaxSize().clip(CircleShape).clickable(onClick=click),contentAlignment=Alignment.Center) { Glyph(index,tint) }
        if(badge>0) Box(Modifier.align(Alignment.TopEnd).heightIn(min=19.dp).widthIn(min=19.dp).background(c.onSurface,CircleShape),contentAlignment=Alignment.Center) {
            Text("$badge",color=c.surface,fontSize=12.sp,lineHeight=14.sp,fontWeight=FontWeight.Bold)
        }
    }
}

internal fun initial(name:String)=name.removePrefix("@").take(1).uppercase()

@Composable internal fun Dotted(text:String,color:Color,square:Boolean=false,modifier:Modifier=Modifier) {
    Row(modifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
        Box(Modifier.size(11.dp).background(color,if(square) RoundedCornerShape(3.dp) else CircleShape))
        Text(text,style=MaterialTheme.typography.labelLarge)
    }
}

/** Everyday limits per stat, widened when a value falls outside, so a dot never sits in the wrong place. */
internal fun scaleOf(code:String,values:List<Long>):ClosedFloatingPointRange<Float> {
    val (low,high)=when(code) {
        "sleep" -> 360 to 540
        "steps" -> 2000 to 12000
        "xp" -> 0 to 350
        "pulse","bpm" -> 45 to 85
        "light" -> 120 to 330
        "deep","rem" -> 30 to 150
        "distance" -> 0 to 10000
        "floors" -> 0 to 20
        "load" -> 0 to 40
        "hrv" -> 20 to 90
        "oxygen" -> 90 to 100
        "resp" -> 10 to 20
        "vo2","runvo2" -> 25 to 60
        "weight" -> ((values.minOrNull() ?: 61000L)-1000).toInt() to ((values.maxOrNull() ?: 79000L)+1000).toInt()
        "fat" -> 100 to 350
        "skin" -> 300 to 370
        "temp" -> 360 to 380
        "glucose" -> 70 to 140
        "calories" -> 1200 to 3500
        "burned" -> 0 to 1000
        "sitting" -> 240 to 900
        "climb" -> 0 to 100
        "swim" -> 0 to 500
        else -> 0 to 60
    }
    return minOf(low.toLong(),values.minOrNull() ?: low.toLong()).toFloat()..maxOf(high.toLong(),values.maxOrNull() ?: high.toLong()).toFloat()
}
internal fun ClosedFloatingPointRange<Float>.at(value:Long)=((value-start)/(endInclusive-start)).coerceIn(0f,1f)

/**
 * One line for every stat. Orange is you, blue is who you compare with, grey dots are the other friends
 * and the grey band is your usual range. Missing people are simply not drawn. Rows describe it in words.
 */
@Composable internal fun Ruler(code:String,you:Long?,them:Long?=null,initial:String="",average:Boolean=false,others:List<Long> = emptyList(),usual:LongRange?=null) {
    val s=LocalStrideColors.current
    val bg=MaterialTheme.colorScheme.surface
    val scale=scaleOf(code,listOfNotNull(you,them,usual?.first,usual?.last)+others)
    val measure=rememberTextMeasurer()
    val letter=with(LocalDensity.current) { TextStyle(color=s.onThem,fontSize=12.dp.toSp(),fontWeight=FontWeight.Bold) }
    val t=revealProgress(listOf(code,you,them))
    Canvas(Modifier.fillMaxWidth().height(30.dp)) {
        val r=11.dp.toPx()
        val mid=center.y
        fun x(v:Long)=r+(size.width-2*r)*scale.at(v)
        drawLine(s.line,Offset(0f,mid),Offset(size.width,mid),2.dp.toPx())
        usual?.let { drawRoundRect(s.band,Offset(x(it.first),mid-7.dp.toPx()),Size((x(it.last)-x(it.first)).coerceAtLeast(4.dp.toPx()),14.dp.toPx()),CornerRadius(3.dp.toPx())) }
        others.forEach { v ->
            drawCircle(bg,8.dp.toPx(),Offset(x(v),mid));drawCircle(s.dot,6.dp.toPx(),Offset(x(v),mid))
        }
        them?.let { v ->
            val at=Offset(x(v),mid)
            if(average) {
                drawRoundRect(bg,Offset(at.x-5.dp.toPx(),mid-14.dp.toPx()),Size(10.dp.toPx(),28.dp.toPx()),CornerRadius(4.dp.toPx()))
                drawRoundRect(s.them,Offset(at.x-3.dp.toPx(),mid-12.dp.toPx()),Size(6.dp.toPx(),24.dp.toPx()),CornerRadius(3.dp.toPx()))
            } else {
                drawCircle(bg,r+2.dp.toPx(),at);drawCircle(s.them,r,at)
                val text=measure.measure(initial,letter)
                drawText(text,topLeft=Offset(at.x-text.size.width/2f,mid-text.size.height/2f))
            }
        }
        you?.let { v ->
            val at=Offset(r+(x(v)-r)*t,mid)
            drawCircle(bg,r+2.dp.toPx(),at);drawCircle(s.you,r,at)
        }
    }
}

internal data class PersonBar(val name:String,val value:Int?,val text:String,val color:Color,val note:String="")

/** Bars from zero, one per person. Someone without a result gets words, never an empty bar. */
@Composable internal fun PersonBars(rows:List<PersonBar>) {
    val c=MaterialTheme.colorScheme
    val peak=maxOf(1,rows.maxOfOrNull { it.value ?: 0 } ?: 0)
    val t=revealProgress(rows.map { it.name to it.value })
    Column(Modifier.fillMaxWidth()) {
        rows.forEach { row ->
            val box=Modifier.fillMaxWidth().semantics(mergeDescendants=true) {}.heightIn(min=48.dp).padding(vertical=4.dp)
            @Composable fun Name(m:Modifier)=Text(row.name,m,style=MaterialTheme.typography.bodyLarge,maxLines=2,overflow=TextOverflow.Ellipsis)
            @Composable fun Bar(m:Modifier)=Box(m) {
                if(row.value!=null && row.value>0) Box(Modifier.fillMaxWidth((row.value.toFloat()/peak*t).coerceAtLeast(.01f)).height(14.dp).background(row.color,RoundedCornerShape(topEnd=4.dp,bottomEnd=4.dp)))
            }
            @Composable fun Value(m:Modifier,align:TextAlign)=Column(m) {
                Text(row.text,Modifier.fillMaxWidth(),textAlign=align,style=if(row.value==null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleMedium,
                    color=if(row.value==null) c.onSurfaceVariant else c.onSurface)
                if(row.note.isNotEmpty()) Text(row.note,Modifier.fillMaxWidth(),textAlign=align,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
            if(LargeText()) Column(box,verticalArrangement=Arrangement.spacedBy(4.dp)) { Name(Modifier);Value(Modifier,TextAlign.Start);Bar(Modifier.fillMaxWidth()) }
            else Row(box,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                // Fixed label widths, so every bar is measured against the same length.
                val scale=LocalDensity.current.fontScale.coerceAtLeast(1f)
                Name(Modifier.width(84.dp*scale));Bar(Modifier.weight(1f));Value(Modifier.width(96.dp*scale),TextAlign.End)
            }
        }
    }
}

/** Parts of a whole on one line, with the longest person filling the width. */
@Composable internal fun SplitBar(parts:List<Int>,longest:Int) {
    val s=LocalStrideColors.current
    Row(Modifier.fillMaxWidth((parts.sum().toFloat()/maxOf(1,longest)).coerceIn(.02f,1f)).height(28.dp),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
        parts.forEachIndexed { i,v -> if(v>0) Box(Modifier.weight(v.toFloat()).fillMaxHeight().background(s.stages[i],RoundedCornerShape(4.dp))) }
    }
}

/** Seven boxes, one per day of a challenge. */
@Composable internal fun SevenDays(count:Int,color:Color) {
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.spacedBy(4.dp)) {
        repeat(7) { Box(Modifier.weight(1f).height(18.dp).background(if(it<count) color else LocalStrideColors.current.fill,RoundedCornerShape(3.dp))) }
    }
}

/** A round step that gives two to five lines across [range]. */
internal fun inHours(code:String)=code=="sleep" || code=="sitting" || code in stages
internal fun ticks(code:String,range:ClosedFloatingPointRange<Float>):List<Long> {
    val minutes=inHours(code)
    val steps=if(minutes) listOf(15L,30L,60L,120L,240L,480L) else (0..6).flatMap { p -> listOf(1L,2L,5L).map { it*10.0.pow(p).toLong() } }
    val span=range.endInclusive-range.start
    val step=steps.firstOrNull { span/it<=5 } ?: steps.last()
    return (ceil(range.start/step).toLong()..floor(range.endInclusive/step).toLong()).map { it*step }
}
internal fun tickLabel(code:String,v:Long)=when {
    inHours(code) -> if(v%60==0L) "${v/60}h" else "${v/60}h${v%60}"
    code=="distance" -> "${v/1000} km"
    code=="weight" -> "%.1f".format(v/1000.0)
    code in listOf("fat","skin","temp") -> "%.1f".format(v/10.0)
    v>=1000 && v%1000==0L -> "${v/1000}k"
    else -> "$v"
}
