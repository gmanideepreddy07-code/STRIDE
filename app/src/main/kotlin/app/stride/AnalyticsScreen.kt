package app.stride

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.design.*
import app.stride.domain.Pillar
import java.util.Locale

private val dayNames = listOf("Wed", "Thu", "Fri", "Sat", "Sun", "Mon", "Tue")
private fun duration(minutes: Int) = "${minutes/60}h ${minutes%60}m"

@Composable fun AnalyticsScreen(initialPillar: Pillar = Pillar.Activity, days: List<app.stride.data.LocalDay> = app.stride.data.previewDays) {
    if(days.size!=7) { Text("Your demo history is loading."); return }
    val sampleSteps=days.map { it.steps };val sampleSleep=days.map { it.sleepMinutes }
    var pillar by rememberSaveable { mutableStateOf(initialPillar) }
    var day by rememberSaveable { mutableIntStateOf(6) }
    var details by rememberSaveable { mutableStateOf(false) }
    val reduced=LocalReducedMotion.current
    val dateScroll=rememberLazyListState(initialFirstVisibleItemIndex=day)
    val chipColors=FilterChipDefaults.filterChipColors(selectedContainerColor=MaterialTheme.colorScheme.primary.copy(alpha=.14f),selectedLabelColor=MaterialTheme.colorScheme.primary,labelColor=MaterialTheme.colorScheme.onSurfaceVariant)
    Text("YOUR PRIVATE PICTURE",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("Find your rhythm.",style=MaterialTheme.typography.headlineLarge)
    Text("A week in moments, not a score to chase.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Pillar.entries.forEach { item -> FilterChip(colors=chipColors,selected=pillar==item,onClick={pillar=item},label={Text(item.name)}) }
    }
    AnimatedContent(targetState=pillar,transitionSpec={ (fadeIn(tween(if(reduced) 0 else 240)) togetherWith fadeOut(tween(if(reduced) 0 else 120))).using(null) },label="wellness pillar") { current ->
        Column(verticalArrangement=Arrangement.spacedBy(20.dp)) {
            when(current) {
                Pillar.Activity -> ActivityPlot(day,sampleSteps)
                Pillar.Sleep -> SleepPlot(day,sampleSleep)
                Pillar.Recovery -> RecoveryUnavailable()
            }
        }
    }
    if(pillar!=Pillar.Recovery) {
        LazyRow(Modifier.fillMaxWidth(),state=dateScroll,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            items(dayNames.size) { i ->
                val name=dayNames[i]
                FilterChip(colors=chipColors,selected=day==i,onClick={day=i},label={Column(horizontalAlignment=Alignment.CenterHorizontally) { Text(name);Text("${i+2}",style=MaterialTheme.typography.labelSmall) }},modifier=Modifier.semantics { contentDescription="December ${i+2}, 2026. ${sampleSteps[i]} demo steps; ${duration(sampleSleep[i])} demo sleep." })
            }
        }
        Text("2–8 DEC 2026  ·  SYNTHETIC DEMO",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider()
    TextButton(onClick={details=!details},contentPadding=PaddingValues(0.dp),modifier=Modifier.heightIn(min=48.dp)) { Text(if(details) "Hide data notes  −" else "About these visuals  +") }
    AnimatedVisibility(visible=details,enter=fadeIn(tween(if(reduced) 0 else 180))+expandVertically(tween(if(reduced) 0 else 240)),exit=fadeOut(tween(if(reduced) 0 else 100))+shrinkVertically(tween(if(reduced) 0 else 180))) {
        Text("These are fictional samples, not imported Google Health records. Day buttons reveal exact values and work with screen readers. Charts do not award XP. Provider scores remain unavailable. Wearable estimates are not diagnoses.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable private fun ActivityPlot(day: Int,sampleSteps: List<Int>) {
    val accent=if(MaterialTheme.colorScheme.background==StrideTheme.Light.background) Color(0xFF426B13) else ActivityColor
    val reveal=revealProgress("activity")
    val track=MaterialTheme.colorScheme.onSurface.copy(alpha=.1f)
    val formatted=String.format(Locale.US,"%,d",sampleSteps[day])
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text("MOVEMENT / ${dayNames[day].uppercase()} ${day+2}",style=MaterialTheme.typography.labelSmall,color=accent)
        Row(verticalAlignment=Alignment.Bottom,horizontalArrangement=Arrangement.spacedBy(10.dp)) { Text(formatted,style=MaterialTheme.typography.displayLarge); Text("steps",modifier=Modifier.padding(bottom=8.dp),color=MaterialTheme.colorScheme.onSurfaceVariant) }
        Text("Your week, at your own pace.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Column(Modifier.height(200.dp),verticalArrangement=Arrangement.SpaceBetween) { listOf("10k","5k","0").forEach { Text(it,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant) } }
        Canvas(Modifier.weight(1f).height(200.dp).semantics { contentDescription="Steps over seven days, zero to 10000 scale. Selected ${dayNames[day]}: ${sampleSteps[day]} steps. Use day buttons for other values." }) {
            val pad=10.dp.toPx(); val width=size.width-2*pad; val height=size.height-2*pad
            val points=sampleSteps.mapIndexed { i,v -> Offset(pad+i*width/6,pad+height*(1-v/10000f)) }
            listOf(0f,.5f,1f).forEach { t -> drawLine(track,Offset(pad,pad+height*t),Offset(size.width-pad,pad+height*t),1.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(),5.dp.toPx()))) }
            val line=Path().apply { moveTo(points[0].x,points[0].y); points.zipWithNext().forEach { (a,b) -> val mid=(a.x+b.x)/2; cubicTo(mid,a.y,mid,b.y,b.x,b.y) } }
            val fill=Path().apply { addPath(line);lineTo(points.last().x,size.height-pad);lineTo(points.first().x,size.height-pad);close() }
            clipRect(right=size.width*reveal) {
                drawPath(fill,Brush.verticalGradient(listOf(accent.copy(alpha=.24f),accent.copy(alpha=0f))))
                drawPath(line,accent,style=Stroke(3.dp.toPx(),cap=StrokeCap.Round))
            }
            val selected=points[day]
            drawLine(accent.copy(alpha=.4f),Offset(selected.x,pad),Offset(selected.x,size.height-pad),1.dp.toPx())
            drawCircle(accent.copy(alpha=.13f),12.dp.toPx(),selected)
            drawCircle(accent,5.dp.toPx(),selected)
        }
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        MetricNote("7-DAY TOTAL",String.format(Locale.US,"%,d",sampleSteps.sum()))
        MetricNote("DAILY AVERAGE",String.format(Locale.US,"%,d",sampleSteps.sum()/sampleSteps.size))
    }
}
@Composable private fun SleepPlot(day: Int,sampleSleep: List<Int>) {
    val total=sampleSleep[day]
    val rem=total/4; val deep=total/5;val light=total-rem-deep
    val segments=listOf(45,rem,light,deep)
    val colors=listOf(Color(0xFFFFBD70),Color(0xFF75C9FF),Color(0xFFB9A0FF),Color(0xFF7562C9))
    val labels=listOf("Awake","REM","Light","Deep")
    val reveal=revealProgress("sleep-$day")
    val track=MaterialTheme.colorScheme.onSurface.copy(alpha=.08f)
    Text("SLEEP / ${dayNames[day].uppercase()} ${day+2}",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Box(Modifier.fillMaxWidth().height(248.dp),contentAlignment=Alignment.Center) {
        Canvas(Modifier.size(232.dp).semantics { contentDescription="Demo sleep stages: ${duration(total)} asleep. Awake 45 minutes, REM $rem minutes, light $light minutes, deep $deep minutes." }) {
            val inset=14.dp.toPx();val arcSize=Size(size.width-inset*2,size.height-inset*2)
            drawArc(track,-90f,360f,false,Offset(inset,inset),arcSize,style=Stroke(17.dp.toPx()))
            var start=-90f
            segments.forEachIndexed { i, minutes -> val sweep=minutes.toFloat()/segments.sum()*360
                drawArc(colors[i],start,(sweep-12).coerceAtLeast(0f)*reveal,false,Offset(inset,inset),arcSize,style=Stroke(17.dp.toPx(),cap=StrokeCap.Round));start+=sweep
            }
        }
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(duration(total),style=MaterialTheme.typography.headlineLarge)
            Text("TIME ASLEEP",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Demo session",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    // Labels and durations provide the same information without relying on color.
    segments.forEachIndexed { i,minutes ->
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(8.dp).background(colors[i],RoundedCornerShape(3.dp)))
            Text(labels[i],modifier=Modifier.weight(1f))
            Text(duration(minutes),style=MaterialTheme.typography.titleMedium)
        }
    }
    Text("Stage composition · illustrative, not a sleep score",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
}
@Composable private fun RecoveryUnavailable() {
    val accent=MaterialTheme.colorScheme.primary
    val reveal=revealProgress("recovery")
    Box(Modifier.fillMaxWidth().height(200.dp),contentAlignment=Alignment.Center) {
        Canvas(Modifier.size(180.dp)) {
            listOf(.46f,.32f,.18f).forEachIndexed { i,r -> drawCircle(accent.copy(alpha=(.22f-i*.05f)*reveal),size.minDimension*r,style=Stroke(1.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(),7.dp.toPx())))) }
            drawCircle(accent,4.dp.toPx())
        }
    }
    Text("Room to recharge.",style=MaterialTheme.typography.headlineLarge)
    Text("Your recovery picture will appear when an eligible device is connected. There is no score to chase.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    listOf("Readiness","HRV history","Resting heart rate").forEach { name ->
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(name);Text("Not connected",color=MaterialTheme.colorScheme.onSurfaceVariant) }
        HorizontalDivider()
    }
}
@Composable private fun MetricNote(label: String,value: String) {
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) { Text(label,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant);Text(value,style=MaterialTheme.typography.titleLarge) }
}
