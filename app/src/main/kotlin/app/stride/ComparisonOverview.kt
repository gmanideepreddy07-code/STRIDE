package app.stride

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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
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

/** You first, then one lasting colour per friend. */
@Composable internal fun personTone(i:Int):Color {
    val tones=app.stride.design.LocalStrideTheme.current.series
    return if(i==0) tones[0] else tones[1+(i-1)%(tones.size-1)]
}

@Composable internal fun Face(name:String,initial:String,fill:Color,ink:Color,selected:Boolean?=null,note:String="",click:()->Unit) {
    val c=MaterialTheme.colorScheme
    val label=name+if(note.isEmpty()) "" else ", $note"
    Column(Modifier.width(76.dp*LocalDensity.current.fontScale.coerceAtLeast(1f)).clip(RoundedCornerShape(16.dp))
        .then(if(selected==null) Modifier.clickable(role=Role.Button,onClick=click) else Modifier.selectable(selected,role=Role.Tab,onClick=click))
        .clearAndSetSemantics { contentDescription=label }.padding(vertical=4.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(62.dp).border(3.dp,if(selected==true) c.onSurface else Color.Transparent,CircleShape).padding(6.dp).background(fill,CircleShape),contentAlignment=Alignment.Center) {
            Text(initial,color=ink,fontSize=19.sp,fontWeight=FontWeight.Bold)
        }
        Text(name,style=MaterialTheme.typography.labelMedium,textAlign=TextAlign.Center,maxLines=2,overflow=TextOverflow.Ellipsis,fontWeight=if(selected==true) FontWeight.Bold else FontWeight.Medium)
        if(note.isNotEmpty()) Text(note,style=MaterialTheme.typography.bodySmall,textAlign=TextAlign.Center,color=c.onSurfaceVariant)
    }
}
internal fun initial(name:String)=name.removePrefix("@").take(1).uppercase()

internal data class Side(val title:String,val value:String,val note:String,val fill:Color,val ink:Color)

@Composable internal fun FaceOff(left:Side,right:Side,label:String,click:(()->Unit)?) {
    @Composable fun Half(side:Side,modifier:Modifier,align:Alignment.Horizontal) {
        Column(modifier.background(side.fill).padding(horizontal=16.dp,vertical=14.dp),horizontalAlignment=align) {
            val text=if(align==Alignment.End) TextAlign.End else TextAlign.Start
            Text(side.title,color=side.ink,textAlign=text,style=MaterialTheme.typography.titleSmall)
            Text(side.value,color=side.ink,textAlign=text,style=MaterialTheme.typography.displaySmall)
            Text(side.note,color=side.ink,textAlign=text,style=MaterialTheme.typography.bodySmall)
        }
    }
    val box=Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .then(if(click==null) Modifier else Modifier.clickable(onClickLabel=label,onClick=click))
        .semantics(mergeDescendants=true) {}
    if(LocalDensity.current.fontScale>1.35f) Column(box) {
        Half(left,Modifier.fillMaxWidth(),Alignment.Start)
        Half(right,Modifier.fillMaxWidth(),Alignment.Start)
    } else Row(box.height(IntrinsicSize.Min)) {
        Half(left,Modifier.weight(1f).fillMaxHeight(),Alignment.Start)
        Half(right,Modifier.weight(1f).fillMaxHeight(),Alignment.End)
    }
}

/** One side of a stat. A missing result has no bar, so it never looks like zero. */
internal data class Reading(val name:String,val value:Int?,val note:String,val fill:Color)
internal fun reading(name:String,row:SharedAverage?,missing:String,fill:Color)=
    Reading(name,row?.value,if(row==null) missing else if(row.days>1 && row.samples<row.days) "${row.samples}/${row.days} days" else "",fill)

@Composable internal fun FaceStat(i:Int,left:Reading,right:Reading,gap:String?,yesterday:DayContrast?=null,click:(()->Unit)?) {
    val c=MaterialTheme.colorScheme
    val code=metrics[i].first
    val title=nameFor(i)
    val peak=maxOf(1,left.value ?: 0,right.value ?: 0)
    val t=revealProgress(listOf(i,left,right))
    fun shown(side:Reading)=side.value?.let { if(code=="steps") "%,d".format(it) else label(code,it) } ?: side.note
    val summary=listOf(left,right).joinToString(". ") { it.name+", "+shown(it)+if(it.value!=null && it.note.isNotEmpty()) ", "+it.note else "" }
    @Composable fun Value(side:Reading,modifier:Modifier,align:TextAlign) {
        Column(modifier) {
            Text(shown(side),Modifier.fillMaxWidth(),textAlign=align,style=if(side.value==null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall,
                color=if(side.value==null) c.onSurfaceVariant else c.onSurface)
            if(side.value!=null && side.note.isNotEmpty()) Text(side.note,Modifier.fillMaxWidth(),textAlign=align,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
        .then(if(click==null) Modifier else Modifier.clickable(onClickLabel="Open $title for all friends",onClick=click))
        .semantics(mergeDescendants=true) { contentDescription="$title. $summary" }
        .heightIn(min=48.dp).padding(vertical=7.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        @Composable fun Title(modifier:Modifier=Modifier) = Text(title+if(click==null) "" else "  ›",modifier,style=MaterialTheme.typography.titleMedium,textAlign=TextAlign.Center)
        val large=LocalDensity.current.fontScale>1.35f
        if(large) Title(Modifier.fillMaxWidth())
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Value(left,Modifier.weight(1f),TextAlign.Start)
            if(!large) Title(Modifier.widthIn(max=190.dp))
            Value(right,Modifier.weight(1f),TextAlign.End)
        }
        Canvas(Modifier.fillMaxWidth().height(14.dp)) {
            val half=size.width/2-2.dp.toPx()
            val r=CornerRadius(size.height/2)
            listOf(left,right).forEachIndexed { n,side ->
                val start=if(n==0) 0f else size.width-half
                if(side.value!=null) {
                    drawRoundRect(c.onSurface.copy(.08f),Offset(start,0f),Size(half,size.height),r)
                    val bar=half*t*side.value/peak
                    if(bar>0) drawRoundRect(side.fill,Offset(if(n==0) half-bar else start,0f),Size(bar,size.height),r)
                }
            }
        }
        if(gap!=null) Text(gap,Modifier.fillMaxWidth(),textAlign=TextAlign.Center,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        if(yesterday!=null) Text("Yesterday · "+chartValue(code,yesterday.amount)+" · "+yesterday.contextLine(code),Modifier.fillMaxWidth(),
            textAlign=TextAlign.Center,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
    }
}

internal fun friendGap(i:Int,mine:SharedAverage?,other:SharedAverage?):String? {
    val code=metrics[i].first
    val delta=WeeklyRhythm.gap(mine,other) ?: return null
    return if(delta==0) "Same result" else (if(code=="steps") "%,d steps".format(abs(delta)) else label(code,abs(delta)))+" apart"
}

@Composable internal fun Together(week:GroupPulse.Week) {
    val c=MaterialTheme.colorScheme
    Text("Together · "+week.days+" days logged",style=MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.spacedBy(5.dp)) {
        repeat(7) { i ->
            Box(Modifier.weight(1f).height(10.dp).background(if(i<7-week.remaining) c.primary else c.onSurface.copy(.12f),CircleShape))
        }
    }
    Text(if(week.remaining==0) "Milestone reached · "+week.milestones+" sets of 7" else
        "${week.remaining} more to reach ${week.days+week.remaining} · ${week.contributors} people",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}

/** You against one friend, or against the average of everyone. [focus] 0 means everyone. */
@Composable internal fun AllStats(names:List<String>,values:List<List<SharedAverage?>>,span:Int,
    sample:Boolean=false,focus:Int=0,choose:(Int)->Unit={},favourite:Int=0,follow:((Int)->Unit)?=null,pinned:Set<String> = emptySet(),missing:List<List<String>> = emptyList(),previous:Int?=null,changes:Map<String,List<String>> = emptyMap(),brief:Map<String,DayContrast> = emptyMap(),
    between:@Composable ()->Unit={},actions:@Composable (Int)->Unit={},pick:(Int)->Unit) {
    val c=MaterialTheme.colorScheme
    val display=remember(names) { FriendBoard.displayNames(names) }
    val active=focus.coerceIn(names.indices)
    val xp=values[3]
    val ranks=FriendBoard.xpPlaces(xp.map { it?.value })
    val everyone=c.onSurfaceVariant
    val face=76.dp*LocalDensity.current.fontScale.coerceAtLeast(1f)
    val offset=with(LocalDensity.current) { (face*(active-1).coerceAtLeast(0)).roundToPx() }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState(offset)).selectableGroup()) {
        Face("Everyone","All",everyone,c.surface,active==0) { choose(0) }
        names.indices.drop(1).forEach { i -> Face(display[i],initial(display[i]),personTone(i),c.onPrimary,active==i,if(i==favourite) "Favourite" else "") { choose(i) } }
    }
    fun absent(i:Int,person:Int)=missing.getOrNull(i)?.getOrNull(person) ?: "No records"
    val mine=xp[0]
    val left=Side("You",mine?.value?.toString() ?: "—",if(mine==null) absent(3,0) else when(span) { 1->"XP yesterday";7->"Weekly XP";else->"XP in $span days" },personTone(0),c.onPrimary)
    val right=if(active==0) {
        val place=ranks[0]
        Side("Your place",place?.let { "#$it" } ?: "—",when {
            place==null -> "No XP to place yet"
            xp.count { it!=null }==1 -> "Waiting for friends"
            else -> (if(ranks.count { it==place }>1) "Tied, " else "")+"out of ${xp.count { it!=null }}"
        },everyone,c.surface)
    } else xp[active].let { theirs ->
        val gap=if(mine==null || theirs==null) null else abs(mine.value-theirs.value)
        Side(display[active],theirs?.value?.toString() ?: "—",if(theirs==null) absent(3,active) else if(gap==null) "XP" else if(gap==0) "Level on XP" else "$gap XP apart",personTone(active),c.onPrimary)
    }
    FaceOff(left,right,"Open XP for all friends",if(sample) null else { { pick(3) } })
    between()
    val updated=metrics.indices.mapNotNull { i ->
        changes[metrics[i].first].orEmpty().filter { active==0 || it==names[active] }.takeIf { it.isNotEmpty() }?.let { i to it }
    }
    if(updated.isNotEmpty()) {
        Text(if(sample) "Example updates" else "Since your last check",Modifier.semantics { heading() },style=MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            updated.forEach { (i,who) ->
                val label=display.getOrElse(names.indexOf(who.first())) { who.first() }+(if(who.size>1) " +${who.size-1}" else "")+" · "+nameFor(i)
                if(sample) Text(label,Modifier.padding(8.dp),style=MaterialTheme.typography.labelLarge)
                else FilledTonalButton(onClick={pick(i)},modifier=Modifier.heightIn(min=48.dp)) { Text(label) }
            }
        }
    }
    val chosen=metrics.indices.filter { metrics[it].first in pinned && it!=3 }
    val available=metrics.indices.filter { i -> i!=3 && (i in chosen || values[i][0]!=null || (if(active==0) values[i].any { it!=null } else values[i][active]!=null)) }
    if(available.isNotEmpty()) Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.SpaceBetween) {
        Text("You",style=MaterialTheme.typography.labelMedium,color=c.onSurfaceVariant)
        Text(if(active==0) "Friends’ average" else display[active],style=MaterialTheme.typography.labelMedium,color=c.onSurfaceVariant)
    }
    val groups=listOf("Pinned" to chosen) + sections.map { (title,list) -> title to list.filter { it in available && it !in chosen } }
    groups.filter { it.second.isNotEmpty() }.forEach { (title,indices) ->
        Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Column {
            indices.forEach { i ->
                val row=values[i]
                val mean=if(active==0) DailyBrief.mean(row) else null
                val other=if(active>0) reading(display[active],row[active],absent(i,active),personTone(active)) else Reading("Average of friends",mean?.value,when {
                    mean!=null -> if(mean.peers==1) "1 friend" else "${mean.peers} friends"
                    row.drop(1).any { it!=null } -> "Some days missing"
                    else -> "Not shared"
                },everyone)
                val gap=if(active>0) friendGap(i,row[0],row[active]) else DailyBrief.friends(row)?.let {
                    differenceText(metrics[i].first,it.difference)+if(it.peers==1) " 1 friend" else " the average of ${it.peers} friends"
                }
                FaceStat(i,reading("You",row[0],absent(i,0),personTone(0)),other,gap,brief[metrics[i].first],if(sample) null else { { pick(i) } })
            }
        }
    }
    FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
        actions(active)
        if(follow!=null && active>0) OutlinedButton(onClick={follow(if(active==favourite) 0 else active)},modifier=Modifier.heightIn(min=48.dp)) {
            Text(if(active==favourite) "Clear favourite" else "Always compare with "+display[active])
        }
    }
    @Composable fun Standings() {
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(FriendBoard.recap(xp.map { it?.value }),style=MaterialTheme.typography.titleMedium)
            if(span==7 && previous!=null && mine!=null) {
                val delta=mine.value-previous
                Text((if(delta>0) "+" else "")+"$delta XP vs previous 7 days",style=MaterialTheme.typography.bodyMedium)
            }
            names.indices.sortedByDescending { xp[it]?.value ?: -1 }.forEach { i ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).then(if(i==0) Modifier else Modifier.clickable(onClickLabel="Compare with "+display[i]) { choose(i) }).heightIn(min=48.dp)
                    .clearAndSetSemantics { contentDescription=names[i]+", "+(xp[i]?.let { "${it.value} XP, place "+ranks[i] } ?: absent(3,i)) },
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text(ranks[i]?.let { "#$it" } ?: "—",Modifier.widthIn(min=32.dp),style=MaterialTheme.typography.titleSmall)
                    Box(Modifier.size(12.dp).background(personTone(i),CircleShape))
                    Text(display[i],Modifier.weight(1f),style=MaterialTheme.typography.bodyLarge)
                    Text(xp[i]?.let { "${it.value} XP" } ?: absent(3,i),style=if(xp[i]==null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall)
                }
            }
            val week=GroupPulse.week(xp,xp.firstOrNull { it!=null }?.date.orEmpty())
            if(span==7 && week.contributors>=2) Together(week)
            Text("50 XP per saved day · Device scores",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
    }
    if(active==0) {
        if("xp" in pinned) Standings()
        else Fold(if(span==7) "Weekly XP and standings" else "XP and standings","standings") { Standings() }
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
