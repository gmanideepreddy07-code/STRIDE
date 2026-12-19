package app.stride

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.SharedAverage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

internal val loadIndex get()=metrics.indexOfFirst { it.first=="load" }.also { require(it>=0) }
internal fun loadWeek(today:LocalDate)= (7L downTo 1L).map { today.minusDays(it) }

@Composable internal fun LoadWeek(date:LocalDate,compare:()->Unit,data:()->Unit) {
    val ctx=LocalContext.current.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val days=remember(date) { loadWeek(date) }
    val preview=LocalInspectionMode.current
    var result by remember(date) { mutableStateOf<SharedAverage?>(null) }
    var series by remember(date) { mutableStateOf<Map<LocalDate,Long?>>(emptyMap()) }
    var message by remember(date) { mutableStateOf(if(preview) "Connect heart rate to see your estimate" else "Reading heart rate…") }
    var loading by remember(date) { mutableStateOf(!preview) }
    if(!preview) {
        SecureScreen()
        LaunchedEffect(lifecycle,date,HealthGlance.pulls) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    loading=true
                    message="Reading heart rate…"
                    result=snapshot(ctx,"load",7,days.last()) { series=it.toMap() }
                    message="No usable heart-rate samples this week"
                    loading=false
                    awaitCancellation()
                } catch(e:CancellationException) { throw e }
                catch(e:SecurityException) { message="Allow heart rate in Health Connect";loading=false }
                catch(e:Exception) { message="Couldn’t read heart rate";loading=false }
                finally { result=null;series=emptyMap() }
            }
        }
    }
    val accent=Color(0xFFACF8DF)
    val sample=result
    val stamp=DateTimeFormatter.ofPattern("d MMM")
    Column(Modifier.fillMaxWidth().pane().clickable(role=Role.Button,onClickLabel="Compare cardio load with everyone",onClick=compare)
        .padding(horizontal=16.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        FlowRow(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,itemVerticalAlignment=Alignment.CenterVertically) {
            Text("Cardio load",color=Color.White,style=MaterialTheme.typography.titleLarge,modifier=Modifier.semantics { heading() })
            Text("Compare  ↗",color=accent,style=MaterialTheme.typography.labelLarge)
        }
        Text("Daily estimate · "+days.first().format(stamp)+" – "+days.last().format(stamp),color=Color.White.copy(.86f),style=MaterialTheme.typography.bodySmall)
        if(sample==null) {
            Text(message,color=Color.White,style=MaterialTheme.typography.titleSmall)
            if(!loading) TextButton(onClick=data) { Text("Check Health access",color=accent) }
        } else {
            Text("${sample.value} pts / day",color=Color.White,style=MaterialTheme.typography.headlineMedium)
            val peak=(series.values.filterNotNull().maxOrNull() ?: 0L).coerceAtLeast(1L)
            val progress=revealProgress(series)
            Row(Modifier.fillMaxWidth()) {
                days.forEach { day ->
                    val amount=series[day]
                    Column(Modifier.weight(1f).clearAndSetSemantics {
                        contentDescription=day.format(stamp)+", "+(amount?.let { "$it points" } ?: "no reading")
                    },horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.height(38.dp),contentAlignment=Alignment.BottomCenter) {
                            if(amount==null) Text("–",color=Color.White.copy(.75f))
                            else Box(Modifier.width(16.dp).height((amount.toFloat()/peak*38f*progress).coerceAtLeast(2f).dp).background(lime,CircleShape))
                        }
                        Text(day.format(DateTimeFormatter.ofPattern(if(LargeText()) "EEEEE" else "EEE")),color=Color.White,style=MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Text("${sample.samples} of 7 days recorded · From heart rate",color=accent,style=MaterialTheme.typography.bodySmall)
        }
    }
}
