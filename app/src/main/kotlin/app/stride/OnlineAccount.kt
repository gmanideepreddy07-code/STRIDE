package app.stride

import app.stride.domain.ChallengeKind
import app.stride.domain.EveryoneChallenge
import app.stride.domain.FriendBoard
import app.stride.domain.Relay
import app.stride.domain.RelayRoute
import app.stride.domain.RelayPlan
import app.stride.domain.Runner
import app.stride.domain.SharedAverage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

data class OnlineSession(val userId: String, val token: String)
data class OnlineProfile(val id: String, val username: String, val name: String, val discoverable: Boolean)
data class OnlineRequest(val id: String, val sender: String, val receiver: String, val status: String)
data class FriendDuel(val id:String,val host:String,val guest:String,val category:String,val status:String,val since:java.time.Instant)
class OnlineFailure(val status: Int,val feedback:String?=null): Exception()

/** Uses only the project's publishable key. Only the rotating refresh credential is persisted, encrypted on device. */
class OnlineAccount internal constructor(
    private val transport: (suspend (String,String,JSONObject?,String?) -> String)?
): ViewModel() {
    constructor(): this(null)
    var invitationAfterLogin:String?=null
    var invitation by mutableStateOf<String?>(null)
    var lastBoardRead by mutableStateOf<java.time.LocalDateTime?>(null)
        private set
    private var currentSession by mutableStateOf<OnlineSession?>(null)
    var session:OnlineSession?
        get()=currentSession
        private set(value) {
            currentSession=value
            if(value==null) widgetApplication?.let { ctx -> runCatching { StrideWidget.publish(ctx,null) } }
        }
    var profile by mutableStateOf<OnlineProfile?>(null); private set
    var friends by mutableStateOf<List<String>>(emptyList()); private set
    var requests by mutableStateOf<List<OnlineRequest>>(emptyList()); private set
    var duels by mutableStateOf<List<FriendDuel>>(emptyList()); private set
    var blocks by mutableStateOf<List<String>>(emptyList()); private set
    var memberLabels by mutableStateOf<Map<String,String>>(emptyMap()); private set
    var busy by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null); private set
    val configured get() = BuildConfig.SUPABASE_URL.startsWith("https://") && BuildConfig.SUPABASE_PUBLISHABLE_KEY.startsWith("sb_publishable_")

    var board by mutableStateOf<List<Pair<String,Long>>>(emptyList());private set
    var shareXp by mutableStateOf(false);private set
    /** Null until the server answers, and while it doesn't have the challenge update yet. */
    var challenges by mutableStateOf<List<EveryoneChallenge>?>(null);private set
    /** Challenge XP of this person and every friend, highest first. */
    var xpBoard by mutableStateOf<List<Pair<String,Int>>>(emptyList());private set
    private suspend fun challenge(op:String,id:String?=null,kind:ChallengeKind?=null,target:Int?=null,day:java.time.LocalDate?=null) {
        val args=JSONObject().put("op",op).put("challenge_id",id ?: JSONObject.NULL).put("metric_key",kind?.code ?: JSONObject.NULL)
            .put("goal",target ?: JSONObject.NULL).put("on_day",day?.toString() ?: JSONObject.NULL)
        val data=JSONObject(call("/rest/v1/rpc/everyone_challenge","POST",args,session?.token ?: throw OnlineFailure(401)))
        val items=data.getJSONArray("items")
        challenges=(0 until items.length()).mapNotNull { i ->
            val row=items.getJSONObject(i)
            val done=row.getJSONArray("finished")
            // A newer server may know kinds this version doesn't.
            val type=ChallengeKind.entries.firstOrNull { it.code==row.getString("metric") } ?: return@mapNotNull null
            EveryoneChallenge(row.getString("id"),row.getString("creator"),type,row.getInt("target"),java.time.LocalDate.parse(row.getString("day")),List(done.length()) { done.getString(it) })
        }
        val points=data.getJSONArray("board")
        xpBoard=List(points.length()) { i -> points.getJSONObject(i).let { it.getString("member") to it.getInt("xp") } }
    }
    /** Null until the server answers, and while it doesn't have the relay update yet. */
    var relays by mutableStateOf<List<Relay>?>(null);private set
    var routesAvailable by mutableStateOf(false)
        private set
    private suspend fun relay(op:String,today:java.time.LocalDate,id:String?=null,plan:JSONObject?=null,ran:List<java.time.LocalDate>?=null) {
        val rows=JSONArray(call("/rest/v1/rpc/team_relay","POST",JSONObject().put("op",op).put("relay_id",id ?: JSONObject.NULL).put("plan",plan ?: JSONObject.NULL)
            .put("ran",ran?.let { days -> JSONArray(days.map { it.toString() }) } ?: JSONObject.NULL).put("on_day",today.toString()),session?.token ?: throw OnlineFailure(401)))
        val parsed = List(rows.length()) { parseRelay(rows.getJSONObject(it)) }
        // Both versions return [] for a new account. Only a recognized wire value proves support.
        routesAvailable = parsed.isNotEmpty() && parsed.indices.all { i ->
            val code = rows.getJSONObject(i).optString("route")
            RelayRoute.entries.any { it.code == code }
        }
        relays = parsed
    }
    internal var reactions by mutableStateOf<Map<String,FriendSignal>>(emptyMap())
        private set
    private suspend fun reactionRequest(op:String,peer:String?=null,value:Reaction?=null) {
        val user=session ?: throw OnlineFailure(401)
        val args=JSONObject().put("op",op).put("peer",peer).put("reaction",value?.code)
        val rows=JSONArray(call("/rest/v1/rpc/friend_reactions","POST",args,user.token))
        if(user.userId==session?.userId) reactions=signals(rows)
    }

    internal fun react(peer:String,value:Reaction)=run {
        reactionRequest("send",peer,value)
        message="Reaction sent."
    }
    internal fun muteReactions(peer:String,mute:Boolean)=run {
        reactionRequest(if(mute) "mute" else "unmute",peer)
        message=if(mute) "Reactions muted." else "Reactions unmuted."
    }

    fun startRelay(plan:RelayPlan,friends:Set<String>,today:java.time.LocalDate)=run {
        if (!routesAvailable && plan.route != RelayRoute.Goa) {
            message="Only Hyderabad to Goa is available right now. Review your relay and try again."
            return@run
        }
        val settings=JSONObject().put("days",plan.days).put("rest",plan.rest).put("meters",plan.meters)
            .put("runs_only",plan.runsOnly).put("friends",JSONArray(friends.toList()))
        if(routesAvailable) settings.put("route",plan.route.code)
        relay("start",today,plan=settings)
        message=if(friends.isEmpty()) "Your relay has started." else "Your relay has started and your friends are invited."
    }
    /** [op] is join, leave or cancel. */
    fun answerRelay(op:String,id:String,today:java.time.LocalDate)=run { relay(op,today,id) }
    /** Sends only which days reached the distance, never the distance itself. */
    fun countRuns(id:String,days:List<java.time.LocalDate>,today:java.time.LocalDate)=run {
        fun done()=relays.orEmpty().firstOrNull { it.id==id }?.runner(session?.userId)?.finished==true
        val before=done()
        relay("run",today,id,ran=days)
        if(done() && !before) {
            message="You finished the relay."
            refreshChallenges()
        }
    }
    private suspend fun refreshChallenges() {
        try { challenge("list") } catch(e:OnlineFailure) { if(e.status!=404) throw e }
    }
    fun challengeEveryone(kind:ChallengeKind,target:Int,day:java.time.LocalDate)=
        run { challenge("create",kind=kind,target=target,day=day);message="Sent to all your friends." }
    fun claimChallenge(id:String)=
        run {
            fun xp()=xpBoard.firstOrNull { it.first==session?.userId }?.second ?: 0
            val before=xp()
            challenge("claim",id)
            message=if(challenges.orEmpty().none { it.id==id && session?.userId in it.finished })
                "Couldn’t confirm completion. Refresh to check this challenge."
            else if(xp()>before) "Challenge complete. You earned ${app.stride.domain.Challenges.XP} XP." else "Challenge complete. No additional XP was awarded."
        }
    fun changeSharing(value:Boolean)=run {
        val user=session ?: return@run
        call("/rest/v1/profiles?id=eq."+user.userId,"PATCH",JSONObject().put("share_xp",value),user.token)
        refreshData()
    }
    private var widgetApplication:android.app.Application?=null
    private var vault:SessionStore?=null
    private var renewAt=Long.MAX_VALUE
    var scores by mutableStateOf<Map<String,Pair<Int,Int>>>(emptyMap()); private set
    var rewards by mutableStateOf<List<Pair<String,Int>>>(emptyList()); private set
    var retryRestore by mutableStateOf(false); private set
    private var googleStore:SessionStore?=null
    private var appContext:android.content.Context?=null
    fun googleLogin(context:android.content.Context) = run(false) {
        if(session!=null) return@run
        if(!JSONObject(call("/auth/v1/settings","GET")).getJSONObject("external").optBoolean("google")) {
            message="Google sign-in is awaiting setup. Use email for now."
            return@run
        }
        val verifier=GoogleFlow.verifier()
        requireNotNull(googleStore).save(System.currentTimeMillis().toString()+"|"+verifier)
        val url=android.net.Uri.parse(BuildConfig.SUPABASE_URL+"/auth/v1/authorize").buildUpon()
            .appendQueryParameter("provider","google")
            .appendQueryParameter("redirect_to",GoogleFlow.redirect)
            .appendQueryParameter("code_challenge",GoogleFlow.challenge(verifier))
            .appendQueryParameter("code_challenge_method","s256").build()
        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,url))
    }
    private suspend fun finishGoogle(uri:android.net.Uri) {
        if(session!=null || uri.scheme!="app.stride.demo" || uri.host!="login" || uri.path!="/google") return
        val store=googleStore ?: return
        val saved=store.read() ?: return
        val code=uri.getQueryParameter("code")
        if(code.isNullOrBlank() || !GoogleFlow.fresh(saved,System.currentTimeMillis())) {
            runCatching { store.clear() }
            message="Google sign-in was cancelled or expired. Try again."
            return
        }
        val body=JSONObject().put("auth_code",code).put("code_verifier",saved.substringAfter('|'))
        try {
            accept(JSONObject(call("/auth/v1/token?grant_type=pkce","POST",body)))
        } finally {
            runCatching { store.clear() }
        }
        // PKCE verifier is always cleared in finally above.
        refreshData()
    }
    fun googleReturn(uri:android.net.Uri) {
        viewModelScope.launch {
            while(busy) delay(50)
            run(false) { finishGoogle(uri) }
        }
    }
    fun attach(context:android.content.Context) {
        if(appContext==null) appContext=context.applicationContext
        if(vault!=null || !configured) return
        googleStore=SessionStore(context,true)
        widgetApplication=context.applicationContext as? android.app.Application
        vault=SessionStore(context)
        restore()
    }
    fun restore() = run {
        retryRestore=true
        if(vault?.read()!=null) { renew();refreshData() }
        retryRestore=false
    }
    private suspend fun accept(data:JSONObject) {
        val next=OnlineSession(data.getJSONObject("user").getString("id"),data.getString("access_token"))
        check(session==null || session?.userId==next.userId)
        appContext?.let { ctx ->
            val ownerPrefs=ctx.getSharedPreferences("online_account_owner",android.content.Context.MODE_PRIVATE)
            val previousOwner=ownerPrefs.getString("user_id",null)
            if(previousOwner!=null && previousOwner!=next.userId) clearDeviceHealthState(ctx,previousOwner)
            ownerPrefs.edit().putString("user_id",next.userId).apply()
        }
        vault?.save(data.getString("refresh_token"))
        renewAt=System.currentTimeMillis()+((data.optLong("expires_in",3600)-120).coerceAtLeast(0)*1000)
        session=next
        invitationAfterLogin?.let { invitation=it;invitationAfterLogin=null }
        retryRestore=false
    }
    // The refresh credential changes on every use. The app and the background check take turns, and neither stops halfway.
    private suspend fun renew()=withContext(NonCancellable) { renewLock.withLock {
        val refresh=vault?.read() ?: throw OnlineFailure(401)
        try {
            accept(JSONObject(call("/auth/v1/token?grant_type=refresh_token","POST",JSONObject().put("refresh_token",refresh))))
        } catch(e:OnlineFailure) {
            if(e.status==400 || e.status==401) { clearSession();vault?.clear();throw OnlineFailure(401) }
            throw e
        }
    } }
    private companion object { val renewLock=Mutex() }
    /** Everything worth a phone notification: what waits for an answer, relay invitations included. */
    internal fun notices(today:java.time.LocalDate)=invites(session?.userId,requests,duels,memberLabels,java.time.Instant.now(),challenges.orEmpty(),today)+
        relayInvites(relays,session?.userId,memberLabels)
    /** For the background check, on an instance of its own. Null when signed out. */
    internal suspend fun waiting(context:android.content.Context,today:java.time.LocalDate):List<Invite>? {
        val store=SessionStore(context)
        if(!configured || store.read()==null) return null
        widgetApplication=context.applicationContext as? android.app.Application
        vault=store
        renew()
        refreshData()
        return notices(today)
    }
    private fun launchAction(renewFirst:Boolean=true,action: suspend () -> Unit):Job? {
        if(busy) return null
        busy=true; message=null
        return viewModelScope.launch {
            try {
                if(renewFirst && session!=null && System.currentTimeMillis()>=renewAt)
                    renew()
                action()
            }
            catch(e: CancellationException) { throw e }
            catch(e: OnlineFailure) {
                if(e.status==401) clearSession()
                message=e.feedback ?: when(e.status) {
                    401 -> "Sign in again to continue."
                    429 -> "Too many requests. Wait before trying again."
                    409 -> "That username or request already exists. Refresh and try again."
                    else -> "The request was not accepted. Check your details, email confirmation and privacy settings, then try again."
                }
            }
            catch(e: Exception) { message="Could not reach STRIDE. Check your connection and try again." }
            finally { busy=false }
        }
    }

    private fun run(renewFirst:Boolean=true,action:suspend () -> Unit) { launchAction(renewFirst,action) }
    var summaries by mutableStateOf<Map<String,List<SharedAverage>>>(emptyMap())
        private set
    var unavailable by mutableStateOf<Set<String>>(emptySet())
        private set

    private suspend fun fetchSummary(peer:String,op:String,sample:SharedAverage?):List<SharedAverage> {
        val args=JSONObject().put("op",op).put("peer",peer).put("metric_key",sample?.metric ?: JSONObject.NULL)
            .put("days_count",sample?.days ?: JSONObject.NULL).put("last_day",sample?.date ?: JSONObject.NULL)
            .put("val",sample?.value ?: JSONObject.NULL).put("n",sample?.samples ?: JSONObject.NULL)
        val rows=JSONArray(call("/rest/v1/rpc/compare_friend","POST",args,session?.token ?: throw OnlineFailure(401)))
        return List(rows.length()) { i ->
            val r=rows.getJSONObject(i)
            SharedAverage(r.getString("metric"),r.getInt("days"),r.getString("date"),r.getInt("value"),r.getInt("samples"),r.getBoolean("self"))
        }
    }

    /** Friends, requests, challenges and shared results. Null when already loading or signed out. */
    fun pull()=if(session==null) null else launchAction { refreshData();exchange(friends,"list",null) }
    fun loadBoard() = updateBoard(friends,"list",null)
    fun shareBoard(ids:List<String>,sample:SharedAverage) = updateBoard(ids,"share",sample)
    // Waits for results already on their way, so none arrives after the removal.
    fun removeShares(id:String) = run { shareLock.withLock { exchange(listOf(id),"remove",null) } }
    private val shareLock=Mutex()

    /** Why the last automatic send failed, for Sharing check. */
    var shareIssue by mutableStateOf(""); private set

    /** Sends what each friend doesn't have yet, without blocking the screen. False when anything failed; the next call sends the rest. */
    // shortcut: one request per result and friend, about 50 each on a new day. Add a bulk server call if friend lists grow past a dozen.
    suspend fun keepShared(owner:String,values:List<SharedAverage>,allowed:()->Boolean):Boolean {
        while(busy) delay(200)
        if(System.currentTimeMillis()>=renewAt) launchAction {}?.join()
        shareIssue=""
        var complete=true
        for(id in friends) {
            suspend fun put(op:String,sample:SharedAverage?):Boolean {
                fun live()=session?.userId==owner && id in friends && allowed()
                if(!live()) return false
                return try {
                    val rows=fetchSummary(id,op,sample)
                    if(session?.userId==owner && id in friends) summaries=summaries+(id to rows)
                    true
                } catch(e:CancellationException) { throw e }
                catch(e:OnlineFailure) { shareIssue=if(e.status==401) "Sign in again." else "The server refused them (code ${e.status}).";false }
                catch(_:Exception) { shareIssue="STRIDE’s server couldn’t be reached.";false }
            }
            if(!put("list",null)) { complete=false;continue }
            val due=values.filter { app.stride.domain.AutoShare.targets(it,listOf(id),summaries).isNotEmpty() }
            for(batch in due.chunked(4)) shareLock.withLock {
                if(coroutineScope { batch.map { async { put("share",it) } }.awaitAll() }.any { !it }) complete=false
            }
            // Parallel answers can arrive out of order, so finish with one fresh read.
            if(due.isNotEmpty() && !put("list",null)) complete=false
        }
        return complete
    }

    private fun updateBoard(ids:List<String>,op:String,sample:SharedAverage?) = run { exchange(ids,op,sample) }

    fun sendSelected(owner:String, peers:List<String>, values:List<SharedAverage>, stillAllowed:()->Boolean) = launchAction {
        var confirmed=0
        var attempted=0
        for(value in values) {
            if(session?.userId!=owner || !stillAllowed()) break
            val recipients=app.stride.domain.AutoShare.targets(value,FriendBoard.recipients(peers,friends),summaries)
            if(recipients.isEmpty()) continue
            attempted+=recipients.size
            confirmed+=exchange(recipients,"share",value)
        }
        message=when {
            attempted==0 -> "No new results to share."
            confirmed<attempted -> "Confirmed $confirmed of $attempted shares. Refresh to check the others."
            else -> "Shared $confirmed new results."
        }
    }
    private suspend fun exchange(ids:List<String>,op:String,sample:SharedAverage?):Int {
        val targets=FriendBoard.recipients(ids,friends)
        if(op=="list") {
            lastBoardRead=null
            summaries=emptyMap()
            unavailable=emptySet()
        }
        var success=0
        // Limit concurrent requests to the existing friendship-scoped endpoint.
        for(batch in targets.chunked(4)) {
            val results=coroutineScope {
                batch.map { id -> async {
                    try { id to fetchSummary(id,op,sample) }
                    catch(e:CancellationException) { throw e }
                    catch(e:OnlineFailure) { if(e.status==401) throw e else id to null }
                    catch(_:Exception) { id to null }
                } }.awaitAll()
            }
            for((id,rows) in results) {
                if(rows==null) {
                    unavailable=unavailable+id
                    if(op=="list") summaries=summaries-id
                } else {
                    success++
                    unavailable=unavailable-id
                    summaries=summaries+(id to rows)
                }
            }
        }
        if(op=="list") lastBoardRead=if(success==targets.size) java.time.LocalDateTime.now() else null
        message=when {
            success<targets.size && op=="share" -> "Confirmed $success of ${targets.size} shares. Refresh to check the others."
            success<targets.size && op=="remove" -> "Removal unconfirmed. Refresh and check sharing."
            success<targets.size -> "Some friends could not be loaded. Try Refresh."
            op=="share" -> "Shared with $success "+if(success==1) "friend." else "friends."
            op=="remove" -> "Removed your summaries for this friend."
            else -> null
        }
        return success
    }
    fun signIn(email: String,password: String) = run {
        val data=JSONObject(call("/auth/v1/token?grant_type=password","POST",JSONObject().put("email",email.trim()).put("password",password)))
        accept(data)
        refreshData()
    }
    var signupSuccess by mutableStateOf(0)
        private set
    fun signUp(email: String,password: String) = run {
        val response=JSONObject(call("/auth/v1/signup","POST",JSONObject().put("email",email.trim()).put("password",password)))
        if(response.optString("access_token").isNotBlank() && response.optString("refresh_token").isNotBlank()) {
            accept(response)
            refreshData()
        } else {
            signupSuccess++
            message="Check your email for a confirmation link. After confirming, return here and sign in. Already confirmed? Enter your password."
        }
    }
    fun deleteAccount(context: android.content.Context, confirmedUser: String) = run {
        if (session?.userId != confirmedUser) return@run
        // Finish cleanup even if navigation clears this ViewModel during the request.
        withContext(kotlinx.coroutines.NonCancellable) {
            renewLock.withLock {
                rpc("delete_my_account", JSONObject())
                clearSession()
                runCatching { vault?.clear() }
                runCatching { googleStore?.clear() }
            }
            runCatching { DailyReminder.set(context, null) }
            runCatching { context.getSystemService(android.app.job.JobScheduler::class.java).cancelAll() }
            runCatching { context.getSystemService(android.app.NotificationManager::class.java).cancelAll() }
            // Android erases the sandbox, including databases, private files and preferences.
            val clearing = runCatching {
                context.getSystemService(android.app.ActivityManager::class.java).clearApplicationUserData()
            }.getOrDefault(false)
            if (!clearing) {
                message="Account deleted. To finish erasing local data, open Android Settings → Apps → STRIDE → Storage → Clear data."
            }
        }
    }

    private suspend fun clearDeviceHealthState(ctx:android.content.Context,previousUser:String?) {
        runCatching { StrideWidget.publish(ctx,null) }
        runCatching { clearRecapExports(ctx) }
        HealthGlance.clear()
        GoogleHealth.disconnect(ctx)
        PhoneStats.clear()
        runCatching { PrivateHealthStore(ctx).clear() }
        runCatching { PrivateHealthStore(ctx).clearProgress() }
        runCatching { ChallengeAlerts.clearOnSignOut(ctx) }
        if(previousUser!=null) {
            runCatching { ctx.deleteSharedPreferences("comparison_$previousUser") }
            runCatching { ctx.deleteSharedPreferences("faceoff_$previousUser") }
        }
    }

    fun signOut() = run(renewFirst=false) {
        val token=session?.token
        val previousUser=session?.userId
        clearSession()
        renewLock.withLock {
            runCatching { vault?.clear() }
            runCatching { googleStore?.clear() }
        }
        appContext?.let { ctx ->
            val ownerPrefs=ctx.getSharedPreferences("online_account_owner",android.content.Context.MODE_PRIVATE)
            clearDeviceHealthState(ctx,previousUser ?: ownerPrefs.getString("user_id",null))
            ownerPrefs.edit().remove("user_id").apply()
        }
        if(token!=null) runCatching { call("/auth/v1/logout?scope=local","POST",token=token) }
        message="Signed out on this device."
    }
    private fun clearSession() { routesAvailable=false;reactions=emptyMap();session=null;invitation=null;invitationAfterLogin=null;lastBoardRead=null;summaries=emptyMap();unavailable=emptySet();challenges=null;relays=null;xpBoard=emptyList();board=emptyList();shareXp=false;retryRestore=false;renewAt=Long.MAX_VALUE;scores=emptyMap();rewards=emptyList();duels=emptyList();profile=null;friends=emptyList();requests=emptyList();blocks=emptyList();memberLabels=emptyMap() }
    fun refresh() = run { refreshData() }
    /** The screen may be hours old when someone comes back, or a notification may point at something newer. */
    fun returned() { if(session!=null) viewModelScope.launch { while(busy) delay(200);if(session!=null) refresh() } }
    fun saveProfile(username: String,name: String,discoverable: Boolean) = run {
        val user=session ?: return@run
        val normalized=username.trim().lowercase(java.util.Locale.ROOT)
        if(!Regex("[a-z0-9_]{3,24}").matches(normalized) || name.trim().length !in 1..60) {
            message="Use a 3–24 character username (a–z, 0–9, _) and a name of 1–60 characters.";return@run
        }
        val data=JSONObject().put("username",normalized).put("display_name",name.trim()).put("discoverable",discoverable)
        if(profile==null) { data.put("id",user.userId);call("/rest/v1/profiles","POST",data,user.token) }
        else call("/rest/v1/profiles?id=eq.${user.userId}","PATCH",data,user.token)
        refreshData();message="Profile saved."
    }
    fun sendRequest(username: String) = run {
        rpc("send_friend_request",JSONObject().put("target_username",username.trim().lowercase(java.util.Locale.ROOT)))
        refreshData();message="Request sent. Your friend can reply from the friends button in Compare."
    }
    fun resolve(id: String,decision: String) = run {
        rpc("resolve_friend_request",JSONObject().put("request_id",id).put("decision",decision))
        refreshData();message="Request updated."
    }
    fun block(id: String,value: Boolean) = run {
        rpc("set_friend_block",JSONObject().put("target_id",id).put("blocked",value))
        refreshData();message=if(value) "Blocked. Any friendship was removed." else "Unblocked. Friendship is not restored automatically."
    }
    fun removeFriend(id: String) = run {
        rpc("remove_friend",JSONObject().put("target_id",id));refreshData();message="Friend removed."
    }
    fun duel(action:String,target:String,category:String="") = run {
        try {
            rpc("duel_action",JSONObject().put("action_name",action).put("target",target).put("pillar",category))
        } catch(e:OnlineFailure) {
            if(e.status!=400) throw e
            message="That invitation is unavailable. Refresh to check for an open challenge or try again after 24 hours."
            return@run
        }
        refreshData()
        message=if(action=="invite") "Invitation sent. Your friend can reply in Compare, under Challenges." else "Challenge updated."
    }
    fun syncParticipation(context:android.content.Context,event:FriendDuel) =
        launchAction {
        if(androidx.health.connect.client.HealthConnectClient.getSdkStatus(context)!=androidx.health.connect.client.HealthConnectClient.SDK_AVAILABLE) {
            message="Health Connect is unavailable. Open Health, then Data and permissions."
            return@launchAction
        }
        val provider=androidx.health.connect.client.HealthConnectClient.getOrCreate(context.applicationContext)
        val source=HealthConnectHistorySource(provider)
        val metric=when(event.category) {
            "Activity" -> app.stride.domain.HealthMetric.Steps
            "Sleep" -> app.stride.domain.HealthMetric.SleepMinutes
            else -> return@launchAction
        }
        val now=java.time.Instant.now()
        val windows=app.stride.domain.DuelWindows.available(event.since,now)
        var matched=0
        for((index,window) in windows.withIndex()) {
            if(metric !in source.grantedMetrics()) { message="Allow this category in Health, under Data and permissions, first.";return@launchAction }
            val value=source.aggregate(metric,window.first,window.second)
            if(value==null || value<=0) continue
            if(metric !in source.grantedMetrics()) { message="Read permission changed. Sync stopped.";return@launchAction }
            currentCoroutineContext().ensureActive()
            rpc("record_day",JSONObject().put("event_id",event.id).put("day_index",index))
            matched++
        }
        refreshData()
        message="Matched $matched participation days. Repeated imports count once."
    }
    private suspend fun rpc(name: String,data: JSONObject) { call("/rest/v1/rpc/$name","POST",data,session?.token ?: throw OnlineFailure(401)) }
    private suspend fun ensureProfile(user: OnlineSession): JSONObject {
        suspend fun read() = JSONArray(call("/rest/v1/profiles?id=eq.${user.userId}&select=id,username,display_name,discoverable,share_xp","GET",token=user.token)).optJSONObject(0)
        return ProfileSetup.ensure(
            read = { read() },
            create = { handle, label ->
                val body=JSONObject().put("id",user.userId).put("username",handle)
                    .put("display_name",label).put("discoverable",false)
                call("/rest/v1/profiles","POST",body,user.token)
                body
            }
        )
    }

    fun allowRequests(enabled:Boolean) = run {
        val user=session ?: return@run
        val current=profile ?: return@run
        call("/rest/v1/profiles?id=eq.${user.userId}","PATCH",JSONObject().put("discoverable",enabled),user.token)
        profile=current.copy(discoverable=enabled)
    }

    private suspend fun refreshData() {
        val user=session ?: return
        val row=ensureProfile(user)
        profile=OnlineProfile(row.getString("id"),row.getString("username"),row.getString("display_name"),row.getBoolean("discoverable"))
        shareXp=row.optBoolean("share_xp",false)
        val incoming=JSONArray(call("/rest/v1/friend_requests?status=eq.pending&select=id,sender_id,receiver_id,status&order=created_at.desc&limit=100","GET",token=user.token))
        requests=List(incoming.length()) { incoming.getJSONObject(it).let { row -> OnlineRequest(row.getString("id"),row.getString("sender_id"),row.getString("receiver_id"),row.getString("status")) } }
        val connected=JSONArray(call("/rest/v1/friendships?select=user_a_id,user_b_id&limit=100","GET",token=user.token))
        friends=List(connected.length()) { connected.getJSONObject(it).let { row -> if(row.getString("user_a_id")==user.userId) row.getString("user_b_id") else row.getString("user_a_id") } }
        summaries=summaries.filterKeys { it in friends }
        unavailable=unavailable.intersect(friends.toSet())
        val visible=JSONArray(call("/rest/v1/profiles?select=id,username,display_name&limit=300","GET",token=user.token))
        memberLabels=(0 until visible.length()).associate { index -> visible.getJSONObject(index).let { it.getString("id") to "${it.getString("display_name")} · @${it.getString("username")}" } }
        val events=JSONArray(call("/rest/v1/friend_duels?select=id,host_id,guest_id,category,status,created_at,accepted_at&order=created_at.desc&limit=100","GET",token=user.token))
        duels=List(events.length()) { index ->
            val row=events.getJSONObject(index)
            val state=row.getString("status")
            FriendDuel(row.getString("id"),row.getString("host_id"),row.getString("guest_id"),row.getString("category"),state,
                java.time.Instant.parse(row.getString(if(state=="accepted") "accepted_at" else "created_at")))
        }
        val totals=JSONArray(call("/rest/v1/rpc/my_scores","POST",JSONObject(),user.token))
        scores=(0 until totals.length()).associate { i -> totals.getJSONObject(i).let { it.getString("event_id") to (it.getInt("mine") to it.getInt("theirs")) } }
        val ledger=JSONArray(call("/rest/v1/xp_history?select=awarded_at,amount&order=awarded_at.desc&limit=100","GET",token=user.token))
        rewards=List(ledger.length()) { i -> ledger.getJSONObject(i).let { it.getString("awarded_at").take(10) to it.getInt("amount") } }
        val leaders=JSONArray(call("/rest/v1/rpc/friend_board","POST",JSONObject(),user.token))
        board=List(leaders.length()) { i -> leaders.getJSONObject(i).let { it.getString("member") to it.getLong("points") } }
        // Before the leaderboard, because finishing the relay adds XP.
        try { relay("list",java.time.LocalDate.now()) } catch(e:OnlineFailure) { if(e.status!=404) throw e }
        refreshChallenges()
        val blocked=JSONArray(call("/rest/v1/blocked_users?select=blocked_id&limit=100","GET",token=user.token))
        blocks=List(blocked.length()) { blocked.getJSONObject(it).getString("blocked_id") }
        reactions=emptyMap()
        if(friends.isNotEmpty()) try { reactionRequest("list") }
        catch(e:CancellationException) { throw e }
        catch(e:OnlineFailure) { if(e.status==401) throw e }
        catch(_:java.io.IOException) { /* Optional inbox. Keep comparisons available offline. */ }
    }

    private suspend fun call(path: String,method: String,data: JSONObject?=null,token: String?=null): String {
        try {
            return transport?.invoke(path,method,data,token) ?: request(path,method,data,token)
        } catch(e:OnlineFailure) {
            if(e.status!=404) throw e
            val feedback=when(path) {
                "/rest/v1/rpc/delete_my_account" -> "Account deletion isn’t available yet. You’re still signed in and nothing was deleted."
                "/rest/v1/rpc/friend_reactions" -> {
                    reactions=emptyMap()
                    "Reactions aren’t available yet."
                }
                "/rest/v1/rpc/everyone_challenge" -> {
                    challenges=null
                    xpBoard=emptyList()
                    "Challenges aren’t available yet."
                }
                "/rest/v1/rpc/team_relay" -> {
                    routesAvailable=false
                    relays=null
                    "Team relays aren’t available yet."
                }
                else -> throw e
            }
            throw OnlineFailure(404,feedback)
        }
    }

    private suspend fun request(path:String,method:String,data:JSONObject?,token:String?): String = withContext(Dispatchers.IO) {
        check(configured)
        val connection=URL(BuildConfig.SUPABASE_URL.trimEnd('/')+path).openConnection() as HttpsURLConnection
        try {
            connection.requestMethod=method;connection.connectTimeout=15000;connection.readTimeout=15000;connection.instanceFollowRedirects=false
            connection.setRequestProperty("apikey",BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            connection.setRequestProperty("Content-Type","application/json")
            token?.let { connection.setRequestProperty("Authorization","Bearer $it") }
            if(data!=null) { connection.doOutput=true;connection.outputStream.use { it.write(data.toString().toByteArray(Charsets.UTF_8)) } }
            val status=connection.responseCode
            if(status !in 200..299) {
                val challenge=path.endsWith("/everyone_challenge") || path.endsWith("/team_relay")
                val feedback=if(path.endsWith("/friend_reactions") && status==400) "Check your friendship and the reaction limit before trying again." else if(challenge || path.startsWith("/auth/v1/signup") || path.startsWith("/auth/v1/token?grant_type=password")) {
                    runCatching {
                        connection.errorStream?.bufferedReader()?.use { reader ->
                            val buffer=CharArray(8192)
                            var length=0
                            while(length<buffer.size) {
                                val n=reader.read(buffer,length,buffer.size-length)
                                if(n<=0) break
                                length+=n
                            }
                            val body=JSONObject(String(buffer,0,length))
                            if(challenge) app.stride.domain.Challenges.refusal(body.optString("message")) else app.stride.domain.AuthFeedback.explain(body.optString("error_code"))
                        }
                    }.getOrNull()
                } else null
                throw OnlineFailure(status,feedback)
            }
            val text=connection.inputStream.bufferedReader().use { reader ->
                val result=StringBuilder();val buffer=CharArray(4096)
                while(true) { val count=reader.read(buffer);if(count<0) break;check(result.length+count<=1_000_000);result.append(buffer,0,count) }
                result.toString()
            }
            currentCoroutineContext().ensureActive()
            text
        } finally { connection.disconnect() }
    }
}

internal fun parseRelay(row: JSONObject): Relay {
    val schedule = row.optJSONObject("schedule") ?: row
    val plan = RelayPlan(schedule.getInt("days"), schedule.getInt("rest"), row.getInt("meters"), row.getBoolean("runs_only"),RelayRoute.from(row.optString("route")))
    val team = row.getJSONArray("team")
    val runners = List(team.length()) { index ->
        val who = team.getJSONObject(index)
        val legs = who.getJSONArray("legs")
        Runner(
            who.getString("member"), who.getBoolean("joined"), who.getBoolean("finished"),
            (0 until legs.length()).map { java.time.LocalDate.parse(legs.getString(it)) }.toSet(),
            if (who.isNull("joined_day")) null else java.time.LocalDate.parse(who.getString("joined_day"))
        )
    }
    return Relay(row.getString("id"), row.getString("creator"), java.time.LocalDate.parse(schedule.getString("starts")),
        plan, row.getBoolean("cancelled"), runners, hasJoinDates = row.optJSONObject("schedule") != null)
}
