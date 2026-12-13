package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable fun OnlineAccountScreen(model: OnlineAccount,showBack:Boolean=true,duels:Boolean=false,back: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember(model.profile) { mutableStateOf(model.profile?.username ?: "") }
    var name by remember(model.profile) { mutableStateOf(model.profile?.name ?: "") }
    var discoverable by remember(model.profile) { mutableStateOf(model.profile?.discoverable ?: false) }
    var friendName by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<Pair<String,()->Unit>?>(null) }
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val context=LocalContext.current
    DisposableEffect(lifecycle) {
        val observer=LifecycleEventObserver { _,event -> if(event==Lifecycle.Event.ON_STOP) password="" }
        lifecycle.addObserver(observer)
        val activity=generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()
        val flag=android.view.WindowManager.LayoutParams.FLAG_SECURE
        val alreadySecure=(activity?.window?.attributes?.flags ?: 0) and flag!=0
        activity?.window?.addFlags(flag)
        onDispose { lifecycle.removeObserver(observer);if(!alreadySecure) activity?.window?.clearFlags(flag) }
    }
    if(showBack) TextButton(onClick=back) { Text("← Back") }
    if(!showBack) PhotoHeader("FRIENDS") else Text(if(duels) "Duels" else "Account",style=MaterialTheme.typography.displaySmall)
    if(model.session==null) Text("Sign in to chat and compete.",color=MaterialTheme.colorScheme.onSurfaceVariant)
    if(!model.configured) { Text("The backend is not configured in this build.");return }
    if(model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    model.message?.let { Text(it,color=MaterialTheme.colorScheme.primary) }
    val session=model.session
    if(session==null) {

        if(model.retryRestore && !model.busy) {
            OutlinedButton(onClick=model::restore) { Text("Retry saved sign-in") }
            TextButton(onClick=model::signOut) { Text("Forget saved sign-in") }
        }
        var create by remember(model.signupSuccess) { mutableStateOf(false) }
        Surface(shape=androidx.compose.foundation.shape.RoundedCornerShape(26.dp),color=MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    listOf("Sign in","Create account").forEachIndexed { i,label ->
                        FilterChip(selected=create==(i==1),onClick={create=i==1;password=""},enabled=!model.busy,label={Text(label)})
                    }
                }
                OutlinedTextField(email,{email=it.take(254)},keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Email),label={Text("Email")},singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large)
                OutlinedTextField(password,{password=it.take(128)},keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Password),label={Text("Password")},visualTransformation=PasswordVisualTransformation(),singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.large)
                if(create) Text("Use at least 8 characters. Check your email for confirmation.",style=MaterialTheme.typography.bodySmall)
                Button(modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),onClick={
                    if(create) model.signUp(email.trim(),password) else model.signIn(email.trim(),password)
                    password=""
                },enabled=!model.busy && email.contains('@') && password.length>=(if(create) 8 else 1)) { Text(if(create) "Create account" else "Sign in") }
            }
        }
        Fold("Sign-in & privacy") {
        Text("Follow any email confirmation requested by the project. Passwords are sent securely to Supabase and are not saved in STRIDE. STRIDE keeps you signed in with an encrypted session on this device. Sign out to remove it.",style=MaterialTheme.typography.bodySmall)
        }
    } else {
        var section by remember(model.session?.userId) { mutableIntStateOf(0) }
        if(model.profile!=null && !showBack) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                listOf("People","Rooms","Duels").forEachIndexed { index,label ->
                    FilterChip(selected=section==index,onClick={section=index},label={Text(label)})
                }
            }
        }
        @Composable fun EditProfile() {
        Text(if(model.profile==null) "Create your profile" else "Your profile",style=MaterialTheme.typography.titleLarge)
        OutlinedTextField(username,{username=it.take(24)},label={Text("Username")},singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth())
        OutlinedTextField(name,{name=it.take(60)},label={Text("Display name")},singleLine=true,enabled=!model.busy,modifier=Modifier.fillMaxWidth())
        Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(discoverable,{discoverable=it},enabled=!model.busy)
            Text("Allow friend requests using my exact username",Modifier.weight(1f))
        }
        Button(onClick={model.saveProfile(username,name,discoverable)},enabled=!model.busy) { Text("Save profile") }
        }
        if(model.profile==null || (showBack && !duels)) EditProfile()
        if(duels && model.profile!=null) FriendChallenges(model,session.userId)
        if(model.profile!=null && !showBack) {
            if(section==1) {

            OnlineSocial(model,session.userId)
            Fold("Verified XP history") {
            Text("Verified XP history",style=MaterialTheme.typography.titleLarge)
            if(model.rewards.isEmpty()) Text("No verified awards yet. Participation points are separate from XP.")
            model.rewards.forEach { (date,amount) -> Text("$date · +$amount XP") }
            }
            } else if(section==2) FriendChallenges(model,session.userId)
            else {
            Text("Add a friend",style=MaterialTheme.typography.titleLarge)
            Text("Ask your friend for their username. They must enable friend requests. No contact list is uploaded.")
            OutlinedTextField(friendName,{friendName=it.take(24)},label={Text("Friend’s username")},enabled=!model.busy,modifier=Modifier.fillMaxWidth())
            Button(onClick={pending="Send a friend request to @${friendName.trim()}?" to {model.sendRequest(friendName)}},enabled=!model.busy && friendName.trim().length>=3) { Text("Send request") }
            Text("Pending requests",style=MaterialTheme.typography.titleLarge)
            if(model.requests.isEmpty()) Text("No pending requests.")
            model.requests.forEach { request ->
                val incoming=request.receiver==session.userId
                val other=if(incoming) request.sender else request.receiver
                Text("${if(incoming) "From" else "To"} ${model.memberLabels[other] ?: "Member ${other.take(8)}"}")
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    if(incoming) TextButton(onClick={model.resolve(request.id,"accepted")},enabled=!model.busy) { Text("Accept") }
                    TextButton(onClick={model.resolve(request.id,if(incoming) "declined" else "cancelled")},enabled=!model.busy) { Text(if(incoming) "Decline" else "Cancel") }
                    if(incoming) TextButton(onClick={pending="Block this member?" to {model.block(other,true)}},enabled=!model.busy) { Text("Block") }
                }
            }
            Text("Friends · ${model.friends.size}",style=MaterialTheme.typography.titleLarge)
            model.friends.forEach { id ->
                Text(model.memberLabels[id] ?: "Member ${id.take(8)}")
                Row {
                    TextButton(onClick={pending="Remove this friend and clear shared challenges and end shared room access?" to {model.removeFriend(id)}},enabled=!model.busy) { Text("Remove") }
                    TextButton(onClick={pending="Block this member and end the friendship, shared challenges and shared room access?" to {model.block(id,true)}},enabled=!model.busy) { Text("Block") }
                }
            }
            if(model.blocks.isNotEmpty()) {
                Text("Blocked members",style=MaterialTheme.typography.titleLarge)
                model.blocks.forEach { id -> TextButton(onClick={pending="Unblock this member? They can request again if you allow requests." to {model.block(id,false)}},enabled=!model.busy) { Text("Unblock ${id.take(8)}") } }
            }
            Text("Showing up to 100 entries.",style=MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick=model::refresh,enabled=!model.busy) { Text("Refresh friends & challenges") }
            }
        }
        if(showBack && !duels) OutlinedButton(onClick=model::signOut,enabled=!model.busy) { Text("Sign out") }
        if(!showBack) Fold("Account settings") {
            if(model.profile!=null) EditProfile()
        OutlinedButton(onClick=model::signOut,enabled=!model.busy) { Text("Sign out") }
        }
    }
    pending?.let { item -> AlertDialog(onDismissRequest={pending=null},title={Text(item.first)},confirmButton={TextButton(onClick={pending=null;item.second()},enabled=!model.busy) { Text("Confirm") }},dismissButton={TextButton(onClick={pending=null}) { Text("Cancel") }}) }
}

@Composable private fun FriendChallenges(model:OnlineAccount, me:String) {
    val appContext=LocalContext.current.applicationContext
    var chosen by remember { mutableStateOf<String?>(null) }
    var category by remember { mutableStateOf("Activity") }
    var confirm by remember { mutableStateOf<Pair<String,()->Unit>?>(null) }
    fun label(id:String)=model.memberLabels[id] ?: "Member "+id.take(8)
    Text("Seven days together",style=MaterialTheme.typography.headlineMedium)
    Text("Invite one friend. The week begins when they accept. Invitations expire in seven days. One invitation per friend every 24 hours. Sync is optional. Both friends can see participation totals. Raw readings stay private.")
    OutlinedButton(onClick=model::refresh,enabled=!model.busy) { Text("Refresh invitations") }
    if(model.friends.isEmpty()) Text("Add a friend in People to start a challenge.")
    else {
        Text("Choose a friend",style=MaterialTheme.typography.titleMedium)
        model.friends.forEach { id ->
            FilterChip(selected=chosen==id,onClick={chosen=id},label={Text(label(id))})
        }
        if(chosen?.let { it in model.friends }==true) {
            app.stride.domain.Pillar.entries.forEach { pillar ->
                FilterChip(selected=category==pillar.name,onClick={category=pillar.name},label={Text(pillar.name)})
            }
            Button(enabled=!model.busy,onClick={
                val id=chosen ?: return@Button
                val kind=category
                confirm="Invite "+label(id)+" to a seven-day "+kind+" challenge?" to { model.duel("invite",id,kind) }
            }) { Text("Invite friend") }
        }
    }
    Text("Invitations & history",style=MaterialTheme.typography.titleLarge)
    if(model.duels.isEmpty()) Text("No challenges yet.")
    model.duels.forEach { event ->
        val incoming=event.guest==me
        val end=event.since.plus(java.time.Duration.ofDays(7))
        val expired=!java.time.Instant.now().isBefore(end)
        val state=when(event.status) {
            "pending" -> if(expired) "Expired" else if(incoming) "Your invitation" else "Waiting for reply"
            "accepted" -> if(expired) "Week ended" else "In progress"
            else -> event.status.replaceFirstChar { it.uppercase() }
        }
        Surface(shape=MaterialTheme.shapes.large,color=MaterialTheme.colorScheme.surfaceVariant) {
            Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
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
                            confirm="Read $metric for this challenge from Health Connect? STRIDE saves which challenge days have a positive total on its server. Your friend sees your total points. Previously shared points remain until the friendship is removed." to {
                                model.syncParticipation(appContext,event)
                            }
                        }) { Text("Sync participation") }
                        TextButton(enabled=!model.busy || auto,onClick={
                            if(auto) auto=false else confirm="Automatically read $metric now and every 15 minutes while this page is open? STRIDE saves qualifying day indexes on its server and shows your total to this friend. Leaving the page stops automatic sync." to {auto=true}
                        }) { Text(if(auto) "Stop automatic sync" else "Auto-sync while here") }
                        model.message?.let { Text(it,style=MaterialTheme.typography.bodySmall) }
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
    Text("Removing or blocking a friend clears your shared challenge history.",style=MaterialTheme.typography.bodySmall)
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
        Text("$who · $count / 7")
        LinearProgressIndicator(progress={count/7f},modifier=Modifier.fillMaxWidth().height(9.dp),
            color=if(who=="You") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
    }
    Text("One point per synced 24-hour window. Extra activity or sleep adds no points. Unsynced days say nothing about your health. Device reports are unverified.",style=MaterialTheme.typography.bodySmall)
}
