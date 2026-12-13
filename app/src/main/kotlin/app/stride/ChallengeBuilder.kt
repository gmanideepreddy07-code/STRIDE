package app.stride

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.stride.domain.*
import java.time.LocalDate
import java.util.UUID

/** Installed only while the editor is composed; callers remove its route after leaving. */
class ChallengeNavigationGuard {
    var request: ((() -> Unit) -> Unit)? = null
}
val LocalChallengeNavigationGuard = staticCompositionLocalOf<ChallengeNavigationGuard?> { null }

@Composable fun ChallengeBuilder(model: DemoController,id: String,back: () -> Unit) {
    if(!model.storageReady) { Text("Loading local drafts…");return }
    val existing=model.challengeDrafts.firstOrNull { it.id==id }
    if(id!="new" && existing==null) { Text("Draft unavailable");TextButton(onClick=back) { Text("Back to challenges") };return }
    val newId=rememberSaveable(id) { UUID.randomUUID().toString() }
    val initial=remember(id) { existing ?: ChallengeDraft(newId,"","",Pillar.Activity,DraftFormat.Friends,listOf("Alex","Maya"),emptySet(),LocalDate.now().toString(),LocalDate.now().plusDays(6).toString(),5,"Orbit") }
    key(initial.id) { ChallengeEditor(model,initial,back) }
}

@Composable private fun ChallengeEditor(model: DemoController,initial: ChallengeDraft,back: () -> Unit) {
    var title by rememberSaveable { mutableStateOf(initial.title) }
    var description by rememberSaveable { mutableStateOf(initial.description) }
    var pillarName by rememberSaveable { mutableStateOf(initial.pillar.name) }
    var formatName by rememberSaveable { mutableStateOf(initial.format.name) }
    var participantsText by rememberSaveable { mutableStateOf(initial.participants.joinToString("\n")) }
    var teamText by rememberSaveable { mutableStateOf(initial.teamOne.joinToString("\n")) }
    var start by rememberSaveable { mutableStateOf(initial.start) }
    var end by rememberSaveable { mutableStateOf(initial.end) }
    var cap by rememberSaveable { mutableIntStateOf(initial.dailyCap) }
    var banner by rememberSaveable { mutableStateOf(initial.banner) }
    var review by rememberSaveable { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }
    var pendingExit by remember { mutableStateOf<(() -> Unit)?>(null) }
    var submitted by remember { mutableStateOf<ChallengeDraft?>(null) }
    var saveConfirmed by remember { mutableStateOf(false) }
    val names=participantsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val format=DraftFormat.valueOf(formatName)
    val team=if(format==DraftFormat.Teams) teamText.lines().filter { it in names }.toSet() else emptySet()
    val draft=ChallengeDraft(initial.id,title.trim(),description.trim(),Pillar.valueOf(pillarName),format,names,team,start.trim(),end.trim(),cap,banner)
    val errors=draft.errors()
    val persisted=model.challengeDrafts.firstOrNull { it.id==initial.id }
    val dirty=draft!=(persisted ?: initial)
    fun requestExit(action: () -> Unit) { if(!model.storageBusy) { if(dirty) pendingExit=action else action() } }
    fun exit() = requestExit(back)
    val guard=LocalChallengeNavigationGuard.current
    SideEffect { guard?.request = { action -> requestExit(action) } }
    DisposableEffect(guard) { onDispose { guard?.request=null } }
    BackHandler(enabled=dirty || model.storageBusy) { if(!model.storageBusy) exit() }
    LaunchedEffect(model.challengeDrafts,submitted) {
        if(submitted!=null && model.challengeDrafts.any { it==submitted }) { saveConfirmed=true;submitted=null }
    }
    TextButton(onClick={exit()},enabled=!model.storageBusy) { Text("← Back to challenges") }
    Text("FRIENDLY COMPETITION",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text(if(review) "Review your challenge." else "Make it your own.",style=MaterialTheme.typography.headlineLarge)
    Text("Local planning preview · Names are placeholders, not connected accounts. Saving never sends invitations or starts scoring.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    ChallengeBanner(banner)
    if(review) {
        ChallengeDraftReview(draft)
        if(saveConfirmed && draft==persisted) Text("Saved on this phone. No invitations sent.",color=MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick={review=false;saveConfirmed=false},enabled=!model.storageBusy) { Text("Edit details") }
            Button(onClick={submitted=draft;saveConfirmed=false;model.saveChallengeDraft(draft)},enabled=!model.storageBusy && errors.isEmpty() && draft!=persisted) { Text(if(model.storageBusy) "Saving…" else if(draft==persisted) "Saved" else "Save draft") }
        }
    } else {
        OutlinedTextField(title,{if(it.length<=60) title=it},label={Text("Challenge name")},supportingText={Text("${title.length}/60")},modifier=Modifier.fillMaxWidth(),enabled=!model.storageBusy)
        OutlinedTextField(description,{if(it.length<=500) description=it},label={Text("Description")},supportingText={Text("${description.length}/500")},modifier=Modifier.fillMaxWidth(),minLines=2,maxLines=5,enabled=!model.storageBusy)
        Text("Format",style=MaterialTheme.typography.titleMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            DraftFormat.entries.forEach { choice -> FilterChip(selected=format==choice,onClick={formatName=choice.name},enabled=!model.storageBusy,label={Text(choice.label)}) }
        }
        Text(format.explanation,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Category",style=MaterialTheme.typography.titleMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Pillar.entries.forEach { choice -> FilterChip(selected=pillarName==choice.name,onClick={pillarName=choice.name},enabled=!model.storageBusy,label={Text(choice.name)}) }
        }
        Text("Banner",style=MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            listOf("Orbit","Horizon","Pulse").forEach { choice -> FilterChip(selected=banner==choice,onClick={banner=choice},enabled=!model.storageBusy,label={Text(choice)}) }
        }
        OutlinedTextField(participantsText,{if(it.length<=650) participantsText=it},label={Text("Participant names · one per line")},supportingText={Text("Solo: 1 · Duel: 2 · Teams: 2–20 · Seasonal/custom: 1–20. Names must be unique.")},modifier=Modifier.fillMaxWidth(),minLines=3,maxLines=7,enabled=!model.storageBusy)
        if(format==DraftFormat.Teams) {
            Text("Team assignments",style=MaterialTheme.typography.titleMedium)
            Text("Choose a side for each name. Both teams need at least one participant.")
            names.distinct().forEach { name ->
                Column {
                    Text(name)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected=name in team,onClick={teamText=(team+name).joinToString("\n")},enabled=!model.storageBusy,label={Text("Team A")})
                        FilterChip(selected=name !in team,onClick={teamText=(team-name).joinToString("\n")},enabled=!model.storageBusy,label={Text("Team B")})
                    }
                }
            }
        }
        OutlinedTextField(start,{if(it.length<=10) start=it},label={Text("Start date · YYYY-MM-DD")},modifier=Modifier.fillMaxWidth(),singleLine=true,enabled=!model.storageBusy)
        OutlinedTextField(end,{if(it.length<=10) end=it},label={Text("End date · YYYY-MM-DD")},supportingText={Text("1–90 days, including both dates. Planning dates do not schedule a live event.")},modifier=Modifier.fillMaxWidth(),singleLine=true,enabled=!model.storageBusy)
        Text("Proposed daily cap: $cap points per person",style=MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick={cap--},enabled=cap>1 && !model.storageBusy) { Text("Lower cap") }
            OutlinedButton(onClick={cap++},enabled=cap<10 && !model.storageBusy) { Text("Raise cap") }
        }
        Text(draft.rule)
        Text("The cap is a maximum, not a daily target. No deductions for rest or missing data. XP rewards stay pending; no points are awarded by this draft.",style=MaterialTheme.typography.bodySmall)
        if(showErrors) errors.forEach { Text(it,color=MaterialTheme.colorScheme.error) }
        Button(onClick={showErrors=true;if(errors.isEmpty()) review=true},enabled=!model.storageBusy) { Text("Review challenge") }
    }
    if(pendingExit!=null) AlertDialog(onDismissRequest={pendingExit=null},title={Text("Discard unsaved changes?")},text={Text("The last saved draft is kept. Your unsaved edits will be lost.")},confirmButton={TextButton(onClick={val action=pendingExit;pendingExit=null;action?.invoke()}) { Text("Discard edits") }},dismissButton={TextButton(onClick={pendingExit=null}) { Text("Keep editing") }})
}

@Composable fun ChallengeDraftReview(draft: ChallengeDraft) {
    Text(draft.title,style=MaterialTheme.typography.headlineMedium)
    Text(draft.description)
    Text("${draft.format.label} · ${draft.pillar}",style=MaterialTheme.typography.titleMedium)
    Text(draft.format.explanation)
    Text("${draft.start} → ${draft.end}")
    if(draft.format==DraftFormat.Teams) {
        Text("Team A: ${draft.participants.filter { it in draft.teamOne }.joinToString()}")
        Text("Team B: ${draft.participants.filter { it !in draft.teamOne }.joinToString()}")
    } else Text("Participants: ${draft.participants.joinToString()}")
    Text("Maximum ${draft.dailyCap} proposed participation points per person per day.")
    Text(draft.rule)
    Text("No penalty for rest; missing data is not failure. Eligibility, team aggregation, ties and server verification are pending. This is not an active competition.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    Text("XP: not configured · Invitations: not sent",style=MaterialTheme.typography.bodySmall)
}

@Composable private fun ChallengeBanner(name: String) {
    val color=MaterialTheme.colorScheme.primary
    Surface(shape=MaterialTheme.shapes.large) {
        Canvas(Modifier.fillMaxWidth().height(100.dp)) {
            when(name) {
                "Horizon" -> repeat(5) { i -> drawLine(color.copy(alpha=.2f+i*.15f),Offset(0f,size.height*(.2f+i*.15f)),Offset(size.width,size.height*(.1f+i*.15f)),2.dp.toPx()) }
                "Pulse" -> repeat(7) { i -> val x=size.width*(i+1)/8;drawLine(color,Offset(x,size.height*.5f-(i%3+1)*10.dp.toPx()),Offset(x,size.height*.5f+(i%3+1)*10.dp.toPx()),4.dp.toPx()) }
                else -> repeat(3) { i -> drawCircle(color.copy(alpha=.3f+i*.25f),size.height*(.2f+i*.15f),style=Stroke(2.dp.toPx())) }
            }
        }
    }
}
