package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.domain.*

/** The chosen chip is solid, so it always stands out from the outlined ones. */
@Composable internal fun chipColors()=FilterChipDefaults.filterChipColors(selectedContainerColor=MaterialTheme.colorScheme.primary,
    selectedLabelColor=MaterialTheme.colorScheme.onPrimary,selectedLeadingIconColor=MaterialTheme.colorScheme.onPrimary)

@Composable fun SectionPicker(labels:List<String>,active:Int,enabled:Boolean=true,onPick:(Int)->Unit) {
    val c=MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup().background(c.surfaceVariant,RoundedCornerShape(12.dp)).padding(3.dp)) {
        val scale=androidx.compose.ui.platform.LocalDensity.current.fontScale
        val vertical=maxWidth.value/scale < labels.size*(if(labels.size==4) 80 else 94)
        @Composable fun item(i:Int,m:Modifier) {
            val chosen=i==active
            Surface(modifier=m.selectable(chosen,enabled,Role.Tab) {onPick(i)},
                shape=RoundedCornerShape(10.dp),color=if(chosen) (if(app.stride.design.LocalStrideColors.current.dark) androidx.compose.ui.graphics.Color(0xFF3A3A3B) else c.surface) else androidx.compose.ui.graphics.Color.Transparent,
                shadowElevation=if(chosen) 1.dp else 0.dp,contentColor=if(chosen) c.onSurface else c.onSurfaceVariant) {
                Box(Modifier.heightIn(min=48.dp).padding(horizontal=6.dp,vertical=6.dp),contentAlignment=Alignment.Center) {
                    Text(labels[i],style=MaterialTheme.typography.labelLarge,fontWeight=if(chosen) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium)
                }
            }
        }
        if(vertical) Column { labels.indices.forEach { item(it,Modifier.fillMaxWidth()) } }
        else Row { labels.indices.forEach { item(it,Modifier.weight(1f)) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun TaskPicker(close:()->Unit,open:(String)->Unit) {
    var query by remember { mutableStateOf("") }
    val results=Tasks.find(query)
    ModalBottomSheet(onDismissRequest=close,sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true)) {
        Column(Modifier.fillMaxWidth().imePadding().padding(horizontal=20.dp)) {
            Text("Find anything",style=MaterialTheme.typography.headlineMedium,modifier=Modifier.semantics { heading() })
            OutlinedTextField(query,{query=it.take(60)},singleLine=true,modifier=Modifier.fillMaxWidth().padding(vertical=10.dp),
                label={Text("Search")},placeholder={Text("Try sleep, chat or share")})
            Column(Modifier.weight(1f,fill=false).verticalScroll(rememberScrollState()).navigationBarsPadding()) {
                if(results.isEmpty()) {
                    Text("No matching action. Try a shorter word.")
                    TextButton(onClick={query=""}) {Text("Show all actions")}
                }
                results.forEach { task ->
                    ActionTile(task.icon,task.title,task.place) { close();open(task.route) }
                }
            }
        }
    }
}
