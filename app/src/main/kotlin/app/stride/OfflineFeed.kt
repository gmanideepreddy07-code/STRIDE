package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun OfflineStorageStatus(model: DemoController) {
    if (!model.storageReady && model.storageError==null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Preparing your offline space…")
    }
    model.storageError?.let { message ->
        Text(message, color=MaterialTheme.colorScheme.error)
        OutlinedButton(onClick=model::retryStorage,enabled=!model.storageBusy) { Text("Try again") }
    }
}

@Composable fun OfflineFeed(model: DemoController) {
    var composing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    var submitted by remember { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(model.posts) {
        if(submitted!=null && model.posts.any { it.owned && it.body==submitted }) {
            draft="";composing=false;submitted=null
        }
    }
    Text("AROUND THE SQUAD",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("Small moments worth sharing.",style=MaterialTheme.typography.titleLarge)
    Text("Offline demo · Posts stay on this phone and are never sent to anyone.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    if(composing) {
        OutlinedTextField(value=draft,onValueChange={if(it.length<=280) draft=it},label={Text("Your demo moment")},supportingText={Text("${draft.length}/280")},modifier=Modifier.fillMaxWidth(),minLines=3,maxLines=6,enabled=!model.storageBusy)
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Button(onClick={submitted=draft.trim();model.publishPost(draft)},enabled=model.storageReady && !model.storageBusy && draft.isNotBlank()) { Text(if(model.storageBusy) "Saving…" else "Save demo post") }
            TextButton(onClick={composing=false},enabled=!model.storageBusy) { Text("Cancel") }
        }
    } else OutlinedButton(onClick={composing=true},enabled=model.storageReady) { Text("Share a demo moment  +") }
    model.posts.forEach { post ->
        key(post.id) {
            Surface(color=MaterialTheme.colorScheme.surface,shape=MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text(post.author,style=MaterialTheme.typography.titleLarge)
                    Text(post.body)
                    Text(if(post.owned) "Your local demo post" else "Fictional demo post",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick={model.cheerPost(post.id)},enabled=!model.storageBusy) { Text("${if(post.liked) "Cheered ♥" else "Cheer ♡"} ${post.cheers}") }
                        if(post.owned) TextButton(onClick={deleteId=post.id},enabled=!model.storageBusy) { Text("Delete") }
                    }
                }
            }
        }
    }
    if(deleteId!=null) AlertDialog(onDismissRequest={deleteId=null},title={Text("Delete this demo post?")},text={Text("This removes your post from this phone.")},confirmButton={TextButton(onClick={deleteId?.let(model::deletePost);deleteId=null}) { Text("Delete") }},dismissButton={TextButton(onClick={deleteId=null}) { Text("Keep post") }})
}
