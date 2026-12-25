package app.stride

import android.app.PendingIntent
import android.appwidget.*
import android.content.*
import android.widget.RemoteViews
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import app.stride.domain.*
import java.time.*
import java.time.format.DateTimeFormatter

internal fun widgetRank(me:String,sharing:Boolean,board:List<Pair<String,Long>>):Int? {
    if(!sharing) return null
    val mine=board.firstOrNull { it.first==me }?.second ?: return null
    return 1+board.count { it.second>mine }
}

internal data class WidgetSnapshot(val day:LocalDate,val steps:Long?,val relay:String?,val rank:Int?,val updated:Instant) {
    fun save(ctx:Context) {
        cache(ctx).edit {
            clear()
            putString("day",day.toString())
            steps?.let { putLong("steps",it) }
            putString("relay",relay)
            rank?.let { putInt("rank",it) }
            putLong("updated",updated.toEpochMilli())
        }
    }
    companion object {
        private fun cache(ctx:Context)=ctx.getSharedPreferences("stride_widget",Context.MODE_PRIVATE)
        fun clear(ctx:Context) { cache(ctx).edit(commit=true) { clear() } }
        fun read(ctx:Context):WidgetSnapshot? {
            val p=cache(ctx)
            val day=p.getString("day",null) ?: return null
            return WidgetSnapshot(LocalDate.parse(day),p.getLong("steps",-1).takeIf { it>=0 },
                p.getString("relay",null),p.getInt("rank",0).takeIf { it>0 },Instant.ofEpochMilli(p.getLong("updated",0)))
        }
    }
}

class StrideWidget:AppWidgetProvider() {
    override fun onUpdate(context:Context,manager:AppWidgetManager,ids:IntArray) {
        manager.updateAppWidget(ids,views(context,WidgetSnapshot.read(context)))
    }
    override fun onDisabled(context:Context) { WidgetSnapshot.clear(context) }

    companion object {
        internal fun publish(ctx:Context,data:WidgetSnapshot?) {
            if(data==null) WidgetSnapshot.clear(ctx)
            val manager=AppWidgetManager.getInstance(ctx)
            val ids=manager.getAppWidgetIds(ComponentName(ctx,StrideWidget::class.java))
            if(ids.isEmpty()) return
            data?.save(ctx)
            manager.updateAppWidget(ids,views(ctx,data))
        }
        internal fun views(ctx:Context,data:WidgetSnapshot?,today:LocalDate=LocalDate.now()):RemoteViews {
            val current=data?.takeIf { it.day==today }
            val intent=Intent(ctx,MainActivity::class.java).setAction("app.stride.OPEN_WIDGET").putExtra("open","today")
            return RemoteViews(ctx.packageName,R.layout.stride_widget).apply {
                setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(ctx,54,intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                setTextViewText(R.id.widget_steps,current?.steps?.let { "%,d".format(it) } ?: "—")
                setTextViewText(R.id.widget_relay,current?.relay ?: "—")
                setTextViewText(R.id.widget_rank,current?.rank?.let { "#"+it } ?: "—")
                setTextViewText(R.id.widget_updated,data?.let {
                    val time=it.updated.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM, HH:mm"))
                    "Updated "+time+if(current==null) " · Tap to refresh" else ""
                } ?: ctx.getString(R.string.widget_empty))
            }
        }
    }
}

/** Consume the foreground session and existing health readings only. */
@Composable internal fun UpdateHomeWidget(account:OnlineAccount) {
    val ctx=LocalContext.current.applicationContext
    val me=account.session?.userId ?: return
    val history=HealthGlance.history
    val state=HealthGlance.state
    val board=account.board
    val shared=account.shareXp
    val relays=account.relays
    LaunchedEffect(me,history,state,board,shared,relays,account.busy) {
        if(account.busy || account.session?.userId!=me || account.profile?.id!=me || state==Glance.Loading) return@LaunchedEffect
        val today=LocalDate.now()
        val steps=history?.takeIf { it.today==today && it.zone==ZoneId.systemDefault() && HealthMetric.Steps in it.allowed }
            ?.days?.lastOrNull { it.date==today }?.values?.get(HealthMetric.Steps)
        val progress=Relays.current(relays.orEmpty(),me,today)?.let { "${Relays.legs(it)}/${Relays.goal(it)}" }
        StrideWidget.publish(ctx,WidgetSnapshot(today,steps,progress,widgetRank(me,shared,board),history?.readAt ?: Instant.now()))
    }
}
