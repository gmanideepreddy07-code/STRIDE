package app.stride

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

/** Wins, draws and losses, in [Outcome] order. */
internal class Tally(val month:List<Int>,val all:List<Int>)
internal class Match(val name:String,val result:FaceoffResult?,val waiting:String,val record:Tally)

private fun tally(values:Collection<String>)=Outcome.entries.map { o -> values.count { it==o.name } }

/** Keeps only who won each day. The scores and health numbers are not stored. */
private fun record(ctx:Context,account:String,friend:String,month:YearMonth):Tally {
    val mine=ctx.getSharedPreferences("faceoff_$account",Context.MODE_PRIVATE).all.filterKeys { it.startsWith("$friend|") }.mapValues { it.value.toString() }
    return Tally(tally(mine.filterKeys { it.substringAfterLast('|').startsWith(month.toString()) }.values),tally(mine.values))
}
private fun settle(ctx:Context,account:String,board:Map<String,List<SharedAverage>>) {
    val edit=ctx.getSharedPreferences("faceoff_$account",Context.MODE_PRIVATE).edit()
    board.forEach { (id,rows) ->
        // A friend may answer after midnight, so settle whichever day both sides still hold.
        rows.filter { it.days==1 }.map { it.date }.distinct().forEach { day ->
            Faceoff.result(rows,LocalDate.parse(day))?.let { edit.putString("$id|$day",it.outcome.name) }
        }
    }
    edit.apply()
}

/** Today's round with every friend. Results are sent only by tapping Play. */
@Composable internal fun FaceoffCard(model:OnlineAccount,date:LocalDate,data:()->Unit) {
    val account=model.session?.userId ?: return
    val ids=model.friends
    if(ids.isEmpty()) return
    key(account) {
        val ctx=LocalContext.current.applicationContext
        val prefs=remember { ctx.getSharedPreferences("comparison_$account",Context.MODE_PRIVATE) }
        val end=date.minusDays(1)
        val scope=rememberCoroutineScope()
        var playing by remember { mutableStateOf(false) }
        var confirm by remember { mutableStateOf(false) }
        var note by remember(end) { mutableStateOf("") }
        val names=FriendBoard.displayNames(ids.map { model.memberLabels[it] ?: "Friend "+it.take(6) })
        val matches=remember(model.summaries,ids,names,end,model.busy) {
            settle(ctx,account,model.summaries.filterKeys { it in ids })
            ids.mapIndexed { i,id ->
                val rows=model.summaries[id]
                Match(names[i],rows?.let { Faceoff.result(it,end) },when {
                    rows==null -> if(model.busy) "Loading" else "Couldn’t load"
                    Faceoff.played(rows.filter { it.self },end) -> "Waiting for them to play"
                    Faceoff.played(rows.filter { !it.self },end) -> "Played. Your turn"
                    else -> "Not played yet"
                },record(ctx,account,id,YearMonth.from(end)))
            }
        }
        val played=ids.all { id -> model.summaries[id]?.let { rows -> Faceoff.played(rows.filter { it.self },end) }==true }
        fun play() {
            if(playing) return
            playing=true;note=""
            scope.launch {
                try {
                    var blocked=false
                    val values=Faceoff.metrics.flatMap { code ->
                        val pair=try { listOf(1,30).mapNotNull { snapshot(ctx,code,it,end) } } catch(_:SecurityException) { blocked=true;emptyList() }
                        if(Faceoff.points(pair,code,end)!=null) pair else emptyList()
                    }
                    if(values.isEmpty()) {
                        if(blocked) data() else note="Yesterday isn’t ready. It needs a full day and at least ${DailyBrief.USUAL_DAYS} recorded days. Let your watch sync, then try again."
                        return@launch
                    }
                    while(model.busy) delay(100)
                    model.sendSelected(account,ids,values) { model.session?.userId==account }?.join()
                    if(ids.none { id -> Faceoff.played(model.summaries[id].orEmpty().filter { it.self },end) }) note=model.message ?: "Your round wasn’t sent. Try again."
                } catch(e:CancellationException) { throw e }
                catch(_:Exception) { note="Couldn’t read your health data. Check it in Health, under Data and permissions." }
                finally { playing=false }
            }
        }
        FaceoffContent(end,matches,played,playing || model.busy,note) { if(prefs.getBoolean("faceoffAgreed",false)) play() else confirm=true }
        if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Play with "+(if(ids.size==1) names[0] else "all ${ids.size} friends")+"?")},
            text={Text("Each time you tap Play, STRIDE sends yesterday’s steps and sleep and your 30-day averages to every friend you have then. They can see those numbers in Compare. Remove them any time under Compare, Settings, Sharing.")},
            confirmButton={TextButton(onClick={confirm=false;prefs.edit().putBoolean("faceoffAgreed",true).apply();play()}) { Text("Play") }},
            dismissButton={TextButton(onClick={confirm=false}) { Text("Cancel") }})
    }
}

internal fun wins(r:List<Int>)="${r[0]} won, ${r[2]} lost"+if(r[1]>0) ", ${r[1]} drawn" else ""

@Composable internal fun FaceoffContent(day:LocalDate,matches:List<Match>,played:Boolean,busy:Boolean=false,note:String="",play:()->Unit={}) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Column {
            Text("Daily face-off",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
            Text(day.format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))+". Match your own usual to win.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
        matches.forEach { m ->
            Column(Modifier.fillMaxWidth().semantics(mergeDescendants=true) {},verticalArrangement=Arrangement.spacedBy(2.dp)) {
                val r=m.result
                Text(if(r==null) m.name else when(r.outcome) { Outcome.Won -> "You beat ${m.name}";Outcome.Lost -> "${m.name} beat you";Outcome.Drawn -> "You and ${m.name} drew" },style=MaterialTheme.typography.titleMedium)
                if(r==null) Text(m.waiting,color=c.onSurfaceVariant)
                else {
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                        Text("${r.mine}",Modifier.semantics { contentDescription="You ${r.mine} points" },style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.SemiBold)
                        Text("–",Modifier.clearAndSetSemantics {},style=MaterialTheme.typography.titleLarge,color=c.onSurfaceVariant)
                        Text("${r.theirs}",Modifier.semantics { contentDescription="${m.name} ${r.theirs} points" },style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.SemiBold)
                    }
                    Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.spacedBy(14.dp)) { Dotted("You",s.you);Dotted(m.name,s.them,square=true) }
                    Text(r.rounds.joinToString("  ·  ") { (if(it.metric=="steps") "Steps " else "Sleep ")+"${it.mine} to ${it.theirs}" },style=MaterialTheme.typography.bodySmall)
                }
                if(m.record.all.sum()>0) Text((if(m.record.month.sum()>0) day.format(DateTimeFormatter.ofPattern("MMMM"))+": "+wins(m.record.month)+". " else "")+"All time: "+wins(m.record.all)+".",
                    style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
        }
        if(!played) Button(onClick=play,enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text(if(busy) "Checking…" else "Play your round") }
        if(note.isNotEmpty()) Text(note,Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        Fold("How scoring works","faceoff rules") {
            Text("Steps and sleep are worth 50 to 100 points each. You score 100 by matching your own 30-day average. Steps above your average add nothing, so a long day can’t buy a win, and a rest day still keeps half. Only stats you both have are counted.",style=MaterialTheme.typography.bodySmall)
        }
    }
}

private val calls=listOf("Below","About usual","Above")

/** Tomorrow's guess and how the last one went. Only the picks are stored, on this phone. */
@Composable internal fun DayCallCard(history:HealthHistory) {
    if(HealthMetric.Steps !in history.allowed) return
    val prefs=if(LocalInspectionMode.current) null else LocalContext.current.let { ctx -> remember { ctx.getSharedPreferences("day_calls",Context.MODE_PRIVATE) } }
    val today=history.today
    val points=history.points(HealthMetric.Steps)
    var picks by remember(history) { mutableStateOf(prefs?.all.orEmpty().mapValues { it.value.toString() }.let { saved ->
        // Settled picks gain the result, such as "1:2" for called usual, landed above.
        val next=saved.mapValues { (day,v) -> if(':' in v) v else DayCall.landed(points,LocalDate.parse(day),today)?.let { "$v:$it" } ?: v }
        if(next!=saved) prefs?.edit()?.apply { next.forEach { (day,v) -> putString(day,v) } }?.apply()
        next
    }) }
    val tomorrow=today.plusDays(1)
    val usual=DayCall.range(points,tomorrow)
    val settled=picks.filterValues { ':' in it }.toSortedMap().values.toList()
    CallContent(usual,picks[tomorrow.toString()]?.take(1)?.toIntOrNull(),picks[today.minusDays(1).toString()],settled.count { it[0]==it[2] },settled.size) { pick ->
        prefs?.edit()?.putString(tomorrow.toString(),"$pick")?.apply()
        picks=picks+(tomorrow.toString() to "$pick")
    }
}

@Composable internal fun CallContent(usual:LongRange?,pick:Int?,last:String?,right:Int,total:Int,choose:(Int)->Unit={}) {
    val c=MaterialTheme.colorScheme
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("Call tomorrow’s steps",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        if(last!=null && ':' in last) Text(if(last[0]==last[2]) "You called yesterday right: "+calls[last[2].digitToInt()].lowercase()+"." else "Yesterday landed "+calls[last[2].digitToInt()].lowercase()+". You called "+calls[last[0].digitToInt()].lowercase()+".")
        if(usual==null) Text("Calls open after ${DailyBrief.USUAL_DAYS} recorded days of steps.",color=c.onSurfaceVariant)
        else {
            Text("Your usual is ${chartValue("steps",usual.first)} to ${chartValue("steps",usual.last)}. Where will tomorrow land?",color=c.onSurfaceVariant)
            SectionPicker(calls,pick ?: -1,onPick=choose)
            if(pick!=null) Text("Locked in at midnight. Change it until then.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
        if(total>0) Text("$right of $total calls right",style=MaterialTheme.typography.titleMedium)
    }
}
