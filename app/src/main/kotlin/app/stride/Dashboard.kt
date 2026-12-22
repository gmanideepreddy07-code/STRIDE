package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*

@Composable internal fun Wordmark(modifier:Modifier=Modifier,color:Color=MaterialTheme.colorScheme.onSurface) {
    Row(modifier.heightIn(min=56.dp),verticalAlignment=Alignment.CenterVertically) {
        Image(
            painter=androidx.compose.ui.res.painterResource(R.drawable.stride_symbol),
            contentDescription=null,
            modifier=Modifier.size(28.dp),
            colorFilter=if(app.stride.design.LocalStrideColors.current.dark) null else ColorFilter.tint(color)
        )
        Text("STRIDE",Modifier.padding(start=10.dp),color=color,style=matrixHeading(MaterialTheme.typography.headlineSmall),letterSpacing=.3.sp)
    }
}

@Composable internal fun Chevron() {
    val ink=MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(9.dp,16.dp)) {
        val path=Path().apply { moveTo(1.dp.toPx(),1.dp.toPx());lineTo(size.width-1.dp.toPx(),center.y);lineTo(1.dp.toPx(),size.height-1.dp.toPx()) }
        drawPath(path,ink,style=Stroke(1.8.dp.toPx(),cap=StrokeCap.Round,join=StrokeJoin.Round))
    }
}

@Composable fun ActionTile(index:Int,title:String,description:String,click:()->Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical=2.dp).innerGlass().clickable(onClick=click).heightIn(min=64.dp).padding(12.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.primary.copy(.12f),androidx.compose.foundation.shape.RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) { Glyph(index,MaterialTheme.colorScheme.primary) }
        Column(Modifier.weight(1f)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            if(description.isNotBlank()) Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Chevron()
    }
}

@Composable fun Fold(title:String,stateKey:String=title,content:@Composable ()->Unit) {
    var expanded by rememberSaveable(stateKey) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().semantics { stateDescription=if(expanded) "Expanded" else "Collapsed" }.clickable { expanded=!expanded }.heightIn(min=48.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
            Text(if(expanded) "⌃" else "⌄",Modifier.clearAndSetSemantics {},fontSize=22.sp,color=MaterialTheme.colorScheme.primary)
        }
        if(LocalReducedMotion.current) { if(expanded) content() } else androidx.compose.animation.AnimatedVisibility(visible=expanded) { Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { content() } }
    }
}

@Composable fun DemoDisclosure(title:String,content:@Composable ()->Unit) {
    var open by remember { mutableStateOf(false) }
    TextButton(onClick={open=!open}) { Text(if(open) "Close sample content" else "Preview "+title+" · Demo") }
    if(open) {
        androidx.activity.compose.BackHandler { open=false }
        Text("OFFLINE DEMO · FICTIONAL DATA",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
        content()
    }
}
