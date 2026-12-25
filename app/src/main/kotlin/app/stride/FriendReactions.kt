package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import org.json.JSONArray

internal enum class Reaction(val code:String,val label:String,val description:String) {
    Fire("fire","🔥","Fire"), Clap("clap","👏","Clap"), Turn("turn","Your turn","Your turn")
}
internal data class FriendSignal(val muted:Boolean,val latest:Reaction?)
internal fun signals(rows:JSONArray):Map<String,FriendSignal> = buildMap {
    repeat(rows.length()) { index ->
        val row=rows.getJSONObject(index)
        val muted=row.getBoolean("muted")
        val latest=if(muted) null else Reaction.entries.find { it.code==row.optString("preset") }
        put(row.getString("peer"),FriendSignal(muted,latest))
    }
}

@Composable internal fun ReactionPanel(name:String,state:FriendSignal,busy:Boolean,send:(Reaction)->Unit,mute:(Boolean)->Unit) {
    Column(Modifier.fillMaxWidth().innerGlass().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("React to "+name,style=MaterialTheme.typography.titleMedium)
        state.latest?.let { Text("Latest from "+name+"  ·  "+it.label) }
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Reaction.entries.forEach { reaction ->
                FilledTonalButton(onClick={send(reaction)},enabled=!busy,modifier=Modifier.heightIn(min=48.dp)
                    .semantics { contentDescription="Send "+reaction.description+" to "+name }) { Text(reaction.label) }
            }
        }
        Text("One per friend every 10 minutes, up to 12 in 24 hours.",style=MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth().toggleable(state.muted,enabled=!busy,role=Role.Switch,onValueChange=mute).heightIn(min=48.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Text("Mute reactions from "+name,Modifier.weight(1f))
            Switch(state.muted,null,enabled=!busy)
        }
    }
}
