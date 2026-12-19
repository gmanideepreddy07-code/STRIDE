package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import app.stride.domain.SharedAverage
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

/** [ok] is null when nothing is broken but something is missing or still loading. */
internal data class SharingStep(val title:String,val detail:String,val ok:Boolean?,val idle:String="Waiting",val review:(()->Unit)?=null)

private val shortDay=DateTimeFormatter.ofPattern("d MMM")

/** Counts and dates only, never a health value, so a screenshot is safe to send. Null [rows] means the friend's results couldn't be checked. */
internal fun friendStep(name:String,rows:List<SharedAverage>?,loading:Boolean,end:LocalDate):SharingStep {
    if(rows==null) return SharingStep(name,if(loading) "Checking…" else "Couldn’t check. Try again.",if(loading) null else false)
    val (sent,received)=rows.partition { it.self }
    fun last(list:List<SharedAverage>)=list.maxOf { LocalDate.parse(it.date) }
    fun results(n:Int)=if(n==1) "1 result" else "$n results"
    return SharingStep(name,
        (if(sent.isEmpty()) "Has nothing from you." else "Has ${results(sent.size)} from you, up to ${last(sent).format(shortDay)}.")+"\n"+
        (if(received.isEmpty()) "No results from them yet. They can share from Compare or turn on automatic sharing." else "You have ${results(received.size)} from them, up to ${last(received).format(shortDay)}."+
            if(last(received)<end) " Waiting for newer results from them." else ""),
        if(sent.isNotEmpty() && received.isNotEmpty() && last(sent)>=end && last(received)>=end) true else null)
}

/** Shows which part of sharing works. Sends nothing itself; automatic sharing, when on, also runs on a new check. */
@Composable internal fun SharingCheck(model:OnlineAccount?,close:()->Unit) {
    val ctx=LocalContext.current.applicationContext
    val scope=rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    val account=model?.session?.userId
    suspend fun check() {
        checking=true
        try { coroutineScope { launch { model?.pull()?.join() };HealthGlance.pull(ctx) } } finally { checking=false }
    }
    LaunchedEffect(account) { check() }
    val busy=checking || model?.busy==true
    val glance=HealthGlance.state
    val missing=GoogleHealth.failed
    val choice=account?.let { StatSharing.choice(ctx,it) }
    val review:(()->Unit)?=if(account!=null && model.friends.isNotEmpty() && choice!=true) {
        { StatSharing.requestedFor=account }
    } else null
    val steps=buildList {
        add(SharingStep("Account",if(account!=null) "Signed in." else "Not signed in. Sign in under You, Account.",account!=null))
        add(when(glance) {
            Glance.Ready -> SharingStep("Steps and sleep","STRIDE can read them.",true)
            Glance.Loading -> SharingStep("Steps and sleep","Reading…",null)
            Glance.NoAccess -> SharingStep("Steps and sleep","Not allowed. Open Data and permissions.",false)
            Glance.Failed -> SharingStep("Steps and sleep","Couldn’t be read. Try again.",false)
        })
        add(when {
            !GoogleHealth.connected(ctx) -> SharingStep("Google Health","Not connected. STRIDE uses what you allow in Health Connect.",null,"Optional")
            GoogleHealth.problem.isNotEmpty() -> SharingStep("Google Health",GoogleHealth.problem,false)
            missing.isNotEmpty() -> SharingStep("Google Health","Connected, but couldn’t read: "+missing.joinToString { statName(it) }+".",false)
            else -> SharingStep("Google Health","Connected.",true)
        })
        val ready=allStats.filter { it.key in shareable && it.value.isNotEmpty() }.keys
        add(if(ready.isEmpty()) SharingStep("Other stats","None found. Connect Google Health, or allow more in Data and permissions.",null,"Optional")
            else SharingStep("Other stats",ready.joinToString { statName(it) }+".",true))
        if(account!=null) {
            val last=StatSharing.last(ctx,account)?.atZone(ZoneId.systemDefault())?.format(DateTimeFormatter.ofPattern("d MMM, HH:mm"))
            add(when {
                choice==null -> SharingStep("Automatic sharing","Choose whether to share all stats. Your existing Compare settings still apply.",null,"Optional",review)
                !choice -> SharingStep("Automatic sharing","Individual sharing settings in Compare still apply.",null,"Off",review)
                StatSharing.failedFor==account -> SharingStep("Automatic sharing","Couldn’t confirm all results. "+model.shareIssue.ifEmpty { "Your health data couldn’t be read." }+(last?.let { " Last successful check: $it." } ?: ""),false)
                last==null -> SharingStep("Automatic sharing","On. Nothing sent yet.",null)
                else -> SharingStep("Automatic sharing","On. Last checked $last.",true)
            })
            val names=app.stride.domain.FriendBoard.displayNames(model.friends.map { model.memberLabels[it] ?: "Friend "+it.take(6) })
            if(model.friends.isEmpty()) add(SharingStep("Friends",if(busy) "Checking…" else "No friends yet. Add one in Friends.",null))
            model.friends.forEachIndexed { i,id -> add(friendStep(names[i],model.summaries[id],busy,LocalDate.now().minusDays(1))) }
        }
    }
    SharingCheckContent(steps,busy,{ scope.launch { check() } },close)
}

@Composable internal fun SharingCheckContent(steps:List<SharingStep>,busy:Boolean,again:()->Unit,close:()->Unit) {
    val c=MaterialTheme.colorScheme
    TextButton(onClick=close) { Text("Back to profile") }
    Text("Sharing check",Modifier.semantics { heading() },style=MaterialTheme.typography.displaySmall)
    Text("See who has recent results. Waiting means one side has no recent data. Friend names, dates and counts appear here.")
    Column {
        steps.forEach { step ->
            Row(Modifier.fillMaxWidth().padding(vertical=14.dp).semantics(mergeDescendants=true) {},horizontalArrangement=Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    Text(step.title,style=MaterialTheme.typography.titleMedium)
                    Text(step.detail,style=MaterialTheme.typography.bodyMedium,color=c.onSurfaceVariant)
                }
                Text(when(step.ok) { true -> "Working";false -> "Fix this";null -> step.idle },style=MaterialTheme.typography.labelLarge,
                    color=if(step.ok==false) c.error else c.onSurfaceVariant)
            }
            if(step.review!=null) {
                OutlinedButton(onClick=step.review,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) { Text("Review sharing") }
            }
            HorizontalDivider()
        }
    }
    Button(onClick=again,enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=54.dp)) { Text(if(busy) "Checking…" else "Check again") }
    Text("Checking again also sends your new results if automatic sharing is on. STRIDE ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}).",style=MaterialTheme.typography.bodySmall,color=c.onSurfaceVariant)
}
