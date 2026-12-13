package app.stride

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.stride.design.StrideDesign
import app.stride.design.StrideTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import app.stride.domain.HealthHistory
import app.stride.domain.PersonalXp
import app.stride.domain.HealthHistoryImporter
import app.stride.domain.HealthMetric
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private val stepsPermission=HealthPermission.getReadPermission(StepsRecord::class)
private val sleepPermission=HealthPermission.getReadPermission(SleepSessionRecord::class)

@Composable fun HealthPrivacyText() {
    Text("Your health stays yours.",style=MaterialTheme.typography.headlineLarge)
    Text("STRIDE can request activity, sleep, wellness, vitals, body measurements, nutrition, and cycle/reproductive health data. Select all supported data or individual permissions; Android asks for consent. The offline demo works without access.")
    Text("This preview reads the selected seven- or thirty-day history only when you tap Import history. The overview counts up to 10,000 source records per type and shows daily steps and sleep totals when allowed. Medical documents and exercise route maps are not included. Results clear from the screen when you leave or background the app. You can explicitly save one encrypted copy of daily steps and sleep totals on this phone for up to 30 days after import. Saving replaces the previous copy. Other record counts are not saved. Saved history is excluded from backup, separate from the demo database, and never uploaded or shared. Each imported date with positive steps or sleep earns 50 private XP once. If you enable progress saving, STRIDE keeps qualifying dates encrypted on this phone across imports until you reset private XP or disconnect. Revoking source access stops new reads. Delete private XP separately from saved totals. Permissions are checked before opening it; revoked access or expired copies are removed when this screen next checks them.")
    Text("Separately, you can choose Sync participation for an accepted friend challenge, or opt into automatic sync while the duel screen is open. The server keeps the qualifying challenge day indexes and shares your points total with that friend. Removing the friendship clears shared challenges. Disconnect stops new reads but does not erase shared points.")
    Text("STRIDE does not write or delete Health Connect records. You can revoke access in Health Connect or use Disconnect here. Disconnecting deletes the saved private copy but does not delete source data or your offline demo. You can also delete the saved copy without disconnecting.")
    Text("Google Health cloud access is separate and is not connected in this preview. Device support and account eligibility are controlled by the provider; unavailable access is never bypassed.")
}

class HealthPrivacyActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StrideDesign(StrideTheme.Midnight) {
            Surface { Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
                HealthPrivacyText()
                Button(onClick={finish()}) { Text("Back") }
            } }
        } }
    }
}

@Composable fun HealthConnectionsScreen(showBack:Boolean=true,back: () -> Unit) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val scope=rememberCoroutineScope()
    val privateStore=remember(context) { PrivateHealthStore(context) }
    var hasSavedHistory by remember { mutableStateOf(false) }
    var showingSaved by remember { mutableStateOf(false) }
    val preview=androidx.compose.ui.platform.LocalInspectionMode.current
    var availability by remember { mutableIntStateOf(if(preview) HealthConnectClient.SDK_UNAVAILABLE else HealthConnectClient.getSdkStatus(context)) }
    val client=remember(availability) { if(availability==HealthConnectClient.SDK_AVAILABLE) HealthConnectClient.getOrCreate(context) else null }
    var granted by remember { mutableStateOf(emptySet<String>()) }
    var selected by remember { mutableStateOf(emptySet<String>()) }
    val supported = remember(client) { client?.let { provider -> healthDataCatalog.filter { it.supported(provider) }.map { it.permission }.toSet() } ?: emptySet() }
    var overview by remember { mutableStateOf<List<HealthTypeOverview>?>(null) }
    var readProgress by remember { mutableStateOf("Preparing") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var journey by remember { mutableStateOf<PersonalXp?>(null) }
    var keepProgress by remember { mutableStateOf(false) }
    var reset by remember { mutableStateOf(false) }
    var progressError by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf<HealthHistory?>(null) }
    var historyDays by remember { mutableIntStateOf(7) }
    val activity=remember(context) {
        generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<android.app.Activity>().firstOrNull()
    }
    DisposableEffect(summary!=null || overview!=null) {
        val window=activity?.window
        val secure=android.view.WindowManager.LayoutParams.FLAG_SECURE
        val alreadySecure=(window?.attributes?.flags ?: 0) and secure != 0
        if(summary!=null || overview!=null) window?.addFlags(secure)
        onDispose { if(!alreadySecure) window?.clearFlags(secure) }
    }
    var readJob by remember { mutableStateOf<Job?>(null) }
    suspend fun refresh() {
        if(preview) return
        keepProgress=false
        progressError=false
        journey=null;summary=null;overview=null;showingSaved=false;hasSavedHistory=false
        availability=HealthConnectClient.getSdkStatus(context)
        granted=client?.permissionController?.getGrantedPermissions() ?: emptySet()
        val allowed=buildSet { if(stepsPermission in granted) add(HealthMetric.Steps);if(sleepPermission in granted) add(HealthMetric.SleepMinutes) }
        hasSavedHistory=privateStore.load(allowed)!=null
        try { keepProgress=privateStore.progress()!=null }
        catch(e:CancellationException) { throw e }
        catch(e:Exception) { progressError=true }
    }
    fun refreshSafely() { scope.launch {
        try { refresh() } catch(e: CancellationException) { throw e } catch(e: Exception) { granted=emptySet();message="Health Connect could not be checked. Try again from this screen." }
    } }
    val launcher=if(preview) null else rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
        message="Permission choices saved. Only allowed categories can be read."
        refreshSafely()
    }
    DisposableEffect(lifecycle,client) {
        val observer=LifecycleEventObserver { _,event ->
            if(event==Lifecycle.Event.ON_RESUME) refreshSafely()
            if(event==Lifecycle.Event.ON_STOP) { readJob?.cancel();journey=null;summary=null;overview=null }
        }
        lifecycle.addObserver(observer);refreshSafely()
        onDispose { lifecycle.removeObserver(observer);readJob?.cancel() }
    }
    if(showBack) TextButton(onClick=back) { Text("← Back") }
    Text("Health",style=MaterialTheme.typography.displaySmall)
    Surface(color=MaterialTheme.colorScheme.surface,shape=androidx.compose.foundation.shape.RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                NavGlyph(1,true)
                Text("Health Connect",style=MaterialTheme.typography.titleLarge)
            }
            PulseArt()
            Text(when(availability) {
        HealthConnectClient.SDK_AVAILABLE -> "Earn 50 XP per day with steps or sleep. Your records stay on this phone."
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> "Install or update Health Connect to connect."
        else -> "Health Connect is unavailable for this device or profile."
            },color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if(progressError) Text("Private XP storage is unavailable. This import can only show temporary XP. Retry before resetting.",color=MaterialTheme.colorScheme.error)
    if(reset) AlertDialog(onDismissRequest={reset=false},title={Text("Erase private XP?")},
        text={Text("All saved XP dates on this phone will be removed and saving will turn off. Health Connect records and online XP stay unchanged.")},
        dismissButton={TextButton(onClick={reset=false}) { Text("Cancel") }},
        confirmButton={TextButton(onClick={
            reset=false;busy=true;journey=null
            scope.launch {
                try { privateStore.clearProgress();keepProgress=false;progressError=false }
                catch(e:CancellationException) { throw e }
                catch(e:Exception) { progressError=true }
                finally { busy=false }
            }
        }) { Text("Erase private XP") }})
    if(client!=null) {

        if(stepsPermission !in granted && sleepPermission !in granted) {
            Button(onClick={try { launcher?.launch(setOf(stepsPermission,sleepPermission).intersect(supported)) }
                catch(e:Exception) { message="Open Health Connect settings to choose access." }},
                enabled=!busy && (stepsPermission in supported || sleepPermission in supported),
                modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text("Connect steps and sleep") }
        }
        if(granted.intersect(supported).isNotEmpty()) {
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            listOf(7,30).forEach { count -> FilterChip(selected=historyDays==count,onClick={historyDays=count;journey=null;summary=null;overview=null},enabled=!busy,label={Text("$count days")}) }
        }
        if(busy) { LinearProgressIndicator(modifier=Modifier.fillMaxWidth());Text(readProgress) }
        Button(onClick={
            busy=true;message=null;journey=null;summary=null;overview=null;showingSaved=false;readProgress="Preparing"
            readJob=scope.launch {
                try {
                    val now=Instant.now()
                    val zone=ZoneId.systemDefault()
                    val start=now.atZone(zone).toLocalDate().minusDays(historyDays.toLong()-1).atStartOfDay(zone).toInstant()
                    val importedOverview=readHealthOverview(client,start,now) { done,total -> readProgress="Reading category $done of $total" }
                    val permissions=client.permissionController.getGrantedPermissions()
                    val imported=if(stepsPermission in permissions || sleepPermission in permissions) {
                        HealthHistoryImporter(HealthConnectHistorySource(client)).read(historyDays,now,zone) { done,_ -> readProgress="Daily totals: $done of $historyDays days" }
                    } else null
                    currentCoroutineContext().ensureActive()
                    val required=healthDataCatalog.filter { it.title in importedOverview.map { row -> row.title } }.map { it.permission }.toSet()
                    if(!client.permissionController.getGrantedPermissions().containsAll(required)) throw SecurityException()
                    currentCoroutineContext().ensureActive()
                    var pending:PersonalXp?=null
                    if(imported!=null) {
                        if(!HealthConnectHistorySource(client).grantedMetrics().containsAll(imported.allowed)) throw SecurityException()
                        pending=PersonalXp().include(imported)
                        if(keepProgress) {
                            try { pending=privateStore.progress(imported);progressError=false }
                            catch(e:CancellationException) { throw e }
                            catch(e:Exception) { progressError=true }
                        }
                    }
                    summary=imported
                    journey=pending
                    overview=importedOverview
                    message=null
                } catch(e: CancellationException) { throw e }
                catch(e: SecurityException) { granted=emptySet();journey=null;summary=null;overview=null;privateStore.clear();hasSavedHistory=false;message="Read access is no longer available. Review your permissions." }
                catch(e: Exception) { journey=null;summary=null;overview=null;message="The summary could not be read. Try again or check Health Connect." }
                finally { busy=false }
            }
        },modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),enabled=!busy && granted.intersect(supported).isNotEmpty()) { Text(if(busy) "Reading…" else "Import history") }
        }
        journey?.takeIf { summary!=null }?.let { xp ->
            PersonalJourney(xp,java.time.YearMonth.from(requireNotNull(summary).let { it.readAt.atZone(it.zone) }),keepProgress && !progressError)
            if(!keepProgress && !progressError) {
                Text("Keep qualifying dates encrypted on this phone across future imports until you reset or disconnect. No step counts or sleep durations are saved by this option.")
                OutlinedButton(enabled=!busy,onClick={
                    val snapshot=summary ?: return@OutlinedButton
                    busy=true
                    readJob=scope.launch {
                        try {
                            if(!HealthConnectHistorySource(client).grantedMetrics().containsAll(snapshot.allowed)) throw SecurityException()
                            journey=privateStore.progress(snapshot)
                            keepProgress=true
                        } catch(e:CancellationException) { throw e }
                        catch(e:SecurityException) { journey=null;summary=null;overview=null;message="Access changed. Read again." }
                        catch(e:Exception) { progressError=true }
                        finally { busy=false }
                    }
                }) { Text("Keep my private XP") }
            }
        }
        message?.let { Text(it,color=MaterialTheme.colorScheme.primary) }
        if(showingSaved && summary!=null) Text("SAVED SNAPSHOT · Not a fresh import",color=MaterialTheme.colorScheme.primary)
        summary?.let { history -> HealthHistoryContent(history) }
        overview?.let { Fold("Other health records") { HealthOverviewContent(it) } }
        Fold("Permissions") {

        HealthAccessChoices(supported, granted, selected, busy) { selected=it }
        Button(onClick={
            try { launcher?.launch(selected.intersect(supported)) } catch(e: Exception) { message="The permission screen could not open. Check Health Connect in Android Settings." }
        },enabled=!busy && selected.intersect(supported).isNotEmpty()) { Text("Choose access in Android") }
        }
        Fold("Saved history") {

        Text("One encrypted steps/sleep snapshot, kept for up to 30 days after import. Saving replaces the previous copy. Nothing is shared or backed up.",style=MaterialTheme.typography.bodySmall)
        if(summary!=null && !showingSaved) OutlinedButton(onClick={
            val snapshot=summary ?: return@OutlinedButton
            busy=true;readProgress="Saving encrypted daily totals"
            readJob=scope.launch {
                try {
                    val allowed=HealthConnectHistorySource(client).grantedMetrics()
                    if(!allowed.containsAll(snapshot.allowed)) throw SecurityException()
                    privateStore.save(snapshot)
                    if(!HealthConnectHistorySource(client).grantedMetrics().containsAll(snapshot.allowed)) throw SecurityException()
                    currentCoroutineContext().ensureActive()
                    hasSavedHistory=true;message="Daily totals saved privately on this phone."
                } catch(e: CancellationException) { throw e }
                catch(e: SecurityException) { privateStore.clear();hasSavedHistory=false;journey=null;summary=null;message="Access changed. The saved copy was removed." }
                catch(e: Exception) { message="The private copy could not be saved. Your source records are unchanged." }
                finally { busy=false }
            }
        },enabled=!busy) { Text("Save encrypted daily history") }
        OutlinedButton(onClick={
            busy=true;journey=null;summary=null;overview=null;readProgress="Opening private history"
            readJob=scope.launch {
                try {
                    val snapshot=privateStore.load(HealthConnectHistorySource(client).grantedMetrics())
                    if(snapshot!=null && !HealthConnectHistorySource(client).grantedMetrics().containsAll(snapshot.allowed)) throw SecurityException()
                    currentCoroutineContext().ensureActive()
                    hasSavedHistory=snapshot!=null;showingSaved=snapshot!=null;summary=snapshot
                    message=if(snapshot==null) "No current saved copy. Read your history to create one." else "Saved snapshot opened. Read again for updated totals."
                } catch(e: CancellationException) { throw e }
                catch(e: SecurityException) { privateStore.clear();hasSavedHistory=false;journey=null;summary=null;message="Access changed. The saved copy was removed." }
                catch(e: Exception) { journey=null;summary=null;message="Saved history could not be opened. Check Health Connect availability." }
                finally { busy=false }
            }
        },enabled=!busy && hasSavedHistory) { Text("Open saved daily history") }
        }
        Fold("Disconnect") {
        OutlinedButton(onClick={busy=true;scope.launch {
            try { readJob?.cancel();privateStore.clearProgress();keepProgress=false;journey=null;privateStore.clear();hasSavedHistory=false;client.permissionController.revokeAllPermissions();refresh();message="Disconnected. Private XP and saved history deleted." }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) { journey=null;summary=null;overview=null;message="Could not disconnect. Revoke STRIDE access in Health Connect settings." }
            finally { busy=false }
        }},enabled=!busy && granted.isNotEmpty()) { Text("Disconnect and erase private XP and history") }
        }
    }
    Fold("Privacy & storage") {
    TextButton(onClick={context.startActivity(Intent(context,HealthPrivacyActivity::class.java))}) { Text("How your health data is used") }
    if(keepProgress || progressError) {
        if(!progressError) Text("XP dates stay encrypted until reset or disconnect.")
        TextButton(onClick={reset=true},enabled=!busy) { Text("Reset private XP") }
    }
    OutlinedButton(onClick={
        journey=null;summary=null;overview=null;showingSaved=false;busy=true
        readJob=scope.launch {
            try { privateStore.clear();hasSavedHistory=false;message="Saved private history deleted. Source records are unchanged." }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) { message="Could not delete the private copy. Try again." }
            finally { busy=false }
        }
    },enabled=!busy) { Text("Delete saved private history") }
    OutlinedButton(onClick={try { context.startActivity(Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)) } catch(e: Exception) { message="Open Android Settings and search for Health Connect." }}) { Text("Health Connect settings") }
    TextButton(onClick={refreshSafely()},enabled=!busy) { Text("Check availability again") }
    }
    if(client==null) message?.let { Text(it,color=MaterialTheme.colorScheme.primary) }
}
