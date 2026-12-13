package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.stride.domain.MessageDraft
import java.util.UUID

@Composable fun SquadChat(model: DemoController, back: () -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    var draftId by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
    var replyId by rememberSaveable { mutableStateOf<String?>(null) }
    var submittedId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    LaunchedEffect(model.messages,submittedId) {
        if (submittedId != null && model.messages.any { it.id == submittedId && it.owned }) {
            draft="";replyId=null;submittedId=null;draftId=UUID.randomUUID().toString();saved=true
        }
    }
    TextButton(onClick=back) { Text("← Back to squad") }
    Text("THE WEEKEND COLLECTIVE",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("Make room for\na little conversation.",style=MaterialTheme.typography.headlineLarge)
    Text("Local demo · Fictional members. Messages are saved on this phone only and are never delivered to anyone.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("A note to your demo squad",style=MaterialTheme.typography.titleMedium)
            replyId?.let { id ->
                val target=model.messages.firstOrNull { it.id==id }
                Text(if(target==null || target.deleted) "Reply unavailable · cancel this reply to continue" else "Replying to ${target.author}: ${target.body.take(100)}",style=MaterialTheme.typography.bodySmall)
                TextButton(onClick={replyId=null},enabled=!model.storageBusy) { Text("Cancel reply") }
            }
            OutlinedTextField(value=draft,onValueChange={if(it.length<=MessageDraft.MAX_LENGTH) { draft=it;saved=false }},
                label={Text("Message")},supportingText={Text("${draft.length}/${MessageDraft.MAX_LENGTH} · stored locally")},
                modifier=Modifier.fillMaxWidth(),minLines=2,maxLines=5,enabled=!model.storageBusy)
            Button(onClick={submittedId=draftId;model.saveMessage(draftId,draft,replyId)},
                enabled=model.storageReady && !model.storageBusy && draft.isNotBlank() && (replyId==null || model.messages.any { it.id==replyId && !it.deleted })) {
                Text(if(model.storageBusy) "Saving…" else "Save local message")
            }
            if(saved) Text("Saved on this phone. No message was sent.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.primary)
        }
    }
    Text("CONVERSATION · ${model.messageCount} MESSAGES",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    if(model.messageCount>model.messages.size) OutlinedButton(onClick=model::olderMessages,enabled=!model.storageBusy) { Text("Load earlier messages") }
    if(model.messages.isEmpty() && model.storageReady) Text("No messages yet. Add a local note to start.")
    model.messages.forEach { message ->
        key(message.id) {
            Surface(shape=MaterialTheme.shapes.large,color=if(message.owned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text(if(message.owned) "You · local only" else "${message.author} · fictional member",style=MaterialTheme.typography.titleMedium)
                    message.replyPreview?.let { Text("↳ $it",style=MaterialTheme.typography.bodySmall) }
                    Text(if(message.deleted) "Message deleted" else message.body)
                    if(!message.deleted) {
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick={model.reactMessage(message.id)},enabled=!model.storageBusy,
                                modifier=Modifier.semantics { contentDescription="${if(message.liked) "Remove" else "Add"} heart reaction to ${message.author}'s message" }) { Text(if(message.liked) "♥ 1" else "♡ React") }
                            TextButton(onClick={replyId=message.id;saved=false},enabled=!model.storageBusy) { Text("Reply") }
                        }
                        if(message.owned) TextButton(onClick={deleteId=message.id},enabled=!model.storageBusy) { Text("Delete message") }
                    }
                }
            }
        }
    }
    Text("No delivery receipts, live replies or XP are simulated.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    if(deleteId!=null) AlertDialog(onDismissRequest={deleteId=null},title={Text("Delete your local message?")},
        text={Text("The text is removed from this phone. Replies will show “Message deleted”.")},
        confirmButton={TextButton(onClick={deleteId?.let(model::deleteMessage);deleteId=null},enabled=!model.storageBusy) { Text("Delete") }},
        dismissButton={TextButton(onClick={deleteId=null}) { Text("Keep message") }})
}
