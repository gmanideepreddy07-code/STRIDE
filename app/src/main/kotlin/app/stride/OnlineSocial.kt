package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import java.util.UUID
import kotlinx.coroutines.delay

@Composable fun OnlineSocial(model:OnlineAccount,me:String,tournaments:Boolean=false) {
    var create by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var confirm by remember { mutableStateOf<Pair<String,()->Unit>?>(null) }
    HorizontalDivider()
    Text(if(tournaments) "Choose a group" else "Group chats",style=MaterialTheme.typography.titleLarge)
    if(tournaments) Text("Join a group to enter its challenge. Only the group owner can start one.")
    else Text("Group members can see the last 50 messages, including those sent before they joined.")
    if(model.friends.isEmpty()) Text("Add a friend before creating a group.")
    OutlinedButton(onClick=model::refresh,enabled=!model.busy) { Text("Refresh groups") }
    if(model.friends.isNotEmpty()) TextButton(onClick={create=!create}) { Text(if(create) "Cancel group setup" else "Create group") }
    if(create) {
        Text("Choose up to seven mutual friends. Invitees can see the group name and usernames.")
        OutlinedTextField(title,{title=it.take(40)},label={Text("Group name")},singleLine=true,modifier=Modifier.fillMaxWidth())
        model.friends.forEach { id ->
            FilterChip(selected=id in selected,onClick={selected=if(id in selected) selected-id else selected+id},
                enabled=id in selected || selected.size<7,label={Text(model.memberLabels[id] ?: "Friend")})
        }
        Button(enabled=!model.busy && title.isNotBlank() && selected.isNotEmpty() && model.friends.containsAll(selected),onClick={
            val people=selected.toList()
            val name=title
            confirm="Create this group and invite "+people.size+" friends?" to {model.createRoom(name,people);create=false;selected=emptySet();title=""}
        }) { Text("Review invitations") }
    }
    if(model.rooms.isEmpty()) Text("No groups yet.")
    model.rooms.forEach { room ->
        val owner=room.owner==me
        Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surfaceVariant) {
            Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(room.title,style=MaterialTheme.typography.titleLarge)
                Text(room.members)
                if(room.joined) {
                    OutlinedButton(onClick={if(model.cupRoom==room.id) model.closeCups() else model.cupAction("list",room.id)},enabled=!model.busy) {
                        Text(if(model.cupRoom==room.id) "Hide challenges" else "View group challenges")
                    }
                    if(!tournaments) Button(onClick={if(model.activeRoom==room.id) model.closeRoom() else model.openRoom(room.id)},enabled=!model.busy) {
                        Text(if(model.activeRoom==room.id) "Close chat" else "Open chat")
                    }
                } else Button(onClick={model.roomAction("join",room.id)},enabled=!model.busy) { Text("Join group") }
                TextButton(enabled=!model.busy,onClick={
                    confirm=(if(owner) "Delete the group and messages for everyone?" else "Leave this group? Existing messages stay in its history.") to {model.roomAction("leave",room.id)}
                }) { Text(if(owner) "Delete group" else if(room.joined) "Leave group" else "Decline invitation") }
            }
        }
        if(model.cupRoom==room.id && room.joined) key(room.id+"cup") { CupScreen(model,room,owner) }
        if(!tournaments && model.activeRoom==room.id) key(room.id) { RoomChat(model,me,room) }
    }
    model.message?.let { Text(it,color=MaterialTheme.colorScheme.primary) }
    confirm?.let { item -> AlertDialog(onDismissRequest={confirm=null},title={Text(item.first)},confirmButton={TextButton(onClick={confirm=null;item.second()},enabled=!model.busy) { Text("Confirm") }},dismissButton={TextButton(onClick={confirm=null}) { Text("Cancel") }}) }
}

@Composable private fun RoomChat(model:OnlineAccount,me:String,room:CircleRoom) {
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    var body by remember { mutableStateOf("") }
    var mid by remember { mutableStateOf(UUID.randomUUID().toString()) }
    var action by remember { mutableStateOf<Pair<String,String>?>(null) }
    LaunchedEffect(lifecycle,room.id) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while(true) {
                delay(15000)
                if(!model.busy && model.activeRoom==room.id) model.openRoom(room.id)
            }
        }
    }
    LaunchedEffect(model.chat,mid) {
        if(model.chat.any { it.id==mid && it.author==me }) { body="";mid=UUID.randomUUID().toString() }
    }
    Text("Latest messages · refreshes every 15 seconds",style=MaterialTheme.typography.bodySmall)
    model.chat.forEach { line ->
        val own=line.author==me
        Column {
            Text(if(own) "You" else "@"+line.username,color=MaterialTheme.colorScheme.primary)
            Text(line.body)
            TextButton(onClick={action=(if(own) "delete" else "report") to line.id},enabled=!model.busy) { Text(if(own) "Delete" else "Report") }
        }
    }
    OutlinedTextField(body,{if(it.length<=1000) {body=it;mid=UUID.randomUUID().toString()}},enabled=!model.busy,
        label={Text("Message")},maxLines=5,modifier=Modifier.fillMaxWidth())
    Button(onClick={model.chatAction("send",room.id,mid,body.trim())},enabled=!model.busy && body.isNotBlank()) { Text("Send message") }
    action?.let { (op,id) -> AlertDialog(onDismissRequest={action=null},title={Text(if(op=="delete") "Delete this message for everyone?" else "Report this message for review?")},
        confirmButton={TextButton(onClick={action=null;model.chatAction(op,room.id,id)},enabled=!model.busy) { Text("Confirm") }},
        dismissButton={TextButton(onClick={action=null}) { Text("Cancel") }}) }
}

@Composable fun VerifiedBoard(model:OnlineAccount,me:String) {
    Text("Friends · lifetime XP",style=MaterialTheme.typography.titleLarge)
    Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
        Checkbox(model.shareXp,{model.changeSharing(it)},enabled=!model.busy)
        Text("Share my verified XP total with accepted friends",Modifier.weight(1f))
    }
    Text("Only opted-in friends appear. Ties share a rank. Device-reported points do not count here.",style=MaterialTheme.typography.bodySmall)
    model.board.forEach { (id,xp) ->
        val rank=model.board.indexOfFirst { it.second==xp }+1
        val name=if(id==me) "You" else model.memberLabels[id] ?: "Friend"
        Row(Modifier.fillMaxWidth()) {
            Text("#$rank  $name",Modifier.weight(1f))
            Text("$xp XP",color=MaterialTheme.colorScheme.primary)
        }
    }
}
