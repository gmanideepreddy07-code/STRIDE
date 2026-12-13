package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable fun PersonalJourney(progress:PersonalXp, month:YearMonth, saved:Boolean) {
    val level=progress.level
    val start=Progression.threshold(level)
    val next=Progression.threshold(level+1)
    val animation=revealProgress(progress.total)
    var expanded by remember(progress) { mutableStateOf(false) }
    var limit by remember(progress) { mutableIntStateOf(10) }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(if(saved) "PRIVATE XP · ON THIS PHONE" else "PRIVATE XP · THIS IMPORT",
                style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary)
            Text(progress.total.toString()+" XP",style=MaterialTheme.typography.displaySmall)
            Text("Level $level · "+Progression.rank(level),style=MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(progress={animation*(progress.total-start)/(next-start)},modifier=Modifier.fillMaxWidth().height(10.dp))
            Text((next-progress.total).toString()+" XP to level "+(level+1))
            HorizontalDivider()
            Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))+" · "+progress.month(month)+" XP")
            Text("One award per date with imported steps or sleep. Rest days never cost XP. Private XP stays off the online leaderboard.",style=MaterialTheme.typography.bodySmall)
            if(progress.dates.isEmpty()) Text("No qualifying dates in this import.")
            else {
                TextButton(onClick={expanded=!expanded}) { Text(if(expanded) "Hide XP history" else "View XP history · "+progress.dates.size+" days") }
                if(expanded) {
                    remember(progress) { progress.dates.sortedDescending() }.take(limit).forEach { date ->
                        Row(Modifier.fillMaxWidth()) {
                            Text(date.format(DateTimeFormatter.ofPattern("d MMM yyyy")),Modifier.weight(1f))
                            Text("+"+PersonalXp.DAILY+" XP",color=MaterialTheme.colorScheme.primary)
                        }
                    }
                    if(limit<progress.dates.size) TextButton(onClick={limit+=10}) { Text("Earlier awards") }
                }
            }
        }
    }
}
