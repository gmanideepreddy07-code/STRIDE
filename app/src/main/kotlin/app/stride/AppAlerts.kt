package app.stride

import android.app.*
import android.app.job.*
import android.content.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.health.connect.client.HealthConnectClient
import kotlinx.coroutines.*

internal object AppAlerts {
    const val UPDATE="app_updates"
    const val CONNECTION="data_connection"
    const val JOB=51
    private fun prefs(ctx:Context)=ctx.getSharedPreferences("app_alerts",Context.MODE_PRIVATE)
    fun enabled(ctx:Context,key:String)=prefs(ctx).getBoolean(key,false)
    private fun cancel(ctx:Context,key:String)=ctx.getSystemService(NotificationManager::class.java).cancel(key,JOB)

    fun set(ctx:Context,key:String,on:Boolean) {
        prefs(ctx).edit { putBoolean(key,on) }
        if(!on) cancel(ctx,key)
        schedule(ctx)
    }

    fun schedule(ctx:Context) {
        val jobs=ctx.getSystemService(JobScheduler::class.java)
        if(!enabled(ctx,UPDATE) && !enabled(ctx,CONNECTION)) jobs.cancel(JOB)
        else if(jobs.getPendingJob(JOB)==null) {
            jobs.schedule(JobInfo.Builder(JOB,ComponentName(ctx,AppAlertJob::class.java))
                .setPeriodic(12*60*60_000L).setPersisted(true).build())
        }
    }

    private fun post(ctx:Context,key:String,title:String,text:String,page:String):Boolean {
        if(!enabled(ctx,key) || !DailyReminder.allowed(ctx) || MainActivity.visible) return false
        val manager=ctx.getSystemService(NotificationManager::class.java)
        val update=key==UPDATE
        manager.createNotificationChannel(NotificationChannel(key,if(update) "App updates" else "Data connection",NotificationManager.IMPORTANCE_DEFAULT))
        if(manager.getNotificationChannel(key)?.importance==NotificationManager.IMPORTANCE_NONE) return false
        val intent=Intent(ctx,MainActivity::class.java).setAction(key).putExtra("open",page)
        val pending=PendingIntent.getActivity(ctx,JOB,intent,PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        try {
            manager.notify(key,JOB,Notification.Builder(ctx,key).setSmallIcon(R.drawable.stride_notify)
                .setContentTitle(title).setContentText(text).setVisibility(Notification.VISIBILITY_PRIVATE)
                .setAutoCancel(true).setContentIntent(pending).build())
        } catch(_:SecurityException) { return false }
        return true
    }

    fun update(ctx:Context,code:Int,version:String) {
        if(code<=BuildConfig.VERSION_CODE || code<=prefs(ctx).getInt("announced",0)) return
        if(post(ctx,UPDATE,"STRIDE $version is available","Tap to review and install the update.","profile")) {
            prefs(ctx).edit { putInt("announced",code) }
            ctx.getSharedPreferences("release_checks",0).edit { remove("last") }
        }
    }

    fun reviewed(ctx:Context,code:Int) {
        if(code>=prefs(ctx).getInt("announced",0)) {
            prefs(ctx).edit { putInt("announced",code) }
            cancel(ctx,UPDATE)
        }
    }

    fun connection(ctx:Context,connected:Boolean) {
        if(connected) {
            if(prefs(ctx).getBoolean("reminded",false)) {
                prefs(ctx).edit { remove("reminded") }
                cancel(ctx,CONNECTION)
            }
        } else if(!prefs(ctx).getBoolean("reminded",false) &&
            post(ctx,CONNECTION,"Your data is not connected","Connect Google Health or Health Connect to compare stats.","health/data"))
            prefs(ctx).edit { putBoolean("reminded",true) }
    }

    suspend fun check(ctx:Context) {
        if(!DailyReminder.allowed(ctx)) return
        if(enabled(ctx,CONNECTION)) {
            try {
                val linked=GoogleHealth.connected(ctx) || (HealthConnectClient.getSdkStatus(ctx)==HealthConnectClient.SDK_AVAILABLE &&
                    HealthConnectClient.getOrCreate(ctx).permissionController.getGrantedPermissions().let { granted ->
                        healthDataCatalog.any { it.permission in granted }
                    })
                connection(ctx,linked)
            } catch(e:CancellationException) { throw e }
            catch(_:Exception) { /* An unknown permission state is not evidence of disconnection. */ }
        }
        if(enabled(ctx,UPDATE) && ctx.supportsUpdates()) {
            val build=try { withContext(Dispatchers.IO) { latest(ctx).second } }
                catch(e:CancellationException) { throw e }
                catch(_:Exception) { return }
            if(build!=null) update(ctx,build.code,build.version)
        }
    }
}

class AppAlertJob:JobService() {
    private val scope=MainScope()
    override fun onStartJob(params:JobParameters):Boolean {
        scope.launch {
            AppAlerts.check(applicationContext)
            jobFinished(params,false)
        }
        return true
    }
    override fun onStopJob(params:JobParameters):Boolean { scope.coroutineContext.cancelChildren();return false }
    override fun onDestroy() { scope.cancel();super.onDestroy() }
}

@Composable internal fun AppAlertSettings() {
    val ctx=LocalContext.current.applicationContext
    @Composable fun Option(key:String,title:String,detail:String) {
        var on by remember(key) { mutableStateOf(AppAlerts.enabled(ctx,key)) }
        NotifySwitch(title,detail,on) { AppAlerts.set(ctx,key,it);on=it }
    }
    if(remember { ctx.supportsUpdates() })
        Option(AppAlerts.UPDATE,"App updates","Notify me when a new version of STRIDE is available to install.")
    Option(AppAlerts.CONNECTION,"Data connection","Remind me once if neither Google Health nor Health Connect is linked.")
}
