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
    missing:(Int,Int)->String,open:((Int)->Unit)?,choose:(Int)->Unit,favourite:Int,pinned:Set<String>
) {
    var metric by rememberSaveable { mutableIntStateOf(loadIndex) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var people by rememberSaveable { mutableStateOf(false) }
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
    @Composable fun Picker(caption:String,value:String,m:Modifier,action:()->Unit) {
        Row(m.innerGlass(18).clickable(role=Role.Button,onClick=action).heightIn(min=60.dp).padding(horizontal=12.dp,vertical=8.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(caption,style=MaterialTheme.typography.labelMedium,color=c.onSurfaceVariant)
                Text(value,style=MaterialTheme.typography.titleMedium,maxLines=2,overflow=TextOverflow.Ellipsis)
            }
            Text("⌄",Modifier.clearAndSetSemantics {},color=c.primary,fontSize=21.sp)
        }
    }
    val who=if(focus==0) "Everyone" else names[focus]
    if(LargeText()) Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Picker("Compare with",who,Modifier.fillMaxWidth()) { people=true }
        Picker("Choose stat",nameFor(metric),Modifier.fillMaxWidth()) { showMenu=true }
    } else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Picker("Compare with",who,Modifier.weight(1f)) { people=true }
        Picker("Choose stat",nameFor(metric),Modifier.weight(1f)) { showMenu=true }
    }
    Column(Modifier.fillMaxWidth().innerGlass(26).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        FlowRow(Modifier.fillMaxWidth().selectableGroup(),horizontalArrangement=Arrangement.spacedBy(4.dp),itemVerticalAlignment=Alignment.CenterVertically) {
            quick.forEach { i ->
                Box(Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).clip(CircleShape).selectable(metric==i,role=Role.Tab) { metric=i },contentAlignment=Alignment.Center) {
                    Text(if(i==loadIndex) "Load" else nameFor(i),Modifier.background(if(metric==i) tone else Color.Transparent,CircleShape).padding(horizontal=8.dp,vertical=8.dp),
                        color=if(metric==i) (if(s.dark) Color(0xFF121218) else Color.White) else c.onSurface,style=MaterialTheme.typography.labelLarge)
                }
            }
            if(focus!=0) TextButton(onClick={choose(0)}) { Text("Everyone") }
        }
        Row(verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(nameFor(metric),style=MaterialTheme.typography.titleLarge,modifier=Modifier.semantics { heading() })
                Text(when { span==1 -> "Yesterday"; isXp -> "Total over $span days"; else -> "Daily average over $span days" },
                    style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
            if(open!=null) TextButton(onClick={open(metric)}) { Text("Details ↗") }
        }
        if(!isXp && rows.size>1) rows.firstOrNull()?.let { mine ->
            FlowRow(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(tone.copy(.13f)).padding(12.dp),
                horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
                Text("You",style=MaterialTheme.typography.titleMedium)
                Text(matrixReading(label(mine.metric,mine.value)),style=MaterialTheme.typography.headlineMedium)
                if(partly(mine).isNotEmpty()) Text(partly(mine),style=MaterialTheme.typography.bodySmall)
            }
        }
        visible.filter { isXp || it!=0 || rows.firstOrNull()==null || rows.size==1 }.forEach { person ->
            key(names[person],person) {
                val row=rows[person]
                val fraction=comparisonFraction(row?.value,peak)
                val tint=if(person==0 || !isXp) tone else s.them
                val fill=animateFloatAsState(fraction ?: 0f,if(reduced) snap() else tween(400,easing=FastOutSlowInEasing),label="Relative result")
                val text=if(row!=null) label(row.metric,row.value) else missing(metric,person).let { if(it=="Tap to read") "Open details" else it }
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .then(if(person==0) Modifier else Modifier.clickable(role=Role.Button,
                        onClickLabel=if(focus==0) "Compare with "+names[person] else "Show everyone") {
                            choose(if(focus==0) person else 0)
                        }).heightIn(min=48.dp).padding(vertical=5.dp).semantics(mergeDescendants=true) {},
                    verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                            Box(Modifier.size(10.dp).background(tint,if(person==0) CircleShape else RoundedCornerShape(3.dp)))
                            Text(if(person>0 && person==favourite) "★ "+names[person] else names[person],style=MaterialTheme.typography.titleMedium,maxLines=2,overflow=TextOverflow.Ellipsis)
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
        if(focus>0 && !isXp) friendGap(metric,rows[0],rows[focus])?.let {
            Text(it,style=MaterialTheme.typography.titleMedium,color=c.onSurface)
        }
        if(!isXp && rows.firstOrNull()!=null && rows.size>1)
            Text("Ticks mark your reading. "+if(focus==0) "Tap a friend to compare." else "Tap their row to show everyone.",
                color=c.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
        if(metric==loadIndex) Text("Estimated from heart rate",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        if(order.size>5) TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "Show fewer" else "Show all ${order.size} people") }
        if(open!=null && rows.first()==null && missing(metric,0) in listOf("Tap to read","Allow access","Check Health","No records")) {
            FilledTonalButton(onClick={open(metric)}) { Text(if(metric==loadIndex) "Check heart-rate data" else "Read my "+nameFor(metric).lowercase()) }
        }
    }
    if(showMenu || people) {
        val choosingPeople=people
        var query by remember(choosingPeople) { mutableStateOf("") }
        fun close() { people=false;showMenu=false }
        val groups=if(choosingPeople) listOf("" to names.indices.toList()) else comparisonSections
        fun title(i:Int)=if(choosingPeople) { if(i==0) "Everyone" else names[i] } else nameFor(i)
        val sections=groups.mapNotNull { (label,items) ->
            val matches=items.filter { i -> label.contains(query.trim(),true) || title(i).contains(query.trim(),true) ||
                (!choosingPeople && metrics[i].first.contains(query.trim(),true)) }
            if(matches.isEmpty()) null else label to matches
        }
        AlertDialog(onDismissRequest={close()},title={Text(if(choosingPeople) "Compare with" else "Choose a stat")},
            text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),
                    label={Text(if(choosingPeople) "Search friends" else "Search stats")},singleLine=true)
                if(sections.isEmpty()) Text("No matches. Try a shorter search.")
                key(query) {
                    Column(Modifier.weight(1f,fill=false).verticalScroll(rememberScrollState()).selectableGroup()) {
                        sections.forEach { (heading,items) ->
                            if(heading.isNotBlank()) Text(heading,Modifier.padding(vertical=8.dp),style=MaterialTheme.typography.titleMedium,color=c.primary)
                            items.forEach { i ->
                                val selected=i==if(choosingPeople) focus else metric
                                val star=if(choosingPeople) i>0 && favourite==i else metrics[i].first in pinned
                                Row(Modifier.fillMaxWidth().selectable(selected,role=Role.RadioButton) {
                                    if(choosingPeople) choose(i) else metric=i
                                    close()
                                }.heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                                    Text((if(star) "★ " else "")+title(i),Modifier.weight(1f))
                                    RadioButton(selected=selected,onClick=null)
                                }
                            }
                        }
                    }
                }
            }},confirmButton={TextButton(onClick={close()}) { Text("Close") }})
    }
}
