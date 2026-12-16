package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import app.stride.domain.*
import kotlin.math.*

private val sections=listOf(
    "Daily highlights" to listOf(0,8,1,11),
    "Sleep stages" to listOf(4,5,6,7),
    "Movement" to listOf(9,10),
    "Heart & breathing" to listOf(2,17,18,19,20,21),
    "Heart-rate zones" to listOf(12,13,14,15,16)
)
private fun nameFor(i:Int)=when(i) {
    2 -> "Resting pulse"
    11 -> "Cardio load estimate"
    19 -> "Blood oxygen"
    20 -> "Breathing"
    else -> metrics[i].second
}

@Composable internal fun AllStats(names:List<String>,values:List<List<SharedAverage?>>,span:Int,
    sample:Boolean=false,featured:Int=0,follow:((Int)->Unit)?=null,pinned:Set<String> = emptySet(),missing:List<List<String>> = emptyList(),previous:Int?=null,changes:Map<String,List<String>> = emptyMap(),brief:Map<String,DayContrast> = emptyMap(),pick:(Int)->Unit) {
    val c=MaterialTheme.colorScheme
    var page by remember(names,featured) { mutableIntStateOf((featured-1).coerceAtLeast(0)/3) }
    val pages=((names.size-1+2)/3).coerceAtLeast(1)
    val positions=listOf(0)+names.indices.drop(1+page*3).take(3)
    val display=remember(names) { FriendBoard.displayNames(names) }
    val participants=positions.map { display[it] }
    val xp=values[3]
    val ranks=FriendBoard.xpPlaces(xp.map { it?.value })
    var focus by remember(page,names,featured) { mutableIntStateOf(positions.indexOf(featured).coerceAtLeast(0)) }
    val active=positions[focus]
    val t=revealProgress(listOf(span,page))
    val fs=LocalDensity.current.fontScale
    val theme=app.stride.design.LocalStrideTheme.current
    val people=theme.series
    val apple=theme==app.stride.design.StrideTheme.Apple
    if(pages>1) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
        TextButton(onClick={page--},enabled=page>0) { Text("Previous") }
        Text("${page+1} of $pages")
        TextButton(onClick={page++},enabled=page+1<pages) { Text("Next") }
    }
    val updated=metrics.indices.filter { changes[metrics[it].first].orEmpty().isNotEmpty() }
    if(follow!=null && positions.size>1) {
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            positions.forEachIndexed { n,i ->
                FilterChip(selected=focus==n,onClick={focus=n},
                    label={Text(if(i==0) "Everyone" else display[i])},
                    modifier=Modifier.heightIn(min=48.dp))
            }
        }
        if(active!=0 || featured>0) TextButton(onClick={follow(if(active==featured) 0 else active)}) {
            Text(if(active==0 || active==featured) "Clear favourite" else "Always compare with "+display[active])
        }
    }
    @Composable fun Standings() {
        val week=GroupPulse.week(xp,xp.firstOrNull { it!=null }?.date.orEmpty())
        val shape=RoundedCornerShape(29.dp)
        Surface(shape=shape,color=c.surface,contentColor=c.onSurface,shadowElevation=if(apple) 4.dp else 0.dp,
            border=BorderStroke(1.dp,Brush.linearGradient(listOf(c.primary.copy(.32f),c.outlineVariant,people[1].copy(.21f))))) {
            Column(Modifier.fillMaxWidth().background(Brush.radialGradient(listOf(lerp(c.surface,people[0],if(apple) .12f else .15f),c.surface,lerp(c.surface,people[1],.07f)),
                center=Offset.Zero,radius=890f)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Text(if(span==7) "Weekly XP" else "Group XP",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
                    if(sample) Text("Sample",color=people[0],style=MaterialTheme.typography.labelLarge)
                    else TextButton(onClick={pick(3)}) { Text("Details  ›",color=people[0]) }
                }
                if(xp.any { it!=null } || !sample) {
                    Text(FriendBoard.recap(xp.map { it?.value }),style=MaterialTheme.typography.titleMedium)
                    if(active>0) WeeklyRhythm.gap(xp[0],xp[active])?.let { gap ->
                        Text(if(gap==0) "Level on XP" else "${abs(gap)} XP apart",style=MaterialTheme.typography.labelMedium)
                    }
                    if(span==7 && previous!=null && xp.first()!=null) {
                        val delta=xp.first()!!.value-previous
                        Text((if(delta>0) "+" else "")+"$delta XP vs previous 7 days",style=MaterialTheme.typography.bodyMedium)
                    }

                }
                @Composable fun Rings(modifier:Modifier) {
                    Box(modifier.aspectRatio(1f),contentAlignment=Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val w=size.minDimension
                            val stroke=w*.054f
                            positions.forEachIndexed { n,i ->
                                val radius=w*(.456f-.068f*n)
                                val ratio=((xp[i]?.value ?: 0)/(span*PersonalXp.DAILY).toFloat()).coerceIn(0f,1f)
                                val color=people[n]
                                drawCircle(color.copy(.14f),radius,style=Stroke(stroke))
                                if(ratio>0) {
                                    val sweep=ratio*360f*t
                                    drawArc(Brush.sweepGradient(listOf(color,color.copy(.76f),color)), -90f,sweep,false,
                                        Offset(center.x-radius,center.y-radius),Size(radius*2,radius*2),style=Stroke(stroke,cap=StrokeCap.Round))
                                    val angle=(sweep-90)*PI/180
                                    drawCircle(Color.White.copy(.85f),stroke*.23f,center+Offset(cos(angle).toFloat()*radius,sin(angle).toFloat()*radius))
                                }
                            }
                        }
                        if(fs<=1.25f) Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(ranks[active]?.let { "#$it" } ?: "—",color=people[focus],fontSize=19.sp,fontWeight=FontWeight.Bold)
                            Text("Place",fontSize=10.sp,color=c.onSurfaceVariant)
                        }
                    }
                }
                @Composable fun Legend(modifier:Modifier) {
                    Column(modifier) {
                        positions.forEachIndexed { n,i ->
                            Row(Modifier.fillMaxWidth().background(if(n==focus) people[n].copy(.13f) else Color.Transparent,RoundedCornerShape(14.dp))
                                .clickable { focus=n }.heightIn(min=48.dp).padding(horizontal=7.dp,vertical=4.dp)
                                .semantics(mergeDescendants=true) { selected=n==focus;contentDescription=names[i]+", "+(xp[i]?.let { "${it.value} XP, place "+ranks[i] } ?: "no shared XP") },
                                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(9.dp).background(people[n],CircleShape))
                                Text(display[i],Modifier.weight(1f),style=MaterialTheme.typography.bodySmall)
                                Text(xp[i]?.value?.toString() ?: "—",color=if(theme==app.stride.design.StrideTheme.Mono) c.onSurface else people[n],fontWeight=FontWeight.Bold)
                            }
                        }
                    }
                }
                if(xp.any { it!=null } || follow!=null) BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if(xp.none { it!=null }) Legend(Modifier.fillMaxWidth()) else if(maxWidth.value/fs<285) Column(horizontalAlignment=Alignment.CenterHorizontally) {
                        Rings(Modifier.width(190.dp))
                        Legend(Modifier.fillMaxWidth())
                    } else Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        Rings(Modifier.weight(1.08f))
                        Legend(Modifier.weight(1f))
                    }
                }
                if(span==7 && week.contributors>=2) {
                    HorizontalDivider(color=c.outlineVariant)
                    Text("Together · "+week.days+" days logged",style=MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        val filled=if(week.remaining==0) 7 else 7-week.remaining
                        repeat(7) { i ->
                            Box(Modifier.weight(1f).height(8.dp).background(if(i<filled) people[0] else c.onSurface.copy(.12f),CircleShape))
                        }
                    }
                    Text(if(week.remaining==0) "Milestone reached · "+week.milestones+" sets of 7" else
                        "${week.remaining} more to reach ${week.days+week.remaining} · ${week.contributors} people",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
                }
                if(!sample) Text("50 XP per saved day · Device scores",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
        }
    }
    if("xp" in pinned) Standings()
    else Fold(if(span==7) "Weekly XP and standings" else "XP and standings","standings") { Standings() }
    if(updated.isNotEmpty()) {
        Text(if(sample) "Example updates" else "Since your last check",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            updated.forEach { i ->
                val who=changes.getValue(metrics[i].first)
                val label=display.getOrElse(names.indexOf(who.first())) { who.first() }+(if(who.size>1) " +${who.size-1}" else "")+" · "+nameFor(i)
                if(sample) Text(label,Modifier.padding(8.dp),style=MaterialTheme.typography.labelLarge)
                else FilledTonalButton(onClick={pick(i)},modifier=Modifier.heightIn(min=48.dp)) { Text(label) }
            }
        }
    }
    val chosen=metrics.indices.filter { metrics[it].first in pinned && it!=3 }
    val available=metrics.indices.filter { it!=3 && (it in chosen || values[it].any { row -> row!=null }) }
    val sorted=listOf("Pinned" to chosen) + sections.map { (title,list) ->
        title to list.filter { it in available && it !in chosen }
    }
    sorted.filter { it.second.isNotEmpty() }.forEach { (title,indices) ->
        Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        indices.forEach { i ->
            val rows=positions.map { values[i][it] }
            StatLanes(i,participants,rows,people,focus,t,sample,
                if(focus==0) DailyBrief.friends(values[i]) else null,
                brief[metrics[i].first],positions.map { missing.getOrNull(i)?.getOrNull(it) ?: "No records" }) { pick(i) }
        }
    }
    val shortcuts=sections.first().second.filter { it !in available }
    if(!sample && shortcuts.isNotEmpty()) {
        Text(if(available.isEmpty()) "Compare a stat" else "Quick comparisons",style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics { heading() })
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            shortcuts.forEach { i ->
                OutlinedButton(onClick={pick(i)},modifier=Modifier.heightIn(min=48.dp)) { Text(nameFor(i)) }
            }
        }
    }
    val others=sections.drop(1).map { (title,items) -> title to items.filter { it !in available } }.filter { it.second.isNotEmpty() }
    if(!sample && others.isNotEmpty()) Fold("All other stats") {
        others.forEach { (title,items) ->
            Text(title,style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics { heading() })
            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                items.forEach { i ->
                    OutlinedButton(onClick={pick(i)},modifier=Modifier.heightIn(min=48.dp)) { Text(nameFor(i)) }
                }
            }
        }
    }
    Text(if(sample) "Fictional group · No personal data" else "Each chart has its own scale. Averages use recorded days. Only device XP has places.",
        style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}

@Composable private fun StatLanes(i:Int,names:List<String>,rows:List<SharedAverage?>,colors:List<Color>,
    focus:Int,t:Float,sample:Boolean,group:FriendContrast?,yesterday:DayContrast?,missing:List<String>,pick:()->Unit) {
    val c=MaterialTheme.colorScheme
    val peak=maxOf(1,rows.maxOfOrNull { it?.value ?: 0 } ?: 0)
    val title=nameFor(i)
    val summary=names.indices.joinToString(". ") { n ->
        names[n]+", "+(rows[n]?.let { label(it.metric,it.value)+", ${it.samples} of ${it.days} days" } ?: missing[n])
    }
    Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp),color=c.surface,
        border=BorderStroke(1.dp,c.outlineVariant.copy(.55f))) {
        Column(Modifier.fillMaxWidth()
            .then(if(sample) Modifier else Modifier.clickable(onClickLabel="Open $title for all friends",onClick=pick))
            .semantics(mergeDescendants=true) { contentDescription="$title. $summary" }
            .padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                if(!sample) Text("›",Modifier.clearAndSetSemantics {},color=c.primary,style=MaterialTheme.typography.titleLarge)
            }
            val key=metrics[i].first
            if(group!=null) {
                val comparison=if(group.peers==1) "1 friend" else "the average of ${group.peers} friends"
                Text(differenceText(key,group.difference)+" "+comparison+" · Full periods only",
                    style=MaterialTheme.typography.bodyMedium,color=c.primary)
            }
            if(focus>0) {
                val delta=WeeklyRhythm.gap(rows.first(),rows[focus])
                if(delta!=null) {
                    val code=metrics[i].first
                    val gap=if(delta==0) "Same result" else (if(code=="steps") "%,d steps".format(abs(delta)) else label(code,abs(delta)))+" apart"
                    Text(gap+" · You & "+names[focus],style=MaterialTheme.typography.bodyMedium,color=c.primary)
                }
            }
            if(yesterday!=null) {
                Column(Modifier.fillMaxWidth().background(c.primary.copy(.07f),RoundedCornerShape(14.dp)).padding(12.dp)) {
                    Text("Yesterday · "+chartValue(key,yesterday.amount),style=MaterialTheme.typography.titleSmall)
                    Text(yesterday.contextLine(key),style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
                }
            }
            val large=LocalDensity.current.fontScale>1.35f
            val order=(listOf(0,focus)+names.indices).distinct()
            order.forEach { n ->
                val name=names[n]
                val item=rows[n]
                val tone=colors[n]
                val person=name
                val value=item?.let { if(it.metric=="steps") "%,d".format(it.value) else label(it.metric,it.value) } ?: missing[n]
                Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    val caption=if(item!=null && item.days>1 && item.samples<item.days) "$person · ${item.samples}/${item.days} days" else person
                    val weight=if(n==focus) FontWeight.Bold else FontWeight.Medium
                    if(large) {
                        Text(caption,style=MaterialTheme.typography.bodyMedium)
                        Text(value,style=MaterialTheme.typography.titleMedium,fontWeight=weight)
                    } else Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(caption,Modifier.weight(1f),style=MaterialTheme.typography.bodyMedium,fontWeight=weight)
                        Text(value,Modifier.weight(1f),textAlign=androidx.compose.ui.text.style.TextAlign.End,
                            style=MaterialTheme.typography.bodyMedium,fontWeight=weight,color=if(item==null) c.onSurfaceVariant else c.onSurface)
                    }
                    if(item!=null) Canvas(Modifier.fillMaxWidth().height(if(i==0 || i==8) 13.dp else 8.dp)) {
                        val r=CornerRadius(size.height/2)
                        drawRoundRect(c.onSurface.copy(.08f),cornerRadius=r)
                        val len=size.width*t*item.value/peak
                        if(len>0) drawRoundRect(Brush.horizontalGradient(listOf(tone.copy(.57f),tone),endX=len),
                            size=Size(len,size.height),cornerRadius=r)
                        if(i==8) repeat(9) { k ->
                            val x=(k+1)*size.width/10
                            drawLine(c.surface,Offset(x,0f),Offset(x,size.height),2.dp.toPx())
                        }
                        if(i==0 && len>0) {
                            val dot=Offset(len.coerceIn(size.height/2,size.width-size.height/2),size.height/2)
                            drawCircle(c.surface,size.height*.34f,dot)
                            drawCircle(tone,size.height*.19f,dot)
                        }
                    }
                }
            }
        }
    }
}
