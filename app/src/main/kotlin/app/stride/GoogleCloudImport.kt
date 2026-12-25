package app.stride

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.stride.domain.*
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.*
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.time.*
import java.util.concurrent.TimeUnit
import javax.net.ssl.HttpsURLConnection

private const val prefix="https://www.googleapis.com/auth/googlehealth."
private val readScopes=mapOf(
    HealthMetric.Steps to ACTIVITY,
    HealthMetric.SleepMinutes to SLEEP
)
private class CloudIssue(val status:Int):Exception()
private fun cloudRequest(path:String,token:String,post:JSONObject?=null):JSONObject {
    val c=URL("https://health.googleapis.com/v4/users/me/dataTypes/"+path).openConnection() as HttpsURLConnection
    try {
        c.instanceFollowRedirects=false
        c.connectTimeout=12000
        c.readTimeout=20000
        c.setRequestProperty("Authorization","Bearer "+token)
        c.setRequestProperty("Accept","application/json")
        if(post!=null) {
            c.requestMethod="POST"
            c.setRequestProperty("Content-Type","application/json")
            c.doOutput=true
            c.outputStream.use { it.write(post.toString().toByteArray()) }
        }
        if(c.responseCode!=200) throw CloudIssue(c.responseCode)
        val text=StringBuilder()
        c.inputStream.bufferedReader().use { reader ->
            val buffer=CharArray(8192)
            while(true) {
                val n=reader.read(buffer)
                if(n<0) break
                require(text.length+n<=8_000_000)
                text.append(buffer,0,n)
            }
        }
        return JSONObject(text.toString())
    } finally { c.disconnect() }
}
private fun civil(date:LocalDate)=JSONObject().put("date",JSONObject().put("year",date.year)
    .put("month",date.monthValue).put("day",date.dayOfMonth)).put("time",JSONObject())

internal fun parseCloudPage(metric:HealthMetric,page:JSONObject,zone:ZoneId,totals:MutableMap<LocalDate,Long>) {
    val steps=metric==HealthMetric.Steps
    val items=page.optJSONArray(if(steps) "rollupDataPoints" else "dataPoints") ?: return
    for(i in 0 until items.length()) {
        val row=items.getJSONObject(i)
        if(steps) {
            val item=row.optJSONObject("steps") ?: continue
            if(item.isNull("countSum")) continue
            val day=row.getJSONObject("civilStartTime").day()
            totals[day]=item.getLong("countSum").also { require(it>=0) }
        } else {
            val sleep=row.getJSONObject("sleep")
            val summary=sleep.optJSONObject("summary") ?: continue
            if(summary.isNull("minutesAsleep")) continue
            val day=sleep.getJSONObject("interval").sessionDay("end",zone)
            val mins=summary.getLong("minutesAsleep").also { require(it>=0) }
            totals[day]=Math.addExact(totals[day] ?: 0L,mins)
        }
    }
}

private suspend fun readCloud(token:String,allowed:Set<HealthMetric>,days:Int):HealthHistory=withContext(Dispatchers.IO) {
    val now=Instant.now()
    val zone=ZoneId.systemDefault()
    val end=now.atZone(zone).toLocalDate().plusDays(1)
    val first=end.minusDays(days.toLong())
    val entries=allowed.associateWith { linkedMapOf<LocalDate,Long>() }
    for((metric,values) in entries) {
        var next=""
        var pages=0
        do {
            ensureActive()
            require(++pages<=25)
            val page=if(metric==HealthMetric.Steps) {
                val body=JSONObject().put("range",JSONObject().put("start",civil(first)).put("end",civil(end)))
                    .put("windowSizeDays",1).put("dataSourceFamily","users/me/dataSourceFamilies/google-sources")
                if(next.isNotEmpty()) body.put("pageToken",next)
                cloudRequest("steps/dataPoints:dailyRollUp",token,body)
            } else {
                val filter="sleep.interval.civil_end_time >= \""+first+"\""
                val path="sleep/dataPoints:reconcile?dataSourceFamily=users/me/dataSourceFamilies/google-wearables&filter="+
                    URLEncoder.encode(filter,"UTF-8")+"&pageSize=25"+if(next.isEmpty()) "" else "&pageToken="+URLEncoder.encode(next,"UTF-8")
                cloudRequest(path,token)
            }
            parseCloudPage(metric,page,zone,values)
            next=page.optString("nextPageToken")
        } while(next.isNotBlank())
    }
    HealthHistory(List(days) { i ->
        val day=first.plusDays(i.toLong())
        HealthDay(day,entries.mapValues { it.value[day] })
    },allowed,now,zone)
}

/** One data type for the last [days] days, as stat code to day to value. */
private suspend fun readStat(token:String,stat:CloudStat,days:Int):Map<String,Map<LocalDate,Long>> {
    val zone=ZoneId.systemDefault()
    val end=LocalDate.now(zone).plusDays(1)
    val first=end.minusDays(days.toLong())
    val found=stat.codes.associateWithTo(mutableMapOf()) { mutableMapOf<LocalDate,Double>() }
    var from=first
    do {
        // Google limits how many days some types return at once.
        val to=if(stat.kind==CloudKind.Rollup) minOf(end,from.plusDays(stat.maxDays.toLong())) else end
        var next=""
        var pages=0
        do {
            currentCoroutineContext().ensureActive()
            require(++pages<=25)
            val page=if(stat.kind==CloudKind.Rollup) {
                val body=JSONObject().put("range",JSONObject().put("start",civil(from)).put("end",civil(to)))
                    .put("windowSizeDays",1).put("dataSourceFamily","users/me/dataSourceFamilies/google-sources")
                if(next.isNotEmpty()) body.put("pageToken",next)
                cloudRequest(stat.path+"/dataPoints:dailyRollUp",token,body)
            } else {
                val date=if(stat.kind==CloudKind.Daily) ".date" else if(stat.path=="sleep") ".interval.civil_end_time" else ".interval.civil_start_time"
                val family=if(stat.path=="sleep") "google-wearables" else "google-sources"
                cloudRequest(stat.path+"/dataPoints:reconcile?dataSourceFamily=users/me/dataSourceFamilies/"+family+"&filter="+
                    URLEncoder.encode(stat.field+date+" >= \""+first+"\"","UTF-8")+(if(stat.kind==CloudKind.Session) "&pageSize=25" else "")+
                    if(next.isEmpty()) "" else "&pageToken="+URLEncoder.encode(next,"UTF-8"),token)
            }
            parseCloudStat(stat,page,zone,found)
            next=page.optString("nextPageToken")
        } while(next.isNotBlank())
        from=to
    } while(from<end)
    return found.mapValues { it.value.whole() }
}

private fun request(scopes:Set<String>)=AuthorizationRequest.builder().setRequestedScopes(scopes.map { Scope(prefix+it) }).build()

/** Daily totals read straight from Google. Only the choice to connect is stored; readings stay in memory until the app leaves the screen. */
internal object GoogleHealth {
    /** Today plus thirty full days, the longest period Compare shows. */
    private const val DAYS=31
    var history by mutableStateOf<HealthHistory?>(null); private set
    var problem by mutableStateOf(""); private set
    private var triedAt:Instant?=null
    private val lock=Mutex()
    /** Every other stat, as code to day to value. A code is present once read, even with no days. */
    var more by mutableStateOf<Map<String,Map<LocalDate,Long>>>(emptyMap()); private set
    var failed by mutableStateOf<Set<String>>(emptySet()); private set
    private val moreAt=mutableMapOf<String,Instant>()
    private var exerciseZone:ZoneId?=null
    private val moreLock=Mutex()
    val scopes=cloudStats.map { it.scope }.toSet()

    // Not in compare_access: erasing XP clears that file.
    private fun prefs(ctx:Context)=ctx.getSharedPreferences("google_health",Context.MODE_PRIVATE)
    fun granted(ctx:Context)=prefs(ctx).getStringSet("scopes",null).orEmpty().intersect(scopes)
    private fun metrics(ctx:Context)=granted(ctx).let { saved -> HealthMetric.entries.filterTo(mutableSetOf()) { readScopes[it] in saved } }
    fun connected(ctx:Context)=granted(ctx).isNotEmpty()
    /** Whether steps or sleep were allowed, not only other stats. */
    fun readsDays(ctx:Context)=metrics(ctx).isNotEmpty()
    fun connect(ctx:Context,allowed:Set<String>) { prefs(ctx).edit().putStringSet("scopes",allowed).apply();clear();if(connected(ctx)) AppAlerts.connection(ctx,true) }
    fun disconnect(ctx:Context) { prefs(ctx).edit().clear().apply();clear() }
    /** The next read asks Google again. Keeps what is shown. */
    fun expire() { triedAt=null;moreAt.clear() }
    fun clear() { history=null;problem="";triedAt=null;more=emptyMap();failed=emptySet();moreAt.clear() }

    private suspend fun token(ctx:Context,scopes:Set<String>):String {
        val result=withContext(Dispatchers.IO) { Tasks.await(Identity.getAuthorizationClient(ctx).authorize(request(scopes)),20,TimeUnit.SECONDS) }
        return result.accessToken?.takeIf { !result.hasResolution() && it.isNotBlank() } ?: throw CloudIssue(401)
    }
    private fun explain(e:Exception)=if(e !is CloudIssue) "Couldn’t reach Google Health. Check your connection and try again." else when(e.status) {
        401 -> "Google access expired. Connect again."
        403 -> "Google hasn’t allowed this account or app to read these records."
        429 -> "Google’s request limit was reached. Try later."
        else -> "Google Health couldn’t return your records. Check that your watch is set up in the Google Health app."
    }

    /** Reads [codes] into [more]. One type failing never hides the others; [failed] names it. */
    suspend fun load(ctx:Context,codes:Collection<String> = cloudStats.flatMap { it.codes })=moreLock.withLock {
        val granted=granted(ctx)
        val now=Instant.now()
        val zone=ZoneId.systemDefault()
        if(exerciseZone!=zone || moreAt["exercise"]?.atZone(zone)?.toLocalDate()!=now.atZone(zone).toLocalDate()) {
            moreAt.remove("exercise")
            more=more-"exercise"
            exerciseZone=zone
        }
        val due=cloudStats.filter { stat -> stat.scope in granted && stat.codes.any { it in codes } &&
            moreAt[stat.path]?.let { Duration.between(it,now).seconds in 0 until (if(stat.codes.first() in failed) 60 else 300) }!=true }
        if(due.isEmpty()) return@withLock
        val token=try { token(ctx,granted) } catch(e:CancellationException) { throw e } catch(e:Exception) { problem=explain(e);return@withLock }
        // shortcut: four requests at a time, raise it if opening Health feels slow and Google allows more
        val gate=Semaphore(4)
        val results=coroutineScope { due.map { stat -> async(Dispatchers.IO) { gate.withPermit {
            stat to try { readStat(token,stat,DAYS) } catch(e:CancellationException) { throw e } catch(_:Exception) { null }
        } } }.awaitAll() }
        // Disconnected or changed while reading: drop the result.
        if(granted(ctx)!=granted) return@withLock
        results.forEach { (stat,days) ->
            moreAt[stat.path]=now
            if(days==null) { failed=failed+stat.codes;more=more-stat.codes.toSet() } else { failed=failed-stat.codes.toSet();more=more+days }
        }
    }

    /** Null when not connected or unreachable; [problem] says why. Never opens a consent screen. */
    suspend fun read(ctx:Context):HealthHistory?=lock.withLock {
        val allowed=metrics(ctx)
        if(allowed.isEmpty()) return@withLock null
        val now=Instant.now()
        val age=triedAt?.let { Duration.between(it,now).seconds }
        if(age!=null && age in 0 until (if(history==null) 60 else 300) && history?.let { it.today==LocalDate.now() }!=false) return@withLock history
        var fresh:HealthHistory?=null
        var issue=""
        try {
            fresh=readCloud(token(ctx,granted(ctx)),allowed,DAYS)
        } catch(e:CancellationException) { throw e }
        catch(e:Exception) { issue=explain(e) }
        // Disconnected or changed while reading: drop the result.
        if(metrics(ctx)!=allowed) return@withLock null
        history=fresh;problem=issue;triedAt=now
        fresh
    }
}

/** Connect, status and disconnect. With [always] false it only shows when there is something to do. */
@Composable internal fun GoogleHealthCard(always:Boolean=true) {
    val ctx=LocalContext.current
    val activity=generateSequence(ctx) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull() ?: return
    val app=ctx.applicationContext
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val scope=rememberCoroutineScope()
    val client=remember(activity) { Identity.getAuthorizationClient(activity) }
    var linked by remember { mutableStateOf(GoogleHealth.connected(app)) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val history=GoogleHealth.history
    val problem=GoogleHealth.problem
    suspend fun update() {
        busy=true
        try { GoogleHealth.read(app);HealthGlance.clear();HealthGlance.load(app);GoogleHealth.load(app) } finally { busy=false }
    }
    LaunchedEffect(lifecycle,linked) { lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { if(linked) { GoogleHealth.read(app);GoogleHealth.load(app) } } }
    fun receive(result:AuthorizationResult) {
        val allowed=GoogleHealth.scopes.filterTo(mutableSetOf()) { prefix+it in result.grantedScopes }
        busy=false
        if(allowed.isEmpty()) { message="Google access wasn’t allowed, so nothing changed.";return }
        GoogleHealth.connect(app,allowed)
        linked=true;message=""
        scope.launch { update() }
    }
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { response ->
        busy=false
        if(response.resultCode!=Activity.RESULT_OK) message="Google Health connection cancelled."
        else try { receive(client.getAuthorizationResultFromIntent(response.data)) }
        catch(_:Exception) { message="Couldn’t confirm Google access. Try again." }
    }
    fun connect() {
        busy=true;message=""
        client.authorize(request(GoogleHealth.scopes)).addOnSuccessListener(activity) { response ->
            if(!scope.isActive) return@addOnSuccessListener
            try {
                if(response.hasResolution()) launcher.launch(IntentSenderRequest.Builder(requireNotNull(response.pendingIntent)).build())
                else receive(response)
            } catch(_:Exception) { busy=false;message="Google consent couldn’t open. Try again." }
        }.addOnFailureListener(activity) { busy=false;message="Google Health isn’t available for this account or version of STRIDE." }
    }
    if(!always && linked && problem.isEmpty() && message.isEmpty()) {
        history?.let { Text("From Google Health, updated "+it.clock()+". Health Connect fills missing days.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }
        return
    }
    if(history!=null) SecureScreen()
    Surface(Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text(if(linked) "Google Health connected" else "Fitbit or Pixel Watch?",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
            if(!linked) Text("Connect Google Health to use your watch’s sleep and steps in Home, Health and Compare, with heart, oxygen, breathing, VO₂ max and activity stats in Health. Google groups heart, breathing and oxygen under a broader measurements permission. STRIDE skips glucose, temperature and body measurements. Your sharing choices stay the same.")
            else if(history!=null) {
                val day=history.days.last()
                Text(history.allowed.joinToString("\n") { metric ->
                    val code=if(metric==HealthMetric.Steps) "steps" else "sleep"
                    (if(code=="steps") "Steps today: " else "Sleep last night: ")+(day.values[metric]?.let { chartValue(code,it) } ?: "nothing yet")
                },style=MaterialTheme.typography.titleMedium)
                Text("Updated "+history.clock()+". Used in Home, Health and Compare. Health Connect fills missing days.",style=MaterialTheme.typography.bodySmall)
            }
            if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            val status=message.ifEmpty { if(linked) problem else "" }
            if(status.isNotEmpty()) Text(status,Modifier.semantics { liveRegion=LiveRegionMode.Polite })
            if(!linked || problem.isNotEmpty()) Button(onClick=::connect,enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text(if(linked) "Connect again" else "Connect Google Health") }
            if(linked) FlowRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                TextButton(enabled=!busy,onClick={ GoogleHealth.clear();scope.launch { update() } }) { Text("Refresh") }
                if(!GoogleHealth.granted(app).containsAll(GoogleHealth.scopes)) TextButton(enabled=!busy,onClick=::connect) { Text("Allow more categories") }
                TextButton(enabled=!busy,onClick={ GoogleHealth.disconnect(app);HealthGlance.clear();linked=false;message="Disconnected. STRIDE no longer reads Google Health. To remove its permission too, use Manage Google access." }) { Text("Disconnect") }
            }
            if(always) TextButton(onClick={ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://myaccount.google.com/connections")))}) { Text("Manage Google access") }
        }
    }
}
private fun HealthHistory.clock()=readAt.atZone(zone).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
