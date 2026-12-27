package app.stride

import android.app.*
import android.app.job.*
import android.content.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.*
import java.time.LocalDate
import kotlinx.coroutines.*

/** Phone notifications for friend requests and challenges, off until chosen. Reads what Home would list; holds no health values. */
// shortcut: checks about every 30 minutes and Android may delay that. Move to push messages if alerts must be instant.
internal object ChallengeAlerts {
    private const val CHANNEL="challenges"
    private const val JOB=50
    /** The only pages a notification may open. */
    val routes=setOf("home","today","profile","health/data","challenges","challengeDuels","requests","relay")
    private fun prefs(ctx:Context)=ctx.getSharedPreferences("challenge_alerts",Context.MODE_PRIVATE)
    fun on(ctx:Context)=prefs(ctx).getBoolean("on",false)
    fun set(ctx:Context,on:Boolean) { prefs(ctx).edit().putBoolean("on",on).apply();schedule(ctx) }
    /** Cancels background polling and clears pending challenge notifications when signing out. */
    fun clearOnSignOut(ctx:Context) {
        val store=prefs(ctx)
        val manager=ctx.getSystemService(NotificationManager::class.java)
        store.getStringSet("seen",emptySet()).orEmpty().forEach { manager.cancel(it,JOB) }
        store.edit().putBoolean("on",false).remove("seen").apply()
        schedule(ctx)
    }

    fun schedule(ctx:Context) {
        val jobs=ctx.getSystemService(JobScheduler::class.java)
        if(!on(ctx)) jobs.cancel(JOB)
        // Scheduling again would restart the wait.
        else if(jobs.getPendingJob(JOB)==null) jobs.schedule(JobInfo.Builder(JOB,ComponentName(ctx,ChallengeAlertJob::class.java))
            .setPeriodic(30*60_000L).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).build())
    }
    /** Already visible in the app, so never announced later. */
    fun seen(ctx:Context,waiting:List<Invite>) {
        val manager=ctx.getSystemService(NotificationManager::class.java)
        waiting.forEach { manager.cancel(it.id,JOB) }
        // The open app can be behind the background check, so it adds to the list. The next check, always fresh, trims it.
        val before=if(on(ctx)) prefs(ctx).getStringSet("seen",emptySet()).orEmpty() else emptySet()
        prefs(ctx).edit().putStringSet("seen",before+waiting.map { it.id }).apply()
    }
    /** One notification per new item, ever. */
    fun announce(ctx:Context,waiting:List<Invite>) {
        if(!on(ctx) || !DailyReminder.allowed(ctx)) return
        val seen=prefs(ctx).getStringSet("seen",emptySet()).orEmpty()
        val manager=ctx.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL,"Challenges, The Relay and friend requests",NotificationManager.IMPORTANCE_DEFAULT))
        waiting.filter { it.id !in seen }.forEach { item ->
            val open=PendingIntent.getActivity(ctx,item.id.hashCode(),Intent(ctx,MainActivity::class.java).putExtra("open",item.route),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            manager.notify(item.id,JOB,Notification.Builder(ctx,CHANNEL).setSmallIcon(R.drawable.stride_notify).setContentTitle(item.title).setContentText(item.detail).setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).setContentIntent(open).build())
        }
        prefs(ctx).edit().putStringSet("seen",waiting.map { it.id }.toSet()).apply()
    }
}

class ChallengeAlertJob:JobService() {
    private val scope=MainScope()
    override fun onStartJob(params:JobParameters):Boolean {
        // An open app shows these itself.
        if(MainActivity.visible) return false
        scope.launch {
            try { OnlineAccount().waiting(applicationContext,LocalDate.now())?.let { if(!MainActivity.visible) ChallengeAlerts.announce(applicationContext,it) } }
            catch(e:CancellationException) { throw e }
            catch(_:Exception) { /* Offline or signed out. The next run tries again. */ }
            jobFinished(params,false)
        }
        return true
    }
    override fun onStopJob(params:JobParameters):Boolean { scope.coroutineContext.cancelChildren();return false }
    override fun onDestroy() { scope.cancel();super.onDestroy() }
}

/** [prompt] shows it only while off, for the Challenges page. */
@Composable internal fun AlertSetting(prompt:Boolean=false) {
    val ctx=LocalContext.current.applicationContext
    val preview=LocalInspectionMode.current
    val start=remember { !preview && ChallengeAlerts.on(ctx) && DailyReminder.allowed(ctx) }
    var on by remember { mutableStateOf(start) }
    if(prompt && start) return
    NotifySwitch("Challenge notifications","Get a notification when a friend challenges you, invites you or sends a request. It can take half an hour or longer.",on) { ChallengeAlerts.set(ctx,it);on=it }
}
