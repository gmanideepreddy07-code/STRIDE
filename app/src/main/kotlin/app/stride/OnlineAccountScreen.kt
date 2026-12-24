package app.stride

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable fun OnlineAccountScreen(model: OnlineAccount,showBack:Boolean=true,duels:Boolean=false,duelFriend:String?=null,requestsOnly:Boolean=false,embedded:Boolean=false,rootTap:Int=0,back: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember(model.profile) { mutableStateOf(model.profile?.username ?: "") }
    var name by remember(model.profile) { mutableStateOf(model.profile?.name ?: "") }
    var friendName by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<Pair<String,()->Unit>?>(null) }
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer=LifecycleEventObserver { _,event -> if(event==Lifecycle.Event.ON_STOP) password="" }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    SecureScreen()
    if(!embedded && (showBack || duels || requestsOnly)) TextButton(onClick=back) { Text("Back") }
    val heading=when { requestsOnly->"Friend requests";duels->"1-on-1 weeks";showBack->"Account";else->"Your friends" }
    if(!embedded) SignalBanner(heading,"STRIDE")

    if(!model.configured) { Text("The backend is not configured in this build.");return }
    if(model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    model.message?.let { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite },color=MaterialTheme.colorScheme.primary) }
    val session=model.session
    if(session==null) {

        if(model.retryRestore && !model.busy) {
            OutlinedButton(onClick=model::restore) { Text("Retry saved sign-in") }
            TextButton(onClick=model::signOut) { Text("Forget saved sign-in") }
        }
        GoogleEntry(model) { password="" }
        Fold("Sign in or create an account with email") {
        val focus=LocalFocusManager.current
        val passwordFocus=remember { FocusRequester() }
        var create by remember(model.signupSuccess) { mutableStateOf(false) }
        val emailValid=android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
        val canSubmit=!model.busy && emailValid && password.length>=(if(create) 8 else 1)
        fun submit() {
            if(!canSubmit) return
            focus.clearFocus()
            if(create) model.signUp(email.trim(),password) else model.signIn(email.trim(),password)
            password=""
        }
        Surface(shape=androidx.compose.foundation.shape.RoundedCornerShape(26.dp),color=MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                SectionPicker(listOf("Sign in", "Create account"), if (create) 1 else 0, enabled = !model.busy) { index ->
                    val next = index == 1
                    if (create != next) {
                        create = next
                        password = ""
                    }
                }
                OutlinedTextField(email,{email=it.take(254)},keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Email,imeAction=ImeAction.Next),keyboardActions=KeyboardActions(onNext={passwordFocus.requestFocus()}),isError=email.isNotBlank() && !emailValid,label={Text("Email")},singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large)
                if(email.isNotBlank() && !emailValid) Text("Enter a complete email, like name@example.com.",color=MaterialTheme.colorScheme.error)
                OutlinedTextField(password,{password=it.take(128)},keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Password,imeAction=ImeAction.Done),keyboardActions=KeyboardActions(onDone={submit()}),label={Text("Password")},visualTransformation=PasswordVisualTransformation(),singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth().focusRequester(passwordFocus),shape=MaterialTheme.shapes.large)
                if(create) Text("Use at least 8 characters. Check your email for confirmation.",style=MaterialTheme.typography.bodySmall)
                Button(modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),onClick={submit()},enabled=canSubmit) { Text(if(create) "Create account" else "Sign in") }
            }
        }
        }
        Fold("Sign-in & privacy") {
        Text("Follow any email confirmation requested by the project. Passwords are sent securely to Supabase and are not saved in STRIDE. STRIDE keeps you signed in with an encrypted session on this device. Sign out to remove it.",style=MaterialTheme.typography.bodySmall)
        }
    } else {
        var section by androidx.compose.runtime.saveable.rememberSaveable(model.session?.userId,rootTap) { mutableIntStateOf(if(requestsOnly) 2 else 0) }
        if(model.profile!=null && !showBack && !requestsOnly) {
            SectionPicker(listOf("My friends","Requests"),if(section==2) 1 else 0) { section=if(it==1) 2 else 0 }
        }
        @Composable fun EditProfile() {
        Text("Choose how friends see you",style=MaterialTheme.typography.titleMedium)
        OutlinedTextField(username,{username=it.take(24)},label={Text("Friend ID")},singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth())
        OutlinedTextField(name,{name=it.take(60)},label={Text("Display name")},singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth())
        Button(onClick={model.saveProfile(username,name,model.profile?.discoverable ?: false)},enabled=!model.busy) { Text("Save profile") }
        }
        if(model.profile==null && !model.busy) {
            Button(onClick=model::refresh) { Text("Retry profile setup") }
        }
        if(model.profile!=null && !duels && !requestsOnly && (showBack || section==0)) {
            FriendPass(model)
            if(showBack) Fold("Edit name and friend ID") { EditProfile() }
        }
        if(showBack && !duels && model.profile!=null) Fold("Verified XP and leaderboard") {
            VerifiedBoard(model,session.userId)
            if(model.rewards.isEmpty()) Text("No verified awards. Private XP stays on your phone.")
            model.rewards.forEach { (date,amount) -> Text("$date · +$amount XP") }
        }
        if(duels && model.profile!=null) FriendChallenges(model,session.userId,duelFriend)
        if(model.profile!=null && !showBack) {
            if(section==0) {
            Text("Add a friend",style=MaterialTheme.typography.titleLarge)
            Text("Enter the friend ID they shared with you.")
            OutlinedTextField(friendName,{friendName=app.stride.domain.FriendBoard.inviteId(it) ?: it.trim().removePrefix("@").take(24)},label={Text("Friend ID")},enabled=!model.busy,modifier=Modifier.fillMaxWidth())
            Button(onClick={pending="Send a friend request to @${friendName.trim()}?" to {model.sendRequest(friendName)}},enabled=!model.busy && friendName.trim().length>=3) { Text("Send request") }
            val incomingCount=model.requests.count { it.receiver==session.userId }
            if(incomingCount>0) TextButton(onClick={section=2}) { Text("View requests ($incomingCount)") }
            Text("Friends · ${model.friends.size}",style=MaterialTheme.typography.titleLarge)
            if(model.friends.isEmpty()) Text("Accepted requests appear here. Check Requests for invitations.")
            model.friends.forEach { id ->
                val label=model.memberLabels[id]
                Box(Modifier.fillMaxWidth().then(if(label!=null && " · @" in label) Modifier.copiesId(label.substringAfterLast(" · @")) else Modifier).heightIn(min=48.dp),
                    contentAlignment=androidx.compose.ui.Alignment.CenterStart) { Text(label ?: "Member ${id.take(8)}") }
                Fold("Manage friendship") {
                    TextButton(onClick={pending="Remove this friend and clear your 1-on-1 challenges?" to {model.removeFriend(id)}},enabled=!model.busy) { Text("Remove") }
                    TextButton(onClick={pending="Block this member and end the friendship and your 1-on-1 challenges?" to {model.block(id,true)}},enabled=!model.busy) { Text("Block") }
                }
            }
            } else {
            Text("Pending requests",style=MaterialTheme.typography.titleLarge)
            if(model.requests.isEmpty()) Text(if(model.busy) "Checking for requests…" else "No pending requests.")
            model.requests.forEach { request ->
                val incoming=request.receiver==session.userId
                val other=if(incoming) request.sender else request.receiver
                Text("${if(incoming) "From" else "To"} ${model.memberLabels[other] ?: "Member ${other.take(8)}"}")
                FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    if(incoming) TextButton(onClick={model.resolve(request.id,"accepted")},enabled=!model.busy) { Text("Accept") }
                    TextButton(onClick={model.resolve(request.id,if(incoming) "declined" else "cancelled")},enabled=!model.busy) { Text(if(incoming) "Decline" else "Cancel") }
                    if(incoming) TextButton(onClick={pending="Block this member?" to {model.block(other,true)}},enabled=!model.busy) { Text("Block") }
                }
            }
            if(model.blocks.isNotEmpty()) {
                Text("Blocked members",style=MaterialTheme.typography.titleLarge)
                model.blocks.forEach { id -> TextButton(onClick={pending="Unblock this member? They can request again if you allow requests." to {model.block(id,false)}},enabled=!model.busy) { Text("Unblock ${id.take(8)}") } }
            }
            }
            OutlinedButton(onClick=model::refresh,enabled=!model.busy) { Text("Refresh friends and requests") }
        }
        if(showBack && !duels && !embedded) {
            OutlinedButton(onClick=model::signOut,enabled=!model.busy) { Text("Sign out") }
            val context = LocalContext.current.applicationContext
            DeleteAccountButton(session.userId, model.busy) { model.deleteAccount(context, it) }
        }
        if(!showBack && !requestsOnly) Fold("Edit my profile") {
            if(model.profile!=null) EditProfile()
        OutlinedButton(onClick=model::signOut,enabled=!model.busy) { Text("Sign out") }
        }
    }
    pending?.let { item -> AlertDialog(onDismissRequest={pending=null},title={Text(item.first)},confirmButton={TextButton(onClick={pending=null;item.second()},enabled=!model.busy) { Text("Confirm") }},dismissButton={TextButton(onClick={pending=null}) { Text("Cancel") }}) }
}

@Composable
internal fun DeleteAccountButton(userId: String, busy: Boolean, onConfirm: (String) -> Unit) {
    var confirming by remember(userId) { mutableStateOf(false) }
    TextButton(onClick={ confirming=true }, enabled=!busy) {
        Text("Delete account", color=MaterialTheme.colorScheme.error)
    }
    if(confirming) AlertDialog(
        onDismissRequest={ confirming=false },
        title={ Text("Permanently delete your account?") },
        text={ Text("Your profile, friends, shared results, messages and XP will be deleted. Relays, rooms and challenges you created will end for everyone. Friends keep earned XP. STRIDE will close and erase all its data on this device, including saved health history and demo progress. Your original watch data stays with its provider. This cannot be undone.", Modifier.verticalScroll(rememberScrollState())) },
        confirmButton={
            TextButton(enabled=!busy, onClick={
                confirming=false
                onConfirm(userId)
            }) { Text("Delete permanently", color=MaterialTheme.colorScheme.error) }
        },
        dismissButton={ TextButton(onClick={ confirming=false }) { Text("Cancel") } }
    )
}

@Composable private fun FriendChallenges(model:OnlineAccount, me:String, friend:String?) {
    val appContext=LocalContext.current.applicationContext
    var chosen by remember { mutableStateOf(friend) }
    var category by remember { mutableStateOf("Activity") }
    var confirm by remember { mutableStateOf<Pair<String,()->Unit>?>(null) }
    fun label(id:String)=model.memberLabels[id] ?: "Member "+id.take(8)
    fun over(event:FriendDuel)=event.status !in listOf("pending","accepted") || !java.time.Instant.now().isBefore(event.since.plus(java.time.Duration.ofDays(7)))
    @Composable fun Week(event:FriendDuel) {
        val incoming=event.guest==me
        val end=event.since.plus(java.time.Duration.ofDays(7))
        val expired=!java.time.Instant.now().isBefore(end)
        val state=when(event.status) {
            "pending" -> if(expired) "Expired" else if(incoming) "Your invitation" else "Waiting for reply"
            "accepted" -> if(expired) "Week ended" else "In progress"
            else -> event.status.replaceFirstChar { it.uppercase() }
        }
        Box {
            Column(Modifier.fillMaxWidth().innerGlass().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(event.category+" · "+state,style=MaterialTheme.typography.titleMedium)
                Text(label(if(incoming) event.host else event.guest))
                if(event.status in listOf("pending","accepted")) {
                    val date=end.atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm z"))
                    Text((if(event.status=="pending") "Reply deadline · " else "Week ends · ")+date)
                }
                if(event.status=="accepted" && event.category!="Recovery") {
                    model.scores[event.id]?.let { (mine,theirs) ->
                        DuelScorecard(mine,theirs,expired)
                    }
                    if(!expired) {
                        val lifecycle=LocalLifecycleOwner.current.lifecycle
                        var auto by remember(event.id,me) { mutableStateOf(false) }
                        LaunchedEffect(event.id,auto,lifecycle) {
                            if(auto) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                                while(java.time.Instant.now().isBefore(end)) {
                                    while(model.busy) delay(1000)
                                    val sync=model.syncParticipation(appContext,event)
                                    try { sync?.join() } finally { sync?.cancel() }
                                    delay(900000)
                                }
                            }
                        }
                        val metric=if(event.category=="Activity") "steps" else "sleep minutes"
                        OutlinedButton(enabled=!model.busy,onClick={
                            confirm="Read $metric for this challenge from Health Connect? Your friend sees how many days counted, never the readings." to {
                                model.syncParticipation(appContext,event)
                            }
                        }) { Text("Sync participation") }
                        TextButton(enabled=!model.busy || auto,onClick={
                            if(auto) auto=false else confirm="Read $metric now and every 15 minutes while this page is open? Your friend sees how many days counted, never the readings." to {auto=true}
                        }) { Text(if(auto) "Stop automatic sync" else "Auto-sync while here") }
                    }
                } else if(event.status=="accepted") Text("Recovery is unscored. No physiological readings are compared.")
                if(!expired && event.status=="pending" && incoming) {
                    Button(onClick={model.duel("accepted",event.id)},enabled=!model.busy) { Text("Accept challenge") }
                    TextButton(onClick={model.duel("declined",event.id)},enabled=!model.busy) { Text("Decline") }
                } else if(!expired && event.status in listOf("accepted","pending")) {
                    TextButton(onClick={confirm="End this challenge for both people?" to {model.duel("cancelled",event.id)}},enabled=!model.busy) {
                        Text(if(event.status=="pending") "Withdraw invitation" else "Leave challenge")
                    }
                }
            }
        }
    }
    val (past,current)=model.duels.partition(::over)
    // What needs an answer comes first.
    current.sortedBy { if(it.status=="pending" && it.guest==me) 0 else if(it.status=="accepted") 1 else 2 }.forEach { key(it.id) { Week(it) } }
    Text("Start a week",Modifier.semantics { heading() },style=MaterialTheme.typography.titleLarge)
    if(model.friends.isEmpty()) Text("Add a friend first, from the friends button in Compare.")
    else {
        Text("One point for each day you both record. It begins when your friend accepts.")
        FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) { model.friends.forEach { id ->
            FilterChip(colors=chipColors(),selected=chosen==id,onClick={chosen=id},label={Text(label(id).substringBefore(" · @"))})
        } }
        SectionPicker(app.stride.domain.Pillar.entries.map { it.name },app.stride.domain.Pillar.entries.indexOfFirst { it.name==category }) { category=app.stride.domain.Pillar.entries[it].name }
        Button(enabled=!model.busy && chosen in model.friends,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),onClick={ chosen?.let { model.duel("invite",it,category) } }) {
            Text(chosen?.takeIf { it in model.friends }?.let { "Invite "+label(it).substringBefore(" · @") } ?: "Choose a friend")
        }
        Text("One invitation per friend a day.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if(past.isNotEmpty()) Fold("Past weeks (${past.size})","past weeks") {
        past.forEach { event ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants=true) {},horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Text(label(if(event.guest==me) event.host else event.guest).substringBefore(" · @")+", "+event.category.lowercase(),Modifier.weight(1f))
                Text(if(event.status=="accepted") model.scores[event.id]?.let { (mine,theirs) -> "$mine to $theirs" } ?: "Finished" else if(event.status=="pending") "Expired" else event.status.replaceFirstChar { it.uppercase() },
                    color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    confirm?.let { item -> AlertDialog(onDismissRequest={confirm=null},title={Text(item.first)},confirmButton={TextButton(onClick={confirm=null;item.second()},enabled=!model.busy) { Text("Confirm") }},dismissButton={TextButton(onClick={confirm=null}) { Text("Cancel") }}) }
}

@Composable fun DuelScorecard(mine:Int,theirs:Int,finished:Boolean) {
    val verdict=when {
        mine+theirs==0 -> "No synced participation yet"
        mine==theirs -> "Tied"
        mine>theirs -> if(finished) "You won" else "You lead"
        else -> if(finished) "Your friend won" else "Your friend leads"
    }
    Text(verdict,style=MaterialTheme.typography.titleLarge)
    listOf("You" to mine,"Friend" to theirs).forEach { (who,count) ->
        Text("$who, $count of 7 days",style=MaterialTheme.typography.titleMedium)
        SevenDays(count,app.stride.design.LocalStrideColors.current.let { if(who=="You") it.you else it.them })
    }
    Text("One point per synced 24-hour window. Extra activity or sleep adds no points. Unsynced days say nothing about your health. Device reports are unverified.",style=MaterialTheme.typography.bodySmall)
}

@Composable
internal fun GoogleEntry(model:OnlineAccount, before:()->Unit = {}) {
    val context=LocalContext.current
    Button(onClick={before(); model.googleLogin(context)},enabled=model.configured && !model.busy,
        modifier=Modifier.fillMaxWidth().heightIn(min=54.dp)) { Text("Continue with Google") }
    Text("New here? We’ll create a friend ID for you. Health Connect needs separate permission on this phone.",
        style=MaterialTheme.typography.bodySmall)
}

/** Copies "@id" on a tap or a long press. Android 13 and later confirm a copy themselves. */
@Composable private fun Modifier.copiesId(username:String):Modifier {
    val context=LocalContext.current
    fun copy() {
        context.getSystemService(android.content.ClipboardManager::class.java).setPrimaryClip(android.content.ClipData.newPlainText("Friend ID","@$username"))
        if(android.os.Build.VERSION.SDK_INT<33) android.widget.Toast.makeText(context,"Friend ID copied",android.widget.Toast.LENGTH_SHORT).show()
    }
    return combinedClickable(onClickLabel="Copy friend ID",onLongClickLabel="Copy friend ID",onLongClick=::copy,onClick=::copy)
}

@Composable
internal fun FriendPass(model:OnlineAccount) {
    val person=model.profile ?: return
    val context=LocalContext.current
    Surface(shape=MaterialTheme.shapes.extraLarge,color=MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text("Your friend ID",style=MaterialTheme.typography.labelLarge)
            Column(Modifier.fillMaxWidth().copiesId(person.username).heightIn(min=48.dp),verticalArrangement=Arrangement.Center) {
                Text("@"+person.username,style=MaterialTheme.typography.titleLarge)
                Text("Tap or hold to copy",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                Text("Allow requests by ID",Modifier.weight(1f))
                Switch(checked=person.discoverable,onCheckedChange=model::allowRequests,enabled=!model.busy,
                    modifier=Modifier.semantics { contentDescription="Allow requests by friend ID" })
            }
            if(person.discoverable) {
                OutlinedButton(onClick={
                    val invite=android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type="text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT,"Compare with me on STRIDE · @"+person.username+"\nhttps://gmanideepreddy07-code.github.io/STRIDE-updates/#invite="+person.username+"\nIf the link doesn’t open, paste my ID in Compare.")
                    }
                    context.startActivity(android.content.Intent.createChooser(invite,"Share friend ID"))
                },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) { Text("Invite a friend") }
            } else Text("You can send requests. Turn this on to receive them too.",style=MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable fun VerifiedBoard(model:OnlineAccount,me:String) {
    Text("Friends · lifetime XP",style=MaterialTheme.typography.titleLarge)
    Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
        Checkbox(model.shareXp,{model.changeSharing(it)},enabled=!model.busy)
        Text("Share my verified XP total with accepted friends",Modifier.weight(1f))
    }
    Text("Only opted-in friends appear. Ties share a rank. Device-reported points do not count here.",style=MaterialTheme.typography.bodySmall)
    model.board.forEach { (id,xp) ->
        val rank=model.board.indexOfFirst { it.second==xp }+1
        val name=if(id==me) "You" else model.memberLabels[id] ?: "Friend"
        Row(Modifier.fillMaxWidth()) {
            Text("#$rank  $name",Modifier.weight(1f))
            Text("$xp XP",color=MaterialTheme.colorScheme.primary)
        }
    }
}
