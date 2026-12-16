package app.stride

import android.app.Activity
import android.content.ContextWrapper
import android.view.WindowManager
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
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.domain.*
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.time.*
import javax.net.ssl.HttpsURLConnection

private const val prefix="https://www.googleapis.com/auth/googlehealth."
private val readScopes=mapOf(
    HealthMetric.Steps to prefix+"activity_and_fitness.readonly",
    HealthMetric.SleepMinutes to prefix+"sleep.readonly"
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
private fun JSONObject.day():LocalDate=getJSONObject("date").let { LocalDate.of(it.getInt("year"),it.getInt("month"),it.getInt("day")) }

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
            val interval=sleep.getJSONObject("interval")
            val day=interval.optJSONObject("civilEndTime")?.day() ?: Instant.parse(interval.getString("endTime"))
                .atZone(interval.optString("endUtcOffset").removeSuffix("s").toIntOrNull()?.let { ZoneOffset.ofTotalSeconds(it) } ?: zone).toLocalDate()
            val mins=summary.getLong("minutesAsleep").also { require(it>=0) }
            totals[day]=Math.addExact(totals[day] ?: 0L,mins)
        }
    }
}

private suspend fun readCloud(token:String,allowed:Set<HealthMetric>):HealthHistory=withContext(Dispatchers.IO) {
    val now=Instant.now()
    val zone=ZoneId.systemDefault()
    val end=now.atZone(zone).toLocalDate().plusDays(1)
    val first=end.minusDays(7)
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
    HealthHistory(List(7) { i ->
        val day=first.plusDays(i.toLong())
        HealthDay(day,entries.mapValues { it.value[day] })
    },allowed,now,zone)
}

@Composable internal fun GoogleCloudImport() {
    val ctx=LocalContext.current
    val activity=generateSequence(ctx) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull() ?: return
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val scope=rememberCoroutineScope()
    val client=remember(activity) { Identity.getAuthorizationClient(activity) }
    var data by remember { mutableStateOf<HealthHistory?>(null) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var receipt by remember { mutableStateOf<ImportReceipt?>(null) }
    var selected by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    val choices=listOf(HealthMetric.entries.toSet(),setOf(HealthMetric.Steps),setOf(HealthMetric.SleepMinutes))
    DisposableEffect(lifecycle) {
        val observer=LifecycleEventObserver { _,event ->
            if(event==Lifecycle.Event.ON_STOP) {
                job?.cancel()
                data=null
                receipt=null
                message=""
                busy=false
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    if(data!=null) DisposableEffect(activity) {
        val flag=WindowManager.LayoutParams.FLAG_SECURE
        val prior=activity.window.attributes.flags and flag!=0
        activity.window.addFlags(flag)
        onDispose { if(!prior) activity.window.clearFlags(flag) }
    }
    fun receive(result:AuthorizationResult) {
        val token=result.accessToken
        val allowed=choices[selected].filterTo(mutableSetOf()) { readScopes[it] in result.grantedScopes }
        if(token.isNullOrBlank() || allowed.isEmpty()) {
            busy=false;message="No selected access was granted. You can still use Health Connect.";return
        }
        busy=true
        job=scope.launch {
            try {
                data=readCloud(token,allowed)
                message=if(allowed.size<choices[selected].size) "Only approved measurements are shown." else ""
            } catch(e:CancellationException) { throw e }
            catch(e:CloudIssue) {
                message=when(e.status) {
                    401 -> "Google access expired. Connect again."
                    403 -> "Google hasn’t allowed this account or app to read those records. Try Health Connect."
                    429 -> "Google’s request limit was reached. Try later."
                    else -> "Google Health couldn’t return these records. Check your Google Health setup."
                }
            } catch(_:Exception) { message="Couldn’t load Google Health. Check your connection and try again." }
            finally { busy=false }
        }
    }
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { response ->
        busy=false
        if(response.resultCode!=Activity.RESULT_OK) message="Google Health connection cancelled."
        else try { receive(client.getAuthorizationResultFromIntent(response.data)) }
        catch(_:Exception) { message="Couldn’t confirm Google access. Try again." }
    }
    Fold("Google Health cloud") {
        Text("Read the last seven days directly from Google. Choose access separately from STRIDE sign-in. Sleep is grouped by wake date. Results stay on this screen.")
        SectionPicker(listOf("Both","Steps","Sleep"),selected,!busy) { selected=it;data=null;receipt=null;message="" }
        Button(enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),onClick={
            busy=true;message="";data=null;receipt=null
            val request=AuthorizationRequest.builder().setRequestedScopes(choices[selected].map { Scope(readScopes.getValue(it)) }).build()
            client.authorize(request).addOnSuccessListener(activity) { response ->
                if(!scope.isActive) return@addOnSuccessListener
                try {
                    if(response.hasResolution()) launcher.launch(IntentSenderRequest.Builder(requireNotNull(response.pendingIntent)).build())
                    else receive(response)
                } catch(_:Exception) {busy=false;message="Google consent couldn’t open. Try again."}
            }.addOnFailureListener(activity) { busy=false;message="Google Health access unavailable. Check account eligibility or use Health Connect." }
        }) { Text("Import from Google Health") }
        if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank()) Text(message,Modifier.semantics { liveRegion=LiveRegionMode.Polite })
        data?.let { history ->
            HealthHistoryContent(history,"Google Health")
            if(PersonalXp().include(history).dates.isNotEmpty() && receipt==null) {
                Text("Save only qualifying dates on this phone. A date already counted through Health Connect earns no extra XP.")
                OutlinedButton(enabled=!busy,onClick={
                    busy=true
                    job=scope.launch {
                        try {
                            val store=PrivateHealthStore(ctx)
                            val before=store.progress() ?: PersonalXp()
                            store.progress(history)
                            receipt=ImportReceipt.from(history,before)
                        } catch(e:CancellationException){throw e}
                        catch(_:Exception){message="Couldn’t save qualifying dates."}
                        finally {busy=false}
                    }
                }) { Text("Save private XP dates") }
            }
            receipt?.let { ImportSummary(it) }
            TextButton(onClick={data=null;receipt=null;message=""}) { Text("Clear cloud preview") }
        }
        TextButton(onClick={ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://myaccount.google.com/connections")))}) { Text("Manage Google access") }
    }
}
