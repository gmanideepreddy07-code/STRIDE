package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.design.LocalStrideColors
import app.stride.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable internal fun WeeklyGoal(xp:PersonalXp,today:LocalDate,saving:Boolean=false,note:String="",save:()->Unit={}) {
    val ctx=LocalContext.current
    val prefs=if(LocalInspectionMode.current) null else remember { ctx.getSharedPreferences("stride_week",0) }
    var goal by remember { mutableIntStateOf(prefs?.getInt("days",3)?.coerceIn(1,7) ?: 3) }
    val weeks=remember(xp,today) { WeeklyRhythm.history(xp.dates,today) }
    val days=weeks[0].days
    val done=today in weeks[0].logged
    val (run,best)=remember(xp,today,goal) { WeeklyRhythm.runs(xp.dates,goal,today) }
    val saved=xp.dates.size
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalArrangement=Arrangement.spacedBy(10.dp),itemVerticalAlignment=Alignment.CenterVertically) {
            Column {
                Text((if(days>goal) "$days days" else "$days of $goal "+(if(goal==1) "day" else "days"))+" this week",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
                Text(if(days>=goal) "Goal of $goal reached" else if(done) "Today is saved" else "Steps or sleep count today",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
            }
            if(!done) Button(onClick=save,enabled=!saving) { Text(if(saving) "Saving…" else "Save today") }
        }
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {},horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            repeat(maxOf(goal,days)) { i ->
                Box(Modifier.weight(1f).height(10.dp).background(if(i<days) s.you else s.fill,RoundedCornerShape(2.dp)).border(1.dp,if(i<days) Color.Transparent else s.mute,RoundedCornerShape(2.dp)))
            }
        }
        val badge=saved.takeIf { done && it in Milestones.days }
        if(badge!=null) Text("New badge: "+(if(badge==1) "first saved day" else "$badge saved days"),style=MaterialTheme.typography.titleMedium)
        if(best>1) Text((if(run>1) "$run weeks in a row at your goal" else "Best run: $best weeks at your goal")+(if(run>1 && best>run) ". Best run: $best." else "."),
            style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        if(note.isNotEmpty()) Text(note,Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        Fold("Goal, badges and level","weekly goal") {
            Text("Days to save each week",style=MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                for(day in 1..7) FilterChip(colors=chipColors(),selected=day==goal,onClick={ goal=day;prefs?.edit()?.putInt("days",day)?.apply() },
                    label={Text("$day")},modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).semantics { contentDescription=if(day==1) "1 day per week" else "$day days per week" })
            }
            PastWeeks(weeks,goal,today)
            Text("Badges",style=MaterialTheme.typography.titleMedium)
            Text((if(saved==0) "None yet" else Milestones.earned(saved).joinToString { if(it==1) "First day" else "$it days" })+(Milestones.next(saved)?.let { ". ${it-saved} more saved "+(if(it-saved==1) "day" else "days")+" to "+(if(it==1) "your first" else "$it")+"." } ?: "."),style=MaterialTheme.typography.bodySmall)
            val next=Progression.threshold(xp.level+1)
            Text("Level ${xp.level} · ${Progression.rank(xp.level)}",style=MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress={(xp.total-Progression.threshold(xp.level)).toFloat()/(next-Progression.threshold(xp.level))},modifier=Modifier.fillMaxWidth().height(8.dp),color=s.you,trackColor=s.fill,drawStopIndicator={})
            Text("%,d XP saved, %,d to level ${xp.level+1}. Each day counts once and rest days cost nothing.".format(xp.total,next-xp.total),style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
        }
    }
}

@Composable private fun PastWeeks(weeks:List<WeekLog>,goal:Int,today:LocalDate) {
    val c=MaterialTheme.colorScheme
    val s=LocalStrideColors.current
    val fmt=DateTimeFormatter.ofPattern("d MMM")
    var offset by rememberSaveable(today.toString()) { mutableIntStateOf(0) }
    Text("Last six weeks",style=MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
        weeks.indices.reversed().forEach { i ->
            val week=weeks[i]
            Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if(i==offset) s.fill else Color.Transparent)
                .clickable(onClickLabel="View week") { offset=i }.semantics(mergeDescendants=true) {
                    selected=i==offset
                    contentDescription="Week of ${week.monday.format(fmt)}, ${week.days} saved days"
                }.padding(6.dp),verticalArrangement=Arrangement.spacedBy(4.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                for(day in 6 downTo 0) {
                    val date=week.monday.plusDays(day.toLong())
                    Box(Modifier.fillMaxWidth().height(8.dp).background(when { date in week.logged -> s.you;date>today -> Color.Transparent;else -> s.band },RoundedCornerShape(2.dp)))
                }
                Text("${week.days}",style=MaterialTheme.typography.labelMedium)
            }
        }
    }
    val week=weeks[offset]
    Text(week.monday.format(fmt)+" to "+week.monday.plusDays(6).format(fmt)+": ${week.days} saved, ${week.points} XP"+if(week.days>=goal) ". Goal reached." else ".",
        Modifier.semantics { liveRegion=LiveRegionMode.Polite },style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}
