package app.stride

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val spans=listOf(1,7,30)
private val groups=listOf("Daily" to listOf("sleep","steps"))+cloudSections+listOf("Heart-rate zones" to zones)
/** [theirs] is in the same order as the friends. */
internal class StatLine(val code:String,val mine:SharedAverage?,val theirs:List<SharedAverage?>,val usual:LongRange?,val opens:Boolean=true)

/** Every stat this phone has, next to what friends shared for the same days. Reading sends nothing. */
@Composable internal fun HomeStats(model:OnlineAccount?,history:HealthHistory?,favourite:Int,names:List<String>,ids:List<String>,date:LocalDate,open:(String)->Unit) {
    val ctx=LocalContext.current.applicationContext
    val account=model?.session?.userId
    val prefs=remember(account) { ctx.getSharedPreferences("comparison_"+(account ?: "none"),Context.MODE_PRIVATE) }
    var span by remember(account) { mutableIntStateOf(prefs.getInt("period",7).takeIf { it in spans } ?: 7) }
    var focus by rememberSaveable(account,favourite,ids.size) { mutableIntStateOf(if(ids.size==1) 1 else favourite) }
    val end=date.minusDays(1)
    val more=allStats
    var hidden by remember(account) { mutableStateOf(prefs.getStringSet("homeHidden",emptySet()).orEmpty().toSet()) }
    val days=remember(history,more) { statDays(history,more) }
    val board=model?.summaries.orEmpty()
    val lines=remember(days,board,ids,span,end) {
        groups.flatMap { it.second }.mapNotNull { code ->
            val mine=days[code]?.let { CompareStats.period(code,it,span,end) }
            val shared=FriendBoard.matching(ids,board,code,span,end.toString())
            val theirs=ids.map { shared[it] }
            if(mine==null && theirs.all { it==null }) null else StatLine(code,mine,theirs,days[code]?.let { DailyBrief.usual(it.toSortedMap().toList(),date) },code in days)
        }
    }
    if(lines.isEmpty()) return
    val visible=lines.filter { it.code !in hidden }.ifEmpty { lines }
    StatsBoard(visible,spans.indexOf(span),{ span=spans[it];prefs.edit().putInt("period",span).apply() },names,focus,{ focus=it },open,
        latest=ids.map { id -> board[id].orEmpty().filter { !it.self }.maxOfOrNull { it.date }?.let(LocalDate::parse) }) {
        StatChooser(lines.map { it.code },hidden) { hidden=it;prefs.edit().putStringSet("homeHidden",it).apply() }
        if(account!=null && ids.isNotEmpty()) SharingStatus(account)
    }
}

internal fun statDays(history:HealthHistory?,more:Map<String,Map<LocalDate,Long>>)=more+listOf("sleep" to HealthMetric.SleepMinutes,"steps" to HealthMetric.Steps)
    .filter { history!=null && it.second in history.allowed }
    .associate { (code,metric) -> code to requireNotNull(history).points(metric).mapNotNull { (day,v) -> v?.let { day to it } }.toMap() }

/** [names] starts with you. [focus] 0 is the friends' average. */
@Composable internal fun StatsBoard(lines:List<StatLine>,period:Int,pickPeriod:(Int)->Unit,names:List<String>,focus:Int,choose:(Int)->Unit,open:(String)->Unit={},latest:List<LocalDate?> = emptyList(),sharing:@Composable ()->Unit={}) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val active=focus.coerceIn(names.indices)
    val them=if(active==0) "Friends’ average" else names[active]
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("All your stats",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        SectionPicker(listOf("Yesterday","7 days","30 days"),period,onPick=pickPeriod)
        if(names.size>2) Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            PersonChip("Everyone",active==0,false) { choose(0) }
            names.indices.drop(1).forEach { i -> PersonChip(names[i],active==i,false) { choose(i) } }
        }
        if(names.size>1) {
            Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.spacedBy(18.dp)) { Dotted("You",s.you);Dotted(them,s.them,square=active==0) }
            if(lines.none { row -> if(active==0) row.theirs.any { it!=null } else row.theirs[active-1]!=null })
                Text((if(active==0) "No friend has" else "$them hasn’t")+" shared stats for these days. "+(if(active>0) latest.getOrNull(active-1) else latest.filterNotNull().maxOrNull()).let {
                    if(it==null) "They need STRIDE 0.40.0 with automatic sharing on." else "The latest result ends on "+it.format(DateTimeFormatter.ofPattern("d MMMM"))+"." },style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
        BoxWithConstraints {
            val wide=LocalDensity.current.fontScale.coerceAtLeast(1f)
            val columns=(maxWidth/(250.dp*wide)).toInt().coerceIn(1,4)
            Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
                groups.forEach { (title,codes) ->
                    val rows=codes.mapNotNull { code -> lines.firstOrNull { it.code==code } }
                    if(rows.isNotEmpty()) Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.labelLarge,color=c.onSurfaceVariant)
                        rows.chunked(columns).forEach { part ->
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                part.forEach { Tile(it,active,them,Modifier.weight(1f).fillMaxHeight(),open) }
                            }
                        }
                    }
                }
            }
        }
        sharing()
        Text("Averages over recorded full days, so today isn’t counted. The grey band is your usual range.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
    }
}

@Composable private fun Tile(line:StatLine,active:Int,them:String,modifier:Modifier,open:(String)->Unit) {
    val c=MaterialTheme.colorScheme
    val mean=if(active==0) DailyBrief.mean(listOf(line.mine)+line.theirs) else null
    val friend=line.theirs.getOrNull(active-1)
    val value=if(active==0) mean?.value else friend?.value
    val name=statName(line.code)
    val days=line.mine?.let(::partly).orEmpty()
    val theirDays=friend?.let(::partly).orEmpty()
    val words=listOfNotNull(name,"You, "+(line.mine?.let { (label(line.code,it.value)+" "+days).trim() } ?: "no records"),value?.let { (them+", "+label(line.code,it)+" "+theirDays).trim() }).joinToString(". ")
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(LocalStrideColors.current.fill)
        .then(if(line.opens) Modifier.clickable { open(line.code) } else Modifier)
        .clearAndSetSemantics { contentDescription=words;if(line.opens) { role=Role.Button;onClick("Open history") { open(line.code);true } } }.padding(horizontal=14.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
        Text(name,style=MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(line.mine?.let { label(line.code,it.value) } ?: "No record",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
            if(value!=null) Text(label(line.code,value),Modifier.weight(1f),textAlign=androidx.compose.ui.text.style.TextAlign.End,style=MaterialTheme.typography.titleLarge,color=LocalStrideColors.current.them)
        }
        if(days.isNotEmpty() || theirDays.isNotEmpty()) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            Text(days,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant);Text(theirDays,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
        Spacer(Modifier.weight(1f))
        Ruler(line.code,line.mine?.value?.toLong(),value?.toLong(),if(active>0) initial(them) else "",active==0,usual=line.usual)
    }
}
