package app.stride

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import java.time.*

/** One local notification a day, off until chosen. It never holds health values and is skipped once STRIDE was opened that day. */
internal object DailyReminder {
    private const val CHANNEL="daily"
    private fun prefs(ctx:Context)=ctx.getSharedPreferences("daily_reminder",Context.MODE_PRIVATE)
    /** Null when off. */
    fun hour(ctx:Context)=prefs(ctx).getInt("hour",-1).takeIf { it in 0..23 }
    fun opened(ctx:Context,date:LocalDate)=prefs(ctx).edit().putString("opened",date.toString()).apply()
    fun set(ctx:Context,hour:Int?) { prefs(ctx).edit().putInt("hour",hour ?: -1).apply();schedule(ctx) }
    fun allowed(ctx:Context)=ctx.getSystemService(NotificationManager::class.java).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT<33 || ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)

    fun schedule(ctx:Context) {
        val alarms=ctx.getSystemService(AlarmManager::class.java)
        val intent=PendingIntent.getBroadcast(ctx,0,Intent(ctx,ReminderReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarms.cancel(intent)
        val hour=hour(ctx) ?: return
        val now=ZonedDateTime.now()
        val today=now.toLocalDate().atTime(hour,0).atZone(now.zone)
        // Inexact is enough here and needs no extra permission.
        alarms.set(AlarmManager.RTC_WAKEUP,(if(today>now) today else today.plusDays(1)).toInstant().toEpochMilli(),intent)
    }
    fun show(ctx:Context) {
        if(hour(ctx)==null || !allowed(ctx) || prefs(ctx).getString("opened","")==LocalDate.now().toString()) return
        val manager=ctx.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL,"Daily reminder",NotificationManager.IMPORTANCE_DEFAULT))
        manager.notify(1,Notification.Builder(ctx,CHANNEL).setSmallIcon(R.drawable.stride_notify).setContentTitle("A new round is ready")
            .setContentText("See how yesterday went and make your call for tomorrow.").setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(ctx,0,Intent(ctx,MainActivity::class.java).putExtra("open","today"),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build())
    }
}

class ReminderReceiver:BroadcastReceiver() {
    override fun onReceive(ctx:Context,intent:Intent) {
        // Restarts, updates and clock changes arrive with an action. Only the alarm itself has none.
        if(intent.action==null) DailyReminder.show(ctx)
        DailyReminder.schedule(ctx)
        ChallengeAlerts.schedule(ctx)
    }
}

/** A switch that turns on only once Android allows notifications. */
@Composable internal fun NotifySwitch(title:String,detail:String,on:Boolean,change:(Boolean)->Unit) {
    val ctx=LocalContext.current.applicationContext
    var note by remember { mutableStateOf("") }
    val blocked="Notifications are off for STRIDE. Allow them in Android settings, then try again."
    val ask=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if(granted && DailyReminder.allowed(ctx)) { note="";change(true) } else note=blocked
    }
    Row(Modifier.fillMaxWidth().heightIn(min=56.dp).toggleable(on,role=Role.Switch) { next ->
        note=""
        if(!next || DailyReminder.allowed(ctx)) change(next)
        else if(Build.VERSION.SDK_INT>=33) ask.launch(Manifest.permission.POST_NOTIFICATIONS)
        else note=blocked
    },verticalAlignment=Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end=8.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            Text(detail,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(on,null)
    }
    if(note.isNotEmpty()) Text(note,Modifier.semantics { liveRegion=LiveRegionMode.Polite },style=MaterialTheme.typography.bodySmall)
}

@Composable internal fun ReminderSetting() {
    val ctx=LocalContext.current.applicationContext
    val preview=LocalInspectionMode.current
    var hour by remember { mutableStateOf(if(preview) null else DailyReminder.hour(ctx)) }
    fun choose(value:Int?) { DailyReminder.set(ctx,value);hour=value }
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        NotifySwitch("Daily reminder","One a day around the time you pick, and none if you already opened STRIDE.",hour!=null) { choose(if(it) 9 else null) }
        if(hour!=null) SectionPicker(listOf("9:00","13:00","19:00"),listOf(9,13,19).indexOf(hour)) { choose(listOf(9,13,19)[it]) }
    }
}
