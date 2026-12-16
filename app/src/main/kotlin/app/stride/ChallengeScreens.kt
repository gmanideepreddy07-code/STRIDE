package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stride.domain.*

@Composable fun ChallengeLibrary(model: DemoController, editDraft: (String) -> Unit, open: (String) -> Unit) {
    var deleteDraftId by remember { mutableStateOf<String?>(null) }
    var category by rememberSaveable { mutableStateOf("All") }
    var joinedOnly by rememberSaveable { mutableStateOf(false) }
    Text("YOUR NEXT CHAPTER",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text("Everyone brings\nsomething.",style=MaterialTheme.typography.headlineLarge)
    Text("Explore activity, sleep and recovery quests. Join at your own pace; rest never costs you points.")
    Button(onClick={editDraft("new")},enabled=model.storageReady && !model.storageBusy) { Text("Create a friend challenge") }
    if(model.challengeDrafts.isNotEmpty()) {
        Text("Your challenge drafts",style=MaterialTheme.typography.titleLarge)
        model.challengeDrafts.forEach { draft ->
            Surface(shape=MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text(draft.title,style=MaterialTheme.typography.titleMedium)
                    Text("${draft.format.label} · ${draft.pillar} · Local draft",style=MaterialTheme.typography.bodySmall)
                    Text("${draft.start} → ${draft.end}")
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick={editDraft(draft.id)},enabled=!model.storageBusy) { Text("Review / edit") }
                        TextButton(onClick={deleteDraftId=draft.id},enabled=!model.storageBusy) { Text("Delete draft") }
                    }
                }
            }
        }
    }
    if(deleteDraftId!=null) AlertDialog(onDismissRequest={deleteDraftId=null},title={Text("Delete this local draft?")},text={Text("Only this draft is removed. No invitations have been sent.")},confirmButton={TextButton(onClick={deleteDraftId?.let(model::deleteChallengeDraft);deleteDraftId=null}) { Text("Delete") }},dismissButton={TextButton(onClick={deleteDraftId=null}) { Text("Keep draft") }})
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        (listOf("All")+Pillar.entries.map { it.name }).forEach { name ->
            FilterChip(colors=chipColors(),selected=category==name,onClick={category=name},label={Text(name)})
        }
    }
    FilterChip(colors=chipColors(),selected=joinedOnly,onClick={joinedOnly=!joinedOnly},label={Text("My quests · ${model.joined.size}")})
    val quests=DemoSeed.quests.filter { (category=="All" || it.pillar.name==category) && (!joinedOnly || it.id in model.joined) }
    if(quests.isEmpty()) {
        Text("No joined quests in this category.",style=MaterialTheme.typography.titleLarge)
        TextButton(onClick={joinedOnly=false;category="All"}) { Text("Explore all quests") }
    }
    quests.forEach { quest ->
        Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Text(quest.pillar.name.uppercase(),style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
                Text(quest.title,style=MaterialTheme.typography.headlineMedium)
                Text(quest.description)
                Text(if(quest.id in model.joined) "Joined · verification pending" else "Open to explore",style=MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick={open(quest.id)}) { Text("View quest") }
            }
        }
    }
    Text("Offline preview · No live opponents, dates or results are simulated. Draft your own competition above. Live invitations and verified scoring are still in development.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable fun ChallengeDetails(model: DemoController, id: String?, back: () -> Unit) {
    val quest=DemoSeed.quests.firstOrNull { it.id==id }
    var confirmLeave by remember { mutableStateOf(false) }
    TextButton(onClick=back) { Text("Back to quests") }
    if(quest==null) { Text("Quest unavailable",style=MaterialTheme.typography.headlineLarge);return }
    val joined=quest.id in model.joined
    Text("${quest.pillar.name.uppercase()} / DEMO QUEST",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)
    Text(quest.title,style=MaterialTheme.typography.headlineLarge)
    Text(quest.description)
    Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
            Text("Your participation",style=MaterialTheme.typography.titleLarge)
            Text(if(joined) "Joined" else "Not joined",style=MaterialTheme.typography.headlineMedium,color=MaterialTheme.colorScheme.primary)
            Text("01  Choose to join${if(joined) " · saved on this phone" else ""}")
            Text("02  Connect and import eligible health data · pending")
            Text("03  Server verifies participation · pending")
            Text("No verified progress yet. Missing data is not zero progress.",style=MaterialTheme.typography.bodySmall)
        }
    }
    Text("How this quest works",style=MaterialTheme.typography.titleLarge)
    Text(when(quest.pillar) {
        Pillar.Activity -> "Ordinary activity can support participation. There is no speed, calorie, distance or exercise-duration competition. Exact eligibility and capped rewards will be published before scoring starts."
        Pillar.Sleep -> "Participation will use an eligible imported sleep session. Sleep duration and sleep score are not rankings, and more sleep does not mean more XP. Exact eligibility remains pending."
        Pillar.Recovery -> "Recovery is a dedicated category. Rest is welcome, and physiological measurements never rank participants. Recovery eligibility is not implemented yet."
    })
    Text("Rewards",style=MaterialTheme.typography.titleLarge)
    Text("0 XP awarded. Joining, leaving and rejoining do not create rewards. Only eligible real imports and server-verified scoring can award XP.")
    Text("Leave whenever you need. There is no penalty, and your Health Connect permissions are unaffected.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    if(joined) OutlinedButton(onClick={confirmLeave=true},enabled=model.storageReady && !model.storageBusy) { Text("Leave quest") }
    else Button(onClick={model.join(quest.id)},enabled=model.storageReady && !model.storageBusy) { Text("Join demo quest") }
    if(confirmLeave) AlertDialog(onDismissRequest={confirmLeave=false},title={Text("Leave this quest?")},
        text={Text("Your local enrollment will be removed. No XP is lost, and you can join again later.")},
        confirmButton={TextButton(onClick={model.leaveQuest(quest.id);confirmLeave=false},enabled=!model.storageBusy) { Text("Leave quest") }},
        dismissButton={TextButton(onClick={confirmLeave=false}) { Text("Stay joined") }})
}
