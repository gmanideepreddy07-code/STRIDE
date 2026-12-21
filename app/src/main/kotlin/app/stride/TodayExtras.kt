package app.stride

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.*
import java.time.format.DateTimeFormatter

internal data class Invite(val title:String,val detail:String,val route:String)

/** Friend requests and challenges waiting for this person's answer. Challenge invitations expire after seven days. */
internal fun invites(me:String?,requests:List<OnlineRequest>,duels:List<FriendDuel>,names:Map<String,String>,now:Instant,everyone:List<EveryoneChallenge> = emptyList(),today:LocalDate=LocalDate.now()):List<Invite> {
    if(me==null) return emptyList()
    fun name(id:String)=names[id]?.substringBefore(" · @") ?: "Someone"
    return requests.filter { it.receiver==me && it.status=="pending" }.map { Invite("${name(it.sender)} wants to be friends","Accept or decline","requests") }+
        duels.filter { it.guest==me && it.status=="pending" && now<it.since.plus(Duration.ofDays(7)) }.sortedBy { it.since }.map {
            Invite("${name(it.host)} challenged you","Seven days of ${it.category.lowercase()}. Reply by "+it.since.plus(Duration.ofDays(7)).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm")),"challengeDuels")
        }+
        Challenges.waiting(everyone,me,today).map {
            Invite("${name(it.creator)} challenged everyone: "+it.kind.amount(it.target.toLong()),(if(it.kind==ChallengeKind.Sleep && it.day>today) "Tonight" else "Today")+", for ${Challenges.XP} XP","challenges")
        }
}

@Composable internal fun InviteList(list:List<Invite>,open:(String)->Unit) {
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        list.take(3).forEach { item ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(LocalStrideColors.current.fill).clickable(role=Role.Button) { open(item.route) }.heightIn(min=56.dp).padding(horizontal=14.dp,vertical=10.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(item.title,style=MaterialTheme.typography.titleMedium)
                    Text(item.detail,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Chevron()
            }
        }
        if(list.size>3) Text("${list.size-3} more in Compare",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Face-off results of one week against every friend, as wins, draws and losses. */
internal fun weekTally(ctx:Context,account:String,start:LocalDate):List<Int> {
    val days=(0L..6L).map { start.plusDays(it).toString() }.toSet()
    val won=ctx.getSharedPreferences("faceoff_$account",Context.MODE_PRIVATE).all.filterKeys { it.substringAfterLast('|') in days }.values.map { it.toString() }
    return Outcome.entries.map { o -> won.count { it==o.name } }
}

/** Plain facts about the week. More is not called better, so a rest week reads the same as a busy one. */
@Composable internal fun RecapCard(recap:WeekRecap,faceoffs:List<Int>) {
    val day=DateTimeFormatter.ofPattern("d MMM")
    fun change(code:String,now:Long,before:Long?)=when {
        before==null -> ""
        now==before -> ", the same as the week before"
        else -> ", "+kotlin.math.abs(now-before).let { if(code=="sleep" && it<60) "$it min" else chartValue(code,it) }+(if(now>before) " more" else " less")+" than the week before"
    }
    Column(Modifier.semantics(mergeDescendants=true) {},verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text("Last week",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
        Text(recap.start.format(day)+" to "+recap.start.plusDays(6).format(day),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${recap.saved} of 7 days saved.")
        recap.sleep?.let { Text("Sleep averaged "+chartValue("sleep",it)+" a night"+change("sleep",it,recap.sleepBefore)+".") }
        recap.steps?.let { Text("Steps averaged "+chartValue("steps",it)+" a day"+change("steps",it,recap.stepsBefore)+".") }
        if(faceoffs.sum()>0) Text("Face-offs: "+wins(faceoffs)+".")
    }
}

/** Hiding only tidies Today. Sharing is set separately. */
@Composable internal fun StatChooser(codes:List<String>,hidden:Set<String>,change:(Set<String>)->Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        TextButton(onClick={open=!open}) { Text(if(open) "Done" else if(hidden.any { it in codes }) "Choose stats (${codes.count { it in hidden }} hidden)" else "Choose stats") }
        if(open) {
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                codes.forEach { code ->
                    val on=code !in hidden
                    // At least one stat stays, so the section never disappears with its own controls.
                    FilterChip(on,{ change(if(on) hidden+code else hidden-code) },{ Text(statName(code)) },enabled=!on || codes.count { it !in hidden }>1,colors=chipColors())
                }
            }
            Text("Hidden stats leave Today only. They stay in Health, and friends still get them if you share automatically.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
