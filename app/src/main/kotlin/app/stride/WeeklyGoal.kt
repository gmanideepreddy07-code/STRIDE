package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable internal fun WeeklyGoal(xp:PersonalXp,today:LocalDate,health:()->Unit={}) {
    val ctx=LocalContext.current
    val prefs=if(LocalInspectionMode.current) null else remember { ctx.getSharedPreferences("stride_week",0) }
    var goal by remember { mutableIntStateOf(prefs?.getInt("days",3)?.coerceIn(1,7) ?: 3) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var offset by rememberSaveable(today.toString()) { mutableIntStateOf(0) }
    val weeks=remember(xp,today) { WeeklyRhythm.history(xp.dates,today) }
    val week=weeks[offset]
    val fmt=DateTimeFormatter.ofPattern("d MMM")
    val c=MaterialTheme.colorScheme
    val series=app.stride.design.LocalStrideTheme.current.series
    val total=weeks.sumOf { it.days }
    val complete=week.days>=goal
    val left=goal-week.days
    Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp),color=c.surface,
        border=BorderStroke(1.dp,c.primary.copy(.18f))) {
        Column(Modifier.background(Brush.linearGradient(listOf(c.primary.copy(.085f),c.surface))).padding(18.dp),
            verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(if(offset==0) "Your week" else if(offset==1) "Last week" else "$offset weeks ago",
                    Modifier.weight(1f).semantics { heading() },style=MaterialTheme.typography.titleLarge)
                TextButton(onClick={editing=!editing}) { Text(if(editing) "Done" else "Set goal") }
            }
            if(editing) {
                Text("How many days a week would you like to save? Steps or sleep count once per day. No penalties or bonus XP.")
                FlowRow(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    for(day in 1..7) FilterChip(selected=day==goal,onClick={
                        goal=day
                        prefs?.edit()?.putInt("days",day)?.apply()
                        offset=0
                    },label={Text("$day")},modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).semantics { contentDescription=if(day==1) "1 day per week" else "$day days per week" })
                }
                Text("Your target repeats each Monday. Past weeks use your current target.",style=MaterialTheme.typography.bodySmall)
            }
            Text(week.monday.format(fmt)+" – "+week.monday.plusDays(6).format(fmt),color=c.onSurfaceVariant,style=MaterialTheme.typography.labelLarge)
            Text("${week.days} of $goal "+if(goal==1) "day" else "days",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold,
                modifier=Modifier.semantics { liveRegion=LiveRegionMode.Polite })
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                for(i in 0L..6L) {
                    val date=week.monday.plusDays(i)
                    val saved=date in week.logged
                    Box(Modifier.weight(1f).heightIn(min=40.dp).background(if(saved) series[0] else c.onSurface.copy(.08f),RoundedCornerShape(12.dp))
                        .border(2.dp,if(date==today) series[0] else androidx.compose.ui.graphics.Color.Transparent,RoundedCornerShape(12.dp))
                        .clearAndSetSemantics { contentDescription=date.format(DateTimeFormatter.ofPattern("EEEE"))+(if(date==today) ", today" else "")+if(saved) ", saved" else ", not saved" },
                        contentAlignment=Alignment.Center) {
                        Text(date.format(DateTimeFormatter.ofPattern("EEEEE")),style=MaterialTheme.typography.labelLarge,color=if(saved) c.onPrimary else c.onSurface)
                    }
                }
            }
            Text(when {
                week.days==0 && offset!=0 -> "No saved dates for this week"
                complete -> "Goal reached · ${week.points} XP saved"
                offset!=0 -> "${week.points} XP saved"
                today in week.logged -> "Today is saved · $left more "+(if(left==1) "day" else "days")+" to go"
                else -> "Import steps or sleep in Health, then save XP to count today."
            },style=MaterialTheme.typography.bodyMedium)
            if(offset==0 && today !in week.logged) FilledTonalButton(onClick=health,modifier=Modifier.heightIn(min=48.dp)) { Text("Import") }
            Fold("Six weeks · $total saved days","six weeks") {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                weeks.indices.reversed().forEach { i ->
                    val w=weeks[i]
                    Column(Modifier.weight(1f).heightIn(min=100.dp).background(if(i==offset) c.primary.copy(.12f) else androidx.compose.ui.graphics.Color.Transparent,RoundedCornerShape(12.dp))
                        .clickable(onClickLabel="View week"){offset=i}.semantics(mergeDescendants=true) {
                            selected=i==offset
                            contentDescription="Week of ${w.monday.format(fmt)}, ${w.days} saved days"
                        }.padding(4.dp),verticalArrangement=Arrangement.spacedBy(4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                        for(day in 6 downTo 0) {
                            val date=w.monday.plusDays(day.toLong())
                            val fill=when {
                                date in w.logged -> if(w.days>=goal) series[2] else series[0]
                                date>today -> c.onSurface.copy(.025f)
                                else -> c.onSurface.copy(.11f)
                            }
                            Box(Modifier.fillMaxWidth().height(7.dp).background(fill,CircleShape))
                        }
                        Text(if(w.days>0) w.days.toString() else "–",style=MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Text("Oldest to newest · Tap a week for its recap",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
        }
    }
}
