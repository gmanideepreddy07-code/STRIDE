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

@Composable fun HealthHistoryContent(history: HealthHistory,source:String="Health Connect") {
    Text("PRIVATE HISTORY",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("${history.days.first().date} – ${history.days.last().date}",style=MaterialTheme.typography.titleLarge)
    Text("Imported ${history.readAt.atZone(history.zone).format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm"))} · $source · ${history.zone.id}",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    HealthMetric.entries.filter { it in history.allowed }.forEach { metric ->
        val code=if(metric==HealthMetric.Steps) "steps" else "sleep"
        DailyChart(code,metric.title,history.days.sortedBy { it.date }.map { it.date to it.values[metric] },history.readAt.atZone(history.zone).toLocalDate())
        val (recent,prior)=history.completedWeeks(metric)
        val avg=recent.average
        val earlier=prior.average
        if(avg!=null && earlier!=null) {
            Text("Last 7 complete days · "+valueLabel(metric,avg.roundToLong())+" average (${recent.count}/7)"+ "\nPrevious 7 · "+valueLabel(metric,earlier.roundToLong())+" average (${prior.count}/7)",
                style=MaterialTheme.typography.bodyMedium)
        }
    }
    Fold("Daily details") {
    history.allowed.forEach { metric -> Text(metric.title+" · Total "+valueLabel(metric,history.total(metric))) }
    Text("Missing records are not counted as zero. Sleep is the duration reported by $source, not a sleep score. Opening a saved snapshot does not issue new XP.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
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
