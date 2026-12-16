package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import java.time.LocalDate
import kotlin.math.abs
import kotlinx.coroutines.CancellationException

private const val WEEK=7

@Composable internal fun FirstFriend(action:String,click:()->Unit) {
    PhotoHeader("MOVE TOGETHER",track=false)
    Text("See your steps, sleep and saved days next to a friend’s. You choose what to share.",style=MaterialTheme.typography.bodyLarge)
    Button(onClick=click,modifier=Modifier.fillMaxWidth().heightIn(min=56.dp)) { Text(action) }
}

/** Rows hold you first, then friends in the same order as [names]. */
@Composable internal fun HomePeople(names:List<String>,focus:Int,xp:List<SharedAverage?>,stats:List<Pair<Int,List<SharedAverage?>>>,
    fresh:List<List<String>>,missing:List<String>,add:()->Unit,compare:(Int)->Unit) {
    val c=MaterialTheme.colorScheme
    val display=remember(names) { FriendBoard.displayNames(names) }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        names.indices.drop(1).forEach { i ->
            val news=fresh[i]
            Face(display[i],initial(display[i]),personTone(i),c.onPrimary,note=when(news.size) { 0->"";1->"New: "+news.first();else->"${news.size} new" }) { compare(i) }
        }
        Face("Add","+",c.onSurface.copy(.10f),c.onSurface,click=add)
    }
    val mine=xp[0]
    val theirs=xp[focus]
    Surface(shape=RoundedCornerShape(24.dp),color=c.surface) {
        Column {
            FaceOff(Side("You",mine?.value?.toString() ?: "—",if(mine==null) "No saved days" else "XP, last 7 days",personTone(0),c.onPrimary),
                Side(display[focus],theirs?.value?.toString() ?: "—",when {
                    theirs==null -> missing[focus]
                    mine==null -> "XP, last 7 days"
                    mine.value==theirs.value -> "Level on XP"
                    else -> "${abs(mine.value-theirs.value)} XP apart"
                },personTone(focus),c.onPrimary),"Compare with "+display[focus]) { compare(focus) }
            Column(Modifier.padding(horizontal=16.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                stats.forEach { (i,row) ->
                    FaceStat(i,reading("You",row[0],"No data yet",personTone(0)),reading(display[focus],row[focus],missing[focus],personTone(focus)),friendGap(i,row[0],row[focus]),click=null)
                }
                Button(onClick={compare(focus)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) { Text("Compare with "+display[focus]) }
            }
        }
    }
    val week=GroupPulse.week(xp,xp.firstOrNull { it!=null }?.date.orEmpty())
    if(week.contributors>=2) Surface(shape=RoundedCornerShape(20.dp),color=c.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Together(week) }
    }
}

/** Reads the same friend summaries as Compare. Your own health stats appear only if you pinned them there. Nothing is sent. */
@Composable internal fun HomeFriends(model:OnlineAccount,today:LocalDate,add:()->Unit,compare:(String?)->Unit) {
    val account=model.session?.userId
    val ids=model.friends
    if(account==null || ids.isEmpty()) {
        val incoming=model.requests.count { it.receiver==account }
        if(model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        else FirstFriend(if(account==null) "Compare with friends" else if(incoming>0) "Review requests ($incoming)" else "Add your first friend") { compare(null) }
        return
    }
    SecureScreen()
    key(account) {
        val ctx=LocalContext.current
        val prefs=remember { ctx.getSharedPreferences("comparison_"+account,0) }
        val end=today.minusDays(1)
        var loaded by remember { mutableStateOf("") }
        LaunchedEffect(ids,end,model.busy) {
            val stamp=end.toString()+ids.joinToString()
            if(!model.busy && loaded!=stamp) {
                if(loaded.isNotEmpty() || model.lastBoardRead==null || ids.any { it !in model.summaries }) model.loadBoard()
                loaded=stamp
            }
        }
        val pins=remember { prefs.getStringSet("pins",emptySet()).orEmpty() }
        val shown=remember(pins) { listOf(8,0).plus(metrics.indices).distinct().filter { metrics[it].first in pins && it!=3 }.take(2) }
        val own=remember(end) { mutableStateMapOf<String,SharedAverage?>() }
        val revision=PrivateHealthStore.revision.intValue
        LaunchedEffect(end,shown,revision) {
            for(code in listOf("xp")+shown.map { metrics[it].first }) {
                val row=try { snapshot(ctx,code,WEEK,end) } catch(e:CancellationException) { throw e } catch(_:Exception) { null }
                own[code]=row
            }
        }
        var fresh by remember(end) { mutableStateOf<Map<String,Set<String>>>(emptyMap()) }
        LaunchedEffect(end,model.lastBoardRead) {
            if(model.lastBoardRead!=null && model.unavailable.isEmpty()) fresh=checkChanges(ctx,account,WEEK,end.toString(),model.summaries,markSeen=false)
        }
        fun row(code:String):List<SharedAverage?> {
            val peers=FriendBoard.matching(ids,model.summaries,code,WEEK,end.toString())
            return listOf(if(code in own) own[code] else model.sharedByMe(code,WEEK,end))+ids.map { peers[it] }
        }
        model.message?.let { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite }) }
        val favourite=ids.indexOf(prefs.getString("spotlight",null)).coerceAtLeast(0)
        HomePeople(listOf("You")+ids.map { model.memberLabels[it] ?: "Friend "+it.take(6) },favourite+1,row("xp"),shown.map { it to row(metrics[it].first) },
            listOf(emptyList<String>())+ids.map { id -> metrics.filter { id in fresh[it.first].orEmpty() }.map { it.second } },
            listOf("No data yet")+ids.map { id -> if(id in model.summaries) "Not shared" else if(model.busy) "Loading…" else "Refresh needed" },add) { compare(ids[it-1]) }
    }
}
