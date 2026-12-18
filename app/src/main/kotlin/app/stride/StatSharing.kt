package app.stride

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.*
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

/** Codes the server accepts. The others never leave the phone. */
internal val shareable=metrics.map { it.first }.toSet()-"xp"

/** Everything sent to friends: each shareable stat and saved days, for yesterday, 7 and 30 full days. */
internal fun shareValues(days:Map<String,Map<LocalDate,Long>>,xp:PersonalXp?,end:LocalDate):List<SharedAverage> = listOf(7,1,30).flatMap { span ->
    listOfNotNull(xp?.let { FriendBoard.xpSummary(it,span,end) })+days.filterKeys { it in shareable }.mapNotNull { (code,values) -> CompareStats.period(code,values,span,end) }
}

/** One answer per account. Null until the person has been asked, and nothing is sent before a yes. */
internal object StatSharing {
    private var revision by mutableIntStateOf(0)
    var failedFor by mutableStateOf<String?>(null)
    // Explicit requests re-open a dismissed dialog without changing stored consent.
    var requestedFor by mutableStateOf<String?>(null)
    private fun prefs(ctx:Context,account:String)=ctx.getSharedPreferences("comparison_$account",Context.MODE_PRIVATE)
    fun choice(ctx:Context,account:String):Boolean? { revision;return prefs(ctx,account).let { if("shareAll" in it) it.getBoolean("shareAll",false) else null } }
    fun choose(ctx:Context,account:String,value:Boolean) {
        prefs(ctx,account).edit().putBoolean("shareAll",value).apply()
        requestedFor=null
        failedFor=null;revision++
    }
    /** Off means off: the older per-stat and pinned sharing in Compare stop too. */
    fun stop(ctx:Context,account:String) {
        prefs(ctx,account).edit().putBoolean("autoShareOpened",false).putBoolean("sendPins",false).apply()
        choose(ctx,account,false)
    }
    fun last(ctx:Context,account:String):Instant? { revision;return prefs(ctx,account).getLong("shareAllAt",0).takeIf { it>0 }?.let(Instant::ofEpochMilli) }
    fun done(ctx:Context,account:String) { prefs(ctx,account).edit().putLong("shareAllAt",System.currentTimeMillis()).apply();failedFor=null;revision++ }
}

internal fun showSharingPrompt(choice:Boolean?,dismissed:Boolean,requested:Boolean):Boolean =
    choice!=true && (requested || (choice==null && !dismissed))

/** Sends new results whenever STRIDE is open, and asks the first time there is a friend to share with. */
@Composable internal fun KeepStatsShared(model:OnlineAccount?) {
    if(model==null || LocalInspectionMode.current) return
    val account=model.session?.userId ?: return
    val ids=model.friends
    if(ids.isEmpty()) return
    val ctx=LocalContext.current.applicationContext
    val choice=StatSharing.choice(ctx,account)
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    if(choice==true) LaunchedEffect(account,ids,HealthGlance.pulls,lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while(true) {
                try {
                    HealthGlance.load(ctx);GoogleHealth.load(ctx)
                    val values=shareValues(statDays(HealthGlance.history,GoogleHealth.more),PrivateHealthStore(ctx).progress(),LocalDate.now().minusDays(1))
                    if(values.isNotEmpty()) {
                        if(model.keepShared(account,values) { StatSharing.choice(ctx,account)==true }) StatSharing.done(ctx,account)
                        else if(StatSharing.choice(ctx,account)==true) StatSharing.failedFor=account
                    }
                } catch(e:CancellationException) { throw e }
                catch(_:Exception) { StatSharing.failedFor=account }
                // Catches a late watch sync and a new day while the app stays open.
                delay(900000)
            }
        }
    }
    var later by remember(account) { mutableStateOf(false) }
    val requested=StatSharing.requestedFor==account
    DisposableEffect(account) {
        onDispose { if(StatSharing.requestedFor==account) StatSharing.requestedFor=null }
    }
    if(showSharingPrompt(choice,later,requested)) AlertDialog(onDismissRequest={later=true;StatSharing.requestedFor=null},title={Text("Share your stats with friends automatically?")},
        text={Text("Each time you open STRIDE, it sends your averages for yesterday, 7 and 30 days to every friend, including friends you add later. That covers saved days, "+
            metrics.map { it.first }.filter { code -> code in shareable && code !in zones }.joinToString { code -> statName(code).let { if(it.startsWith("VO") || it.startsWith("REM")) it else it.replaceFirstChar(Char::lowercase) } }+
            ".\n\nWeight, body fat, temperature, glucose and calories are never sent. You’re asked once and can stop any time on Today.",Modifier.verticalScroll(rememberScrollState()))},
        confirmButton={TextButton(onClick={StatSharing.choose(ctx,account,true)}) { Text("Share automatically") }},
        dismissButton={TextButton(onClick={StatSharing.choose(ctx,account,false)}) { Text("Not now") }})
}

/** Turning this on asks again, so the list of stats is always seen first. */
@Composable internal fun SharingStatus(account:String) {
    val ctx=LocalContext.current.applicationContext
    val on=StatSharing.choice(ctx,account)==true
    val last=StatSharing.last(ctx,account)?.atZone(ZoneId.systemDefault())?.format(DateTimeFormatter.ofPattern("d MMM, HH:mm"))
    SharingRow(on,when {
        !on -> "All-stat sharing is off. Check individual settings in Compare."
        StatSharing.failedFor==account -> "Couldn’t verify all results. STRIDE tries again, or pull down now."
        last!=null -> "On. Last checked $last."
        else -> "On. Sending your first results."
    }) { if(it) StatSharing.requestedFor=account else StatSharing.stop(ctx,account) }
}
@Composable internal fun SharingRow(on:Boolean,status:String,change:(Boolean)->Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min=56.dp).toggleable(on,role=Role.Switch,onValueChange=change),verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end=8.dp)) {
            Text("Share automatically with friends",style=MaterialTheme.typography.titleMedium)
            Text(status,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(on,null)
    }
}
