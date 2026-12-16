package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.stride.domain.ReleaseNote
import app.stride.domain.ReleaseNotes

@Composable fun ReleaseOverview(automatic: Boolean, close: () -> Unit) {
    var expandedCode by rememberSaveable { mutableStateOf<Int?>(null) }
    val notes=ReleaseNotes.history.filter { it.code<=BuildConfig.VERSION_CODE }
    val current=notes.first()
    if(!automatic) TextButton(onClick=close) { Text("Back to profile") }
    Text("What’s new",style=MaterialTheme.typography.displaySmall,modifier=Modifier.semantics { heading() })
    Text(current.title,style=MaterialTheme.typography.displayMedium)
    Text("STRIDE ${current.version}",style=MaterialTheme.typography.titleMedium)
    Text(current.changes.first())
    if(automatic) Button(onClick=close,modifier=Modifier.fillMaxWidth().heightIn(min=54.dp)) { Text("Open STRIDE") }
    ReleaseChanges(current,skipFirst=true)
    Fold("Earlier updates") {
    notes.drop(1).forEach { note ->
        Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Text("${note.version} · ${note.title}",style=MaterialTheme.typography.titleMedium)
                TextButton(onClick={expandedCode=if(expandedCode==note.code) null else note.code}) {
                    Text(if(expandedCode==note.code) "Hide changes for ${note.version}" else "Show changes for ${note.version}")
                }
                if(expandedCode==note.code) ReleaseChanges(note)
            }
        }
    }
    }
}

@Composable internal fun ReleaseChanges(note: ReleaseNote,skipFirst:Boolean=false) {
    note.changes.forEachIndexed { index,change ->
        if(skipFirst && index==0) return@forEachIndexed
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(if(skipFirst) "•" else "${index+1}.",color=MaterialTheme.colorScheme.primary)
            Text(change,modifier=Modifier.weight(1f))
        }
    }
    Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Still in progress",style=MaterialTheme.typography.titleMedium)
            Text(note.limitations,style=MaterialTheme.typography.bodyMedium)
        }
    }
}
