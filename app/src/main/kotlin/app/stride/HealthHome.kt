package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

@Composable internal fun HealthHome(code:String,pick:(String)->Unit,compare:()->Unit,data:()->Unit) {
    val glance=healthGlance()
    HealthHomeContent(glance.history,glance.state,code,pick,compare,data)
}

@Composable internal fun HealthHomeContent(history:HealthHistory?,state:Glance,code:String,pick:(String)->Unit,compare:()->Unit,data:()->Unit) {
    val c=MaterialTheme.colorScheme
    Text("Health",style=MaterialTheme.typography.displaySmall,modifier=Modifier.semantics { heading() })
    if(history==null) {
        if(state==Glance.Loading) { LinearProgressIndicator(Modifier.fillMaxWidth());Text("Reading this phone’s records…") }
        else {
            Text(if(state==Glance.Failed) "Health Connect couldn’t be read. Check that it’s installed and up to date." else "See your sleep and steps day by day, next to what’s usual for you. STRIDE reads them from Health Connect and they stay on this phone.")
            Button(onClick=data,modifier=Modifier.fillMaxWidth()) { Text(if(state==Glance.Failed) "Check Health Connect" else "Connect steps and sleep") }
        }
    } else {
        var span by rememberSaveable { mutableIntStateOf(30) }
        val choices=listOf("sleep" to HealthMetric.SleepMinutes,"steps" to HealthMetric.Steps).filter { it.second in history.allowed }
        val (key,metric)=choices.firstOrNull { it.first==code } ?: choices.first()
        if(choices.size>1) SectionPicker(listOf("Sleep","Steps"),choices.indexOfFirst { it.first==key }) { pick(choices[it].first) }
        val all=history.points(metric)
        val points=all.takeLast(span)
        DailyChart(key,"",points,history.today,DailyBrief.usual(all,history.today),"Today")
        SectionPicker(listOf("7 days","30 days"),if(span==7) 0 else 1) { span=if(it==0) 7 else 30 }
        HorizontalDivider()
        val full=points.filter { it.first<history.today }.mapNotNull { it.second }
        @Composable fun Figure(name:String,value:String) {
            Column(Modifier.semantics(mergeDescendants=true) {}) {
                Text(name,style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
                Text(value,style=MaterialTheme.typography.headlineSmall)
            }
        }
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Figure("Average",if(full.isEmpty()) "–" else chartValue(key,full.average().roundToLong()))
            Figure("Highest",full.maxOrNull()?.let { chartValue(key,it) } ?: "–")
            Figure("Recorded","${full.size} of ${points.size-1}")
        }
        Text("Full days only, so today isn’t counted.",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        Fold("Every day as a list","health list") {
            points.asReversed().forEach { (date,value) ->
                Row(Modifier.fillMaxWidth().heightIn(min=32.dp).semantics(mergeDescendants=true) {},horizontalArrangement=Arrangement.SpaceBetween) {
                    Text(date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))+if(date==history.today) ", so far" else "")
                    Text(if(value==null) "No record" else chartValue(key,value),style=MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    HorizontalDivider()
    Column {
        ActionTile(2,"Compare with friends","Sleep, steps and more",compare)
        ActionTile(5,"Data and permissions","Import, saved copy, access and deletion",data)
    }
}
