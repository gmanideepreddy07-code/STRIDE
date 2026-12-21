package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import kotlin.math.*

internal val comparisonSections=listOf(
    "Daily" to listOf(11,3,0,8,1),
    "Sleep stages" to listOf(4,6,5,7),
    "Movement" to listOf(9,10),
    "Heart and breathing" to listOf(2,17,18,19,20,21),
    "Heart-rate zones" to listOf(12,13,14,15,16)
)
internal fun nameFor(i:Int)=when(i) {
    2 -> "Resting pulse"
    11 -> "Cardio load"
    18 -> "Heart rate variability"
    19 -> "Blood oxygen"
    20 -> "Breathing rate"
    else -> metrics[i].second
}
private fun shown(i:Int,value:Int)=metrics[i].first.let { if(it=="steps") "%,d".format(value) else label(it,value) }

@Composable internal fun PersonChip(name:String,on:Boolean,favourite:Boolean,click:()->Unit) {
    val s=LocalStrideColors.current
    Box(Modifier.heightIn(min=48.dp).clip(RoundedCornerShape(25.dp)).background(if(on) s.them else MaterialTheme.colorScheme.surfaceVariant.copy(.5f))
        .border(1.5.dp,if(on) Color.Transparent else s.line,RoundedCornerShape(25.dp)).selectable(on,role=Role.Tab,onClick=click)
        .semantics { if(favourite) stateDescription="Favourite" }.padding(horizontal=16.dp),contentAlignment=Alignment.Center) {
        Text(if(favourite) "★ $name" else name,style=MaterialTheme.typography.labelLarge,color=if(on) s.onThem else MaterialTheme.colorScheme.onSurface,maxLines=if(LargeText()) 3 else 1,overflow=TextOverflow.Ellipsis)
    }
}

@Composable private fun StatRow(i:Int,left:SharedAverage?,leftMissing:String,right:String?,rightNote:String,summary:String,click:(()->Unit)?,ruler:@Composable ()->Unit) {
    val c=MaterialTheme.colorScheme
    val title=nameFor(i)
    @Composable fun Value(text:String?,note:String,modifier:Modifier,align:TextAlign) {
        Column(modifier) {
            if(text!=null) Text(text,Modifier.fillMaxWidth(),textAlign=align,style=MaterialTheme.typography.titleLarge)
            if(note.isNotEmpty()) Text(note,Modifier.fillMaxWidth(),textAlign=align,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
    }
    Column(Modifier.fillMaxWidth().padding(vertical=4.dp).innerGlass().then(if(click==null) Modifier else Modifier.clickable(onClickLabel="Open $title for all friends",onClick=click))
        .clearAndSetSemantics { contentDescription="$title. $summary";if(click!=null) { role=Role.Button;onClick { click();true } } }.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        if(LargeText()) Text(title,style=MaterialTheme.typography.titleMedium)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Value(left?.let { shown(i,it.value) },if(left==null) leftMissing else partly(left),Modifier.weight(1f),TextAlign.Start)
            if(!LargeText()) Text(title,Modifier.widthIn(max=140.dp),style=MaterialTheme.typography.titleMedium,textAlign=TextAlign.Center)
            Value(right,rightNote,Modifier.weight(1f),TextAlign.End)
        }
        ruler()
    }
}
internal fun partly(row:SharedAverage)=if(row.metric!="xp" && row.days>1 && row.samples<row.days) "${row.samples} of ${row.days} days" else ""

internal fun friendGap(i:Int,mine:SharedAverage?,other:SharedAverage?):String? {
    val code=metrics[i].first
    val delta=WeeklyRhythm.gap(mine,other) ?: return null
    return if(delta==0) "Same result" else label(code,abs(delta))+" apart"
}

/** You against one friend, or against the average of everyone. [focus] 0 means everyone. */
@Composable internal fun AllStats(names:List<String>,values:List<List<SharedAverage?>>,span:Int,
    sample:Boolean=false,focus:Int=0,choose:(Int)->Unit={},favourite:Int=0,follow:((Int)->Unit)?=null,pinned:Set<String> = emptySet(),missing:List<List<String>> = emptyList(),previous:Int?=null,changes:Map<String,List<String>> = emptyMap(),
    usual:(String)->LongRange?={ null },between:@Composable ()->Unit={},actions:@Composable (Int)->Unit={},pick:(Int)->Unit) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val display=remember(names) { FriendBoard.displayNames(names) }
    val active=focus.coerceIn(names.indices)
    val them=if(active==0) "Friends’ average" else display[active]
    fun absent(i:Int,person:Int)=missing.getOrNull(i)?.getOrNull(person) ?: "No records"
    val scroll=rememberScrollState()
    // Keep the chosen person visible when they sit off the right edge.
    LaunchedEffect(active,scroll.maxValue) { if(active>2 && names.size>1) scroll.scrollTo(scroll.maxValue*active/(names.size-1)) }
    @Composable fun People() {
        PersonChip("Everyone",active==0,false) { choose(0) }
        names.indices.drop(1).forEach { i -> PersonChip(display[i],active==i,i==favourite) { choose(i) } }
    }
    if(LargeText()) FlowRow(Modifier.fillMaxWidth().selectableGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp),
        verticalArrangement=Arrangement.spacedBy(6.dp)) { People() }
    else Row(Modifier.fillMaxWidth().horizontalScroll(scroll).selectableGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)) { People() }
    between()
    GroupChart(display,values,active,span,::absent,if(sample) null else pick)
    val xp=values[3]
    val mine=xp[0]
    Row(verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(if(active==0) "XP summary" else "You and "+display[active],Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
            Text(if(active==0) FriendBoard.recap(xp.map { it?.value }) else xp[active].let { theirs -> when {
                mine==null || theirs==null -> "Share saved days to see the gap"
                mine.value==theirs.value -> "Level on saved days"
                else -> (abs(mine.value-theirs.value)/PersonalXp.DAILY.toInt()).let { if(it==1) "One saved day apart" else "$it saved days apart" }
            } },style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
        if(follow!=null && active>0) IconAction(if(active==favourite) 12 else 11,if(active==favourite) "Clear favourite" else "Always open with "+display[active]) { follow(if(active==favourite) 0 else active) }
    }
    if(active>0) FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) { actions(active) }
    val updated=metrics.indices.mapNotNull { i ->
        changes[metrics[i].first].orEmpty().filter { active==0 || it==names[active] }.takeIf { it.isNotEmpty() }?.let { i to it }
    }
    if(updated.isNotEmpty()) {
        Text(if(sample) "Example updates" else "New since your last check",Modifier.semantics { heading() },style=MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            updated.forEach { (i,who) ->
                val label=display.getOrElse(names.indexOf(who.first())) { who.first() }+(if(who.size>1) " +${who.size-1}" else "")+", "+nameFor(i)
                if(sample) Text(label,Modifier.padding(vertical=8.dp),style=MaterialTheme.typography.labelLarge)
                else FilledTonalButton(onClick={pick(i)}) { Text(label) }
            }
        }
    }
    Text("All stats",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
    Row(Modifier.fillMaxWidth().padding(top=6.dp).clearAndSetSemantics {},horizontalArrangement=Arrangement.SpaceBetween) { Dotted("You",s.you);Dotted(them,s.them,square=active==0) }
    fun has(i:Int)=values[i][0]!=null || (if(active==0) values[i].any { it!=null } else values[i][active]!=null)
    val ranks=FriendBoard.xpPlaces(xp.map { it?.value })
    @Composable fun Stat(i:Int) {
        val row=values[i]
        val code=metrics[i].first
        val mean=if(active==0) DailyBrief.mean(row) else null
        val other=if(active>0) row[active] else null
        val value=if(active>0) other?.value else mean?.value
        val place=if(i==3 && active==0) ranks[0] else null
        val note=when {
            active>0 -> if(other==null) absent(i,active) else partly(other)
            i==3 -> if(place==null) "No place yet" else "of ${xp.count { it!=null }}"
            mean!=null -> if(mean.peers==1) "1 friend" else "${mean.peers} friends"
            row.drop(1).any { it!=null } -> "Some days missing"
            else -> "Not shared"
        }
        val right=if(place!=null) "#$place" else value?.let { shown(i,it) }
        val range=usual(code)
        val words=listOfNotNull("You, "+(row[0]?.let { (shown(i,it.value)+" "+partly(it)).trim() } ?: absent(i,0)),them+", "+listOfNotNull(right,note.ifEmpty { null }).joinToString(" "),
            if(active>0) friendGap(i,row[0],other) else null,range?.let { "Your usual day is "+chartValue(code,it.first)+" to "+chartValue(code,it.last) }).joinToString(". ")
        StatRow(i,row[0],absent(i,0),right,note,words,if(sample) null else { { pick(i) } }) {
            Ruler(code,row[0]?.value?.toLong(),value?.toLong(),if(active>0) initial(display[active]) else "",active==0,
                row.indices.drop(1).filter { it!=active }.mapNotNull { row[it]?.value?.toLong() },range)
        }
    }
    val stageRows=comparisonSections[1].second
    // Only draw a split night when every stage is known, so a missing stage never looks like none.
    fun night(person:Int)=stageRows.map { values[it][person]?.value }.takeIf { row -> row.all { it!=null } }?.map { it!! }
    val myNight=night(0)
    val theirNight=if(active>0) night(active) else null
    val split=myNight!=null || theirNight!=null
    comparisonSections.forEachIndexed { n,(title,all) ->
        val rows=if(n==0) (all+metrics.indices.filter { metrics[it].first in pinned && it!in all }) else all.filter { has(it) && metrics[it].first !in pinned }
        if(n==1 && split) {
            HorizontalDivider()
            Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
            val longest=maxOf(myNight?.sum() ?: 0,theirNight?.sum() ?: 0)
            listOf("You" to myNight,them to theirNight).forEach { (who,parts) ->
                if(active>0 || parts!=null) Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(who,style=MaterialTheme.typography.titleMedium)
                    if(parts==null) Text(if(who=="You") "Tap each stage below to read yours" else "Not all stages shared",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant) else SplitBar(parts,longest)
                }
            }
            Column {
                all.forEachIndexed { k,i ->
                    Row(Modifier.fillMaxWidth().then(if(sample) Modifier else Modifier.clickable { pick(i) }).semantics(mergeDescendants=true) {}.heightIn(min=if(sample) 32.dp else 48.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(if(LargeText()) 8.dp else 16.dp)) {
                        Dotted(listOf("Deep","REM","Light","Awake")[k],s.stages[k],square=true,modifier=Modifier.weight(1f))
                        Text(values[i][0]?.let { shown(i,it.value) } ?: "–",style=MaterialTheme.typography.titleMedium)
                        if(active>0) Text(values[i][active]?.let { shown(i,it.value) } ?: "–",Modifier.widthIn(min=72.dp),textAlign=TextAlign.End,style=MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else if(rows.isNotEmpty()) {
            if(n>0) { HorizontalDivider();Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge) }
            Column {
                rows.forEachIndexed { k,i -> if(k>0) HorizontalDivider();Stat(i) }
                if(n==0) Text((if(rows.any { usual(metrics[it].first)!=null }) "The grey band is your usual range. " else "")+(if(names.size>2) "Grey dots are your other friends. " else "")+if(sample) "" else "Tap a stat for details and sharing.",
                    Modifier.padding(top=4.dp),style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
        }
    }
    if(active==0) FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) { actions(active) }
    val week=GroupPulse.week(xp,xp.firstOrNull { it!=null }?.date.orEmpty())
    if(active==0 && span==7 && week.contributors>=2) {
        HorizontalDivider()
        Together(week)
        if(previous!=null && mine!=null) {
            val delta=(mine.value-previous)/PersonalXp.DAILY.toInt()
            Text(if(delta==0) "You saved as many days as the week before." else "You saved ${abs(delta)} "+(if(abs(delta)==1) "day " else "days ")+(if(delta>0) "more" else "fewer")+" than the week before.",style=MaterialTheme.typography.bodyMedium)
        }
    }
    val others=comparisonSections.drop(1).map { (title,items) -> title to items.filter { !has(it) && metrics[it].first !in pinned } }.filter { it.second.isNotEmpty() }
    if(!sample && others.isNotEmpty()) Fold("More stats") {
        others.forEach { (title,items) ->
            Text(title,style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics { heading() })
            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) { items.forEach { i -> FilledTonalButton(onClick={pick(i)}) { Text(nameFor(i)) } } }
        }
    }
    Text(if(sample) "Fictional group. No personal data." else "Averages use recorded days. XP is 50 per saved day, reported by each phone. Only XP has places.",
        style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}

@Composable internal fun Together(week:GroupPulse.Week) {
    Text("${week.days} days saved together",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
    SevenDays(7-week.remaining,LocalStrideColors.current.you)
    Text(if(week.remaining==0) "Milestone reached: "+week.milestones+" sets of 7" else
        "${week.remaining} more to reach ${week.days+week.remaining}, from ${week.contributors} people",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
}
