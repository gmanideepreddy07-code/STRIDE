package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter

data class CupPlayer(val name:String,val self:Boolean,val score:Int)
data class RoomCup(val id:String,val category:String,val start:Instant?,val players:List<CupPlayer>)

@Composable fun CupScreen(model:OnlineAccount,room:CircleRoom,owner:Boolean) {
    val context=LocalContext.current.applicationContext
    var prompt by remember { mutableStateOf<Pair<String,()->Unit>?>(null) }
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) { while(true) { kotlinx.coroutines.delay(30000);now=Instant.now() } }
    Text("Group challenge",style=MaterialTheme.typography.headlineMedium)
    Text("Everyone plays everyone over the same seven days. One point per synced day. The highest total wins and ties share a place. Scores are device-reported. No XP awards.")
    OutlinedButton(onClick={model.cupAction("list",room.id)},enabled=!model.busy) { Text("Refresh standings") }
    if(owner && model.cups.none { it.start==null || now<it.start.plusSeconds(604800) }) {
        listOf("Activity","Sleep").forEach { kind ->
            Button(onClick={model.cupAction("create",room.id,category=kind)},enabled=!model.busy) { Text("Open $kind registration") }
        }
    }
    if(model.cups.isEmpty()) Text("No challenges yet. The group owner can open registration.")
    model.cups.forEachIndexed { index,cup -> key(cup.id) {
        val end=cup.start?.plusSeconds(604800)
        val done=end!=null && now>=end
        val joined=cup.players.any { it.self }
        var expanded by remember { mutableStateOf(index==0) }
        val state=if(done) "Final standings" else if(end==null) "Registration" else "In progress"
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text(cup.category+" · "+state,style=MaterialTheme.typography.titleLarge)
                end?.let { Text("Finish · "+it.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM yyyy HH:mm z"))) }
                TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "Collapse" else "View standings") }
                if(expanded) {
                    CupStandings(cup.players)
                    if(end==null && !joined) Button(enabled=!model.busy,onClick={
                        prompt="Join this challenge? Everyone in this group can see your username and participation total. Syncing health data is optional." to { model.cupAction("join",room.id,cup.id) }
                    }) { Text("Register") }
                    if(end==null && owner) {
                        Button(enabled=!model.busy && cup.players.size>=2,onClick={
                            prompt="Close registration and start the seven-day challenge now?" to {model.cupAction("start",room.id,cup.id)}
                        }) { Text("Start with "+cup.players.size+" players") }
                        TextButton(enabled=!model.busy,onClick={prompt="Cancel registration for everyone?" to {model.cupAction("cancel",room.id,cup.id)}}) { Text("Cancel challenge") }
                    }
                    if(end!=null && !done && joined) Button(enabled=!model.busy,onClick={
                        val metric=if(cup.category=="Sleep") "sleep minutes" else "steps"
                        prompt="Read $metric from Health Connect for this challenge? STRIDE stores qualifying day indexes. All group members see your total. Leaving removes your entry." to {model.syncCup(context,room.id,cup);Unit}
                    }) { Text("Sync my participation") }
                    if(!done && joined) TextButton(enabled=!model.busy,onClick={prompt="Remove your entry and all challenge points?" to {model.cupAction("leave",room.id,cup.id)}}) { Text("Withdraw") }
                }
            }
        }
    } }
    prompt?.let { choice -> AlertDialog(onDismissRequest={prompt=null},title={Text(choice.first)},confirmButton={TextButton(enabled=!model.busy,onClick={prompt=null;choice.second()}) { Text("Confirm") }},dismissButton={TextButton(onClick={prompt=null}) { Text("Cancel") }}) }
}

@Composable fun CupStandings(players:List<CupPlayer>) {
    if(players.isEmpty()) Text("Waiting for registrations")
    val sorted=players.sortedByDescending { it.score }
    sorted.forEach { player ->
        val place=sorted.indexOfFirst { it.score==player.score }+1
        Row(Modifier.fillMaxWidth()) {
            Text("#$place  @"+player.name+if(player.self) " · You" else "",Modifier.weight(1f))
            Text(player.score.toString()+" / 7")
        }
        LinearProgressIndicator(progress={player.score/7f},modifier=Modifier.fillMaxWidth().height(8.dp),
            color=if(player.self) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
    }
    if(players.size>1) {
        var matches by remember { mutableStateOf(false) }
        TextButton(onClick={matches=!matches}) { Text(if(matches) "Hide matchups" else "All matchups") }
        if(matches) sorted.forEachIndexed { i,left -> sorted.drop(i+1).forEach { right ->
            Text("@"+left.name+"  "+left.score+" : "+right.score+"  @"+right.name)
        } }
    }
}
