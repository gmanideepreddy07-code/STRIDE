package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.*
import kotlin.math.roundToLong
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import java.time.format.DateTimeFormatter

private fun valueLabel(metric: HealthMetric,value: Long?): String = when {
    value==null -> "No records"
    metric==HealthMetric.SleepMinutes -> "${value/60}h ${value%60}m"
    else -> "%,d".format(value)
}

@Composable fun HealthHistoryContent(history: HealthHistory) {
    Text("PRIVATE HISTORY",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("${history.days.first().date} – ${history.days.last().date}",style=MaterialTheme.typography.titleLarge)
    Text("Imported ${history.readAt.atZone(history.zone).format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm"))} · Health Connect · ${history.zone.id}",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    HealthMetric.entries.forEach { metric ->
        Surface(color=MaterialTheme.colorScheme.surface,shape=MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(metric.title,style=MaterialTheme.typography.titleMedium)
                Text(if(metric in history.allowed) valueLabel(metric,history.total(metric)) else "Access not allowed",style=MaterialTheme.typography.headlineLarge)
                if(metric in history.allowed) PrivateTrend(history,metric)
                if(metric in history.allowed) Text("${history.daysWithRecords(metric)} of ${history.days.size} days have records. Today may be incomplete.",style=MaterialTheme.typography.bodySmall)
            }
        }
    }
    Fold("Daily details") {
    Text("Missing records are not counted as zero. Sleep is the duration reported by Health Connect, not a sleep score. Opening a saved snapshot does not issue new XP.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    history.days.asReversed().forEach { day ->
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(day.date.format(DateTimeFormatter.ofPattern("EEE, d MMM")),style=MaterialTheme.typography.titleMedium)
            history.allowed.forEach { metric ->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                    Text(metric.title,modifier=Modifier.weight(1f))
                    Text(valueLabel(metric,day.values[metric]))
                }
            }
            HorizontalDivider()
        }
    }
    }
}

@Composable private fun PrivateTrend(history:HealthHistory,metric:HealthMetric) {
    val colors=MaterialTheme.colorScheme
    var selection by remember(history,metric) { mutableStateOf(history.days.last()) }
    val peak=remember(history,metric) { history.days.maxOf { it.values[metric] ?: 0L }.coerceAtLeast(1) }
    val progress=revealProgress(history.readAt)
    Text(selection.date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))+" · "+valueLabel(metric,selection.values[metric]),
        style=MaterialTheme.typography.titleMedium,color=colors.primary)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        history.days.asReversed().forEach { day ->
            val amount=day.values[metric]
            val active=day==selection
            val tint=if(active) colors.primary else colors.tertiary
            Column(Modifier.width(48.dp).semantics(mergeDescendants=true) {
                selected=active
                contentDescription=day.date.toString()+", "+metric.title+", "+valueLabel(metric,amount)
            }.clickable { selection=day }.padding(vertical=6.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.height(88.dp).width(22.dp).background(colors.surfaceVariant,MaterialTheme.shapes.small),
                    contentAlignment=Alignment.BottomCenter) {
                    if(amount==null) Text("–") else if(amount==0L) Text("0") else
                        Box(Modifier.fillMaxWidth().height((4f+84f*progress*(amount.toFloat()/peak)).dp)
                            .background(tint,MaterialTheme.shapes.small))
                }
                Text(day.date.dayOfMonth.toString(),color=if(active) colors.primary else colors.onSurfaceVariant)
                if(active) HorizontalDivider(Modifier.width(18.dp),thickness=3.dp,color=tint)
            }
        }
    }
    Text("Tap a day · Swipe for earlier dates · – means missing",style=MaterialTheme.typography.bodySmall)
    val (recent,prior)=remember(history,metric) { history.completedWeeks(metric) }
    val current=recent.average
    val previous=prior.average
    if(current!=null && previous!=null) {
        Text("Daily average over the last 7 full days",style=MaterialTheme.typography.labelMedium)
        Text(valueLabel(metric,current.roundToLong())+" · "+recent.count+"/7 recorded")
        Text("Previous week · "+valueLabel(metric,previous.roundToLong())+" · "+prior.count+"/7 recorded")
    } else Text("Compare weeks with a 30-day import and at least four recorded days in each of the last two weeks, excluding today.",style=MaterialTheme.typography.bodySmall)
}
