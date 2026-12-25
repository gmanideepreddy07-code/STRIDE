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

internal const val XP_STAT=3
internal val comparisonSections=listOf(
    "Daily" to listOf(8,0,1,11,XP_STAT),
    "Sleep stages" to listOf(4,6,5,7),
    "Movement" to listOf(9,10),
    "Heart and breathing" to listOf(2,17,18,19,20,21),
    "Heart-rate zones" to listOf(12,13,14,15,16)
)
internal fun nameFor(i:Int)=when(i) {
    2 -> "Resting pulse"
    XP_STAT -> "Saved-day XP"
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

/** Everyone's results per stat, or you beside one friend. [focus] 0 means everyone, [end] is the last day of the period. */
@Composable internal fun AllStats(names:List<String>,values:List<List<SharedAverage?>>,end:String?=null,
    sample:Boolean=false,focus:Int=0,choose:(Int)->Unit={},favourite:Int=0,follow:((Int)->Unit)?=null,pinned:Set<String> = emptySet(),missing:List<List<String>> = emptyList(),
    usual:(String)->LongRange?={ null },between:@Composable ()->Unit={},actions:@Composable (Int)->Unit={},hidden:List<String> = emptyList(),pick:((Int)->Unit)?) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val display=remember(names) { FriendBoard.displayNames(names) }
    val active=focus.coerceIn(names.indices)
    fun absent(i:Int,person:Int)=missing.getOrNull(i)?.getOrNull(person) ?: "No records"
    fun note(row:SharedAverage)=listOf(partly(row),if(end==null || row.self || row.date==end) "" else "to "+shortDate(row.date)).filter { it.isNotEmpty() }.joinToString(", ")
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
    if(active>0) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text(display[active]+"’s stats",Modifier.weight(1f).semantics { heading() },style=MaterialTheme.typography.titleLarge)
            if(follow!=null) IconAction(if(active==favourite) 12 else 11,if(active==favourite) "Stop showing first on Home" else "Show ${display[active]} first on Home") { follow(if(active==favourite) 0 else active) }
            actions(active)
        }
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.SpaceBetween) { Dotted("You",s.you);Dotted(display[active],s.them) }
    }
    fun has(i:Int)=if(active==0) values[i].any { it!=null } else values[i][0]!=null || values[i][active]!=null
    @Composable fun Everyone(i:Int) {
        val row=values[i]
        val (with,without)=row.indices.partition { row[it]!=null }
        // Only XP has places. Health results keep the same order, so nobody is ranked on them.
        val order=if(i==XP_STAT) with.sortedByDescending { row[it]!!.value } else with
        Column(Modifier.fillMaxWidth().innerGlass().then(if(sample || pick==null) Modifier else Modifier.clickable(onClickLabel="Open "+nameFor(i),role=Role.Button) { pick(i) }).padding(horizontal=14.dp,vertical=10.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) { Text(nameFor(i),Modifier.weight(1f),style=MaterialTheme.typography.titleMedium);if(!sample && pick!=null) Chevron() }
            PersonBars(order.map { p -> PersonBar(display[p],row[p]!!.value,shown(i,row[p]!!.value),if(p==0) s.you else s.them,note(row[p]!!)) },min=36.dp)
            // The same reason is said once for everyone it applies to.
            without.groupBy { absent(i,it) }.forEach { (why,who) -> Text(who.joinToString { display[it] }+": "+why.replaceFirstChar(Char::lowercase),style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant) }
        }
    }
    @Composable fun Pair(i:Int) {
        val (mine,other)=values[i][0] to values[i][active]
        val range=usual(metrics[i].first)
        val them=other?.let { (shown(i,it.value)+" "+note(it)).trim() } ?: absent(i,active)
        val words=listOfNotNull("You, "+(mine?.let { (shown(i,it.value)+" "+partly(it)).trim() } ?: absent(i,0)),display[active]+", "+them,friendGap(i,mine,other),
            range?.let { "Your usual day is "+chartValue(metrics[i].first,it.first)+" to "+chartValue(metrics[i].first,it.last) }).joinToString(". ")
        StatRow(i,mine,absent(i,0),other?.let { shown(i,it.value) },other?.let(::note) ?: absent(i,active),words,if(sample || pick==null) null else { { pick(i) } }) {
            Ruler(metrics[i].first,mine?.value?.toLong(),other?.value?.toLong(),initial(display[active]),usual=range)
        }
    }
    comparisonSections.forEachIndexed { n,(title,all) ->
        val rows=(if(n==0) all+metrics.indices.filter { metrics[it].first in pinned && it !in all } else all.filter { (pick==null || has(it)) && metrics[it].first !in pinned }).filterNot { metrics[it].first in hidden }
        if(rows.isNotEmpty()) {
            if(n>0) Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
            rows.forEach { if(active==0) Everyone(it) else Pair(it) }
        }
    }
    val others=comparisonSections.drop(1).flatMap { it.second }.filter { !has(it) && metrics[it].first !in pinned }
    if(pick!=null && !sample && others.isNotEmpty()) Fold("Stats nobody has yet") {
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) { others.forEach { i -> FilledTonalButton(onClick={pick(i)}) { Text(nameFor(i)) } } }
    }
    Text(if(sample) "Fictional group. No personal data." else "Averages use recorded days."+if(active>0) " The grey band is your usual range." else "",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}
internal fun shortDate(date:String):String=java.time.LocalDate.parse(date).format(java.time.format.DateTimeFormatter.ofPattern("d MMM"))
