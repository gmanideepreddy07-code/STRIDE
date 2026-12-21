package app.stride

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
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.stride.domain.SharedAverage
import app.stride.design.LocalStrideColors

internal fun comparisonOrder(values:List<Int?>,focus:Int,xp:Boolean):List<Int> {
    val visible=if(focus in 1..values.lastIndex) listOf(0,focus) else values.indices.toList()
    return if(xp) visible.sortedByDescending { values[it] ?: -1 } else visible
}

internal fun comparisonFraction(value:Int?,peak:Int):Float? =
    value?.let { (it.toFloat()/peak.coerceAtLeast(1)).coerceIn(0f,1f) }

@Composable internal fun GroupChart(
    names:List<String>,values:List<List<SharedAverage?>>,focus:Int,span:Int,
    missing:(Int,Int)->String,open:((Int)->Unit)?
) {
    var metric by rememberSaveable { mutableIntStateOf(loadIndex) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable(focus) { mutableStateOf(false) }
    val isXp=metric==3
    val rows=values[metric]
    val scores=rows.map { it?.value }
    val order=comparisonOrder(scores,focus,isXp)
    val visible=if(expanded || order.size<=5) order else order.take(5).let { if(0 in it) it else it.take(4)+0 }
    val peak=order.mapNotNull { scores[it] }.maxOrNull() ?: 0
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val reduced=LocalReducedMotion.current

    val quick=listOf(loadIndex,8,0,3)
    val tone=when(metric) {
        loadIndex -> if(s.dark) Color(0xFFFF96AE) else Color(0xFFAC164A)
        0 -> if(s.dark) Color(0xFFCEB4FF) else Color(0xFF6542B3)
        8 -> if(s.dark) Color(0xFFD6F873) else Color(0xFF436205)
        else -> s.you
    }
    Column(Modifier.fillMaxWidth().innerGlass(26).padding(16.dp),verticalArrangement=Arrangement.spacedBy(15.dp)) {
        FlowRow(Modifier.fillMaxWidth().selectableGroup(),horizontalArrangement=Arrangement.spacedBy(4.dp),itemVerticalAlignment=Alignment.CenterVertically) {
            quick.forEach { i ->
                Box(Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).clip(CircleShape).selectable(metric==i,role=Role.Tab) { metric=i },contentAlignment=Alignment.Center) {
                    Text(if(i==loadIndex) "Load" else nameFor(i),Modifier.background(if(metric==i) tone else Color.Transparent,CircleShape).padding(horizontal=8.dp,vertical=8.dp),
                        color=if(metric==i) (if(s.dark) Color(0xFF121218) else Color.White) else c.onSurface,style=MaterialTheme.typography.labelLarge)
                }
            }
            TextButton(onClick={showMenu=true}) { Text("More") }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(nameFor(metric),style=MaterialTheme.typography.headlineMedium,modifier=Modifier.semantics { heading() })
                Text(when { span==1 -> "Yesterday"; isXp -> "Total over $span days"; else -> "Daily average over $span days" },
                    style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
            if(open!=null) TextButton(onClick={open(metric)}) { Text("Details ↗") }
        }
        if(metric==loadIndex) Text("Estimated from heart rate",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        if(!isXp && rows.size>1) rows.firstOrNull()?.let { mine ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(tone.copy(.13f)).padding(14.dp)) {
                Text("You",style=MaterialTheme.typography.labelLarge,color=c.onSurface)
                Text(matrixReading(label(mine.metric,mine.value)),color=c.onSurface,style=MaterialTheme.typography.displayMedium)
                if(partly(mine).isNotEmpty()) Text(partly(mine),style=MaterialTheme.typography.bodySmall)
                if(!isXp && rows.size>1) Text("The tick on each bar marks your reading.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
        }
        visible.filter { isXp || it!=0 || rows.firstOrNull()==null || rows.size==1 }.forEach { person ->
            key(names[person],person) {
                val row=rows[person]
                val fraction=comparisonFraction(row?.value,peak)
                val tint=if(person==0 || !isXp) tone else s.them
                val fill=animateFloatAsState(fraction ?: 0f,if(reduced) snap() else tween(400,easing=FastOutSlowInEasing),label="Relative result")
                val text=if(row!=null) label(row.metric,row.value) else missing(metric,person).let { if(it=="Tap to read") "Open details" else it }
                Column(Modifier.fillMaxWidth().semantics(mergeDescendants=true) {},verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                            Box(Modifier.size(10.dp).background(tint,if(person==0) CircleShape else RoundedCornerShape(3.dp)))
                            Text(names[person],style=MaterialTheme.typography.titleMedium,maxLines=2,overflow=TextOverflow.Ellipsis)
                        }
                        Text(text,style=if(row==null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleLarge,
                            color=if(row==null) c.onSurfaceVariant else c.onSurface)
                    }
                    if(row!=null) {
                        Canvas(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape)) {
                            drawRect(tint.copy(.12f))
                            if(fill.value>0f) drawRoundRect(Brush.horizontalGradient(listOf(tint.copy(.65f),tint)),
                                size=size.copy(width=size.width*fill.value),cornerRadius=androidx.compose.ui.geometry.CornerRadius(size.height/2))
                            if(!isXp) comparisonFraction(rows.firstOrNull()?.value,peak)?.let {
                                val tick=if(size.width>8.dp.toPx()) (size.width*it).coerceIn(4.dp.toPx(),size.width-4.dp.toPx()) else size.width/2
                                drawLine(c.onSurface,androidx.compose.ui.geometry.Offset(tick,0f),androidx.compose.ui.geometry.Offset(tick,size.height),3.dp.toPx())
                            }
                        }
                        if(partly(row).isNotEmpty()) Text(partly(row),style=MaterialTheme.typography.labelMedium,color=c.onSurfaceVariant)
                    }
                }
            }
        }
        if(order.size>5) TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "Show fewer" else "Show all ${order.size} people") }
        if(open!=null && rows.first()==null && missing(metric,0) in listOf("Tap to read","Allow access","Check Health","No records")) {
            FilledTonalButton(onClick={open(metric)}) { Text(if(metric==loadIndex) "Check heart-rate data" else "Read my "+nameFor(metric).lowercase()) }
        }
    }
    if(showMenu) AlertDialog(onDismissRequest={showMenu=false},title={Text("Choose a stat")},
        text={Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
            comparisonSections.forEach { (title,items) ->
                Text(title,Modifier.padding(vertical=8.dp),style=MaterialTheme.typography.titleMedium,color=c.primary)
                items.forEach { i ->
                    Row(Modifier.fillMaxWidth().selectable(i==metric,role=Role.RadioButton) { metric=i;showMenu=false }
                        .heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text(nameFor(i),Modifier.weight(1f))
                        RadioButton(selected=i==metric,onClick=null)
                    }
                }
            }
        }},confirmButton={TextButton(onClick={showMenu=false}) { Text("Close") }})
}
