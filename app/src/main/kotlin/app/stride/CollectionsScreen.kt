package app.stride

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import kotlin.math.*

@Composable fun ProfileEmblem(frame: String,modifier: Modifier=Modifier) {
    val ink=MaterialTheme.colorScheme.primary
    Box(modifier.size(100.dp).semantics { contentDescription="Alex profile with $frame frame" },contentAlignment=Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r=size.minDimension*.42f
            if(frame=="signal") {
                val path=Path()
                listOf(-1 to -1,1 to -1,-1 to 1,1 to 1).forEach { (x,y) ->
                    val corner=center+Offset(x*r,y*r)
                    path.moveTo(corner.x-x*r*.4f,corner.y);path.lineTo(corner.x,corner.y);path.lineTo(corner.x,corner.y-y*r*.4f)
                }
                drawPath(path,ink,style=Stroke(3.dp.toPx()))
            } else {
                drawCircle(ink,r,style=Stroke(2.dp.toPx()))
                if(frame=="ripple") drawCircle(ink.copy(alpha=.4f),r*.8f,style=Stroke(1.dp.toPx()))
                drawCircle(ink,4.dp.toPx(),center+Offset(r*.7f,-r*.7f))
            }
        }
        Text("AM",style=MaterialTheme.typography.headlineMedium)
    }
}

@Composable private fun BadgeArt(index: Int,title: String) {
    val ink=MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(76.dp).semantics { contentDescription="$title badge artwork; locked" }) {
        val r=size.minDimension*.42f
        val path=Path()
        val sides=6+index
        repeat(sides) { i ->
            val angle=2*PI*i/sides-PI/2
            val x=center.x+(cos(angle)*r).toFloat();val y=center.y+(sin(angle)*r).toFloat()
            if(i==0) path.moveTo(x,y) else path.lineTo(x,y)
        }
        path.close();drawPath(path,ink.copy(alpha=.65f),style=Stroke(2.dp.toPx()))
        drawCircle(ink.copy(alpha=.25f),r*.55f,style=Stroke(1.dp.toPx()))
        drawLine(ink,center+Offset(-r*.3f,r*.2f),center+Offset(0f,-r*.3f),3.dp.toPx())
        drawLine(ink,center+Offset(0f,-r*.3f),center+Offset(r*.3f,r*.2f),3.dp.toPx())
    }
}

@Composable fun CollectionsScreen(model: DemoController,back: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf("Achievements") }
    var category by rememberSaveable { mutableStateOf("All") }
    var previewFrame by rememberSaveable { mutableStateOf(model.profileFrame) }
    TextButton(onClick=back) { Text("← Back to profile") }
    Text("YOUR COLLECTION",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("A story worth keeping.",style=MaterialTheme.typography.headlineLarge)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf("Achievements","Inventory").forEach { name -> FilterChip(selected=tab==name,onClick={tab=name},label={Text(name)}) }
    }
    if(tab=="Achievements") {
        Text("0 unlocked · ${CollectionsCatalog.achievements.size} preview designs",style=MaterialTheme.typography.titleLarge)
        Text("These are proposed achievements, not earned rewards. Unlock criteria and server verification are still being built. Browsing awards no XP.")
        Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("All","Activity","Sleep","Recovery","Social").forEach { name -> FilterChip(selected=category==name,onClick={category=name},label={Text(name)}) }
        }
        CollectionsCatalog.achievements.forEachIndexed { index,badge ->
            if(category=="All" || category==badge.category) Surface(shape=MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                        BadgeArt(index,badge.title)
                        Column(Modifier.weight(1f)) { Text(badge.title,style=MaterialTheme.typography.titleLarge);Text("${badge.rarity} · ${badge.category}",style=MaterialTheme.typography.bodySmall) }
                    }
                    Text(badge.description)
                    Text("Locked · verification pending",color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    } else {
        Text("3 free starter frames",style=MaterialTheme.typography.titleLarge)
        Text("Starter cosmetics are available to everyone in this preview. They are not earned achievements or XP rewards.")
        ProfileEmblem(previewFrame)
        Text("Preview: ${CollectionsCatalog.frames.first { it.id==previewFrame }.title}",style=MaterialTheme.typography.titleMedium)
        CollectionsCatalog.frames.forEach { frame ->
            Surface(shape=MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text(frame.title,style=MaterialTheme.typography.titleLarge)
                    Text(frame.description)
                    Text(if(frame.starter) "Free starter" else "Locked · future seasonal reward",style=MaterialTheme.typography.bodySmall)
                    if(frame.starter) {
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick={previewFrame=frame.id}) { Text("Preview") }
                            OutlinedButton(onClick={model.equipFrame(frame.id);previewFrame=frame.id},enabled=model.profileFrame!=frame.id) { Text(if(model.profileFrame==frame.id) "Equipped" else "Equip") }
                        }
                    }
                }
            }
        }
    }
}

