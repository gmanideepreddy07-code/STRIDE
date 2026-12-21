package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong
import kotlinx.coroutines.launch

@Composable internal fun HealthHome(code:String,pick:(String)->Unit,compare:()->Unit,data:()->Unit) {
    val glance=healthGlance()
    val more=allStats
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) { lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { loadStats(ctx) } }
    if(more.isNotEmpty()) SecureScreen()
    HealthHomeContent(glance.history,glance.state,code,pick,compare,more,GoogleHealth.failed,top={ GoogleHealthCard(always=false) },data=data)
}

@Composable internal fun HealthHomeContent(history:HealthHistory?,state:Glance,code:String,pick:(String)->Unit,compare:()->Unit,more:Map<String,Map<LocalDate,Long>> = emptyMap(),failed:Set<String> = emptySet(),top:@Composable ()->Unit={},data:()->Unit) {
    val c=MaterialTheme.colorScheme
    Text("Health",style=matrixHeading(MaterialTheme.typography.displaySmall),modifier=Modifier.semantics { heading() })
    top()
    val extra=more[code]
    if(history==null && extra==null) {
        if(state==Glance.Loading) { LinearProgressIndicator(Modifier.fillMaxWidth());Text("Reading your records…") }
        else {
            Text(if(state==Glance.Failed) "Your health data couldn’t be read. Check your connections." else "See your sleep and steps day by day, next to what’s usual for you. Without Google Health, STRIDE reads them from Health Connect. They stay on this phone.")
            Button(onClick=data,modifier=Modifier.fillMaxWidth()) { Text(if(state==Glance.Failed) "Check connections" else "Use Health Connect") }
        }
    } else {
        var span by rememberSaveable { mutableIntStateOf(30) }
        val today=history?.today ?: LocalDate.now()
        val choices=listOf("sleep" to HealthMetric.SleepMinutes,"steps" to HealthMetric.Steps).filter { history!=null && it.second in history.allowed }
        val key=if(extra!=null) code else (choices.firstOrNull { it.first==code } ?: choices.first()).first
        if(choices.size>1) SectionPicker(listOf("Sleep","Steps"),choices.indexOfFirst { it.first==key }) { pick(choices[it].first) }
        val all=if(extra!=null) List(30) { today.minusDays(29L-it).let { day -> day to extra[day] } } else requireNotNull(history).points(choices.first { it.first==key }.second)
        val points=all.takeLast(span)
        SectionPicker(listOf("7 days","30 days"),if(span==7) 0 else 1) { span=if(it==0) 7 else 30 }
        DailyChart(key,if(extra!=null) statName(key) else "",points,today,DailyBrief.usual(all,today),"Today")
        val full=points.filter { it.first<today }.mapNotNull { it.second }
        @Composable fun Figure(name:String,value:String) {
            Column(Modifier.semantics(mergeDescendants=true) {}) {
                Text(name,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
                Text(value,style=MaterialTheme.typography.headlineSmall)
            }
        }
        FlowRow(Modifier.fillMaxWidth().innerGlass(22).padding(16.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Figure("Average",if(full.isEmpty()) "–" else chartValue(key,full.average().roundToLong()))
            Figure("Highest",full.maxOrNull()?.let { chartValue(key,it) } ?: "–")
            Figure("Recorded","${full.size} of ${points.size-1}")
        }
        Text("Summary excludes today’s partial readings.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        Fold("Every day as a list","health list") {
            points.asReversed().forEach { (date,value) ->
                Row(Modifier.fillMaxWidth().heightIn(min=32.dp).semantics(mergeDescendants=true) {},horizontalArrangement=Arrangement.SpaceBetween) {
                    Text(date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))+if(date==today) ", so far" else "")
                    Text(if(value==null) "No record" else chartValue(key,value),style=MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if(more.isNotEmpty() || failed.isNotEmpty()) MoreStats(more,failed,code,pick)
    SurfaceLabel("Connections")
    Column {
        ActionTile(2,"Compare with friends","Cardio load, sleep, steps and more",compare)
        ActionTile(5,"Data and permissions","Import, saved copy, access and deletion",data)
    }
}

/** Latest value of every other stat. Tapping one opens it in the chart above. */
@Composable private fun MoreStats(more:Map<String,Map<LocalDate,Long>>,failed:Set<String>,code:String,pick:(String)->Unit) {
    val c=MaterialTheme.colorScheme
    val scroll=LocalPageScroll.current
    val scope=rememberCoroutineScope()
    HorizontalDivider()
    Text("More stats",style=MaterialTheme.typography.titleLarge,modifier=Modifier.semantics { heading() })
    cloudSections.forEach { (title,codes) ->
        val rows=codes.mapNotNull { key -> more[key]?.maxByOrNull { it.key }?.let { key to it } }
        if(rows.isNotEmpty()) Column {
            Text(title,Modifier.semantics { heading() },style=MaterialTheme.typography.labelLarge,color=c.onSurfaceVariant)
            rows.forEach { (key,latest) ->
                Row(Modifier.fillMaxWidth().selectable(key==code,role=Role.Button) { pick(key);scope.launch { scroll?.scrollTo(0) } }.heightIn(min=56.dp).padding(vertical=8.dp),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(statName(key),style=MaterialTheme.typography.titleMedium)
                        Text(latest.key.format(DateTimeFormatter.ofPattern("EEE, d MMM")),style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
                    }
                    Text(chartValue(key,latest.value),style=MaterialTheme.typography.titleMedium)
                    Chevron()
                }
            }
        }
    }
    val order=cloudSections.flatMap { it.second }
    val empty=order.filter { more[it]?.isEmpty()==true }
    if(empty.isNotEmpty()) Text("No records in the last 31 days: "+empty.joinToString { statName(it) }+".",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
    val broken=order.filter { it in failed }
    if(broken.isNotEmpty()) Text("Google couldn’t return these just now: "+broken.joinToString { statName(it) }+".",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}
