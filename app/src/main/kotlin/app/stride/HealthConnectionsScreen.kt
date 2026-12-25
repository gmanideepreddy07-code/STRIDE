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
import app.stride.domain.ImportReceipt
import androidx.compose.ui.semantics.*
import app.stride.domain.HealthHistoryImporter
import app.stride.domain.HealthMetric
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private val stepsPermission=HealthPermission.getReadPermission(StepsRecord::class)
private val sleepPermission=HealthPermission.getReadPermission(SleepSessionRecord::class)

@Composable fun HealthPrivacyText() {
    Text("Your health stays yours.",style=MaterialTheme.typography.headlineLarge)
    Text("Health Connect lets you choose steps, sleep, distance, floors, exercise, VO₂ max, heart rate, resting pulse, heart rate variability, oxygen and breathing. Select all supported data or individual permissions; Android asks for consent. The offline demo works without access.")
    Text("Today, Health and Compare read today and up to thirty earlier days of allowed steps and sleep while you have them open. Today and Health also read the exercise, heart, oxygen, breathing, VO₂ max, distance, floors and sleep stage records you allow in Health Connect, when Google Health doesn’t have them. Compare also reads the stats you pin. Reading sends nothing unless automatic sharing is on. The quick import reads allowed steps and sleep. You can also count records in other permitted categories. In Compare, you can share manually or enable automatic sharing with all accepted friends for the stats you open. Turning it off stops future shares. Shared summaries persist until replaced, removed or unfriended. The overview counts up to 10,000 source records per type and shows daily steps and sleep totals when allowed. Medical documents and exercise route maps are not included. Results clear from the screen when you leave or background the app. You can explicitly save one encrypted copy of daily steps and sleep totals on this phone for up to 30 days after import. Saving replaces the previous copy. Other record counts are not saved. Saved history is excluded from backup, separate from the demo database, and never uploaded or shared. Each imported date with positive steps or sleep earns 50 private XP once. If you enable progress saving, STRIDE keeps qualifying dates encrypted on this phone across imports until you reset private XP or disconnect. Revoking source access stops new reads. Delete private XP separately from saved totals. Today checks workout dates from both connected sources. Your workout streak keeps only workout dates and rest marks encrypted on this device until reset. Reset it in Today under Review days and mark rest. This does not change XP or share your streak. Today can keep your step calls and whether they were right on this phone. Resetting private XP deletes them. Permissions are checked before opening it; revoked access or expired copies are removed when this screen next checks them.")
    Text("In the daily face-off, each tap on Play sends yesterday’s steps and sleep and your 30-day averages to your accepted friends. With automatic sharing on, those numbers are already sent. This phone keeps only who won each day. Remove shared numbers in Compare, under Settings, Sharing.")
    Text("Automatic sharing is off until you agree once. Then, while STRIDE is open, it sends your averages for yesterday, 7 and 30 days, with day counts, and your saved days to every accepted friend, including friends you add later. That covers sleep and its stages, steps, exercise, distance, floors, heart, oxygen, breathing and VO₂ max. Weight, body fat, temperature, glucose, calories and other Health-only stats are never sent. Turn it off on Today or in Compare. Removing your shares for a friend also turns it off.")
    Text("Separately, you can choose Sync participation for an accepted friend challenge, or opt into automatic sync while the duel screen is open. The server keeps the qualifying challenge day indexes and shares your points total with that friend. Removing the friendship clears shared challenges. Disconnect stops new reads but does not erase shared points.")
    Text("STRIDE does not write or delete Health Connect records. You can revoke access in Health Connect or use Disconnect here. Disconnecting deletes the saved private copy but does not delete source data or your offline demo. You can also delete the saved copy without disconnecting.")
    Text("Health Connect reads data on this phone from apps you allow. If you connect Google Health, STRIDE also reads up to 31 days of steps, sleep, heart, oxygen, fitness, activity and breathing records directly from Google on this phone and uses them first. They stay in memory and clear when you leave the app, apart from saved XP dates and summaries you choose to share. Disconnecting stops new reads. A summary you share uses whichever source was read.")
}

class HealthPrivacyActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StrideDesign(StrideTheme.Phone) {
            Surface { Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
                HealthPrivacyText()
                Button(onClick={finish()}) { Text("Back") }
            } }
        } }
    }
}

@Composable fun HealthConnectionsScreen(showBack:Boolean=true,initialPage:Int=0,rootTap:Int=0,back: () -> Unit) {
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
    var historyDays by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(7) }
    var scanAll by remember { mutableStateOf(false) }
    var deleteCopy by remember { mutableStateOf(false) }
    var disconnect by remember { mutableStateOf(false) }
    var receipt by remember { mutableStateOf<ImportReceipt?>(null) }
    if(summary!=null || overview!=null) SecureScreen()
    var readJob by remember { mutableStateOf<Job?>(null) }
    suspend fun refresh() {
        if(preview) return
        HealthGlance.clear()
        keepProgress=false
        progressError=false
        journey=null;summary=null;overview=null;showingSaved=false;hasSavedHistory=false
        availability=HealthConnectClient.getSdkStatus(context)
        granted=client?.permissionController?.getGrantedPermissions() ?: emptySet()
        if(granted.any { it in supported }) AppAlerts.connection(context,true)
        selected=granted.intersect(supported)
        val allowed=buildSet { if(stepsPermission in granted) add(HealthMetric.Steps);if(sleepPermission in granted) add(HealthMetric.SleepMinutes) }
        hasSavedHistory=privateStore.load(allowed)!=null
        try { keepProgress=privateStore.progress()!=null }
        catch(e:CancellationException) { throw e }
        catch(e:Exception) { progressError=true }
    }
    fun refreshSafely() { scope.launch {
        try { refresh() } catch(e: CancellationException) { throw e } catch(e: Exception) { granted=emptySet();selected=emptySet();message="Health Connect could not be checked. Try again from this screen." }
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
    if(showBack) TextButton(onClick=back) { Text("Back") }
    Text("Data and permissions",style=MaterialTheme.typography.displaySmall,modifier=Modifier.semantics { heading() })
    var page by androidx.compose.runtime.saveable.rememberSaveable(initialPage,rootTap) { mutableIntStateOf(initialPage) }
    if(client!=null) SectionPicker(listOf("Import","Saved","Access"),page,!busy) { page=it }
    message?.let { Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite},color=MaterialTheme.colorScheme.primary) }
    if(page==0) GoogleHealthCard()
    val canEarn=stepsPermission in granted || sleepPermission in granted
    val extra=granted.intersect(supported)-setOf(stepsPermission,sleepPermission)
    if(page==0 || client==null) Surface(color=MaterialTheme.colorScheme.surface,shape=androidx.compose.foundation.shape.RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                NavGlyph(1,true)
                Text("Health Connect",style=MaterialTheme.typography.titleLarge)
            }
            Text(when(availability) {
        HealthConnectClient.SDK_AVAILABLE -> if(canEarn) {
            val names=listOfNotNull(if(stepsPermission in granted) "Steps" else null,if(sleepPermission in granted) "Sleep" else null)
            names.joinToString(" + ")+" connected · "+if(keepProgress) "XP saving on" else "Preview only"
        } else "Connect steps or sleep for 50 XP per date. You choose what to allow."
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> "Install or update Health Connect to connect."
        else -> "Health Connect is unavailable for this device or profile."
            },color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if(client==null) {
        Button(onClick={refreshSafely()},modifier=Modifier.fillMaxWidth()) { Text("Check Health Connect again") }
    }
    if(progressError) Text("XP storage unavailable. This import is temporary. Check availability again before resetting.",color=MaterialTheme.colorScheme.error)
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
        if(page==0) {
        val prefs=remember(context) { context.getSharedPreferences("compare_access",0) }
        var sync by remember(page,reset,disconnect) { mutableStateOf(prefs.getBoolean("sync_on_open",false)) }
        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            Text("Sync on app open",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium)
            androidx.compose.material3.Switch(sync,{ enabled ->
                sync=enabled
                prefs.edit().putBoolean("sync_on_open",enabled).remove("last_sync").apply()
                if(enabled && !canEarn && !GoogleHealth.connected(context)) launcher?.launch(setOf(stepsPermission,sleepPermission).intersect(supported))
            },enabled=!busy,modifier=Modifier.semantics { contentDescription="Sync on app open" })
        }
        Text("On reopening STRIDE, read seven days of allowed steps and sleep and save XP dates privately. No automatic sharing.",style=MaterialTheme.typography.bodySmall)
        if(sync && !canEarn && !GoogleHealth.connected(context)) Text("Waiting for steps or sleep permission.")
        else if(sync && prefs.getBoolean("sync_failed",false)) Text("Last sync failed. Check Access or try a manual import.")
        else if(sync && prefs.getLong("last_sync",0)>0) Text("Last sync · "+java.text.DateFormat.getDateTimeInstance().format(java.util.Date(prefs.getLong("last_sync",0))))
        if(showingSaved) Text("Your charts are in Saved. Import again for the latest totals.")
        if(stepsPermission !in granted && sleepPermission !in granted) {
            Button(onClick={try { launcher?.launch(setOf(stepsPermission,sleepPermission).intersect(supported)) }
                catch(e:Exception) { message="Open Health Connect settings to choose access." }},
                enabled=!busy && (stepsPermission in supported || sleepPermission in supported),
                modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)) { Text("Connect Health Connect") }
        }
        if(granted.intersect(supported).isNotEmpty()) {
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            listOf(7,30).forEach { count -> FilterChip(colors=chipColors(),selected=historyDays==count,onClick={historyDays=count;journey=null;summary=null;overview=null},enabled=!busy,label={Text("$count days")}) }
        }
        if(canEarn && extra.isNotEmpty()) Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked=scanAll,onCheckedChange={scanAll=it},enabled=!busy,modifier=Modifier.semantics { contentDescription="Count other allowed records" })
            Text("Also count records in other allowed categories",style=MaterialTheme.typography.bodyMedium)
        }
        if(busy) {
            LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
            Text(readProgress)
            if(readProgress.startsWith("Reading")) TextButton(onClick={readJob?.cancel();message="Import cancelled."}) { Text("Cancel import") }
        }
        Button(onClick={
            busy=true;message=null;journey=null;summary=null;overview=null;showingSaved=false;readProgress="Preparing"
            readJob=scope.launch {
                try {
                    val now=Instant.now()
                    val zone=ZoneId.systemDefault()
                    val start=now.atZone(zone).toLocalDate().minusDays(historyDays.toLong()-1).atStartOfDay(zone).toInstant()
                    val importedOverview=if(!canEarn || (scanAll && extra.isNotEmpty())) readHealthOverview(client,start,now) { done,total -> readProgress="Reading category $done of $total" } else emptyList()
                    val permissions=client.permissionController.getGrantedPermissions()
                    val imported=if(stepsPermission in permissions || sleepPermission in permissions) {
                        HealthHistoryImporter(HealthConnectHistorySource(client)).read(historyDays,now,zone) { done,_ -> readProgress="Reading $done of $historyDays days" }
                    } else null
                    currentCoroutineContext().ensureActive()
                    val required=healthDataCatalog.filter { it.title in importedOverview.map { row -> row.title } }.map { it.permission }.toSet()
                    if(!client.permissionController.getGrantedPermissions().containsAll(required)) throw SecurityException()
                    currentCoroutineContext().ensureActive()
                    readProgress="Finishing import"
                    var pending:PersonalXp?=null
                    receipt=null
                    if(imported!=null) {
                        if(!HealthConnectHistorySource(client).grantedMetrics().containsAll(imported.allowed)) throw SecurityException()
                        pending=PersonalXp().include(imported)
                        receipt=ImportReceipt.from(imported,null)
                        if(keepProgress) {
                            try {
                                val before=privateStore.progress()
                                if(before!=null) {
                                    pending=privateStore.progress(imported)
                                    receipt=ImportReceipt.from(imported,before)
                                } else keepProgress=false
                                progressError=false
                            }
                            catch(e:CancellationException) { throw e }
                            catch(e:Exception) { progressError=true }
                        }
                    }
                    currentCoroutineContext().ensureActive()
                    summary=imported
                    journey=pending
                    overview=importedOverview.takeIf { it.isNotEmpty() }
                    message=if(imported==null) "Category scan complete. Allow steps or sleep for XP." else null
                } catch(e: CancellationException) { throw e }
                catch(e: SecurityException) { granted=emptySet();journey=null;summary=null;overview=null;privateStore.clear();hasSavedHistory=false;message="Read access is no longer available. Review your permissions." }
                catch(e: Exception) { journey=null;summary=null;overview=null;message="The summary could not be read. Try again or check Health Connect." }
                finally { busy=false }
            }
        },modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),enabled=!busy && granted.intersect(supported).isNotEmpty()) { Text(when { busy -> "Working…"; !canEarn -> "Count allowed records"; scanAll && extra.isNotEmpty() -> "Import and count records"; else -> "Import $historyDays days" }) }
        }
        journey?.takeIf { summary!=null }?.let { xp ->
            receipt?.let { ImportSummary(it) }
            PersonalJourney(xp,java.time.YearMonth.from(requireNotNull(summary).let { it.readAt.atZone(it.zone) }),keepProgress && !progressError)
            if(!keepProgress && !progressError && xp.dates.isNotEmpty()) {
                Text("Keep only the qualifying dates, encrypted on this phone until reset or disconnect. This does not save daily totals.")
                OutlinedButton(enabled=!busy,onClick={
                    val snapshot=summary ?: return@OutlinedButton
                    busy=true
                    readJob=scope.launch {
                        try {
                            if(!HealthConnectHistorySource(client).grantedMetrics().containsAll(snapshot.allowed)) throw SecurityException()
                            journey=privateStore.progress(snapshot)
                            receipt=ImportReceipt.from(snapshot,PersonalXp())
                            keepProgress=true
                        } catch(e:CancellationException) { throw e }
                        catch(e:SecurityException) { journey=null;summary=null;overview=null;message="Access changed. Read again." }
                        catch(e:Exception) { progressError=true }
                        finally { busy=false }
                    }
                }) { Text("Save XP") }
            }
        }
        if(!showingSaved) summary?.let { history ->
            TextButton(onClick={page=1}) { Text(if(hasSavedHistory) "Manage saved totals" else "Save daily totals") }
            HealthHistoryContent(history)
        }
        overview?.let { Fold("Other health records") { HealthOverviewContent(it) } }
        }
        if(page==2) {
        Text("Health permissions",style=MaterialTheme.typography.titleLarge)

        HealthAccessChoices(supported, granted, selected, busy) { selected=it }
        // Android shows nothing when every requested permission is already allowed, so open its settings instead.
        val missing=selected.intersect(supported)-granted
        Button(onClick={
            try { if(missing.isEmpty()) context.startActivity(Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)) else launcher?.launch(missing) }
            catch(e: Exception) { message="The permission screen could not open. Check Health Connect in Android Settings." }
        },enabled=!busy) { Text(if(missing.isEmpty()) "Change access in Health Connect" else "Choose access in Android") }
        }
        if(page==1) {
        Text("Saved health history",style=MaterialTheme.typography.titleLarge)
        if(!hasSavedHistory && summary==null) {
            Text("No history saved yet. Import your steps or sleep first.")
            Button(onClick={page=0}) { Text("Go to import") }
        }

        Text("This encrypted copy holds daily steps and sleep for up to 30 days. Saved XP only keeps dates.",style=MaterialTheme.typography.bodyMedium)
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
        },enabled=!busy) { Text(if(hasSavedHistory) "Replace saved totals" else "Save daily totals") }
        if(hasSavedHistory && !showingSaved) Button(onClick={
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
        },enabled=!busy && hasSavedHistory) { Text("View saved charts") }
        if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if(showingSaved) summary?.let { HealthHistoryContent(it) }
        }
        if(page==2 && granted.isNotEmpty()) Fold("Disconnect Health Connect") {
        TextButton(onClick={disconnect=true},enabled=!busy) { Text("Disconnect Health Connect") }
        }
        if(disconnect) AlertDialog(onDismissRequest={disconnect=false},
            title={Text("Disconnect and erase local progress?")},
            text={Text("This removes saved XP and history from this phone. Health Connect records and summaries already shared with friends remain. Remove shared summaries in Compare.")},
            dismissButton={TextButton(onClick={disconnect=false}) { Text("Keep connected") }},
            confirmButton={TextButton(onClick={disconnect=false;busy=true;scope.launch {
            try { readJob?.cancel();privateStore.clearProgress();keepProgress=false;journey=null;privateStore.clear();hasSavedHistory=false;client.permissionController.revokeAllPermissions();refresh();message="Disconnected. Private XP and saved history deleted." }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) { journey=null;summary=null;overview=null;message="Could not disconnect. Revoke STRIDE access in Health Connect settings." }
            finally { busy=false }
        }},enabled=!busy) { Text("Disconnect and erase") }})
    }
    if(page==2 || client==null) Fold("Privacy and storage") {
    TextButton(onClick={context.startActivity(Intent(context,HealthPrivacyActivity::class.java))}) { Text("How your health data is used") }
    if(keepProgress || progressError) {
        if(!progressError) Text("XP dates stay encrypted until reset or disconnect.")
        TextButton(onClick={reset=true},enabled=!busy) { Text("Reset private XP") }
    }
    if(hasSavedHistory) OutlinedButton(enabled=!busy,onClick={deleteCopy=true}) { Text("Delete saved totals") }
    if(deleteCopy) AlertDialog(onDismissRequest={deleteCopy=false},
        title={Text("Delete saved totals?")},text={Text("Saved XP and Health Connect records will stay unchanged.")},
        dismissButton={TextButton(onClick={deleteCopy=false}) { Text("Cancel") }},
        confirmButton={TextButton(onClick={
        deleteCopy=false;journey=null;summary=null;overview=null;showingSaved=false;busy=true
        readJob=scope.launch {
            try { privateStore.clear();hasSavedHistory=false;message="Saved private history deleted. Source records are unchanged." }
            catch(e: CancellationException) { throw e }
            catch(e: Exception) { message="Could not delete the private copy. Try again." }
            finally { busy=false }
        }
    },enabled=!busy) { Text("Delete totals") }})
    OutlinedButton(onClick={try { context.startActivity(Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)) } catch(e: Exception) { message="Open Android Settings and search for Health Connect." }}) { Text("Health Connect settings") }
    TextButton(onClick={refreshSafely()},enabled=!busy) { Text("Check availability again") }
    }

}

@Composable fun ImportSummary(receipt:ImportReceipt) {
    Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp).semantics(mergeDescendants=true) { liveRegion=LiveRegionMode.Polite },
            verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Text(receipt.headline,style=MaterialTheme.typography.titleLarge)
            Text(receipt.detail,style=MaterialTheme.typography.bodyMedium)
        }
    }
}
