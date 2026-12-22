package app.stride

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

/** Pick a preset, every friend gets it, finishing earns XP. Progress is read on this phone; only a claim is sent. */
@Composable internal fun EveryoneChallenges(model:OnlineAccount,health:()->Unit,friends:()->Unit,weeks:()->Unit) {
    val me=model.session?.userId
    if(me==null || model.profile==null) {
        Text("Challenge your friends",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text("Pick steps, kilometres or sleep and send it to everyone with one tap. Finish it to earn ${Challenges.XP} XP and climb the leaderboard.")
        OnlineAccountScreen(model,duels=true,embedded=true) {}
        return
    }
    val glance=healthGlance()
    LoadStatsOnReturn()
    LaunchedEffect(me) { while(model.busy) delay(200);model.refresh() }
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) { while(true) { delay(30000);today=LocalDate.now() } }
    if(model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    model.message?.let { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite },color=MaterialTheme.colorScheme.primary) }
    val people=listOf(me)+model.friends
    val names=people.zip(FriendBoard.displayNames(listOf("You")+model.friends.map { model.memberLabels[it] ?: "Friend "+it.take(6) })).toMap()
    val days=statDays(glance.history,allStats)
    ChallengesContent(me,names,model.challenges,model.xpBoard,{ days[it.kind.code]?.get(it.day) },today,model.busy,
        send=model::challengeEveryone,claim=model::claimChallenge,health=health,friends=friends)
    AlertSetting(prompt=true)
    val incoming=model.duels.count { it.guest==me && it.status=="pending" && java.time.Instant.now()<it.since.plusSeconds(604800) }
    ActionTile(3,"1-on-1 weeks",if(incoming>0) "$incoming waiting for your answer" else "Seven days against one friend",weeks)
}

@Composable internal fun ChallengesContent(me:String,names:Map<String,String>,items:List<EveryoneChallenge>?,board:List<Pair<String,Int>>,value:(EveryoneChallenge)->Long?,today:LocalDate,busy:Boolean,
    send:(ChallengeKind,Int,LocalDate)->Unit={ _,_,_ -> },claim:(String)->Unit={},health:()->Unit={},friends:()->Unit={}) {
    val c=MaterialTheme.colorScheme
    if(names.size<2) {
        Text("Challenges need a friend",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text("Add someone, then challenge them with one tap.")
        Button(onClick=friends) { Text("Add a friend") }
        return
    }
    if(items==null) { Text(if(busy) "Loading challenges…" else "Challenges and the XP leaderboard are waiting for a STRIDE server update. 1-on-1 weeks still work.");return }
    val live=items.filter { it.day>=today || Challenges.state(it,me,value(it),today)==ChallengeState.Ready }
    if(live.isNotEmpty()) {
        Text("Happening now",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        live.sortedBy { Challenges.state(it,me,value(it),today)==ChallengeState.Done }.forEach { LiveChallenge(it,me,names,value(it),today,busy,Challenges.paid(items,it,me),claim,health) }
    }
    NewChallenge(me,items,names.size-1,today,busy,send)
    Text("XP leaderboard",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
    val s=LocalStrideColors.current
    val places=FriendBoard.xpPlaces(board.map { it.second })
    PersonBars(board.mapIndexed { i,(id,xp) -> PersonBar("${places[i]}. "+(names[id] ?: "Friend"),xp,"%,d XP".format(xp),if(id==me) s.you else s.them) })
    Text("Each finished challenge is ${Challenges.XP} XP, once per stat a day. A finished relay week is ${Challenges.XP} XP too. Results come from each person’s own device.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
    val past=items-live.toSet()
    if(past.isNotEmpty()) Fold("Last 7 days","past challenges") {
        past.forEach { item ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants=true) {},horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Text(item.day.format(DateTimeFormatter.ofPattern("EEE d MMM"))+", "+item.kind.amount(item.target.toLong()),Modifier.weight(1f))
                Text(if(me in item.finished) "Finished" else "Ended",color=if(me in item.finished) c.primary else c.onSurfaceVariant)
            }
        }
    }
}

internal fun whenText(day:LocalDate,kind:ChallengeKind,today:LocalDate)=when {
    kind==ChallengeKind.Sleep -> when(day) { today.plusDays(1) -> "tonight";today -> "last night";else -> "on "+day.format(DateTimeFormatter.ofPattern("d MMM")) }
    day==today -> "today"
    day==today.minusDays(1) -> "yesterday"
    day==today.plusDays(1) -> "tomorrow"
    else -> "on "+day.format(DateTimeFormatter.ofPattern("d MMM"))
}

@Composable private fun LiveChallenge(item:EveryoneChallenge,me:String,names:Map<String,String>,value:Long?,today:LocalDate,busy:Boolean,paid:Boolean,claim:(String)->Unit,health:()->Unit) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val state=Challenges.state(item,me,value,today)
    Column(Modifier.fillMaxWidth().innerGlass().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Column(Modifier.semantics(mergeDescendants=true) {},verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(item.kind.amount(item.target.toLong())+" "+whenText(item.day,item.kind,today),style=MaterialTheme.typography.titleLarge)
            Text((if(item.creator==me) "From you" else "From "+(names[item.creator] ?: "a friend"))+(if(state==ChallengeState.Done) "" else if(paid) ", XP already earned" else ", worth ${Challenges.XP} XP"),style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            if(state==ChallengeState.Open || state==ChallengeState.Ready) {
                Box(Modifier.fillMaxWidth().height(12.dp).clip(CircleShape).background(s.fill)) {
                    Box(Modifier.fillMaxWidth(((value ?: 0L).toFloat()/item.target).coerceIn(0f,1f)).fillMaxHeight().background(s.you,CircleShape))
                }
                Text(if(value==null) "No reading yet" else item.kind.amount(value)+" so far",style=MaterialTheme.typography.titleMedium)
            }
            val done=item.finished.filter { it!=me }.mapNotNull { names[it] }
            if(done.isNotEmpty()) Text("Finished by "+done.joinToString(),style=MaterialTheme.typography.bodyMedium)
        }
        when(state) {
            ChallengeState.Ready -> Button(onClick={claim(item.id)},enabled=!busy,modifier=Modifier.fillMaxWidth()) { Text(if(paid) "Mark as finished" else "Claim ${Challenges.XP} XP") }
            ChallengeState.Done -> Text("You finished this one",style=MaterialTheme.typography.titleMedium,color=c.primary)
            ChallengeState.Upcoming -> Text(if(item.kind==ChallengeKind.Sleep && item.day==today.plusDays(1)) "Check back when you wake up." else "Counts "+whenText(item.day,item.kind,today)+".",style=MaterialTheme.typography.bodyMedium)
            ChallengeState.Open -> if(value==null) TextButton(onClick=health) { Text("Check health access") }
            ChallengeState.Ended -> Unit
        }
    }
}

@Composable private fun NewChallenge(me:String,items:List<EveryoneChallenge>,friends:Int,today:LocalDate,busy:Boolean,send:(ChallengeKind,Int,LocalDate)->Unit) {
    var pick by rememberSaveable(today) { mutableIntStateOf(Challenges.suggested(today).ordinal) }
    val kind=ChallengeKind.entries[pick]
    var target by rememberSaveable(pick) { mutableIntStateOf(kind.targets[1]) }
    val day=kind.day(today)
    val sent=items.firstOrNull { it.creator==me && it.kind==kind && it.day==day }
    Column(Modifier.fillMaxWidth().innerGlass().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("Challenge everyone",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        SectionPicker(ChallengeKind.entries.map { it.label },pick) { pick=it }
        SectionPicker(kind.targets.map { kind.amount(it.toLong()).removeSuffix(" steps") },kind.targets.indexOf(sent?.target ?: target),enabled=sent==null) { target=kind.targets[it] }
        Button(onClick={send(kind,target,day)},enabled=!busy && sent==null,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) {
            Text(if(sent!=null) "Sent for "+whenText(day,kind,today) else "Send to "+(if(friends==1) "1 friend" else "all $friends friends"))
        }
        Text("Friends see your XP and the challenges you finish, not your readings.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
